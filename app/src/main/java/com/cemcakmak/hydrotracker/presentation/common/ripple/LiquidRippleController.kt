/*
 *
 *  * HydroTracker - A modern and private water intake tracking application
 *  * Copyright (c) 2026 Ali Cem Çakmak
 *  *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *  *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.cemcakmak.hydrotracker.presentation.common.ripple

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/** One immutable playback request. A locally supplied config overrides the host's default config. */
@Immutable
data class LiquidRippleEvent(
    val id: Int = 0,
    val origin: Offset = Offset.Unspecified,
    val configOverride: LiquidRippleConfig? = null
)

/**
 * Scoped event source for liquid-ripple hosts. Replaying increments the event id even when the
 * origin and configuration are unchanged, which restarts every host observing this controller.
 */
@Stable
class LiquidRippleController {

    var event by mutableStateOf(LiquidRippleEvent())
        private set

    /** Request a new playback at [origin], or at the host centre when no origin is supplied. */
    fun play(origin: Offset = Offset.Unspecified, config: LiquidRippleConfig? = null) {
        event = LiquidRippleEvent(
            id = event.id + 1,
            origin = origin,
            configOverride = config?.sanitised()
        )
    }
}

/** Remember a controller scoped to the current composition, such as one Activity or one preview. */
@Composable
fun rememberLiquidRippleController(): LiquidRippleController = remember { LiquidRippleController() }

/** Activity controller available to full-screen tests and future popup/production integrations. */
val LocalLiquidRippleController = compositionLocalOf<LiquidRippleController?> { null }
