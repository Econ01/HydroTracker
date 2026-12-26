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

package com.cemcakmak.hydrotracker.presentation.common.celebration

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme
import com.cemcakmak.hydrotracker.ui.theme.extendedColorScheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** A single goal-celebration request produced by Home. */
@Immutable
data class GoalCelebrationRequest(
    val eventId: Int = 0,
    val origin: Offset,
    val amountLabel: String
)

/** Celebrate every false-to-true transition; initial achieved state and unchanged states do not fire. */
internal fun shouldCelebrateGoal(
    previousAchieved: Boolean?,
    currentAchieved: Boolean
): Boolean {
    return previousAchieved == false && currentAchieved
}

/**
 * Inline goal celebration for Daily Progress. Full motion includes bounded Material-shape
 * particles and a continuously rotating trophy; the fallback holds a static trophy and message.
 */
@Composable
fun GoalCelebrationContent(
    request: GoalCelebrationRequest,
    fullMotion: Boolean,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val isPreview = LocalInspectionMode.current
    val haptics = LocalHapticFeedback.current
    val title = stringResource(R.string.widget_goal_reached)
    val announcement = "$title ${request.amountLabel}"
    val durationMillis = if (fullMotion) FULL_MOTION_DURATION_MILLIS else FALLBACK_DURATION_MILLIS
    val progress = remember { Animatable(if (isPreview) 0.55f else 0f) }
    val badgeScale = remember { Animatable(if (isPreview || !fullMotion) 1f else 0f) }
    var contentRootPosition by remember { mutableStateOf(Offset.Zero) }
    var badgeCentre by remember { mutableStateOf(Offset.Unspecified) }
    val particleOrigin = if (badgeCentre.isSpecified) {
        badgeCentre - contentRootPosition
    } else {
        Offset.Unspecified
    }
    val badgeRotation = if (fullMotion) {
        rememberInfiniteTransition(label = "goalTrophyRotation").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "goalTrophyRotation"
        ).value
    } else {
        0f
    }

    LaunchedEffect(request) {
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }

    LaunchedEffect(request, fullMotion) {
        if (!isPreview && fullMotion) {
            badgeScale.snapTo(0f)
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.58f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    LaunchedEffect(request, durationMillis) {
        if (!isPreview) {
            if (fullMotion) {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing)
                )
            } else {
                // System animations may have a zero duration scale; hold an accessible static state.
                progress.snapTo(0.85f)
                delay(durationMillis.toLong().milliseconds)
            }
            onFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp)
            .onGloballyPositioned { coordinates ->
                contentRootPosition = coordinates.boundsInRoot().topLeft
            }
            .semantics {
                liveRegion = LiveRegionMode.Assertive
                contentDescription = announcement
            },
        contentAlignment = Alignment.Center
    ) {
        if (fullMotion) {
            MaterialShapeParticles(
                eventId = request.eventId,
                origin = particleOrigin,
                progress = progress.value,
                modifier = Modifier.matchParentSize()
            )
        }

        Column(
            modifier = Modifier.graphicsLayer { alpha = progress.value.overlayAlpha() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(124.dp)
                    .onGloballyPositioned { coordinates ->
                        badgeCentre = coordinates.boundsInRoot().center
                    }
                    .graphicsLayer {
                        rotationZ = badgeRotation
                        scaleX = badgeScale.value
                        scaleY = badgeScale.value
                    },
                shape = MaterialShapes.Cookie12Sided.toShape(),
                color = MaterialTheme.extendedColorScheme.successContainer,
                contentColor = MaterialTheme.extendedColorScheme.onSuccessContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.trophy_filled),
                        contentDescription = null,
                        modifier = Modifier
                            .size(60.dp)
                            .graphicsLayer {
                                // Cancel the badge rotation so the trophy remains upright.
                                rotationZ = -badgeRotation
                            }
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = request.amountLabel,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MaterialShapeParticles(
    eventId: Int,
    origin: Offset,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val specs = remember(eventId) { createParticleSpecs(eventId) }
    val shapes = listOf(
        MaterialShapes.Cookie9Sided.toShape(),
        MaterialShapes.Sunny.toShape(),
        MaterialShapes.Cookie12Sided.toShape(),
        MaterialShapes.Circle.toShape(),
        MaterialShapes.Diamond.toShape(),
        MaterialShapes.Gem.toShape(),
        MaterialShapes.Clover4Leaf.toShape(),
        MaterialShapes.SoftBurst.toShape()
    )
    val colours = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.extendedColorScheme.success,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer
    )

    BoxWithConstraints(modifier = modifier) {
        val centre = if (origin.isSpecified) {
            origin
        } else {
            Offset(constraints.maxWidth / 2f, constraints.maxHeight / 2f)
        }
        specs.forEachIndexed { index, spec ->
            val elapsed = progress - spec.startFraction
            val localProgress = elapsed / spec.lifetimeFraction
            if (elapsed >= 0f && localProgress <= 1f) {
                val clampedProgress = localProgress.coerceIn(0f, 1f)
                val size = with(density) { spec.sizeDp.dp.toPx() }
                val originRadius = with(density) { spec.originRadiusDp.dp.toPx() }
                val requestedDistance = with(density) { spec.distanceDp.dp.toPx() }
                val availableDistance = (
                    minOf(constraints.maxWidth, constraints.maxHeight) / 2f - originRadius - size / 2f
                ).coerceAtLeast(0f)
                val distance = minOf(requestedDistance, availableDistance)
                val radialTravel = originRadius + distance * EaseOut.transform(clampedProgress)
                val wobble = with(density) { spec.wobbleDp.dp.toPx() } *
                    sin(clampedProgress * PI * 2.0).toFloat() * spec.wobbleDirection
                val gravity = with(density) { spec.gravityDp.dp.toPx() } *
                    clampedProgress * clampedProgress
                val horizontalTravel = (cos(spec.angleRadians) * radialTravel).toFloat() + wobble
                val verticalTravel = (sin(spec.angleRadians) * radialTravel).toFloat() + gravity
                val absoluteY = centre.y + verticalTravel
                val textFade = 1f - smoothstep(
                    start = constraints.maxHeight * 0.68f,
                    end = constraints.maxHeight * 0.94f,
                    value = absoluteY
                )
                val lifetimeAlpha = minOf(
                    clampedProgress / 0.1f,
                    (1f - clampedProgress) / 0.22f,
                    1f
                ).coerceIn(0f, 1f)
                val entrance = (clampedProgress / 0.12f).coerceIn(0f, 1f)
                val particleScale = spec.depth * (0.45f + 0.55f * entrance) *
                    (1f - 0.25f * clampedProgress)
                val particleAlpha = lifetimeAlpha * (0.55f + spec.depth * 0.45f) * textFade

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (centre.x - size / 2f).roundToInt(),
                                y = (centre.y - size / 2f).roundToInt()
                            )
                        }
                        .graphicsLayer {
                            translationX = horizontalTravel
                            translationY = verticalTravel
                            scaleX = particleScale
                            scaleY = particleScale
                            alpha = particleAlpha
                        }
                        .size(spec.sizeDp.dp)
                        .background(colours[index % colours.size], shapes[index % shapes.size])
                )
            }
        }
    }
}

private fun Float.overlayAlpha(): Float = when {
    this < 0.08f -> this / 0.08f
    this > 0.9f -> ((1f - this) / 0.1f).coerceIn(0f, 1f)
    else -> 1f
}

private fun smoothstep(start: Float, end: Float, value: Float): Float {
    val progress = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return progress * progress * (3f - 2f * progress)
}

internal data class ParticleSpec(
    val angleRadians: Double,
    val distanceDp: Float,
    val sizeDp: Float,
    val startFraction: Float,
    val lifetimeFraction: Float,
    val originRadiusDp: Float,
    val gravityDp: Float,
    val wobbleDp: Float,
    val wobbleDirection: Float,
    val depth: Float,
    val wave: Int
)

/** Generate a stable but varied pair of particle waves for one celebration event. */
internal fun createParticleSpecs(eventId: Int): List<ParticleSpec> {
    val random = Random(eventId.toLong() xor 0x5DEECE66DL)
    return List(18) { index ->
        val wave = if (index < 12) 0 else 1
        val waveIndex = if (wave == 0) index else index - 12
        val waveCount = if (wave == 0) 12 else 6
        val baseAngle = waveIndex * (360.0 / waveCount) + if (wave == 1) 15.0 else 0.0
        val jitter = random.nextDouble(-10.0, 10.0)
        val startFraction = if (wave == 0) {
            0.02f + random.nextFloat() * 0.03f
        } else {
            0.07f + random.nextFloat() * 0.025f
        }
        val requestedLifetime = if (wave == 0) {
            0.52f + random.nextFloat() * 0.20f
        } else {
            0.42f + random.nextFloat() * 0.16f
        }
        val direction = if (random.nextBoolean()) 1f else -1f

        ParticleSpec(
            angleRadians = Math.toRadians(baseAngle + jitter),
            distanceDp = if (wave == 0) 65f + random.nextFloat() * 40f else 50f + random.nextFloat() * 35f,
            sizeDp = if (wave == 0) 9f + random.nextFloat() * 9f else 7f + random.nextFloat() * 6f,
            startFraction = startFraction,
            lifetimeFraction = requestedLifetime.coerceAtMost(0.96f - startFraction),
            originRadiusDp = 68f + random.nextFloat() * 12f,
            gravityDp = 12f + random.nextFloat() * 22f,
            wobbleDp = 2f + random.nextFloat() * 5f,
            wobbleDirection = direction,
            depth = 0.55f + random.nextFloat() * 0.45f,
            wave = wave
        )
    }
}


private const val FULL_MOTION_DURATION_MILLIS = 4000
private const val FALLBACK_DURATION_MILLIS = 1500

@Preview(showBackground = true)
@Composable
private fun GoalCelebrationContentPreview() {
    HydroTrackerTheme {
        GoalCelebrationContent(
            request = GoalCelebrationRequest(
                origin = Offset.Unspecified,
                amountLabel = "2.4 L / 2.4 L"
            ),
            fullMotion = true,
            onFinished = {}
        )
    }
}
