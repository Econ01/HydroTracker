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

/**
 * Returns -1 when moving backwards, 1 when moving forwards, 0 for the same tab, or null when
 * either route is not a recognized top-level tab.
 */
internal fun tabTransitionDirection(
    initialRoute: NavigationRoutes?,
    targetRoute: NavigationRoutes?
): Int? {
    val fromIndex = NavigationItem.entries.indexOfFirst { it.key == initialRoute }
    val toIndex = NavigationItem.entries.indexOfFirst { it.key == targetRoute }
    if (fromIndex < 0 || toIndex < 0) return null
    return toIndex.compareTo(fromIndex)
}
