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

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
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
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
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
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.models.NavBarLabelMode
import com.cemcakmak.hydrotracker.data.models.showLabels
import com.cemcakmak.hydrotracker.presentation.settings.isSettingsPaneDetail

/** Restores the pre-floating navigation bar, wide rail, FAB, and auto-hide behaviour. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicNavigationScaffold(
    backStack: NavBackStack<NavKey>,
    currentKey: NavigationRoutes,
    isHistoryDaySelected: Boolean = false,
    onAddCustomClick: () -> Unit = {},
    onAddBeverageClick: () -> Unit = {},
    onAddContainerClick: () -> Unit = {},
    onTabSwitch: () -> Unit = {},
    autoHideNavBar: Boolean = false,
    navBarLabelMode: NavBarLabelMode = NavBarLabelMode.ALWAYS,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfoV2(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val useCollapsedRail = shouldUseWideNavigation(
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

    // Auto-hide applies only to the bottom bar. Rails remain pinned, including phone landscape.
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
    val shouldHideNavigation = shouldShowNavigation && !isRailVisible &&
        autoHideNavBar && !scrollDirectionVisible.value
    LaunchedEffect(shouldHideNavigation, navigationSuiteType) {
        if (shouldHideNavigation) navigationState.hide() else navigationState.show()
    }

    val fabVisible = currentKey == NavigationRoutes.Home ||
        (currentKey == NavigationRoutes.History && isHistoryDaySelected)

    // FAB auto-hide mirrors the navigation bar's direction-based logic, but is
    // only active when the navigation bar itself is not auto-hiding.
    val effectiveFabVisible = fabVisible && (autoHideNavBar || scrollDirectionVisible.value)
    val navigationContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh

    NavigationSuiteScaffold(
        modifier = Modifier.nestedScroll(autoHideConnection),
        navigationSuiteType = navigationSuiteType,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            shortNavigationBarContainerColor = navigationContainerColor,
            wideNavigationRailColors = WideNavigationRailDefaults.colors(
                containerColor = navigationContainerColor
            )
        ),
        state = navigationState,
        navigationItems = {
            NavigationItem.entries.forEach { item ->
                val isSelected = selectedKey == item.key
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
                    onClick = {
                        if (!isSelected) {
                            onTabSwitch()
                            backStack.apply {
                                clear()
                                add(item.key)
                            }
                        }
                    },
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
                    label = if (navBarLabelMode.showLabels) {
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
        }
    ) {
        Scaffold(
            floatingActionButton = {
                ClassicFloatingActionMenuButton(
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
        ) { paddingValues ->
            content(paddingValues)
        }
    }
}

/** Original FAB menu used only by the Classic navigation presentation. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClassicFloatingActionMenuButton(
    modifier: Modifier = Modifier,
    currentKey: NavigationRoutes,
    fabVisible: Boolean,
    onAddCustomClick: () -> Unit,
    onAddBeverageClick: () -> Unit,
    onAddContainerClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    val toggleMenuLabel = stringResource(R.string.fab_menu_toggle_menu)

    val items = when (currentKey) {
        NavigationRoutes.Home -> listOf(
            ClassicFabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.blender_filled),
                labelResId = R.string.fab_menu_new_beverage,
                onClick = onAddBeverageClick
            ),
            ClassicFabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.soft_drink_filled),
                labelResId = R.string.fab_menu_new_container,
                onClick = onAddContainerClick
            ),
            ClassicFabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.add_filled),
                labelResId = R.string.nav_add_custom,
                onClick = onAddCustomClick
            )
        )
        NavigationRoutes.History -> listOf(
            ClassicFabMenuItem(
                icon = ImageVector.vectorResource(R.drawable.add_filled),
                labelResId = R.string.fab_menu_add_past_entry,
                onClick = onAddCustomClick
            )
        )
        else -> emptyList()
    }

    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

    BackHandler(fabMenuExpanded) { fabMenuExpanded = false }

    LaunchedEffect(fabVisible) {
        if (!fabVisible) fabMenuExpanded = false
    }

    var isFabInComposition by remember { mutableStateOf(fabVisible) }
    val fabScale by animateFloatAsState(
        targetValue = if (fabVisible || fabMenuExpanded) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        finishedListener = { scale ->
            if (scale == 0f) isFabInComposition = false
        },
        label = "classicFabScale"
    )

    LaunchedEffect(fabVisible, fabMenuExpanded) {
        if (fabVisible || fabMenuExpanded) isFabInComposition = true
    }

    if (isFabInComposition) {
        FloatingActionButtonMenu(
            modifier = modifier.graphicsLayer {
                scaleX = fabScale
                scaleY = fabScale
                alpha = fabScale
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
                            modifier = Modifier.semantics {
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
                        contentAlignment = Alignment.TopEnd,
                        containerSize = containerSize(80.dp, 60.dp),
                        containerCornerRadius = containerCornerRadius(24.dp, 30.dp),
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
                    text = { Text(text = stringResource(labelResId)) }
                )
            }
        }
    }
}

private data class ClassicFabMenuItem(
    val icon: ImageVector,
    @StringRes val labelResId: Int,
    val onClick: () -> Unit
)

@PreviewScreenSizes
@Composable
private fun ClassicNavigationScaffoldPreview() {
    val backStack = rememberNavBackStack(NavigationRoutes.Home)
    ClassicNavigationScaffold(
        backStack = backStack,
        currentKey = NavigationRoutes.Home
    ) {
        Text("Sample Content")
    }
}
