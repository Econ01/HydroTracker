/*
 * Copyright 2024 The Android Open Source Project
 * Copyright 2026 Ali Cem Çakmak
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Portions adapted from AndroidX Material 3 1.6.0-alpha03 FloatingToolbar.kt.
 */

/*
 * HydroTracker - A modern and private water intake tracking application
 * Copyright (c) 2026 Ali Cem Çakmak
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Public Licence as published by
 * the Free Software Foundation, either version 3 of the Licence, or
 * (at your option) any later version.
 */

package com.cemcakmak.hydrotracker.presentation.common

import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.cemcakmak.hydrotracker.data.models.EdgeEffect
import com.cemcakmak.hydrotracker.data.models.NavBarColorMode
import com.cemcakmak.hydrotracker.data.models.NavBarLabelMode
import com.cemcakmak.hydrotracker.data.models.showLabels
import com.cemcakmak.hydrotracker.presentation.common.effect.BackdropBlurState
import com.cemcakmak.hydrotracker.presentation.common.effect.BackdropBlurStyle
import com.cemcakmak.hydrotracker.presentation.common.effect.BackdropProgressive
import com.cemcakmak.hydrotracker.presentation.common.effect.backdropBlur
import com.cemcakmak.hydrotracker.presentation.common.shapes.PillShape
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme

// Reserves a stable maximum width only; the actual pill and FAB heights wrap their content.
internal val FLOATING_NAVIGATION_MAX_FAB_SIZE = 80.dp
private val FAB_MENU_HORIZONTAL_PADDING = 16.dp
private val FAB_MENU_BUTTON_BOTTOM_PADDING = 16.dp
private val FLOATING_NAVIGATION_FAB_GAP = 8.dp
private val FLOATING_NAVIGATION_FAB_GAP_WIDE = 24.dp
private val FLOATING_NAVIGATION_ITEM_GAP_WIDE = 18.dp
private val FLOATING_NAVIGATION_CONTENT_PADDING = 4.dp
private val VERTICAL_ITEM_LABEL_ALLOWANCE = 4.dp
private val FLOATING_NAVIGATION_ICON_SIZE = 24.dp
private val FLOATING_NAVIGATION_ICON_SIZE_LARGE = 32.dp
private val FLOATING_NAVIGATION_ITEM_VERTICAL_PADDING = 12.dp
private val FLOATING_NAVIGATION_LABEL_SPACING = 2.dp
private val FLOATING_NAVIGATION_MIN_ITEM_WIDTH = 48.dp

/**
 * HydroTracker's floating primary navigation, comprising a stable-width pill and its adjacent FAB.
 * The outer scroll modifier is positioned relative to Scaffold rather than the pill so auto-hide
 * moves the entire group beyond the screen edge.
 */
@Composable
fun FloatingNavigationBar(
    currentKey: NavigationRoutes,
    selectedKey: NavigationRoutes,
    navBarLabelMode: NavBarLabelMode,
    navBarColorMode: NavBarColorMode,
    fabVisible: Boolean,
    isWideNavigation: Boolean,
    scrollBehavior: FloatingToolbarScrollBehavior?,
    onNavigate: (NavigationItem) -> Unit,
    onAddCustomClick: () -> Unit,
    onAddBeverageClick: () -> Unit,
    onAddContainerClick: () -> Unit,
    onFabMenuExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shouldFocus by remember(scrollBehavior) {
        derivedStateOf { (scrollBehavior?.state?.offset ?: 0f) == 0f }
    }

    BoxWithConstraints(
        modifier = modifier
            .then(scrollBehavior?.floatingScrollBehaviorModifier ?: Modifier)
            .focusProperties { canFocus = shouldFocus }
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = FloatingToolbarDefaults.ScreenOffset),
        contentAlignment = Alignment.Center
    ) {
        val compactPillWidth = calculateFloatingNavigationPillWidth(maxWidth)
        val compactItemWidth = (
            compactPillWidth - FLOATING_NAVIGATION_CONTENT_PADDING * 2f
            ).coerceAtLeast(0.dp) / NavigationItem.entries.size
        val density = LocalDensity.current
        val labelStyle = MaterialTheme.typography.labelMediumEmphasized
        val labels = NavigationItem.entries.map { stringResource(it.labelResId) }
        val textMeasurer = rememberTextMeasurer()
        val labelMeasurements = remember(textMeasurer, labels, labelStyle, density) {
            labels.map { label ->
                textMeasurer.measure(
                    text = AnnotatedString(label),
                    style = labelStyle,
                    maxLines = 1,
                    softWrap = false,
                    constraints = Constraints(maxWidth = Constraints.Infinity)
                )
            }
        }
        val wideItemSpacing = if (isWideNavigation) {
            FLOATING_NAVIGATION_ITEM_GAP_WIDE
        } else {
            0.dp
        }
        val wideContentItemWidth = with(density) {
            maxOf(
                FLOATING_NAVIGATION_MIN_ITEM_WIDTH,
                labelMeasurements.maxOf { it.size.width }.toDp() + VERTICAL_ITEM_LABEL_ALLOWANCE
            )
        }
        val wideContentPillWidth = calculateWideNavigationPillWidth(
            itemWidth = wideContentItemWidth,
            itemSpacing = wideItemSpacing
        )
        val availableCompactLabelWidth = with(density) {
            (compactItemWidth - VERTICAL_ITEM_LABEL_ALLOWANCE).toPx().coerceAtLeast(0f)
        }
        val effectiveLabelMode = resolveFloatingNavLabelMode(
            requestedMode = navBarLabelMode,
            allLabelsFit = if (isWideNavigation) {
                wideContentPillWidth <= maxWidth
            } else {
                labelMeasurements.all { it.size.width <= availableCompactLabelWidth }
            }
        )
        val showLabels = effectiveLabelMode.showLabels
        val wideItemWidth = if (showLabels) {
            wideContentItemWidth
        } else {
            FLOATING_NAVIGATION_MIN_ITEM_WIDTH
        }
        val itemWidth = if (isWideNavigation) wideItemWidth else compactItemWidth
        val pillWidth = if (isWideNavigation) {
            calculateWideNavigationPillWidth(
                itemWidth = itemWidth,
                itemSpacing = wideItemSpacing
            )
        } else {
            compactPillWidth
        }
        val labelHeight = if (showLabels) {
            with(density) {
                labelMeasurements.maxOf { it.size.height }.toDp()
            }
        } else {
            0.dp
        }
        val sharedNavigationSize = (
            FLOATING_NAVIGATION_ICON_SIZE + if (showLabels) {
                FLOATING_NAVIGATION_LABEL_SPACING + labelHeight
            } else {
                0.dp
            } +
                FLOATING_NAVIGATION_ITEM_VERTICAL_PADDING * 2
            )
        val fabGap = if (isWideNavigation) {
            FLOATING_NAVIGATION_FAB_GAP_WIDE
        } else {
            FLOATING_NAVIGATION_FAB_GAP
        }
        val maxFabSlotWidth = sharedNavigationSize + fabGap
        var fabVisibilityAnimationFinished by remember { mutableStateOf(!fabVisible) }
        var fabMenuExpanded by remember { mutableStateOf(false) }
        val animatedFabPresence by animateFloatAsState(
            targetValue = if (fabVisible) 1f else 0f,
            animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
            visibilityThreshold = 0.001f,
            label = "floatingNavigationFabPresence",
            finishedListener = { finishedValue ->
                if (!fabVisible && finishedValue == 0f) {
                    fabVisibilityAnimationFinished = true
                }
            }
        )
        LaunchedEffect(fabVisible) {
            fabVisibilityAnimationFinished = !fabVisible && animatedFabPresence == 0f
        }
        // Leave presence unclamped so the spring's overshoot remains visible. Only the final
        // measurement layer constrains values to the valid layout bounds.
        val fabPresence = animatedFabPresence
        val fabSlotWidth = maxFabSlotWidth * fabPresence
        val fabScale = 0.5f + 0.5f * fabPresence
        val fabAnchorX = lerp(
            // This anchor is local to the FAB wrapper, which is already placed after the pill.
            start = (sharedNavigationSize - pillWidth) / 2,
            stop = maxFabSlotWidth,
            fraction = fabPresence
        )
        val navigationColors = when (navBarColorMode) {
            NavBarColorMode.STANDARD -> FloatingToolbarDefaults.standardFloatingToolbarColors()
            NavBarColorMode.VIBRANT -> FloatingToolbarDefaults.vibrantFloatingToolbarColors()
        }
        val expandedFabContainerColor = when (navBarColorMode) {
            NavBarColorMode.STANDARD -> MaterialTheme.colorScheme.primary
            NavBarColorMode.VIBRANT -> MaterialTheme.colorScheme.tertiary
        }
        Layout(
            content = {
                FloatingNavigationPillContainer(
                    colors = navigationColors,
                    itemSpacing = wideItemSpacing
                ) {
                    NavigationItem.entries.forEach { item ->
                        FloatingNavigationDestinationItem(
                            item = item,
                            selectedKey = selectedKey,
                            showLabel = showLabels,
                            onNavigate = onNavigate,
                            modifier = Modifier.width(itemWidth)
                        )
                    }
                }
                Box {
                    FloatingActionMenuButton(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = fabScale
                                scaleY = fabScale
                            }
                            .fabMenuVisualBounds(
                                slotWidth = fabSlotWidth,
                                fabSize = sharedNavigationSize,
                                anchorX = fabAnchorX
                            ),
                        currentKey = currentKey,
                        fabVisible = fabVisible,
                        fabSize = sharedNavigationSize,
                        fabColors = navigationColors,
                        expandedFabContainerColor = expandedFabContainerColor,
                        visibilityProgress = fabPresence,
                        visibilityAnimationFinished = fabVisibilityAnimationFinished,
                        scaleVisibility = false,
                        onAddCustomClick = onAddCustomClick,
                        onAddBeverageClick = onAddBeverageClick,
                        onAddContainerClick = onAddContainerClick,
                        onMenuExpandedChange = { expanded ->
                            fabMenuExpanded = expanded
                            onFabMenuExpandedChange(expanded)
                        }
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = FloatingToolbarDefaults.ScreenOffset)
        ) { measurables, constraints ->
            val pillMeasurable = measurables[0]
            val fabPlaceable = measurables[1].measure(
                constraints.copy(minWidth = 0, minHeight = 0)
            )
            val hasFab = fabPlaceable.width > 0
            val fabWidth = if (hasFab) fabPlaceable.width else 0
            val fabHeight = if (hasFab) fabPlaceable.height else 0

            val maxPillIntrinsicWidth = pillMeasurable.maxIntrinsicWidth(constraints.maxHeight)
            val availablePillWidth = (constraints.maxWidth - fabWidth).coerceAtLeast(0)
            val pillWidth = minOf(maxPillIntrinsicWidth, availablePillWidth)
            val pillPlaceable = pillMeasurable.measure(
                constraints.copy(
                    minWidth = 0,
                    maxWidth = pillWidth,
                    minHeight = 0
                )
            )
            val groupWidth = (pillWidth + fabWidth).coerceIn(0, constraints.maxWidth)
            val groupHeight = maxOf(pillPlaceable.height, fabHeight)
                .coerceIn(constraints.minHeight, constraints.maxHeight)

            layout(groupWidth, groupHeight) {
                pillPlaceable.placeRelative(
                    x = 0,
                    y = (groupHeight - pillPlaceable.height) / 2,
                    zIndex = 1f
                )
                if (hasFab) {
                    fabPlaceable.placeRelative(
                        x = pillWidth,
                        y = (groupHeight - fabPlaceable.height) / 2,
                        zIndex = if (fabMenuExpanded) 2f else 0f
                    )
                }
            }
        }
    }
}

/** Draws the replaceable pill visuals independently of navigation and measurement behaviour. */
@Composable
private fun FloatingNavigationPillContainer(
    colors: FloatingToolbarColors,
    itemSpacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .graphicsLayer {
                shadowElevation = FloatingToolbarDefaults.ContainerExpandedElevationWithFab.toPx()
                shape = PillShape
                clip = true
            }
            .background(color = colors.toolbarContainerColor, shape = PillShape)
            .padding(horizontal = FLOATING_NAVIGATION_CONTENT_PADDING),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.toolbarContentColor) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                content = content
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FloatingNavigationDestinationItem(
    item: NavigationItem,
    selectedKey: NavigationRoutes,
    showLabel: Boolean,
    onNavigate: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = selectedKey == item.key
    val label = stringResource(item.labelResId)
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "floatingNavigationItemContentColor"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val tooltipState = rememberTooltipState()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(tooltipState.isVisible) {
        if (tooltipState.isVisible) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            TooltipAnchorPosition.Above
        ),
        tooltip = { PlainTooltip { Text(label) } },
        state = tooltipState
    ) {
        Column(
            modifier = modifier
                .semantics(mergeDescendants = true) {
                    if (!showLabel) contentDescription = label
                }
                .selectable(
                    selected = isSelected,
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = true,
                    role = Role.Tab,
                    onClick = {
                        if (!isSelected) {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onNavigate(item)
                        }
                    }
                )
                .padding(
                    horizontal = 2.dp,
                    vertical = FLOATING_NAVIGATION_ITEM_VERTICAL_PADDING
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(
                    if (isSelected) item.selectedIconRes else item.iconRes
                ),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier
                    .width(if (showLabel) FLOATING_NAVIGATION_ICON_SIZE else FLOATING_NAVIGATION_ICON_SIZE_LARGE)
                    .height(if (showLabel) FLOATING_NAVIGATION_ICON_SIZE else FLOATING_NAVIGATION_ICON_SIZE_LARGE)
            )
            if (showLabel) {
                Spacer(Modifier.height(FLOATING_NAVIGATION_LABEL_SPACING))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Bottom-edge treatment hosted by the Scaffold body, beneath the floating navigation layer.
 * The effect stays bottom-anchored and collapses in height as navigation hides.
 */
@Composable
internal fun BottomNavigationEdgeEffect(
    style: EdgeEffect,
    backdropState: BackdropBlurState,
    visibilityProgress: () -> Float,
    navigationHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val effectHeight = calculateBottomEdgeHeight(
        navigationHeight = navigationHeight,
        visibilityProgress = visibilityProgress()
    )
    val scrimColor = MaterialTheme.colorScheme.surface
    val effectModifier = when (style) {
        EdgeEffect.TRANSPARENT -> Modifier
        EdgeEffect.SCRIM -> Modifier.drawBehind {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, scrimColor)
                )
            )
        }
        EdgeEffect.BLURRED -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Modifier.backdropBlur(
                state = backdropState,
                style = BackdropBlurStyle(
                    blurRadius = 10.dp,
                    progressive = BackdropProgressive(
                        startFraction = 1f,
                        endFraction = 0f
                    ),
                    tint = scrimColor.copy(alpha = 0.4f)
                )
            )
        } else {
            Modifier
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(effectHeight)
            .then(effectModifier)
    )
}

/** Converts the navigation's negative exit offset into a bounded 1-to-0 visibility value. */
internal fun calculateBottomEdgeVisibility(
    offset: Float,
    offsetLimit: Float,
): Float {
    if (offsetLimit >= 0f) return 1f
    return (1f - offset / offsetLimit).coerceIn(0f, 1f)
}

/** Collapses the effect without translating its captured content, retaining a 5 dp strip. */
internal fun calculateBottomEdgeHeight(
    navigationHeight: Dp,
    visibilityProgress: Float,
): Dp {
    val fullHeight = navigationHeight + BOTTOM_EDGE_FADE_EXTENSION
    return (fullHeight * visibilityProgress.coerceIn(0f, 1f))
        .coerceAtLeast(BOTTOM_EDGE_MIN_HEIGHT)
}

private val BOTTOM_EDGE_FADE_EXTENSION = 24.dp
private val BOTTOM_EDGE_MIN_HEIGHT = 20.dp

/** Includes item spacing in the wide pill so its measured width and FAB anchor stay aligned. */
internal fun calculateWideNavigationPillWidth(
    itemWidth: Dp,
    itemSpacing: Dp,
): Dp = itemWidth * NavigationItem.entries.size +
    FLOATING_NAVIGATION_CONTENT_PADDING * 2f +
    itemSpacing * (NavigationItem.entries.size - 1)

/** Keeps FAB space in the calculation even when it is absent, so the pill never changes width. */
internal fun calculateFloatingNavigationPillWidth(maxWidth: Dp): Dp =
    (maxWidth - FLOATING_NAVIGATION_MAX_FAB_SIZE - FLOATING_NAVIGATION_FAB_GAP)
        .coerceAtLeast(0.dp)
        .coerceAtMost(maxWidth * 0.9f)

/** Resolves all-label visibility, treating the legacy Selected value as Always. */
internal fun resolveFloatingNavLabelMode(
    requestedMode: NavBarLabelMode,
    allLabelsFit: Boolean,
): NavBarLabelMode = if (requestedMode.showLabels && allLabelsFit) {
    NavBarLabelMode.ALWAYS
} else {
    NavBarLabelMode.NONE
}

/**
 * Measures the FAB menu without constraining its items to the animated slot. The slot includes the
 * visual gap and changes width without clipping shadows or menu items. [anchorX] positions the
 * visual button between its resting slot and the centre of the pill while its menu stays unclipped.
 */
private fun Modifier.fabMenuVisualBounds(
    slotWidth: Dp,
    fabSize: Dp,
    anchorX: Dp,
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = 0,
            minHeight = 0,
            maxWidth = Constraints.Infinity
        )
    )
    val layoutWidth = slotWidth.roundToPx().coerceIn(0, constraints.maxWidth)
    val anchorX = anchorX.roundToPx()
    val buttonHeight = fabSize.roundToPx().coerceIn(0, constraints.maxHeight)
    val horizontalMenuPadding = FAB_MENU_HORIZONTAL_PADDING.roundToPx()
    val bottomMenuPadding = FAB_MENU_BUTTON_BOTTOM_PADDING.roundToPx()
    layout(layoutWidth, buttonHeight) {
        placeable.placeRelative(
            x = anchorX + horizontalMenuPadding - placeable.width,
            y = buttonHeight + bottomMenuPadding - placeable.height
        )
    }
}

/** Observes touch exploration so auto-hiding never makes navigation inaccessible. */
@Composable
internal fun rememberTouchExplorationEnabled(): State<Boolean> {
    val context = LocalContext.current
    val accessibilityManager = remember(context) {
        context.getSystemService(AccessibilityManager::class.java)
    }
    val enabled = remember(accessibilityManager) {
        mutableStateOf(accessibilityManager?.isTouchExplorationEnabled == true)
    }

    DisposableEffect(accessibilityManager) {
        if (accessibilityManager == null) return@DisposableEffect onDispose {}
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { isEnabled ->
            enabled.value = isEnabled
        }
        enabled.value = accessibilityManager.isTouchExplorationEnabled
        accessibilityManager.addTouchExplorationStateChangeListener(listener)
        onDispose {
            accessibilityManager.removeTouchExplorationStateChangeListener(listener)
        }
    }

    return enabled
}

@Preview(widthDp = 411, heightDp = 160, showBackground = true)
@Composable
private fun FloatingNavigationBarPreview() {
    HydroTrackerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.BottomCenter
        ) {
            FloatingNavigationBar(
                currentKey = NavigationRoutes.Home,
                selectedKey = NavigationRoutes.Home,
                navBarLabelMode = NavBarLabelMode.ALWAYS,
                navBarColorMode = NavBarColorMode.STANDARD,
                fabVisible = true,
                isWideNavigation = false,
                scrollBehavior = null,
                onNavigate = {},
                onAddCustomClick = {},
                onAddBeverageClick = {},
                onAddContainerClick = {},
                onFabMenuExpandedChange = {}
            )
        }
    }
}

@Preview(widthDp = 411, heightDp = 160, showBackground = true)
@Composable
private fun FloatingNavigationBarHiddenLabelPreview() {
    HydroTrackerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.BottomCenter
        ) {
            FloatingNavigationBar(
                currentKey = NavigationRoutes.Home,
                selectedKey = NavigationRoutes.Home,
                navBarLabelMode = NavBarLabelMode.NONE,
                navBarColorMode = NavBarColorMode.VIBRANT,
                fabVisible = true,
                isWideNavigation = false,
                scrollBehavior = null,
                onNavigate = {},
                onAddCustomClick = {},
                onAddBeverageClick = {},
                onAddContainerClick = {},
                onFabMenuExpandedChange = {}
            )
        }
    }
}

@Preview(widthDp = 411, heightDp = 160, showBackground = true, name = "Without FAB")
@Composable
private fun FloatingNavigationBarWithoutFabPreview() {
    HydroTrackerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.BottomCenter
        ) {
            FloatingNavigationBar(
                currentKey = NavigationRoutes.Statistics,
                selectedKey = NavigationRoutes.Statistics,
                navBarLabelMode = NavBarLabelMode.ALWAYS,
                navBarColorMode = NavBarColorMode.STANDARD,
                fabVisible = false,
                isWideNavigation = false,
                scrollBehavior = null,
                onNavigate = {},
                onAddCustomClick = {},
                onAddBeverageClick = {},
                onAddContainerClick = {},
                onFabMenuExpandedChange = {}
            )
        }
    }
}

@Preview(widthDp = 1000, heightDp = 180, showBackground = true, name = "Wide")
@Composable
private fun FloatingNavigationBarWidePreview() {
    HydroTrackerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.BottomCenter
        ) {
            FloatingNavigationBar(
                currentKey = NavigationRoutes.Home,
                selectedKey = NavigationRoutes.Home,
                navBarLabelMode = NavBarLabelMode.ALWAYS,
                navBarColorMode = NavBarColorMode.VIBRANT,
                fabVisible = true,
                isWideNavigation = true,
                scrollBehavior = null,
                onNavigate = {},
                onAddCustomClick = {},
                onAddBeverageClick = {},
                onAddContainerClick = {},
                onFabMenuExpandedChange = {}
            )
        }
    }
}
