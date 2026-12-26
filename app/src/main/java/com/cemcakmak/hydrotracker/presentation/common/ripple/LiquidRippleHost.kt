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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** Whether the platform exposes the RuntimeShader APIs required by the liquid effect. */
fun isLiquidRippleSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * Host one full liquid-ripple surface and expose its controller to descendants.
 *
 * The production host follows power-save mode. Compose's animation duration scale is also honoured
 * by the underlying Animatable, including when system animations are disabled.
 */
@Composable
fun LiquidRippleHost(
    controller: LiquidRippleController,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    config: LiquidRippleConfig = LiquidRippleConfig.Defaults,
    isPowerSaveMode: Boolean = rememberIsPowerSaveMode(),
    content: @Composable () -> Unit
) {
    val isEffectEnabled = enabled && isLiquidRippleSupported() && !isPowerSaveMode

    CompositionLocalProvider(LocalLiquidRippleController provides controller) {
        Box(
            modifier = modifier.liquidRipple(
                controller = controller,
                config = config,
                enabled = isEffectEnabled
            ),
            content = { content() }
        )
    }
}

/** Observe Android's power-save state, including changes while the app remains composed. */
@Composable
fun rememberIsPowerSaveMode(): Boolean {
    val context = LocalContext.current.applicationContext
    val powerManager = remember(context) { context.getSystemService(PowerManager::class.java) }
    var isPowerSaveMode by remember(context) { mutableStateOf(powerManager.isPowerSaveMode) }

    DisposableEffect(context, powerManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
                    isPowerSaveMode = powerManager.isPowerSaveMode
                }
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { context.unregisterReceiver(receiver) }
    }

    return isPowerSaveMode
}
