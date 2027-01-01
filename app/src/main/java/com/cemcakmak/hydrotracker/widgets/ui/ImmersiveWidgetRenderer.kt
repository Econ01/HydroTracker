package com.cemcakmak.hydrotracker.widgets.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import com.cemcakmak.hydrotracker.presentation.common.shapes.SquircleShape

/** One resolved beverage segment, with its effective hydration amount and display colour. */
internal data class ImmersiveRenderSegment(
    val effectiveAmount: Double,
    val colour: Color,
)

/** Vertical bounds of one coloured segment or inter-segment gap, measured from the top. */
internal data class ImmersiveSegmentBounds(
    val top: Float,
    val bottom: Float,
)

/** Coloured segment and gap positions for one Immersive fill. */
internal data class ImmersiveSegmentLayout(
    val segments: List<ImmersiveSegmentBounds>,
    val gaps: List<ImmersiveSegmentBounds>,
    val outerGap: Float = 0f,
)

private const val IMMERSIVE_SEGMENT_GAP_DP = 2f
private const val IMMERSIVE_SEGMENT_OUTER_GAP_DP = 2f

/**
 * Lays out valid bottom-to-top segments inside [fillHeight]. Outer and inter-segment gaps consume
 * part of the fill rather than increasing it, so no coloured content exceeds the original progress
 * bounds. Gap sizes are reduced only when necessary to keep every segment's height non-negative.
 */
internal fun calculateImmersiveSegmentLayout(
    height: Float,
    fillHeight: Float,
    segments: List<ImmersiveRenderSegment>,
    density: Float,
    showSegmentGaps: Boolean = true,
): ImmersiveSegmentLayout {
    val validSegments = segments.filter { it.effectiveAmount.isFinite() && it.effectiveAmount > 0.0 }
    val totalAmount = validSegments.sumOf { it.effectiveAmount }
    if (!height.isFinite() || !fillHeight.isFinite() || height <= 0f || fillHeight <= 0f ||
        validSegments.isEmpty() || !totalAmount.isFinite() || totalAmount <= 0.0
    ) {
        return ImmersiveSegmentLayout(emptyList(), emptyList())
    }

    val clampedFillHeight = fillHeight.coerceIn(0f, height)
    val maximumOuterGapTotal = (clampedFillHeight - validSegments.size).coerceAtLeast(0f)
    val outerGap = if (showSegmentGaps) {
        minOf(
            IMMERSIVE_SEGMENT_OUTER_GAP_DP * density,
            maximumOuterGapTotal / 2f,
        ).coerceAtLeast(0f)
    } else {
        0f
    }
    val contentHeight = (clampedFillHeight - outerGap * 2f).coerceAtLeast(0f)
    val maximumGapTotal = (contentHeight - validSegments.size).coerceAtLeast(0f)
    val gapHeight = if (showSegmentGaps && validSegments.size > 1) {
        minOf(
            IMMERSIVE_SEGMENT_GAP_DP * density,
            maximumGapTotal / (validSegments.size - 1),
        ).coerceAtLeast(0f)
    } else {
        0f
    }
    val colouredHeight = (contentHeight - gapHeight * (validSegments.size - 1)).coerceAtLeast(0f)

    var currentBottom = height - outerGap
    val segmentBounds = mutableListOf<ImmersiveSegmentBounds>()
    val gapBounds = mutableListOf<ImmersiveSegmentBounds>()
    validSegments.forEachIndexed { index, segment ->
        val segmentHeight = colouredHeight * (segment.effectiveAmount / totalAmount).toFloat()
        val segmentTop = currentBottom - segmentHeight
        segmentBounds += ImmersiveSegmentBounds(segmentTop, currentBottom)
        if (index < validSegments.lastIndex && gapHeight > 0f) {
            val gapTop = segmentTop - gapHeight
            gapBounds += ImmersiveSegmentBounds(gapTop, segmentTop)
            currentBottom = gapTop
        } else {
            currentBottom = segmentTop
        }
    }
    return ImmersiveSegmentLayout(segmentBounds, gapBounds, outerGap)
}

/** Draws the Immersive widget's track, bottom-up fill and optional outline. */
internal object ImmersiveWidgetRenderer {

    /**
     * @param surfaceColour Effective widget-background colour, also used for the transparent-mode
     * border. Pure black/white overrides are resolved by the caller.
     * @param fillColour Primary or success colour for the current progress state.
     * @param transparent Whether to omit the track and draw a 1dp [surfaceColour] border instead.
     * @param useSquircle Whether to use [SquircleShape] or the launcher's corner radius.
     * @param segments Optional chronological beverage segments. Empty means a single [fillColour].
     * @param showSegmentGaps Whether to draw outer/inter-segment gaps and inner corners. When false,
     * segments are continuous with flat internal boundaries and the inner radius at the top edge.
     */
    fun createBitmap(
        context: Context,
        size: DpSize,
        progress: Float,
        surfaceColour: Color,
        fillColour: Color,
        transparent: Boolean,
        layoutDirection: LayoutDirection,
        useSquircle: Boolean = true,
        segments: List<ImmersiveRenderSegment> = emptyList(),
        showSegmentGaps: Boolean = true,
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val width = (size.width.value * density).toInt().coerceAtLeast(1)
        val height = (size.height.value * density).toInt().coerceAtLeast(1)
        val outerRadius = resolveOuterRadius(context, width, height, useSquircle)
        val containerPath = createShapedPath(
            width = width.toFloat(),
            height = height.toFloat(),
            density = density,
            outerRadius = outerRadius,
            useSquircle = useSquircle,
            layoutDirection = layoutDirection,
        )
        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)
        val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)

        // Border first: rising water covers it. At the goal, omit it because segment gaps would
        // otherwise expose it along the container's vertical edges.
        if (transparent) {
            if (clampedProgress < 1f) {
                canvas.drawPath(containerPath, borderPaint(surfaceColour, density))
            }
        } else {
            canvas.drawPath(containerPath, fillPaint(surfaceColour))
        }

        val fillHeight = height * clampedProgress
        if (fillHeight > 0f) {
            val visibleSegments = segments.filter { it.effectiveAmount.isFinite() && it.effectiveAmount > 0.0 }
            val totalAmount = visibleSegments.sumOf { it.effectiveAmount }
            if (visibleSegments.isNotEmpty() && totalAmount.isFinite() && totalAmount > 0.0) {
                drawSegments(
                    canvas = canvas,
                    containerPath = containerPath,
                    width = width,
                    height = height,
                    fillHeight = fillHeight,
                    segments = visibleSegments,
                    outerRadius = outerRadius,
                    density = density,
                    useSquircle = useSquircle,
                    layoutDirection = layoutDirection,
                    showSegmentGaps = showSegmentGaps,
                )
            } else {
                val fillPath = createShapedPath(
                    width = width.toFloat(),
                    height = fillHeight,
                    density = density,
                    outerRadius = outerRadius,
                    useSquircle = useSquircle,
                    layoutDirection = layoutDirection,
                )
                fillPath.offset(0f, height - fillHeight)
                canvas.withClip(containerPath) {
                    drawPath(fillPath, fillPaint(fillColour))
                }
            }
        }

        return bitmap
    }

    private fun drawSegments(
        canvas: Canvas,
        containerPath: Path,
        width: Int,
        height: Int,
        fillHeight: Float,
        segments: List<ImmersiveRenderSegment>,
        outerRadius: Float,
        density: Float,
        useSquircle: Boolean,
        layoutDirection: LayoutDirection,
        showSegmentGaps: Boolean,
    ) {
        val layout = calculateImmersiveSegmentLayout(
            height = height.toFloat(),
            fillHeight = fillHeight,
            segments = segments,
            density = density,
            showSegmentGaps = showSegmentGaps,
        )
        val exteriorRadius = (outerRadius - layout.outerGap).coerceAtLeast(0f)
        val innerRadius = outerRadius * 0.25f
        val boundaryRadius = if (showSegmentGaps) innerRadius else 0f
        val segmentWidth = (width - layout.outerGap * 2f).coerceAtLeast(0f)
        canvas.withClip(containerPath) {
            segments.forEachIndexed { index, segment ->
                val bounds = layout.segments.getOrNull(index) ?: return@forEachIndexed
                val segmentHeight = bounds.bottom - bounds.top
                if (segmentHeight <= 0f || segmentWidth <= 0f) return@forEachIndexed

                val topRadius = when {
                    index != segments.lastIndex -> boundaryRadius
                    showSegmentGaps -> exteriorRadius
                    else -> innerRadius
                }
                val bottomRadius = if (index == 0) exteriorRadius else boundaryRadius
                val segmentPath = createShapedPath(
                    width = segmentWidth,
                    height = segmentHeight,
                    density = density,
                    outerRadius = outerRadius,
                    topRadius = topRadius,
                    bottomRadius = bottomRadius,
                    useSquircle = useSquircle,
                    layoutDirection = layoutDirection,
                )
                segmentPath.offset(layout.outerGap, bounds.top)
                drawPath(segmentPath, fillPaint(segment.colour))
            }
        }
    }

    /** Creates a path with independent top and bottom radii in pixels. */
    private fun createShapedPath(
        width: Float,
        height: Float,
        density: Float,
        outerRadius: Float,
        useSquircle: Boolean,
        layoutDirection: LayoutDirection,
        topRadius: Float = outerRadius,
        bottomRadius: Float = outerRadius,
    ): Path {
        if (width <= 0f || height <= 0f) return Path()
        val maximumRadius = minOf(width, height) / 2f
        val resolvedTopRadius = topRadius.coerceIn(0f, maximumRadius)
        val resolvedBottomRadius = bottomRadius.coerceIn(0f, maximumRadius)
        if (useSquircle) {
            val outline = SquircleShape(
                topStart = CornerSize((resolvedTopRadius / density).dp),
                topEnd = CornerSize((resolvedTopRadius / density).dp),
                bottomEnd = CornerSize((resolvedBottomRadius / density).dp),
                bottomStart = CornerSize((resolvedBottomRadius / density).dp),
            ).createOutline(
                androidx.compose.ui.geometry.Size(width, height),
                layoutDirection,
                Density(density),
            ) as Outline.Generic
            // SquircleShape caches outlines; each render needs an independent path before offsetting.
            return Path(outline.path.asAndroidPath())
        }
        return Path().apply {
            addRoundRect(
                RectF(0f, 0f, width, height),
                floatArrayOf(
                    resolvedTopRadius, resolvedTopRadius,
                    resolvedTopRadius, resolvedTopRadius,
                    resolvedBottomRadius, resolvedBottomRadius,
                    resolvedBottomRadius, resolvedBottomRadius,
                ),
                Path.Direction.CW,
            )
        }
    }

    /** Resolves the selected container's effective outer radius before per-segment clamping. */
    internal fun resolveOuterRadius(
        context: Context,
        width: Int,
        height: Int,
        useSquircle: Boolean,
    ): Float {
        val density = context.resources.displayMetrics.density
        val radius = when {
            useSquircle -> 40.dp.value * density
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                context.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
            }
            else -> 16.dp.value * density
        }
        return radius.coerceIn(0f, minOf(width, height) / 2f)
    }

    private fun fillPaint(colour: Color): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colour.toArgb()
    }

    private fun borderPaint(colour: Color, density: Float): Paint = fillPaint(colour).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.dp.value * density
        strokeJoin = Paint.Join.ROUND
    }
}
