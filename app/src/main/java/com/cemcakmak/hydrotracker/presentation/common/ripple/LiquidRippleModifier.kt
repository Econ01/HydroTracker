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

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.intellij.lang.annotations.Language

@Language("AGSL")
private const val LIQUID_RIPPLE_AGSL = """
    uniform shader inputShader;
    uniform float2 uResolution;
    uniform float2 uOrigin;
    uniform float uTime;
    uniform float uDuration;
    uniform float uAmplitude;
    uniform float uFrequency;
    uniform float uDecay;
    uniform float uSpeed;
    uniform float uSecondaryEnabled;
    uniform float uSecondaryStrength;
    uniform float uSecondaryDelay;
    uniform float uHighlight;
    uniform float uWaveWidth;
    uniform float uFadeDuration;
    uniform float uEdgeFeather;
    layout(color) uniform vec4 uTint;

    half4 main(float2 fragCoord) {
        float2 delta = fragCoord - uOrigin;
        float distance = length(delta);
        float2 direction = distance > 0.0001 ? delta / distance : float2(0.0);

        float delay = distance / uSpeed;
        float time = max(0.0, uTime - delay);
        float primary = uAmplitude * sin(uFrequency * time) * exp(-uDecay * time);

        float secondary = 0.0;
        if (uSecondaryEnabled > 0.5) {
            float secondaryTime = max(0.0, time - uSecondaryDelay);
            secondary = (uAmplitude * uSecondaryStrength) *
                sin(uFrequency * 1.15 * secondaryTime) *
                exp(-(uDecay * 0.8) * secondaryTime);
        }
        float totalWave = primary + secondary;

        if (uWaveWidth > 0.0) {
            float radius = uSpeed * uTime;
            float halfWidth = uWaveWidth * 0.5;
            float band = 1.0 - smoothstep(
                halfWidth * 0.35,
                halfWidth,
                abs(distance - radius)
            );
            totalWave *= band;
        }

        float fadeStart = max(0.0, uDuration - uFadeDuration);
        float endFade = uFadeDuration > 0.0
            ? 1.0 - smoothstep(fadeStart, uDuration, uTime)
            : 1.0;

        float edgeDistance = min(
            min(fragCoord.x, uResolution.x - fragCoord.x),
            min(fragCoord.y, uResolution.y - fragCoord.y)
        );
        float edgeFade = smoothstep(0.0, uEdgeFeather, max(0.0, edgeDistance));
        totalWave *= endFade * edgeFade;

        float2 displaced = fragCoord + direction * totalWave;
        float2 maxCoordinate = max(uResolution - float2(1.0), float2(0.0));
        float2 sampleCoordinate = clamp(displaced, float2(0.0), maxCoordinate);
        half4 colour = inputShader.eval(sampleCoordinate);

        float waveRatio = clamp(totalWave / max(uAmplitude, 1.0), -1.0, 1.0);
        float light = waveRatio * uHighlight * colour.a;
        half3 tint = half3(uTint.rgb) * light;
        half3 rgb = clamp(colour.rgb + tint, half3(0.0), half3(colour.a));
        return half4(rgb, colour.a);
    }
"""

/**
 * Distort this layer with a liquid wave for each [LiquidRippleController.play] event.
 *
 * Origins must be in this layer's local pixel coordinates. The effect is a no-op below API 33.
 * Configuration is captured when an event starts, so lab edits affect the next playback rather
 * than changing an in-flight animation's timing.
 */
fun Modifier.liquidRipple(
    controller: LiquidRippleController,
    config: LiquidRippleConfig = LiquidRippleConfig.Defaults,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified
): Modifier = composed {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return@composed Modifier
    }

    val event = controller.event
    val activeConfig = remember(event.id) {
        (event.configOverride ?: config).sanitised()
    }
    val resolvedTint = if (tint == Color.Unspecified) MaterialTheme.colorScheme.primary else tint
    val density = LocalDensity.current
    val animTime = remember { Animatable(0f) }
    val lastHandledEventId = remember { mutableIntStateOf(event.id) }

    LaunchedEffect(event.id, activeConfig) {
        if (event.id > 0 && event.id != lastHandledEventId.intValue) {
            lastHandledEventId.intValue = event.id
            animTime.snapTo(0f)
            animTime.animateTo(
                targetValue = activeConfig.durationMillis / 1000f,
                animationSpec = tween(
                    durationMillis = activeConfig.durationMillis,
                    easing = LinearEasing
                )
            )
            animTime.snapTo(0f)
        }
    }

    with(Api33LiquidRipple) {
        Modifier.createLayer(
            animTime = animTime,
            density = density,
            config = activeConfig,
            origin = event.origin,
            tint = resolvedTint
        )
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object Api33LiquidRipple {

    @Composable
    fun Modifier.createLayer(
        animTime: Animatable<Float, *>,
        density: Density,
        config: LiquidRippleConfig,
        origin: Offset,
        tint: Color
    ): Modifier {
        val shader = remember { RuntimeShader(LIQUID_RIPPLE_AGSL) }
        val amplitude = with(density) { config.amplitudeDp.dp.toPx() }
        val speed = with(density) { config.speedDp.dp.toPx() }
        val waveWidth = with(density) { config.waveWidthDp.dp.toPx() }
        val edgeFeather = with(density) { 24.dp.toPx() }

        SideEffect {
            shader.setFloatUniform("uDuration", config.durationMillis / 1000f)
            shader.setFloatUniform("uAmplitude", amplitude)
            shader.setFloatUniform("uFrequency", config.frequency)
            shader.setFloatUniform("uDecay", config.decay)
            shader.setFloatUniform("uSpeed", speed)
            shader.setFloatUniform("uSecondaryEnabled", if (config.secondaryWaveEnabled) 1f else 0f)
            shader.setFloatUniform("uSecondaryStrength", config.secondaryWaveStrength)
            shader.setFloatUniform("uSecondaryDelay", config.secondaryWaveDelaySeconds)
            shader.setFloatUniform("uHighlight", config.highlightStrength)
            shader.setFloatUniform("uWaveWidth", waveWidth)
            shader.setFloatUniform("uFadeDuration", config.fadeDurationMillis / 1000f)
            shader.setFloatUniform("uEdgeFeather", edgeFeather)
            shader.setColorUniform("uTint", tint.toArgb())
        }

        return graphicsLayer {
            val currentTime = animTime.value
            val maximumTime = config.durationMillis / 1000f
            if (currentTime > 0f && currentTime < maximumTime) {
                val localOrigin = if (origin.isSpecified) {
                    origin
                } else {
                    Offset(size.width / 2f, size.height / 2f)
                }
                shader.setFloatUniform("uResolution", size.width, size.height)
                shader.setFloatUniform("uOrigin", localOrigin.x, localOrigin.y)
                shader.setFloatUniform("uTime", currentTime)
                // Compose must receive a fresh wrapper so the current RenderNode contents are bound.
                renderEffect = RenderEffect.createRuntimeShaderEffect(
                    shader,
                    "inputShader"
                ).asComposeRenderEffect()
            } else {
                renderEffect = null
            }
        }
    }
}
