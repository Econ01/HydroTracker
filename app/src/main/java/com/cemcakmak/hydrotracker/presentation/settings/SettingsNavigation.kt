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

package com.cemcakmak.hydrotracker.presentation.settings

import androidx.compose.runtime.compositionLocalOf
import com.cemcakmak.hydrotracker.presentation.common.NavigationRoutes

private val ROOT_SETTINGS_ROUTES = setOf(
    NavigationRoutes.SettingsAppearance,
    NavigationRoutes.SettingsDisplay,
    NavigationRoutes.SettingsHydration,
    NavigationRoutes.SettingsContainers,
    NavigationRoutes.SettingsNotifications,
    NavigationRoutes.SettingsDataManagement,
    NavigationRoutes.SettingsSupport,
    NavigationRoutes.SettingsAbout,
    NavigationRoutes.SettingsDeveloper,
    NavigationRoutes.SettingsProfile
)

private val NESTED_SETTINGS_ROUTES = setOf(
    NavigationRoutes.SettingsWidget,
    NavigationRoutes.SettingsWidgetQuickAdd,
    NavigationRoutes.SettingsLanguage,
    NavigationRoutes.SettingsContainerPresets,
    NavigationRoutes.SettingsBeverageTypes,
    NavigationRoutes.SettingsReminderInterval,
    NavigationRoutes.SettingsUpdates,
    NavigationRoutes.SettingsLicenses,
    NavigationRoutes.SettingsDeveloperUpdates,
    NavigationRoutes.SettingsDeveloperHaptics,
    NavigationRoutes.SettingsDeveloperHapticsLab,
    NavigationRoutes.SettingsDeveloperMotion,
    NavigationRoutes.SettingsDeveloperRippleLab
)

private val SETTINGS_PANE_ROUTES = ROOT_SETTINGS_ROUTES + NESTED_SETTINGS_ROUTES

/** True for a category directly offered by the Settings hub. */
internal fun NavigationRoutes.isRootSettingsDetail(): Boolean = this in ROOT_SETTINGS_ROUTES

/** True for every destination allowed in the Settings detail pane. */
internal fun NavigationRoutes.isSettingsPaneDetail(): Boolean = this in SETTINGS_PANE_ROUTES

/**
 * Replaces any currently open Settings detail when another hub category is selected.
 */
internal fun settingsBackStackAfterCategorySelection(
    currentStack: List<NavigationRoutes>,
    selectedRoute: NavigationRoutes
): List<NavigationRoutes> {
    if (currentStack.lastOrNull() == selectedRoute) return currentStack
    return currentStack.filterNot { it.isSettingsPaneDetail() } + selectedRoute
}

/** Set from the last route so the shared detail scaffold can select Close versus Back. */
internal val LocalSettingsRootDetail = compositionLocalOf { false }
