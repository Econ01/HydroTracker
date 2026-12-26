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

import androidx.compose.runtime.Immutable

/**
 * Immutable tuning values for one liquid-ripple playback.
 *
 * Distance values are expressed in dp and converted to pixels by the renderer. A [waveWidthDp]
 * of zero disables wavefront limiting and closely matches the original Essentials shader.
 * [secondaryWaveEnabled] controls the optional delayed echo independently of its tuning values.
 */
@Immutable
data class LiquidRippleConfig(
    val durationMillis: Int = 2800,
    val amplitudeDp: Float = 34f,
    val frequency: Float = 9f,
    val decay: Float = 4.5f,
    val speedDp: Float = 1100f,
    val secondaryWaveEnabled: Boolean = false,
    val secondaryWaveStrength: Float = 0.55f,
    val secondaryWaveDelaySeconds: Float = 0.22f,
    val highlightStrength: Float = 0.25f,
    val waveWidthDp: Float = 0f,
    val fadeDurationMillis: Int = 0
) {

    /** Return a finite configuration whose values are safe for both animation and AGSL. */
    fun sanitised(): LiquidRippleConfig {
        val safeDuration = durationMillis.coerceIn(MIN_DURATION_MILLIS, MAX_DURATION_MILLIS)
        return copy(
            durationMillis = safeDuration,
            amplitudeDp = amplitudeDp.finiteOr(Defaults.amplitudeDp)
                .coerceIn(MIN_AMPLITUDE_DP, MAX_AMPLITUDE_DP),
            frequency = frequency.finiteOr(Defaults.frequency)
                .coerceIn(MIN_FREQUENCY, MAX_FREQUENCY),
            decay = decay.finiteOr(Defaults.decay).coerceIn(MIN_DECAY, MAX_DECAY),
            speedDp = speedDp.finiteOr(Defaults.speedDp).coerceIn(MIN_SPEED_DP, MAX_SPEED_DP),
            secondaryWaveStrength = secondaryWaveStrength.finiteOr(Defaults.secondaryWaveStrength)
                .coerceIn(MIN_SECONDARY_STRENGTH, MAX_SECONDARY_STRENGTH),
            secondaryWaveDelaySeconds = secondaryWaveDelaySeconds
                .finiteOr(Defaults.secondaryWaveDelaySeconds)
                .coerceIn(MIN_SECONDARY_DELAY_SECONDS, MAX_SECONDARY_DELAY_SECONDS),
            highlightStrength = highlightStrength.finiteOr(Defaults.highlightStrength)
                .coerceIn(MIN_HIGHLIGHT, MAX_HIGHLIGHT),
            waveWidthDp = waveWidthDp.finiteOr(Defaults.waveWidthDp)
                .coerceIn(MIN_WAVE_WIDTH_DP, MAX_WAVE_WIDTH_DP),
            fadeDurationMillis = fadeDurationMillis
                .coerceIn(MIN_FADE_DURATION_MILLIS, MAX_FADE_DURATION_MILLIS)
                .coerceAtMost(safeDuration)
        )
    }

    companion object {
        const val MIN_DURATION_MILLIS = 200
        const val MAX_DURATION_MILLIS = 5000
        const val MIN_AMPLITUDE_DP = 0f
        const val MAX_AMPLITUDE_DP = 64f
        const val MIN_FREQUENCY = 1f
        const val MAX_FREQUENCY = 32f
        const val MIN_DECAY = 0.1f
        const val MAX_DECAY = 16f
        const val MIN_SPEED_DP = 50f
        const val MAX_SPEED_DP = 5000f
        const val MIN_SECONDARY_STRENGTH = 0f
        const val MAX_SECONDARY_STRENGTH = 1.5f
        const val MIN_SECONDARY_DELAY_SECONDS = 0f
        const val MAX_SECONDARY_DELAY_SECONDS = 1f
        const val MIN_HIGHLIGHT = 0f
        const val MAX_HIGHLIGHT = 0.25f
        const val MIN_WAVE_WIDTH_DP = 0f
        const val MAX_WAVE_WIDTH_DP = 600f
        const val MIN_FADE_DURATION_MILLIS = 0
        const val MAX_FADE_DURATION_MILLIS = 1000

        /** Full-motion production and laboratory default. */
        val Defaults = LiquidRippleConfig()

        /** Original unrestricted liquid wave, now the default experience. */
        val FullMotion = Defaults

        /** Shorter, gentler playback with a bounded wavefront. */
        val LowMotion = LiquidRippleConfig(
            durationMillis = 1600,
            amplitudeDp = 16f,
            frequency = 12f,
            decay = 5f,
            speedDp = 1400f,
            secondaryWaveEnabled = false,
            secondaryWaveStrength = 0.35f,
            secondaryWaveDelaySeconds = 0.16f,
            highlightStrength = 0.07f,
            waveWidthDp = 180f,
            fadeDurationMillis = 300
        )

        /** A compact, faster wave concentrated around its moving front. */
        val Focused = LiquidRippleConfig(
            durationMillis = 1800,
            amplitudeDp = 22f,
            frequency = 14f,
            decay = 5.8f,
            speedDp = 1700f,
            secondaryWaveEnabled = false,
            secondaryWaveStrength = 0.3f,
            secondaryWaveDelaySeconds = 0.14f,
            highlightStrength = 0.08f,
            waveWidthDp = 120f,
            fadeDurationMillis = 300
        )
    }
}

private fun Float.finiteOr(fallback: Float): Float = if (isFinite()) this else fallback
