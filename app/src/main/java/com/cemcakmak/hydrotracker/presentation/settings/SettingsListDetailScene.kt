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

@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.cemcakmak.hydrotracker.presentation.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.MutableThreePaneScaffoldState
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneMotionDefaults
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

private const val SETTINGS_SCENE_KEY = "hydrotracker.settings.list_detail"
private const val SETTINGS_PLACEHOLDER_CONTENT_KEY = "hydrotracker.settings.detail_placeholder"

private enum class SettingsPaneRole {
    LIST,
    DETAIL
}

private object SettingsPaneRoleKey : NavMetadataKey<SettingsPaneRole>
private object SettingsDetailPlaceholderKey : NavMetadataKey<@Composable () -> Unit>

private val SettingsDetailEnterTransition =
    expandHorizontally(PaneMotionDefaults.SizeAnimationSpec) +
        fadeIn(PaneMotionDefaults.VisibilityAnimationSpec)

private val SettingsDetailExitTransition =
    shrinkHorizontally(PaneMotionDefaults.SizeAnimationSpec) +
        fadeOut(PaneMotionDefaults.VisibilityAnimationSpec)

private val SettingsScaffoldValue = ThreePaneScaffoldValue(
    primary = PaneAdaptedValue.Expanded,
    secondary = PaneAdaptedValue.Expanded,
    tertiary = PaneAdaptedValue.Hidden
)

/** True only while content is hosted in the wide Settings detail pane. */
internal val LocalSettingsInDetailPane = compositionLocalOf { false }

internal fun settingsListPaneMetadata(
    detailPlaceholder: @Composable () -> Unit
): Map<String, Any> = metadata {
    put(SettingsPaneRoleKey, SettingsPaneRole.LIST)
    put(SettingsDetailPlaceholderKey, detailPlaceholder)
}

internal fun settingsDetailPaneMetadata(): Map<String, Any> = metadata {
    put(SettingsPaneRoleKey, SettingsPaneRole.DETAIL)
}

@Composable
internal fun <T : Any> rememberSettingsListDetailSceneStrategy(
    directive: PaneScaffoldDirective
): SettingsListDetailSceneStrategy<T> = remember(directive) {
    SettingsListDetailSceneStrategy(directive)
}

/**
 * Keeps the Settings hub in a stable pane while detail destinations, including the placeholder,
 * animate within the second pane. Narrow windows yield to Navigation 3's single-pane scene.
 */
internal class SettingsListDetailSceneStrategy<T : Any>(
    private val directive: PaneScaffoldDirective
) : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (directive.maxHorizontalPartitions < 2) return null

        val sceneEntries = entries.takeLastWhile { it.metadata[SettingsPaneRoleKey] != null }
        val listEntry = sceneEntries.firstOrNull {
            it.metadata[SettingsPaneRoleKey] == SettingsPaneRole.LIST
        } ?: return null

        return SettingsListDetailScene(
            allEntries = entries,
            entries = sceneEntries,
            listEntry = listEntry,
            directive = directive,
            onBack = onBack
        )
    }
}

internal class SettingsListDetailScene<T : Any>(
    allEntries: List<NavEntry<T>>,
    override val entries: List<NavEntry<T>>,
    private val listEntry: NavEntry<T>,
    private val directive: PaneScaffoldDirective,
    private val onBack: () -> Unit
) : Scene<T> {

    override val key: Any = SETTINGS_SCENE_KEY
    override val previousEntries: List<NavEntry<T>> = allEntries.dropLast(1)

    val currentDetailEntry: NavEntry<T>? = entries.findLast {
        it.metadata[SettingsPaneRoleKey] == SettingsPaneRole.DETAIL
    }
    val previousDetailEntry: NavEntry<T>? = entries.dropLast(1).findLast {
        it.metadata[SettingsPaneRoleKey] == SettingsPaneRole.DETAIL
    }

    private val detailPlaceholder: @Composable () -> Unit =
        listEntry.metadata[SettingsDetailPlaceholderKey] ?: {}

    override val content: @Composable () -> Unit = {
        val scaffoldState = remember { MutableThreePaneScaffoldState(SettingsScaffoldValue) }

        ListDetailPaneScaffold(
            directive = directive,
            scaffoldState = scaffoldState,
            listPane = {
                AnimatedPane {
                    listEntry.Content()
                }
            },
            detailPane = {
                AnimatedPane(
                    enterTransition = SettingsDetailEnterTransition,
                    exitTransition = SettingsDetailExitTransition,
                    boundsAnimationSpec = PaneMotionDefaults.AnimationSpec
                ) {
                    CompositionLocalProvider(LocalSettingsInDetailPane provides true) {
                        SettingsDetailContent(
                            currentEntry = currentDetailEntry,
                            previousEntry = previousDetailEntry,
                            detailPlaceholder = detailPlaceholder,
                            onBack = onBack
                        )
                    }
                }
            }
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as SettingsListDetailScene<*>
        return key == other.key &&
            entries == other.entries &&
            previousEntries == other.previousEntries &&
            directive == other.directive
    }

    override fun hashCode(): Int {
        return key.hashCode() * 31 +
            entries.hashCode() * 31 +
            previousEntries.hashCode() * 31 +
            directive.hashCode()
    }
}

@Composable
private fun <T : Any> SettingsDetailContent(
    currentEntry: NavEntry<T>?,
    previousEntry: NavEntry<T>?,
    detailPlaceholder: @Composable () -> Unit,
    onBack: () -> Unit
) {
    val transitionState = remember { SeekableTransitionState(currentEntry) }
    val transition = rememberTransition(
        transitionState = transitionState,
        label = "Settings detail transition"
    )
    val backInfo = SettingsDetailBackInfo(
        currentContentKey = currentEntry?.contentKey,
        previousContentKey = previousEntry?.contentKey
    )
    val navigationEventState = rememberNavigationEventState(currentInfo = backInfo)
    val gestureState = navigationEventState.transitionState
    val inPredictiveBack = gestureState is NavigationEventTransitionState.InProgress &&
        currentEntry != null

    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = currentEntry != null,
        onBackCompleted = onBack
    )

    if (inPredictiveBack) {
        val progress = gestureState.latestEvent.progress
        LaunchedEffect(previousEntry, progress) {
            transitionState.seekTo(progress, previousEntry)
        }
    } else {
        LaunchedEffect(currentEntry) {
            if (transitionState.currentState != currentEntry) {
                // Forward navigation, Back buttons and predictive-back completion.
                transitionState.animateTo(currentEntry)
            } else {
                // A cancelled predictive-back gesture returns to the current detail.
                val totalDuration = transition.totalDurationNanos / 1_000_000
                val predictiveBackCompleted = transition.targetState == currentEntry
                val (finalFraction, remainingDuration) = if (predictiveBackCompleted) {
                    1f to ((1f - transitionState.fraction) * totalDuration).toInt()
                } else {
                    0f to (transitionState.fraction * totalDuration).toInt()
                }
                animate(
                    initialValue = transitionState.fraction,
                    targetValue = finalFraction,
                    animationSpec = tween(remainingDuration)
                ) { value, _ ->
                    this@LaunchedEffect.launch {
                        if (value != finalFraction) transitionState.seekTo(value)
                        if (value == finalFraction) transitionState.snapTo(currentEntry)
                    }
                }
            }
        }
    }

    transition.AnimatedContent(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
        contentKey = { it?.contentKey ?: SETTINGS_PLACEHOLDER_CONTENT_KEY },
        transitionSpec = {
            SettingsDetailEnterTransition togetherWith SettingsDetailExitTransition
        }
    ) { targetEntry ->
        val detailContentScope = this
        val blur by detailContentScope.transition.animateDp(
            transitionSpec = { tween(400) },
            label = "Settings detail blur"
        ) { state ->
            if (state == EnterExitState.Visible) 0.dp else 8.dp
        }

        CompositionLocalProvider(LocalNavAnimatedContentScope provides detailContentScope) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(blur)
            ) {
                targetEntry?.Content() ?: detailPlaceholder()
            }
        }
    }
}

private data class SettingsDetailBackInfo(
    val currentContentKey: Any?,
    val previousContentKey: Any?
) : NavigationEventInfo()
