/*
 *
 *  * HydroTracker - A modern and private water intake tracking application
 *  * Copyright (c) 2026 Ali Cem Çakmak
 *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.cemcakmak.hydrotracker.presentation.common

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.containerCornerRadius
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.containerSize
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberFloatingToolbarState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.window.core.layout.WindowSizeClass
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.models.EdgeEffect
import com.cemcakmak.hydrotracker.data.models.NavBarLabelMode
import com.cemcakmak.hydrotracker.data.models.NavBarColorMode
import com.cemcakmak.hydrotracker.data.models.showLabels
import com.cemcakmak.hydrotracker.presentation.common.effect.backdropSource
import com.cemcakmak.hydrotracker.presentation.common.effect.rememberBackdropBlurState
import com.cemcakmak.hydrotracker.presentation.settings.isSettingsPaneDetail

@Composable
fun MainNavigationScaffold(
    backStack: NavBackStack<NavKey>,
    currentKey: NavigationRoutes,
    isHistoryDaySelected: Boolean = false,
    onAddCustomClick: () -> Unit = {},
    onAddBeverageClick: () -> Unit = {},
    onAddContainerClick: () -> Unit = {},
    onTabSwitch: () -> Unit = {},
    autoHideNavBar: Boolean = false,
    navBarLabelMode: NavBarLabelMode = NavBarLabelMode.ALWAYS,
    navBarColorMode: NavBarColorMode = NavBarColorMode.STANDARD,
    edgeEffect: EdgeEffect = EdgeEffect.BLURRED,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfoV2(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val useCollapsedRail = shouldUseCollapsedNavigationRail(
        windowSizeClass = windowAdaptiveInfo.windowSizeClass
    )
    val rootRoute = backStack.firstOrNull() as? NavigationRoutes
    val isSettingsDetail = currentKey != NavigationRoutes.Settings &&
        currentKey.isSettingsPaneDetail()
    val shouldShowNavigation = currentKey in setOf(
        NavigationRoutes.Home,
        NavigationRoutes.History,
        NavigationRoutes.Statistics,
        NavigationRoutes.Settings
    ) || (useCollapsedRail && isSettingsDetail && rootRoute == NavigationRoutes.Settings)
    val selectedKey = if (isSettingsDetail) NavigationRoutes.Settings else currentKey
    val recommendedNavigationType = NavigationSuiteScaffoldDefaults.navigationSuiteType(windowAdaptiveInfo)
    val navigationSuiteType = when {
        !shouldShowNavigation -> NavigationSuiteType.None
        useCollapsedRail -> NavigationSuiteType.WideNavigationRailCollapsed
        recommendedNavigationType == NavigationSuiteType.WideNavigationRailCollapsed ||
            recommendedNavigationType == NavigationSuiteType.WideNavigationRailExpanded ||
            recommendedNavigationType == NavigationSuiteType.NavigationRail -> {
            // The custom 800dp threshold overrides Material's medium-width rail recommendation.
            NavigationSuiteType.ShortNavigationBarCompact
        }
        else -> recommendedNavigationType
    }
    val isRailVisible = navigationSuiteType == NavigationSuiteType.WideNavigationRailCollapsed
    val useFloatingNavigation = shouldShowNavigation && !isRailVisible
    val effectiveEdgeEffect = if (
        edgeEffect == EdgeEffect.BLURRED && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    ) {
        EdgeEffect.TRANSPARENT
    } else {
        edgeEffect
    }
    val bottomBackdropState = rememberBackdropBlurState()

    // Rails retain their original independent FAB scroll behaviour.
    val scrollDirectionVisible = remember { mutableStateOf(true) }
    LaunchedEffect(currentKey, isRailVisible) { scrollDirectionVisible.value = true }
    val autoHideConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -0.5f) scrollDirectionVisible.value = false
                else if (available.y > 0.5f) scrollDirectionVisible.value = true
                return Offset.Zero
            }
        }
    }
    val navigationState = rememberNavigationSuiteScaffoldState()

    val fabVisible = currentKey == NavigationRoutes.Home ||
        (currentKey == NavigationRoutes.History && isHistoryDaySelected)
    var fabMenuExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(useFloatingNavigation, fabVisible) {
        if (!useFloatingNavigation || !fabVisible) fabMenuExpanded = false
    }

    val floatingToolbarState = rememberFloatingToolbarState()
    val floatingScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(
        exitDirection = FloatingToolbarExitDirection.Bottom,
        state = floatingToolbarState
    )
    val touchExplorationEnabled by rememberTouchExplorationEnabled()
    val floatingAutoHideActive = useFloatingNavigation && autoHideNavBar &&
        !fabMenuExpanded && !touchExplorationEnabled
    val activeFloatingScrollBehavior = if (floatingAutoHideActive) {
        floatingScrollBehavior
    } else {
        null
    }
    val floatingRevealAnimationSpec = FloatingToolbarDefaults.animationSpec<Float>()
    LaunchedEffect(currentKey, navigationSuiteType, floatingAutoHideActive) {
        val initialOffset = floatingToolbarState.offset
        floatingToolbarState.contentOffset = 0f
        if (initialOffset != 0f) {
            animate(
                initialValue = initialOffset,
                targetValue = 0f,
                animationSpec = floatingRevealAnimationSpec
            ) { value, _ ->
                floatingToolbarState.offset = value
            }
        }
    }

    // This legacy visibility rule now applies only to rails and other non-floating layouts.
    val effectiveFabVisible = fabVisible && (autoHideNavBar || scrollDirectionVisible.value)
    val navigationContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val layoutDirection = LocalLayoutDirection.current
    val onNavigate: (NavigationItem) -> Unit = { item ->
        onTabSwitch()
        backStack.apply {
            clear()
            add(item.key)
        }
    }

    NavigationSuiteScaffold(
        modifier = Modifier.then(
            when {
                activeFloatingScrollBehavior != null -> {
                    Modifier.nestedScroll(activeFloatingScrollBehavior)
                }
                !useFloatingNavigation -> Modifier.nestedScroll(autoHideConnection)
                else -> Modifier
            }
        ),
        navigationSuiteType = if (useFloatingNavigation) {
            NavigationSuiteType.None
        } else {
            navigationSuiteType
        },
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            shortNavigationBarContainerColor = navigationContainerColor,
            wideNavigationRailColors = WideNavigationRailDefaults.colors(
                containerColor = navigationContainerColor
            )
        ),
        state = navigationState,
        navigationItems = {
            NavigationItem.entries.forEach { item ->
                MainNavigationDestinationItem(
                    item = item,
                    selectedKey = selectedKey,
                    navigationSuiteType = navigationSuiteType,
                    navBarLabelMode = navBarLabelMode,
                    onNavigate = onNavigate
                )
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                if (useFloatingNavigation) {
                    FloatingNavigationBar(
                        currentKey = currentKey,
                        selectedKey = selectedKey,
                        navBarLabelMode = navBarLabelMode,
                        navBarColorMode = navBarColorMode,
                        fabVisible = fabVisible,
                        scrollBehavior = activeFloatingScrollBehavior,
                        onNavigate = onNavigate,
                        onAddCustomClick = onAddCustomClick,
                        onAddBeverageClick = onAddBeverageClick,
                        onAddContainerClick = onAddContainerClick,
                        onFabMenuExpandedChange = { fabMenuExpanded = it }
                    )
                }
            },
            floatingActionButton = {
                if (!useFloatingNavigation) {
                    FloatingActionMenuButton(
                        modifier = Modifier.graphicsLayer {
                            translationX = 10.dp.toPx()
                            translationY = 16.dp.toPx()
                        },
                        currentKey = currentKey,
                        fabVisible = effectiveFabVisible,
                        onAddCustomClick = onAddCustomClick,
                        onAddBeverageClick = onAddBeverageClick,
                        onAddContainerClick = onAddContainerClick
                    )
                }
            },
            floatingActionButtonPosition = FabPosition.End
        ) { paddingValues ->
            val adjustedPadding = if (useFloatingNavigation) {
                PaddingValues(
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    top = paddingValues.calculateTopPadding(),
                    end = paddingValues.calculateEndPadding(layoutDirection),
                    bottom = paddingValues.calculateBottomPadding() +
                        FloatingToolbarDefaults.ScreenOffset
                )
            } else {
                paddingValues
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (
                                useFloatingNavigation && effectiveEdgeEffect == EdgeEffect.BLURRED
                            ) {
                                Modifier.backdropSource(bottomBackdropState)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    content(adjustedPadding)
                }

                if (useFloatingNavigation && effectiveEdgeEffect != EdgeEffect.TRANSPARENT) {
                    BottomNavigationEdgeEffect(
                        style = effectiveEdgeEffect,
                        backdropState = bottomBackdropState,
                        visibilityProgress = {
                            calculateBottomEdgeVisibility(
                                offset = floatingToolbarState.offset,
                                offsetLimit = floatingToolbarState.offsetLimit
                            )
                        },
                        navigationHeight = paddingValues.calculateBottomPadding(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainNavigationDestinationItem(
    item: NavigationItem,
    selectedKey: NavigationRoutes,
    navigationSuiteType: NavigationSuiteType,
    navBarLabelMode: NavBarLabelMode,
    onNavigate: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = selectedKey == item.key
    val showLabel = navBarLabelMode.showLabels
    val tooltipState = rememberTooltipState()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(tooltipState.isVisible) {
        if (tooltipState.isVisible) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    NavigationSuiteItem(
        selected = isSelected,
        navigationSuiteType = navigationSuiteType,
        onClick = { if (!isSelected) onNavigate(item) },
        modifier = modifier,
        icon = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(stringResource(item.labelResId)) } },
                state = tooltipState
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(
                        if (isSelected) item.selectedIconRes else item.iconRes
                    ),
                    contentDescription = stringResource(item.labelResId),
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        label = if (showLabel) {
            {
                Text(
                    text = stringResource(item.labelResId),
                    style = MaterialTheme.typography.labelMediumEmphasized
                )
            }
        } else {
            null
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingActionMenuButton(
    modifier: Modifier = Modifier,
    currentKey: NavigationRoutes,
    fabVisible: Boolean,
    fabSize: Dp = 60.dp,
    fabColors: FloatingToolbarColors? = null,
    expandedFabContainerColor: Color = MaterialTheme.colorScheme.primary,
    visibilityProgress: Float? = null,
    visibilityAnimationFinished: Boolean = false,
    scaleVisibility: Boolean = true,
    onAddCustomClick: () -> Unit,
    onAddBeverageClick: () -> Unit,
    onAddContainerClick: () -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    val toggleMenuLabel = stringResource(R.string.fab_menu_toggle_menu)

    val items = when (currentKey) {
        NavigationRoutes.Home -> listOf(
            FabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.blender_filled),
                labelResId = R.string.fab_menu_new_beverage,
                onClick = onAddBeverageClick
            ),
            FabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.soft_drink_filled),
                labelResId = R.string.fab_menu_new_container,
                onClick = onAddContainerClick
            ),
            FabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.add_filled),
                labelResId = R.string.nav_add_custom,
                onClick = onAddCustomClick
            )
        )
        NavigationRoutes.History -> listOf(
            FabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.add_filled),
                labelResId = R.string.fab_menu_add_past_entry,
                onClick = onAddCustomClick
            )
        )
        else -> emptyList()
    }

    val fabContainerColor = if (fabColors == null) {
        ToggleFloatingActionButtonDefaults.containerColor()
    } else {
        ToggleFloatingActionButtonDefaults.containerColor(
            initialColor = fabColors.fabContainerColor,
            finalColor = expandedFabContainerColor
        )
    }
    val fabContentColor = if (fabColors == null) {
        ToggleFloatingActionButtonDefaults.iconColor()
    } else {
        ToggleFloatingActionButtonDefaults.iconColor(
            initialColor = fabColors.fabContentColor,
            finalColor = contentColorFor(expandedFabContainerColor)
        )
    }
    val menuItemContainerColor = fabColors?.fabContainerColor
        ?: MaterialTheme.colorScheme.primaryContainer
    val menuItemContentColor = fabColors?.fabContentColor
        ?: contentColorFor(menuItemContainerColor)

    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(fabMenuExpanded) {
        onMenuExpandedChange(fabMenuExpanded)
    }
    BackHandler(fabMenuExpanded) { fabMenuExpanded = false }

    // Collapse the menu whenever the FAB itself is hidden, so items do not pop back separately.
    LaunchedEffect(fabVisible) {
        if (!fabVisible) fabMenuExpanded = false
    }

    var isFabInComposition by remember { mutableStateOf(fabVisible) }
    val internalFabScale = if (visibilityProgress == null) {
        animateFloatAsState(
            targetValue = if (fabVisible || fabMenuExpanded) 1f else 0f,
            animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
            finishedListener = { scale ->
                if (scale == 0f) isFabInComposition = false
            },
            label = "fabScale"
        ).value
    } else {
        0f
    }
    val fabVisibilityProgress = visibilityProgress ?: internalFabScale

    LaunchedEffect(fabVisible, fabMenuExpanded, visibilityProgress, visibilityAnimationFinished) {
        isFabInComposition = if (visibilityProgress != null) {
            fabVisible || fabMenuExpanded || !visibilityAnimationFinished
        } else {
            isFabInComposition || fabVisible || fabMenuExpanded
        }
    }

    if (isFabInComposition) {
        FloatingActionButtonMenu(
            modifier = modifier.graphicsLayer {
                val validScale = if (scaleVisibility) {
                    fabVisibilityProgress.coerceIn(0f, 1f)
                } else {
                    1f
                }
                scaleX = validScale
                scaleY = validScale
                alpha = validScale
                transformOrigin = TransformOrigin(1f, 1f)
            },
            expanded = fabMenuExpanded,
            button = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    if (fabMenuExpanded) {
                        TooltipAnchorPosition.Start
                    } else {
                        TooltipAnchorPosition.Above
                    }
                ),
                tooltip = {
                    PlainTooltip(
                        modifier =
                            Modifier.semantics {
                                liveRegion = LiveRegionMode.Assertive
                                paneTitle = toggleMenuLabel
                            }
                    ) {
                        Text(toggleMenuLabel)
                    }
                },
                state = rememberTooltipState()
            ) {
                ToggleFloatingActionButton(
                    modifier = Modifier
                        .semantics {
                            stateDescription = toggleMenuLabel
                            contentDescription = toggleMenuLabel
                        }
                        .focusRequester(focusRequester),
                    contentAlignment = Alignment.Center,
                    containerColor = fabContainerColor,
                    containerSize = containerSize(fabSize, fabSize),
                    containerCornerRadius = containerCornerRadius(16.dp, 100.dp),
                    checked = fabMenuExpanded,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        fabMenuExpanded = !fabMenuExpanded
                    }
                ) {
                    val imageVector = if (checkedProgress > 0.5f) {
                        ImageVector.vectorResource(R.drawable.close_filled)
                    } else {
                        ImageVector.vectorResource(R.drawable.add_filled)
                    }
                    Icon(
                        painter = rememberVectorPainter(imageVector),
                        contentDescription = null,
                        modifier = Modifier
                            .graphicsLayer {
                                rotationZ = checkedProgress * 180f
                            }
                            .animateIcon(
                                checkedProgress = { checkedProgress },
                                color = fabContentColor,
                                size = ToggleFloatingActionButtonDefaults.iconSize(28.dp, 24.dp)
                            ),
                    )
                }
            }
        }
    ) {
        items.forEachIndexed { index, (icon, labelResId, onClick) ->
            FloatingActionButtonMenuItem(
                modifier = Modifier
                    .semantics {
                        if (index == items.size - 1) {
                            customActions = listOf(
                                CustomAccessibilityAction(
                                    label = toggleMenuLabel,
                                    action = {
                                        fabMenuExpanded = false
                                        true
                                    }
                                )
                            )
                        }
                    }
                    .then(
                        if (index == 0) {
                            Modifier.onKeyEvent {
                                if (
                                    it.type == KeyEventType.KeyDown &&
                                    (it.key == Key.DirectionUp ||
                                            it.key == Key.NumPadDirectionUp ||
                                            (it.isShiftPressed && it.key == Key.Tab))
                                ) {
                                    focusRequester.requestFocus()
                                    return@onKeyEvent true
                                }
                                return@onKeyEvent false
                            }
                        } else {
                            Modifier
                        }
                    ),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    fabMenuExpanded = false
                    onClick()
                },
                icon = { Icon(icon, contentDescription = null) },
                text = { Text(text = stringResource(labelResId)) },
                containerColor = menuItemContainerColor,
                contentColor = menuItemContentColor
            )
        }
    }
    }
}

private data class FabMenuItem(
    val icon: ImageVector,
    @StringRes val labelResId: Int,
    val onClick: () -> Unit
)

/** Uses a collapsed rail at 800dp width and above, regardless of height or posture. */
internal fun shouldUseCollapsedNavigationRail(windowSizeClass: WindowSizeClass): Boolean =
    windowSizeClass.isWidthAtLeastBreakpoint(NAVIGATION_RAIL_MIN_WIDTH_DP)

private const val NAVIGATION_RAIL_MIN_WIDTH_DP = 800

enum class NavigationItem(
    val key: NavigationRoutes,
    @get:StringRes val labelResId: Int,
    @get:DrawableRes val iconRes: Int,
    @get:DrawableRes val selectedIconRes: Int
) {
    HOME(
        key = NavigationRoutes.Home,
        labelResId = R.string.nav_home,
        iconRes = R.drawable.home,
        selectedIconRes = R.drawable.home_filled
    ),
    HISTORY(
        key = NavigationRoutes.History,
        labelResId = R.string.nav_history,
        iconRes = R.drawable.leaderboard,
        selectedIconRes = R.drawable.leaderboard_filled
    ),
    STATISTICS(
        key = NavigationRoutes.Statistics,
        labelResId = R.string.nav_statistics,
        iconRes = R.drawable.analytics,
        selectedIconRes = R.drawable.analytics_filled
    ),
    SETTINGS(
        key = NavigationRoutes.Settings,
        labelResId = R.string.nav_settings,
        iconRes = R.drawable.settings,
        selectedIconRes = R.drawable.settings_filled
    )
}

@PreviewScreenSizes
@Preview
@Composable
fun MainNavigationScaffoldPreview() {
    val backStack = rememberNavBackStack(NavigationRoutes.Home)
    MainNavigationScaffold(
        backStack = backStack,
        currentKey = NavigationRoutes.Home,
        content = { _ ->
            Text(text = "Sample Content")
        }
    )
}
