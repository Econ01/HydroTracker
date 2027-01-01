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

package com.cemcakmak.hydrotracker.presentation.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.presentation.common.shapes.SquircleShape
import com.cemcakmak.hydrotracker.data.models.ThemePreferences
import com.cemcakmak.hydrotracker.presentation.common.celebration.GoalCelebrationContent
import com.cemcakmak.hydrotracker.presentation.common.celebration.GoalCelebrationRequest
import com.cemcakmak.hydrotracker.presentation.common.ripple.LiquidRippleConfig
import com.cemcakmak.hydrotracker.presentation.common.ripple.LocalLiquidRippleController
import com.cemcakmak.hydrotracker.presentation.common.ripple.isLiquidRippleSupported
import com.cemcakmak.hydrotracker.presentation.common.ripple.liquidRipple
import com.cemcakmak.hydrotracker.presentation.common.ripple.rememberIsPowerSaveMode
import com.cemcakmak.hydrotracker.presentation.common.ripple.rememberLiquidRippleController
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme

/** Debug workbench for tuning and playing the liquid shader without enabling production triggers. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidRippleLabScreen(
    themePreferences: ThemePreferences = ThemePreferences(),
    onNavigateBack: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val isPreview = LocalInspectionMode.current
    val isSupported = isLiquidRippleSupported() && !isPreview
    val isPowerSaveMode = rememberIsPowerSaveMode()
    val appController = LocalLiquidRippleController.current
    val previewController = rememberLiquidRippleController()
    val popupController = appController ?: previewController
    val canTestApp = isSupported && !isPowerSaveMode && appController != null &&
        themePreferences.liquidRippleEnabled

    var config by remember { mutableStateOf(LiquidRippleConfig.Defaults) }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var goalPreview by remember { mutableStateOf<GoalCelebrationRequest?>(null) }
    var goalPreviewUsesFullMotion by remember { mutableStateOf(true) }
    var goalPreviewEventId by remember { mutableIntStateOf(0) }

    fun playHaptic() = haptics.performHapticFeedback(HapticFeedbackType.ContextClick)

    SettingsDetailScaffold(
        title = "Liquid Ripple Lab",
        onNavigateBack = onNavigateBack,
        themePreferences = themePreferences
    ) {
        if (!isPreview && (!isSupported || isPowerSaveMode || !themePreferences.liquidRippleEnabled)) {
            Surface(
                shape = getShapeForIndex(0, 1),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.info_filled),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = when {
                            !isSupported -> {
                                "RuntimeShader requires Android 13. You can tune values here, but playback is unavailable on this device."
                            }
                            isPowerSaveMode -> {
                                "Power save mode is on. Isolated preview is available; full-app and popup tests are paused."
                            }
                            else -> {
                                "Liquid Ripple is off in Appearance. Enable it for full-app and popup tests; isolated preview remains available."
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        SettingsSectionHeader("Playback")
        Column {
            SettingsGroupCard(index = 0, size = 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .pointerInput(config, isSupported) {
                            detectTapGestures { origin ->
                                if (isSupported) {
                                    playHaptic()
                                    previewController.play(origin = origin, config = config)
                                }
                            }
                        }
                        .liquidRipple(
                            controller = previewController,
                            config = config,
                            enabled = isSupported
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = goalPreview,
                        contentAlignment = Alignment.Center,
                        transitionSpec = {
                            fadeIn(tween(450)) togetherWith fadeOut(tween(250)) using
                                SizeTransform(clip = false)
                        },
                        label = "labGoalCelebration"
                    ) { celebration ->
                        if (celebration != null) {
                            GoalCelebrationContent(
                                request = celebration,
                                fullMotion = goalPreviewUsesFullMotion,
                                onFinished = { goalPreview = null }
                            )
                        } else {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(R.drawable.water_filled),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(58.dp)
                                )
                                Text(
                                    text = "1,250 ml",
                                    style = MaterialTheme.typography.displaySmallEmphasized
                                )
                                Text(
                                    text = "Tap this surface to choose an origin",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            SettingsGroupCard(index = 1, size = 2) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                playHaptic()
                                previewController.play(config = config)
                            },
                            enabled = isSupported,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Replay preview")
                        }
                        OutlinedButton(
                            onClick = {
                                playHaptic()
                                appController?.play(config = config)
                            },
                            enabled = canTestApp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Full app")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                playHaptic()
                                showDialog = true
                            },
                            enabled = canTestApp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dialog test")
                        }
                        OutlinedButton(
                            onClick = {
                                playHaptic()
                                showSheet = true
                            },
                            enabled = canTestApp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sheet test")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                playHaptic()
                                appController?.play(config = config)
                                goalPreviewUsesFullMotion = true
                                goalPreviewEventId += 1
                                goalPreview = GoalCelebrationRequest(
                                    eventId = goalPreviewEventId,
                                    origin = androidx.compose.ui.geometry.Offset.Unspecified,
                                    amountLabel = "2.4 L / 2.4 L"
                                )
                            },
                            enabled = canTestApp && goalPreview == null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Goal celebration")
                        }
                        OutlinedButton(
                            onClick = {
                                playHaptic()
                                goalPreviewUsesFullMotion = false
                                goalPreviewEventId += 1
                                goalPreview = GoalCelebrationRequest(
                                    eventId = goalPreviewEventId,
                                    origin = androidx.compose.ui.geometry.Offset.Unspecified,
                                    amountLabel = "2.4 L / 2.4 L"
                                )
                            },
                            enabled = appController != null && goalPreview == null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Fallback")
                        }
                    }
                    Text(
                        text = "Session-only values · lab previews are never recorded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        SettingsSectionHeader("Presets")
        val presets = remember {
            listOf(
                "Full Motion" to LiquidRippleConfig.FullMotion,
                "Low Motion" to LiquidRippleConfig.LowMotion,
                "Focused" to LiquidRippleConfig.Focused
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { [label, preset] ->
                ToggleButton(
                    checked = config == preset,
                    onCheckedChange = { selected ->
                        if (selected) {
                            playHaptic()
                            config = preset
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(label)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsSectionHeader("Wave")
            TextButton(
                onClick = {
                    playHaptic()
                    config = LiquidRippleConfig.Defaults
                }
            ) {
                Text("Reset defaults")
            }
        }

        Column {
            SettingsGroupCard(index = 0, size = 2) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RippleSlider(
                        label = "Duration",
                        value = config.durationMillis.toFloat(),
                        range = LiquidRippleConfig.MIN_DURATION_MILLIS.toFloat()..
                            LiquidRippleConfig.MAX_DURATION_MILLIS.toFloat(),
                        formatter = { "${it.toInt()} ms" },
                        onChange = { value ->
                            config = config.copy(
                                durationMillis = value.toInt(),
                                fadeDurationMillis = config.fadeDurationMillis.coerceAtMost(value.toInt())
                            )
                        }
                    )
                    RippleSlider(
                        label = "Amplitude",
                        value = config.amplitudeDp,
                        range = LiquidRippleConfig.MIN_AMPLITUDE_DP..LiquidRippleConfig.MAX_AMPLITUDE_DP,
                        formatter = { "%.1f dp".format(it) },
                        onChange = { config = config.copy(amplitudeDp = it) }
                    )
                    RippleSlider(
                        label = "Propagation speed",
                        value = config.speedDp,
                        range = LiquidRippleConfig.MIN_SPEED_DP..LiquidRippleConfig.MAX_SPEED_DP,
                        formatter = { "${it.toInt()} dp/s" },
                        onChange = { config = config.copy(speedDp = it) }
                    )
                    RippleSlider(
                        label = "Frequency",
                        value = config.frequency,
                        range = LiquidRippleConfig.MIN_FREQUENCY..LiquidRippleConfig.MAX_FREQUENCY,
                        formatter = { "%.1f".format(it) },
                        onChange = { config = config.copy(frequency = it) }
                    )
                    RippleSlider(
                        label = "Decay",
                        value = config.decay,
                        range = LiquidRippleConfig.MIN_DECAY..LiquidRippleConfig.MAX_DECAY,
                        formatter = { "%.1f".format(it) },
                        onChange = { config = config.copy(decay = it) }
                    )
                }
            }

            SettingsGroupCard(index = 1, size = 2) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Secondary wave and finish",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Secondary ripple",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = config.secondaryWaveEnabled,
                            onCheckedChange = { enabled ->
                                haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                config = config.copy(secondaryWaveEnabled = enabled)
                            }
                        )
                    }
                    RippleSlider(
                        label = "Secondary strength",
                        value = config.secondaryWaveStrength,
                        range = LiquidRippleConfig.MIN_SECONDARY_STRENGTH..
                            LiquidRippleConfig.MAX_SECONDARY_STRENGTH,
                        formatter = { "${(it * 100).toInt()}%" },
                        enabled = config.secondaryWaveEnabled,
                        onChange = { config = config.copy(secondaryWaveStrength = it) }
                    )
                    RippleSlider(
                        label = "Secondary delay",
                        value = config.secondaryWaveDelaySeconds,
                        range = LiquidRippleConfig.MIN_SECONDARY_DELAY_SECONDS..
                            LiquidRippleConfig.MAX_SECONDARY_DELAY_SECONDS,
                        formatter = { "${(it * 1000).toInt()} ms" },
                        enabled = config.secondaryWaveEnabled,
                        onChange = { config = config.copy(secondaryWaveDelaySeconds = it) }
                    )
                    RippleSlider(
                        label = "Highlight",
                        value = config.highlightStrength,
                        range = LiquidRippleConfig.MIN_HIGHLIGHT..LiquidRippleConfig.MAX_HIGHLIGHT,
                        formatter = { "%.2f".format(it) },
                        onChange = { config = config.copy(highlightStrength = it) }
                    )
                    RippleSlider(
                        label = "Wavefront width",
                        value = config.waveWidthDp,
                        range = LiquidRippleConfig.MIN_WAVE_WIDTH_DP..LiquidRippleConfig.MAX_WAVE_WIDTH_DP,
                        formatter = { if (it < 1f) "Unlimited" else "${it.toInt()} dp" },
                        onChange = { config = config.copy(waveWidthDp = it) }
                    )
                    RippleSlider(
                        label = "End fade",
                        value = config.fadeDurationMillis.toFloat(),
                        range = LiquidRippleConfig.MIN_FADE_DURATION_MILLIS.toFloat()..
                            LiquidRippleConfig.MAX_FADE_DURATION_MILLIS.toFloat(),
                        formatter = { "${it.toInt()} ms" },
                        onChange = { value ->
                            config = config.copy(
                                fadeDurationMillis = value.toInt().coerceAtMost(config.durationMillis)
                            )
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            modifier = Modifier.liquidRipple(
                controller = popupController,
                config = config,
                enabled = canTestApp
            ),
            onDismissRequest = { showDialog = false },
            title = { Text("Popup ripple") },
            text = {
                Text("Play distorts this dialog and the full app together. Android system chrome remains outside the app surface.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        playHaptic()
                        popupController.play(config = config)
                    }
                ) {
                    Text("Play ripple")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        playHaptic()
                        showDialog = false
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            modifier = Modifier.liquidRipple(
                controller = popupController,
                config = config,
                enabled = canTestApp
            ),
            shape = SquircleShape(),
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(
                    SheetValue.Hidden,
                    SheetValue.Expanded
                )
            ),
            onDismissRequest = { showSheet = false }
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Bottom-sheet ripple",
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
                Text(
                    text = "This separate window observes the same playback event as the full app.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        playHaptic()
                        popupController.play(config = config)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Play coordinated ripple")
                }
            }
        }
    }
}

@Composable
private fun RippleSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    formatter: (Float) -> String,
    enabled: Boolean = true,
    onChange: (Float) -> Unit
) {
    val sliderState = rememberSliderState(value = value, trackRange = range)
    LaunchedEffect(value) { sliderState.value = value }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = formatter(value),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            state = sliderState,
            enabled = enabled,
            onValueChange = {
                sliderState.value = it
                onChange(it)
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LiquidRippleLabScreenPreview() {
    HydroTrackerTheme {
        LiquidRippleLabScreen()
    }
}
