package com.cemcakmak.hydrotracker.widgets.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.TypedValue
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.cemcakmak.hydrotracker.MainActivity
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.models.BeverageType
import com.cemcakmak.hydrotracker.presentation.common.shapes.PillShape
import com.cemcakmak.hydrotracker.ui.theme.ExtendedColorScheme
import com.cemcakmak.hydrotracker.utils.VolumeUnitConverter
import com.cemcakmak.hydrotracker.widgets.HydroWidgetState
import com.cemcakmak.hydrotracker.widgets.familyOf
import com.cemcakmak.hydrotracker.widgets.widgetExtendedColors

/** Selects the horizontal one-row layout or the standard vertical Immersive layout. */
@Composable
internal fun ImmersiveWidgetContent(state: HydroWidgetState) {
    if (LocalSize.current.height < 110.dp) {
        ImmersiveOneRowContent(state)
    } else {
        ImmersiveVerticalContent(state)
    }
}

/** A whole-widget container that fills from the bottom as daily hydration increases. */
@Composable
private fun ImmersiveVerticalContent(state: HydroWidgetState) {
    val context = LocalContext.current
    val size = LocalSize.current
    val layoutDirection = if (context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    val surfaceColour = currentWidgetBackgroundColor(
        pureBlack = state.usePureBlack,
        pureWhite = state.usePureWhite,
    )
    val showSuccess = state.isGoalAchieved && state.showSuccessAtGoal
    val successScheme = immersiveExtendedScheme(state.useDynamicColors)
    val fillColour = if (showSuccess) {
        if (state.useVibrantColors) successScheme.success else successScheme.successContainer
    } else {
        GlanceTheme.colors.primary.getColor(context)
    }
    val segmentStyles = resolveSegmentStyles(state)
    val renderSegments = if (state.showBeverageSegments && !showSuccess) {
        segmentStyles.map { ImmersiveRenderSegment(it.effectiveAmount, it.colour) }
    } else {
        emptyList()
    }
    val bitmap = remember(
        size,
        state.progress,
        surfaceColour,
        fillColour,
        state.useTransparentBackground,
        layoutDirection,
        state.useSquircleContainer,
        renderSegments,
    ) {
        ImmersiveWidgetRenderer.createBitmap(
            context = context,
            size = size,
            progress = state.progress,
            surfaceColour = surfaceColour,
            fillColour = fillColour,
            transparent = state.useTransparentBackground,
            layoutDirection = layoutDirection,
            useSquircle = state.useSquircleContainer,
            segments = renderSegments,
            showSegmentGaps = state.showBeverageSegmentGaps,
        )
    }

    val percent = (state.progress * 100).toInt().coerceIn(0, 100)
    val percentLabel = context.getString(R.string.percent_format, "$percent%")
    val accessibilityLabel = hydrationProgressDescription(context, state) +
        ". ${context.getString(R.string.widget_open_app)}"
    val density = context.resources.displayMetrics.density
    val bottomTextCentre = size.height - immersiveVerticalPadding(size) - immersiveFontSize(size) / 2
    val topTextCentre = immersiveVerticalPadding(size) + immersiveTopFontSize(size) / 2
    val bottomTextIsCovered = immersiveTextIsCovered(size, state.progress) &&
        !immersivePointIsOnSegmentGap(
            size,
            state.progress,
            bottomTextCentre,
            renderSegments,
            density,
            state.showBeverageSegmentGaps,
        )
    val topTextIsCovered = immersiveTopTextIsCovered(size, state.progress) &&
        !immersivePointIsOnSegmentGap(
            size,
            state.progress,
            topTextCentre,
            renderSegments,
            density,
            state.showBeverageSegmentGaps,
        )
    val quickAction = if (immersiveQuickActionVisible(size)) {
        quickAddCardModels(state, count = 1).first()
    } else {
        null
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity<MainActivity>())
            .semantics { contentDescription = accessibilityLabel },
    ) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
        )
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(
                    horizontal = (size.width * 0.08f).coerceIn(8.dp, 24.dp),
                    vertical = immersiveVerticalPadding(size),
                ),
        ) {
            if (immersiveShowAmount(size)) {
                ImmersiveHeader(
                    state = state,
                    covered = topTextIsCovered,
                    segment = segmentStyles.lastOrNull(),
                    size = size,
                )
            }

            Spacer(GlanceModifier.defaultWeight())

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.Bottom,
            ) {
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(
                        text = percentLabel,
                        style = TextStyle(
                            color = immersiveTextColour(state, bottomTextIsCovered, segmentStyles.firstOrNull()),
                            fontSize = immersiveFontSize(size).value.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
                if (quickAction != null) {
                    val actionHeight = (size.height * 0.15f)
                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.BottomEnd,
                    ) {
                        ImmersiveQuickAddCard(
                            card = quickAction,
                            state = state,
                            height = actionHeight,
                            size = size
                        )
                    }
                }
            }
        }
        if (showSuccess) {
            val awardSize = (minOf(size.width, size.height) * 0.35f).coerceIn(24.dp, 48.dp)
            Box(
                modifier = GlanceModifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.award_star_filled),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        immersiveTextColour(state, covered = true, segment = null)
                    ),
                    modifier = GlanceModifier.size(awardSize),
                )
            }
        }
    }
}

@Composable
private fun ImmersiveOneRowContent(state: HydroWidgetState) {
    val context = LocalContext.current
    val size = LocalSize.current
    val layoutDirection = if (context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    val surfaceColour = currentWidgetBackgroundColor(
        pureBlack = state.usePureBlack,
        pureWhite = state.usePureWhite,
    )
    val showSuccess = state.isGoalAchieved && state.showSuccessAtGoal
    val successScheme = immersiveExtendedScheme(state.useDynamicColors)
    val fillColour = if (showSuccess) {
        if (state.useVibrantColors) successScheme.success else successScheme.successContainer
    } else {
        GlanceTheme.colors.primary.getColor(context)
    }
    val segmentStyles = resolveSegmentStyles(state)
    val renderSegments = if (state.showBeverageSegments && !showSuccess) {
        segmentStyles.map { ImmersiveRenderSegment(it.effectiveAmount, it.colour) }
    } else {
        emptyList()
    }
    val bitmap = remember(
        size,
        state.progress,
        surfaceColour,
        fillColour,
        state.useTransparentBackground,
        layoutDirection,
        state.useSquircleContainer,
        renderSegments,
        state.showBeverageSegmentGaps,
    ) {
        ImmersiveHorizontalRenderer.createBitmap(
            context = context,
            size = size,
            progress = state.progress,
            surfaceColour = surfaceColour,
            fillColour = fillColour,
            transparent = state.useTransparentBackground,
            layoutDirection = layoutDirection,
            useSquircle = state.useSquircleContainer,
            segments = renderSegments,
            showSegmentGaps = state.showBeverageSegmentGaps,
        )
    }

    val percent = (state.progress * 100).toInt().coerceIn(0, 100)
    val percentLabel = context.getString(R.string.percent_format, "$percent%")
    val ratioLabel = hydrationGoalRatio(context, state)
    val accessibilityLabel = hydrationProgressDescription(context, state) +
        ". ${context.getString(R.string.widget_open_app)}"
    val horizontalPadding = (size.width * 0.08f).coerceIn(8.dp, 24.dp)
    val percentageSize = oneRowPercentageFontSize(size)
    val percentageWidth = oneRowTextWidth(context, percentLabel, percentageSize)
    val ratioWidth = oneRowTextWidth(context, ratioLabel, immersiveTopFontSize(size))
    val appNameWidth = if (size.width >= 170.dp) {
        6.dp + oneRowTextWidth(
            context,
            context.getString(R.string.app_name),
            immersiveTopFontSize(size) * 0.85f,
            bold = false,
        )
    } else {
        0.dp
    }
    val percentageCentre = horizontalPadding + percentageWidth / 2f
    val ratioCentre = horizontalPadding + immersiveTopFontSize(size) * 0.85f +
        appNameWidth + 8.dp + ratioWidth / 2f
    val density = context.resources.displayMetrics.density
    val bottomTextIsCovered = oneRowTextIsCovered(size, state.progress, percentageCentre) &&
        !oneRowPointIsOnSegmentGap(
            size,
            state.progress,
            percentageCentre,
            renderSegments,
            density,
            state.showBeverageSegmentGaps,
        )
    val topTextIsCovered = oneRowTextIsCovered(size, state.progress, ratioCentre) &&
        !oneRowPointIsOnSegmentGap(
            size,
            state.progress,
            ratioCentre,
            renderSegments,
            density,
            state.showBeverageSegmentGaps,
        )
    val quickAction = if (size.width >= 120.dp) {
        quickAddCardModels(state, count = 1).first()
    } else {
        null
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity<MainActivity>())
            .semantics { contentDescription = accessibilityLabel },
    ) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
        )
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(
                    horizontal = horizontalPadding,
                    vertical = immersiveVerticalPadding(size),
                ),
        ) {
            if (size.width >= 150.dp) {
                ImmersiveHeader(
                    state = state,
                    covered = topTextIsCovered,
                    segment = segmentStyles.firstOrNull(),
                    size = size,
                    ratioAtEnd = false,
                )
            }
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = percentLabel,
                style = TextStyle(
                    color = immersiveTextColour(state, bottomTextIsCovered, segmentStyles.firstOrNull()),
                    fontSize = percentageSize.value.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
        if (quickAction != null) {
            val actionHeight = (size.height * 0.5f).coerceIn(20.dp, 40.dp)
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding),
                contentAlignment = Alignment.CenterEnd,
            ) {
                ImmersiveQuickAddCard(
                    card = quickAction,
                    state = state,
                    height = actionHeight,
                    size = size,
                )
            }
        }
        if (showSuccess) {
            val awardSize = (minOf(size.width, size.height) * 0.35f).coerceIn(24.dp, 48.dp)
            Box(
                modifier = GlanceModifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.award_star_filled),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        immersiveTextColour(state, covered = true, segment = null)
                    ),
                    modifier = GlanceModifier.size(awardSize),
                )
            }
        }
    }
}

private fun oneRowPercentageFontSize(size: DpSize) = (size.height * 0.45f).coerceIn(18.dp, 30.dp)

private fun oneRowTextWidth(
    context: Context,
    text: String,
    fontSize: Dp,
    bold: Boolean = true,
): Dp {
    val metrics = context.resources.displayMetrics
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, fontSize.value, metrics)
        typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }
    return (paint.measureText(text) / metrics.density).dp
}

private fun oneRowTextIsCovered(size: DpSize, progress: Float, pointFromStart: Dp): Boolean {
    val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    return pointFromStart <= size.width * clampedProgress
}

private fun oneRowPointIsOnSegmentGap(
    size: DpSize,
    progress: Float,
    pointFromStart: Dp,
    segments: List<ImmersiveRenderSegment>,
    density: Float,
    showSegmentGaps: Boolean,
): Boolean {
    val width = size.width.value * density
    val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val layout = calculateHorizontalLayout(
        width = width,
        fillWidth = width * clampedProgress,
        segments = segments,
        density = density,
        showSegmentGaps = showSegmentGaps,
    )
    if (layout.segments.isEmpty()) return false
    val point = pointFromStart.value * density
    val isOnOuterGap = layout.outerGap > 0f &&
        (point <= layout.segments.first().bounds.top || point >= layout.segments.last().bounds.bottom)
    return isOnOuterGap || layout.gaps.any { point >= it.top && point <= it.bottom }
}

@Composable
private fun ImmersiveHeader(
    state: HydroWidgetState,
    covered: Boolean,
    segment: ImmersiveSegmentStyle?,
    size: DpSize,
    ratioAtEnd: Boolean = true,
) {
    val context = LocalContext.current
    val headerColour = immersiveTextColour(state, covered, segment)
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(R.drawable.water_drop_filled),
            contentDescription = null,
            colorFilter = ColorFilter.tint(headerColour),
            modifier = GlanceModifier.size(immersiveTopFontSize(size) * 0.85f),
        )
        if (size.width >= 170.dp) {
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = context.getString(R.string.app_name),
                style = immersiveTopTextStyle(state, covered, segment, size).copy(
                    fontSize = (immersiveTopFontSize(size).value * 0.85f).sp,
                    fontWeight = FontWeight.Normal,
                ),
                maxLines = 1,
            )
        }
        if (ratioAtEnd) {
            Spacer(GlanceModifier.defaultWeight())
        } else {
            Spacer(GlanceModifier.width(8.dp))
        }
        Text(
            text = hydrationGoalRatio(context, state),
            style = immersiveTopTextStyle(state, covered, segment, size).copy(
                textAlign = if (ratioAtEnd) TextAlign.End else null,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun immersiveTopTextStyle(
    state: HydroWidgetState,
    covered: Boolean,
    segment: ImmersiveSegmentStyle?,
    size: DpSize,
): TextStyle = TextStyle(
    color = immersiveTextColour(state, covered, segment),
    fontSize = immersiveTopFontSize(size).value.sp,
    fontWeight = FontWeight.Bold,
)

@Composable
private fun immersiveTextColour(
    state: HydroWidgetState,
    covered: Boolean,
    segment: ImmersiveSegmentStyle?,
): ColorProvider {
    if (!covered) return GlanceTheme.colors.onSurface
    if (state.isGoalAchieved && state.showSuccessAtGoal) {
        val scheme = immersiveExtendedScheme(state.useDynamicColors)
        return if (state.useVibrantColors) {
            ColorProvider(day = scheme.onSuccess, night = scheme.onSuccess)
        } else {
            ColorProvider(day = scheme.onSuccessContainer, night = scheme.onSuccessContainer)
        }
    }
    if (state.isGoalAchieved) {
        return immersiveSuccessTextColour(state.useDynamicColors, state.useVibrantColors)
    }
    return segment?.let { ColorProvider(day = it.onColour, night = it.onColour) }
        ?: GlanceTheme.colors.onPrimary
}

/** Resolves the success hue selected by the vibrant-colour preference. */
@Composable
private fun immersiveSuccessTextColour(
    useDynamicColors: Boolean,
    useVibrantColors: Boolean,
): ColorProvider {
    val scheme = immersiveExtendedScheme(useDynamicColors)
    val colour = if (useVibrantColors) scheme.successContainer else scheme.success
    return ColorProvider(day = colour, night = colour)
}

@Composable
private fun immersiveExtendedScheme(useDynamicColors: Boolean): ExtendedColorScheme {
    val context = LocalContext.current
    val isNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
        Configuration.UI_MODE_NIGHT_YES
    val [light, dark] = widgetExtendedColors(context, useDynamicColors)
    return if (isNight) dark else light
}

@Composable
private fun resolveSegmentStyles(state: HydroWidgetState): List<ImmersiveSegmentStyle> {
    if (!state.showBeverageSegments) return emptyList()
    val context = LocalContext.current
    val scheme = immersiveExtendedScheme(state.useDynamicColors)
    return state.immersiveSegments.map { segment ->
        val beverage = BeverageType.fromStringOrDefault(segment.beverageName)
        if (beverage == BeverageType.WATER) {
            if (state.useVibrantColors) {
                ImmersiveSegmentStyle(
                    effectiveAmount = segment.effectiveAmount,
                    colour = GlanceTheme.colors.primary.getColor(context),
                    onColour = GlanceTheme.colors.onPrimary.getColor(context),
                )
            } else {
                ImmersiveSegmentStyle(
                    effectiveAmount = segment.effectiveAmount,
                    colour = GlanceTheme.colors.primaryContainer.getColor(context),
                    onColour = GlanceTheme.colors.onPrimaryContainer.getColor(context),
                )
            }
        } else {
            val family = scheme.familyOf(beverage)
            ImmersiveSegmentStyle(
                effectiveAmount = segment.effectiveAmount,
                colour = if (state.useVibrantColors) family.color else family.container,
                onColour = if (state.useVibrantColors) family.onColor else family.onContainer,
            )
        }
    }
}


@Composable
internal fun ImmersiveQuickAddCard(
    card: QuickAddCardModel,
    state: HydroWidgetState,
    height: Dp,
    modifier: GlanceModifier = GlanceModifier,
    size: DpSize,
) {
    val context = LocalContext.current
    val amountLabel = VolumeUnitConverter.format(context, card.amount, state.volumeUnit)
    val showLabel = size.width >= 170.dp
    val horizontalPadding = (height.value * 0.3).dp
    val iconGap = height * 0.2f
    val metrics = context.resources.displayMetrics
    val textWidth = if (showLabel) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                height.value * 0.5f,
                metrics,
            )
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        (paint.measureText(amountLabel) / metrics.density).dp
    } else {
        0.dp
    }
    // Match the Row's intrinsic width, preserving its original wrap-content sizing.
    val backgroundWidth = horizontalPadding * 2f + height * 0.5f +
        (if (showLabel) iconGap else 0.dp) + textWidth
    val backgroundColour = if (state.useVibrantColors) {
        card.colours.container.getColor(context)
    } else {
        card.colours.pill.getColor(context)
    }
    val contentColour = if (state.useVibrantColors) card.colours.content else card.colours.pillContent
    val background = remember(backgroundWidth, height, backgroundColour, showLabel) {
        createQuickAddBackground(context, backgroundWidth, height, backgroundColour, showLabel)
    }
    val cardModifier = modifier
        .height(height)
        .background(background)
        .semantics {
            contentDescription = quickAddContentDescription(context, state, card)
        }
        .clickable(quickAddAction(card))

    Row(
        modifier = cardModifier.padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
        Image(
            provider = ImageProvider(card.iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(contentColour),
            modifier = GlanceModifier.size(height * 0.5f),
        )
        if (showLabel) {
            Spacer(GlanceModifier.width(iconGap))

            Text(
                text = amountLabel,
                style = TextStyle(
                    color = contentColour,
                    fontSize = (height.value * 0.5f).sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
    }
}

/** Draws a labelled [PillShape], or a centred circle for the icon-only variant. */
private fun createQuickAddBackground(
    context: Context,
    width: Dp,
    height: Dp,
    colour: Color,
    showLabel: Boolean,
): ImageProvider {
    val density = context.resources.displayMetrics.density
    val widthPx = (width.value * density).toInt().coerceAtLeast(1)
    val heightPx = (height.value * density).toInt().coerceAtLeast(1)
    val bitmap = createBitmap(widthPx, heightPx)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colour.toArgb()
    }
    if (showLabel) {
        val outline = PillShape.createOutline(
            Size(widthPx.toFloat(), heightPx.toFloat()),
            LayoutDirection.Ltr,
            Density(density),
        ) as Outline.Generic
        canvas.drawPath(outline.path.asAndroidPath(), paint)
    } else {
        canvas.drawCircle(
            widthPx / 2f,
            heightPx / 2f,
            minOf(widthPx, heightPx) / 2f,
            paint,
        )
    }
    return ImageProvider(bitmap)
}

private data class ImmersiveSegmentStyle(
    val effectiveAmount: Double,
    val colour: Color,
    val onColour: Color,
)

/** Whether the fill has reached the centre of the bottom-start percentage. */
internal fun immersiveTextIsCovered(size: DpSize, progress: Float): Boolean {
    val textCentreFromBottom = immersiveVerticalPadding(size) + immersiveFontSize(size) / 2
    val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    return size.height * clampedProgress >= textCentreFromBottom
}

/** Whether the fill has reached the top-start supplementary labels. */
internal fun immersiveTopTextIsCovered(size: DpSize, progress: Float): Boolean {
    val textCentreFromTop = immersiveVerticalPadding(size) + immersiveTopFontSize(size) / 2
    val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    return size.height * clampedProgress >= size.height - textCentreFromTop
}

/** Whether a text centre falls on an outer or inter-segment gap rather than on a coloured segment. */
internal fun immersivePointIsOnSegmentGap(
    size: DpSize,
    progress: Float,
    pointFromTop: Dp,
    segments: List<ImmersiveRenderSegment>,
    density: Float,
    showSegmentGaps: Boolean = true,
): Boolean {
    val height = size.height.value * density
    val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val layout = calculateImmersiveSegmentLayout(
        height = height,
        fillHeight = height * clampedProgress,
        segments = segments,
        density = density,
        showSegmentGaps = showSegmentGaps,
    )
    if (layout.segments.isEmpty()) return false
    val point = pointFromTop.value * density
    val isOnOuterGap = layout.outerGap > 0f &&
        (point <= layout.segments.last().top || point >= layout.segments.first().bottom)
    return isOnOuterGap || layout.gaps.any { point >= it.top && point <= it.bottom }
}

/** The quick action is hidden at 1x1 and other bounds that cannot fit it beside the percentage. */
internal fun immersiveQuickActionVisible(size: DpSize): Boolean {
    return size.width >= 120.dp && size.height >= 64.dp
}

private fun immersiveShowAmount(size: DpSize): Boolean {
    return size.width >= 150.dp && size.height >= 100.dp
}

private fun immersiveTopFontSize(size: DpSize) = (size.height * 0.1f).coerceIn(12.dp, 16.dp)

private fun immersiveVerticalPadding(size: DpSize) = (size.height * 0.08f).coerceIn(6.dp, 16.dp)

private fun immersiveFontSize(size: DpSize) = (minOf(size.height, size.width) * 0.15f)
