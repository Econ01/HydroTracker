package com.cemcakmak.hydrotracker.widgets.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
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
import com.cemcakmak.hydrotracker.presentation.common.shapes.PillShape
import com.cemcakmak.hydrotracker.presentation.common.shapes.SquircleShape

/** One source segment and its physical start-to-end bounds in the horizontal fill. */
internal data class ImmersiveHorizontalSegment(
    val sourceIndex: Int,
    val bounds: ImmersiveSegmentBounds,
)

/** Physical segment and gap positions for a horizontal fill. */
internal data class ImmersiveHorizontalLayout(
    val segments: List<ImmersiveHorizontalSegment>,
    val gaps: List<ImmersiveSegmentBounds>,
    val outerGap: Float,
)

/** Converts the vertical bottom-to-top layout into chronological start-to-end geometry. */
internal fun calculateHorizontalLayout(
    width: Float,
    fillWidth: Float,
    segments: List<ImmersiveRenderSegment>,
    density: Float,
    showSegmentGaps: Boolean,
): ImmersiveHorizontalLayout {
    val vertical = calculateImmersiveSegmentLayout(
        height = width,
        fillHeight = fillWidth,
        segments = segments,
        density = density,
        showSegmentGaps = showSegmentGaps,
    )
    val horizontalSegments = vertical.segments.mapIndexed { index, bounds ->
        ImmersiveHorizontalSegment(
            sourceIndex = index,
            bounds = ImmersiveSegmentBounds(
                top = width - bounds.bottom,
                bottom = width - bounds.top,
            ),
        )
    }.sortedBy { it.bounds.top }
    val horizontalGaps = vertical.gaps.map { bounds ->
        ImmersiveSegmentBounds(
            top = width - bounds.bottom,
            bottom = width - bounds.top,
        )
    }.sortedBy { it.top }
    return ImmersiveHorizontalLayout(horizontalSegments, horizontalGaps, vertical.outerGap)
}

/** Renders the one-row Immersive layout, advancing horizontally from start to end. */
internal object ImmersiveHorizontalRenderer {

    fun createBitmap(
        context: Context,
        size: DpSize,
        progress: Float,
        surfaceColour: Color,
        fillColour: Color,
        transparent: Boolean,
        layoutDirection: LayoutDirection,
        useSquircle: Boolean,
        segments: List<ImmersiveRenderSegment>,
        showSegmentGaps: Boolean,
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val width = (size.width.value * density).toInt().coerceAtLeast(1)
        val height = (size.height.value * density).toInt().coerceAtLeast(1)
        val outerRadius = ImmersiveWidgetRenderer.resolveOuterRadius(context, width, height, useSquircle)
        val containerRadius = height / 2f
        val containerPath = createHorizontalShapedPath(
            width = width.toFloat(),
            height = height.toFloat(),
            density = density,
            startRadius = containerRadius,
            endRadius = containerRadius,
            useSquircle = useSquircle,
            usePillShape = useSquircle,
        )
        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)
        if (layoutDirection == LayoutDirection.Rtl) {
            canvas.translate(width.toFloat(), 0f)
            canvas.scale(-1f, 1f)
        }
        val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)

        if (transparent) {
            if (clampedProgress < 1f) {
                canvas.drawPath(containerPath, borderPaint(surfaceColour, density))
            }
        } else {
            canvas.drawPath(containerPath, fillPaint(surfaceColour))
        }

        val fillWidth = width * clampedProgress
        if (fillWidth > 0f) {
            val visibleSegments = segments.filter { it.effectiveAmount.isFinite() && it.effectiveAmount > 0.0 }
            val totalAmount = visibleSegments.sumOf { it.effectiveAmount }
            if (visibleSegments.isNotEmpty() && totalAmount.isFinite() && totalAmount > 0.0) {
                drawSegments(
                    canvas = canvas,
                    containerPath = containerPath,
                    width = width,
                    height = height,
                    fillWidth = fillWidth,
                    segments = visibleSegments,
                    outerRadius = outerRadius,
                    density = density,
                    useSquircle = useSquircle,
                    showSegmentGaps = showSegmentGaps,
                )
            } else {
                val fillPath = createHorizontalShapedPath(
                    width = fillWidth,
                    height = height.toFloat(),
                    density = density,
                    startRadius = outerRadius,
                    endRadius = outerRadius,
                    useSquircle = useSquircle,
                )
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
        fillWidth: Float,
        segments: List<ImmersiveRenderSegment>,
        outerRadius: Float,
        density: Float,
        useSquircle: Boolean,
        showSegmentGaps: Boolean,
    ) {
        val layout = calculateHorizontalLayout(
            width = width.toFloat(),
            fillWidth = fillWidth,
            segments = segments,
            density = density,
            showSegmentGaps = showSegmentGaps,
        )
        val exteriorRadius = (outerRadius - layout.outerGap).coerceAtLeast(0f)
        val innerRadius = outerRadius * 0.25f
        val boundaryRadius = if (showSegmentGaps) innerRadius else 0f
        val segmentHeight = (height - layout.outerGap * 2f).coerceAtLeast(0f)
        canvas.withClip(containerPath) {
            layout.segments.forEachIndexed { index, horizontalSegment ->
                val segment = segments[horizontalSegment.sourceIndex]
                val bounds = horizontalSegment.bounds
                val segmentWidth = bounds.bottom - bounds.top
                if (segmentWidth <= 0f || segmentHeight <= 0f) return@forEachIndexed

                val startRadius = if (index == 0) exteriorRadius else boundaryRadius
                val endRadius = if (index == segments.lastIndex) {
                    exteriorRadius
                } else {
                    boundaryRadius
                }
                val segmentPath = createHorizontalShapedPath(
                    width = segmentWidth,
                    height = segmentHeight,
                    density = density,
                    startRadius = startRadius,
                    endRadius = endRadius,
                    useSquircle = useSquircle,
                )
                segmentPath.offset(layout.outerGap, layout.outerGap)
                segmentPath.offset(bounds.top, 0f)
                drawPath(segmentPath, fillPaint(segment.colour))
            }
        }
    }

    /** Creates a horizontal path with independent start/end radii in pixels. */
    private fun createHorizontalShapedPath(
        width: Float,
        height: Float,
        density: Float,
        startRadius: Float,
        endRadius: Float,
        useSquircle: Boolean,
        usePillShape: Boolean = false,
    ): Path {
        if (width <= 0f || height <= 0f) return Path()
        val maximumRadius = minOf(width, height) / 2f
        val resolvedStart = startRadius.coerceIn(0f, maximumRadius)
        val resolvedEnd = endRadius.coerceIn(0f, maximumRadius)
        if (usePillShape && resolvedStart == resolvedEnd) {
            val outline = PillShape.createOutline(
                androidx.compose.ui.geometry.Size(width, height),
                LayoutDirection.Ltr,
                Density(density),
            ) as Outline.Generic
            return Path(outline.path.asAndroidPath())
        }
        if (useSquircle) {
            val outline = SquircleShape(
                topStart = CornerSize((resolvedStart / density).dp),
                topEnd = CornerSize((resolvedEnd / density).dp),
                bottomEnd = CornerSize((resolvedEnd / density).dp),
                bottomStart = CornerSize((resolvedStart / density).dp),
            ).createOutline(
                androidx.compose.ui.geometry.Size(width, height),
                LayoutDirection.Ltr,
                Density(density),
            ) as Outline.Generic
            return Path(outline.path.asAndroidPath())
        }
        return Path().apply {
            addRoundRect(
                RectF(0f, 0f, width, height),
                floatArrayOf(
                    resolvedStart, resolvedStart,
                    resolvedEnd, resolvedEnd,
                    resolvedEnd, resolvedEnd,
                    resolvedStart, resolvedStart,
                ),
                Path.Direction.CW,
            )
        }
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
