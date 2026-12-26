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

import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.cemcakmak.hydrotracker.BuildConfig
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.database.repository.ContainerPresetRepository
import com.cemcakmak.hydrotracker.data.database.repository.CustomBeverageRepository
import com.cemcakmak.hydrotracker.data.database.repository.WaterIntakeRepository
import com.cemcakmak.hydrotracker.data.database.repository.WaterProgress
import com.cemcakmak.hydrotracker.data.models.ActivityLevel
import com.cemcakmak.hydrotracker.data.models.AgeGroup
import com.cemcakmak.hydrotracker.data.models.DarkModePreference
import com.cemcakmak.hydrotracker.data.models.Gender
import com.cemcakmak.hydrotracker.data.models.ThemePreferences
import com.cemcakmak.hydrotracker.data.models.UserProfile
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import com.cemcakmak.hydrotracker.data.update.UpdateRepository
import com.cemcakmak.hydrotracker.health.HealthConnectManager
import com.cemcakmak.hydrotracker.health.HealthConnectSyncManager
import com.cemcakmak.hydrotracker.notifications.BatteryOptimisationManager
import com.cemcakmak.hydrotracker.notifications.HydroNotificationScheduler
import com.cemcakmak.hydrotracker.notifications.HydroNotificationService
import com.cemcakmak.hydrotracker.notifications.NotificationPermissionManager
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme
import com.cemcakmak.hydrotracker.utils.DateTimeFormatters
import com.cemcakmak.hydrotracker.utils.SmartHaptics
import com.cemcakmak.hydrotracker.utils.VolumeUnitConverter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.time.Duration.Companion.milliseconds

/**
 * Developer / debug tools
 */
@Composable
fun DeveloperOptionsScreen(
    themePreferences: ThemePreferences = ThemePreferences(),
    wasPop: Boolean = false,
    userProfile: UserProfile? = null,
    userRepository: UserRepository? = null,
    waterIntakeRepository: WaterIntakeRepository? = null,
    containerPresetRepository: ContainerPresetRepository? = null,
    customBeverageRepository: CustomBeverageRepository? = null,
    updateRepository: UpdateRepository? = null,
    onNavigateBack: () -> Unit = {},
    onNavigateToOnboarding: () -> Unit = {},
    onNavigateToHapticsTest: () -> Unit = {},
    onNavigateToHapticsLab: () -> Unit = {},
    onNavigateToAnimationMotionLab: () -> Unit = {},
    onNavigateToLiquidRippleLab: () -> Unit = {},
    onNavigateToUpdateTesting: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    val isPreview = LocalInspectionMode.current
    val shouldApplyDepth = !isPreview && wasPop && !LocalSettingsInDetailPane.current

    val blur by if (shouldApplyDepth) {
        val animatedContentScope = LocalNavAnimatedContentScope.current
        animatedContentScope.transition.animateDp(
            transitionSpec = { tween(400) },
            label = "developerOptionsEnterBlur"
        ) { state ->
            if (state == EnterExitState.PreEnter) 8.dp else 0.dp
        }
    } else {
        remember { mutableStateOf(0.dp) }
    }

    // Depth scrim that clears in sync with the blur as the page comes forward.
    val scrimAlpha by if (shouldApplyDepth) {
        val animatedContentScope = LocalNavAnimatedContentScope.current
        animatedContentScope.transition.animateFloat(
            transitionSpec = { tween(400) },
            label = "developerOptionsEnterScrim"
        ) { state ->
            if (state == EnterExitState.PreEnter) 0.4f else 0f
        }
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val scrimColor = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        Color.White
    } else {
        Color.Black
    }

    // Title of the action currently running, drives its inline spinner. Only one at a time.
    var busy by remember { mutableStateOf<String?>(null) }

    var showResetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showInjectDialog by remember { mutableStateOf(false) }
    var injectDays by remember { mutableIntStateOf(30) }
    var isInjecting by remember { mutableStateOf(false) }

    // Runs [block] off the click, toasts its returned message (or the error), and clears the spinner.
    fun runWithToast(key: String, block: suspend () -> String) {
        if (busy != null) return
        busy = key
        scope.launch {
            try {
                val message = try {
                    block()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (e: Exception) {
                    "Error: ${e.message}"
                }
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            } finally {
                busy = null
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().blur(blur)) {
            SettingsDetailScaffold(
                title = "Developer Options",
                onNavigateBack = onNavigateBack,
                themePreferences = themePreferences
            ) {
                // Device Info
                DeviceInfoSection(themePreferences = themePreferences)

                // Haptics
                DevSection("Haptics") {
                    DeveloperActionCard(
                        index = 0,
                        size = 2,
                        title = "Test Haptics Engine",
                        description = "Compare system and custom haptic feedback",
                        icon = ImageVector.vectorResource(R.drawable.mobile_vibrate_filled),
                        showChevron = true,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onNavigateToHapticsTest()
                        }
                    )
                    DeveloperActionCard(
                        index = 1,
                        size = 2,
                        title = "Haptics Primitive Lab",
                        description = "Build & test primitive compositions live",
                        icon = ImageVector.vectorResource(R.drawable.data_object_filled),
                        showChevron = true,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onNavigateToHapticsLab()
                        }
                    )
                }

                // Motion
                DevSection("Motion") {
                    DeveloperActionCard(
                        index = 0,
                        size = 2,
                        title = "Animation Motion Lab",
                        description = "Test RollingNumberText and BlurMorph animations",
                        icon = ImageVector.vectorResource(R.drawable.automation_filled),
                        showChevron = true,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onNavigateToAnimationMotionLab()
                        }
                    )
                    DeveloperActionCard(
                        index = 1,
                        size = 2,
                        title = "Liquid Ripple Lab",
                        description = "Tune and test the full-screen AGSL liquid shader",
                        icon = ImageVector.vectorResource(R.drawable.ripples_filled),
                        showChevron = true,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onNavigateToLiquidRippleLab()
                        }
                    )
                }

                // Data
                DevSection("Data") {
                    DeveloperActionCard(
                        index = 0,
                        size = 4,
                        title = "Reset Onboarding",
                        description = "Clear user data and restart onboarding",
                        icon = ImageVector.vectorResource(R.drawable.reset_exposure_filled),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            showResetDialog = true
                        }
                    )
                    DeveloperActionCard(
                        index = 1,
                        size = 4,
                        title = "Clear All Data",
                        description = "Remove all stored preferences, water data, presets and beverages",
                        icon = ImageVector.vectorResource(R.drawable.delete_fill),
                        isLoading = busy == "Clear All Data",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            showClearDialog = true
                        }
                    )
                    DeveloperActionCard(
                        index = 2,
                        size = 4,
                        title = "Inject Sample Data",
                        description = "Generate realistic intake history",
                        icon = ImageVector.vectorResource(R.drawable.data_object_filled),
                        showChevron = true,
                        isLoading = isInjecting,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            showInjectDialog = true
                        }
                    )
                    DeveloperActionCard(
                        index = 3,
                        size = 4,
                        title = "Show Entry Source Counts",
                        description = "Count LOCAL / EXTERNAL / RESTORED entries",
                        icon = ImageVector.vectorResource(R.drawable.analytics_filled),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            runWithToast("Show Entry Source Counts") {
                                val entries = waterIntakeRepository?.getAllEntriesForExport() ?: emptyList()
                                val local = entries.count { it.source == com.cemcakmak.hydrotracker.data.models.EntrySource.LOCAL }
                                val external = entries.count { it.source == com.cemcakmak.hydrotracker.data.models.EntrySource.HEALTH_CONNECT_EXTERNAL }
                                val restored = entries.count { it.source == com.cemcakmak.hydrotracker.data.models.EntrySource.HEALTH_CONNECT_RESTORED }
                                "LOCAL: $local, EXTERNAL: $external, RESTORED: $restored"
                            }
                        }
                    )
                }

                // Health Connect testing
                if (isPreview || HealthConnectManager.isVersionSupported()) {
                    DevSection("Health Connect testing") {
                        val hcActions = buildList {
                            add(
                                DevAction(
                                    title = "Test Add & Sync",
                                    description = "Add a local entry and sync it to Health Connect",
                                    icon = ImageVector.vectorResource(R.drawable.cloud_upload_filled)
                                ) {
                                    if (busy != null) return@DevAction
                                    if (userRepository == null || waterIntakeRepository == null) {
                                        Toast.makeText(context, "Test unavailable: repositories missing", Toast.LENGTH_LONG).show()
                                        return@DevAction
                                    }
                                    busy = "Test Add & Sync"
                                    scope.launch {
                                        val preset = com.cemcakmak.hydrotracker.data.models.ContainerPreset(
                                            name = "Debug Test",
                                            volume = 250.0,
                                            isDefault = false
                                        )
                                        val result = waterIntakeRepository.addWaterIntake(
                                            amount = 250.0,
                                            containerPreset = preset,
                                            note = "Health Connect Debug Test Entry"
                                        )
                                        val message = if (result.isSuccess) {
                                            "Added and synced 250 ml test entry"
                                        } else {
                                            "Test failed: ${result.exceptionOrNull()?.message}"
                                        }
                                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                        busy = null
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Test Read All",
                                    description = "Read all hydration records from the last day",
                                    icon = ImageVector.vectorResource(R.drawable.cloud_download_filled)
                                ) {
                                    runWithToast("Test Read All") {
                                        val since = Instant.now().minus(1, ChronoUnit.DAYS)
                                        val result = HealthConnectManager.readHydrationRecords(context, since)
                                        result.fold(
                                            onSuccess = { records ->
                                                "Read ${records.size} record(s) from Health Connect"
                                            },
                                            onFailure = {
                                                "Health Connect read failed: ${it.message}"
                                            }
                                        )
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Test Read External",
                                    description = "Read records from other health apps",
                                    icon = ImageVector.vectorResource(R.drawable.cloud_download_filled)
                                ) {
                                    runWithToast("Test Read External") {
                                        val since = Instant.now().minus(7, ChronoUnit.DAYS)
                                        val result = HealthConnectManager.readExternalHydrationRecords(context, since)
                                        result.fold(
                                            onSuccess = { records ->
                                                "Found ${records.size} external record(s)"
                                            },
                                            onFailure = {
                                                "External read failed: ${it.message}"
                                            }
                                        )
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Test Read HydroTracker",
                                    description = "Read HydroTracker's own records for restore",
                                    icon = ImageVector.vectorResource(R.drawable.cloud_download_filled)
                                ) {
                                    runWithToast("Test Read HydroTracker") {
                                        val since = Instant.now().minus(30, ChronoUnit.DAYS)
                                        val result = HealthConnectManager.readHydroTrackerRecords(context, since)
                                        result.fold(
                                            onSuccess = { records ->
                                                "Found ${records.size} HydroTracker record(s)"
                                            },
                                            onFailure = {
                                                "HydroTracker read failed: ${it.message}"
                                            }
                                        )
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Test Import External",
                                    description = "Import external hydration data (last 7 days)",
                                    icon = ImageVector.vectorResource(R.drawable.sync_filled)
                                ) {
                                    if (busy != null) return@DevAction
                                    if (userRepository == null || waterIntakeRepository == null) {
                                        Toast.makeText(context, "Import unavailable: repositories missing", Toast.LENGTH_LONG).show()
                                        return@DevAction
                                    }
                                    busy = "Test Import External"
                                    val since = Instant.now().minus(7, ChronoUnit.DAYS)
                                    HealthConnectSyncManager.importExternalHydrationData(context, userRepository, waterIntakeRepository, since) { imported, errors ->
                                        scope.launch {
                                            Toast.makeText(
                                                context,
                                                "Import complete: $imported imported, $errors error(s)",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            busy = null
                                        }
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Test Restore HydroTracker",
                                    description = "Restore HydroTracker history from Health Connect",
                                    icon = ImageVector.vectorResource(R.drawable.sync_filled)
                                ) {
                                    if (busy != null) return@DevAction
                                    if (userRepository == null || waterIntakeRepository == null) {
                                        Toast.makeText(context, "Restore unavailable: repositories missing", Toast.LENGTH_LONG).show()
                                        return@DevAction
                                    }
                                    busy = "Test Restore HydroTracker"
                                    val since = Instant.now().minus(30, ChronoUnit.DAYS)
                                    HealthConnectSyncManager.restoreHydroTrackerHistory(context, userRepository, waterIntakeRepository, since) { imported, skipped ->
                                        scope.launch {
                                            Toast.makeText(
                                                context,
                                                "Restore complete: $imported imported, $skipped skipped",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            busy = null
                                        }
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Trigger App Launch Sync",
                                    description = "Run the incremental external import manually",
                                    icon = ImageVector.vectorResource(R.drawable.sync_filled)
                                ) {
                                    if (busy != null) return@DevAction
                                    if (userRepository == null || waterIntakeRepository == null) {
                                        Toast.makeText(context, "Sync unavailable: repositories missing", Toast.LENGTH_LONG).show()
                                        return@DevAction
                                    }
                                    busy = "Trigger App Launch Sync"
                                    HealthConnectSyncManager.performAppLaunchSync(context, userRepository, waterIntakeRepository)
                                    scope.launch {
                                        kotlinx.coroutines.delay(1500.milliseconds)
                                        Toast.makeText(context, "App launch sync triggered", Toast.LENGTH_SHORT).show()
                                        busy = null
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Reset Last Sync Time",
                                    description = "Force the next import to start from the beginning",
                                    icon = ImageVector.vectorResource(R.drawable.restart_alt_filled)
                                ) {
                                    if (busy != null) return@DevAction
                                    if (userRepository == null) {
                                        Toast.makeText(context, "Reset unavailable: repository missing", Toast.LENGTH_LONG).show()
                                        return@DevAction
                                    }
                                    busy = "Reset Last Sync Time"
                                    scope.launch {
                                        userRepository.updateLastHealthConnectImportTime(null)
                                        Toast.makeText(context, "Last sync time reset", Toast.LENGTH_SHORT).show()
                                        busy = null
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Check Status",
                                    description = "Verify Health Connect availability and permissions",
                                    icon = ImageVector.vectorResource(R.drawable.health_and_safety_filled)
                                ) {
                                    runWithToast("Check Status") {
                                        val available = HealthConnectManager.isAvailable(context)
                                        val hasPermissions = HealthConnectManager.hasPermissions(context)
                                        val status = HealthConnectManager.getStatusMessage(context)
                                        HealthConnectManager.debugPermissions()
                                        "$status (available: $available, permissions: $hasPermissions)"
                                    }
                                }
                            )
                        }
                        DevActionList(hcActions, busy)
                    }
                }

                // Backup testing
                DevSection("Backup testing") {
                    val backupActions = listOf(
                        DevAction(
                            title = "Test Export JSON",
                            description = "Export entries to a temporary JSON file",
                            icon = ImageVector.vectorResource(R.drawable.save_fill)
                        ) {
                            runWithToast("Test Export JSON") {
                                val entries = waterIntakeRepository?.getAllEntriesForExport() ?: emptyList()
                                "${entries.size} entries ready for JSON export"
                            }
                        },
                        DevAction(
                            title = "Test Export CSV",
                            description = "Export entries to a temporary CSV file",
                            icon = ImageVector.vectorResource(R.drawable.save_fill)
                        ) {
                            runWithToast("Test Export CSV") {
                                val entries = waterIntakeRepository?.getAllEntriesForExport() ?: emptyList()
                                "${entries.size} entries ready for CSV export"
                            }
                        }
                    )
                    DevActionList(backupActions, busy)
                }

                // Notifications
                DevSection("Notifications") {
                    val notifActions = buildList {
                        add(
                            DevAction(
                                title = "Send Test Notification",
                                description = "Show a real hydration reminder",
                                icon = ImageVector.vectorResource(R.drawable.notifications_filled)
                            ) {
                                runWithToast("Send Test Notification") {
                                    val profile = userProfile ?: fallbackProfile()
                                    val progress = try {
                                        waterIntakeRepository?.getTodayProgress()?.first() ?: fallbackProgress(profile)
                                    } catch (cancellation: CancellationException) {
                                        throw cancellation
                                    } catch (_: Exception) {
                                        fallbackProgress(profile)
                                    }
                                    val quickAddPresets = try {
                                        waterIntakeRepository?.getQuickAddPresets()
                                            ?.let { listOfNotNull(it.primary, it.secondary) }
                                            ?: emptyList()
                                    } catch (cancellation: CancellationException) {
                                        throw cancellation
                                    } catch (_: Exception) {
                                        emptyList()
                                    }
                                    val nextIgnoredCount =
                                        HydroNotificationScheduler.getConsecutiveIgnoredCount(context) + 1
                                    val showPauseAction = nextIgnoredCount >=
                                        HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT
                                    HydroNotificationService(context).showTestNotification(profile, progress, quickAddPresets, showPauseAction)
                                    "Test notification sent"
                                }
                            }
                        )
                        add(
                            DevAction(
                                title = "Send Fun Notification",
                                description = "Show a daily hydration fact",
                                icon = ImageVector.vectorResource(R.drawable.notification_add_filled)
                            ) {
                                runWithToast("Send Fun Notification") {
                                    HydroNotificationService(context).showFunFact()
                                    "Fun notification sent"
                                }
                            }
                        )
                        add(
                            DevAction(
                                title = "Check Notification Permission",
                                description = "Display current permission status",
                                icon = ImageVector.vectorResource(R.drawable.security_filled)
                            ) {
                                runWithToast("Check Notification Permission") {
                                    val granted = NotificationPermissionManager.hasNotificationPermission(context)
                                    "Notification permission: ${if (granted) "GRANTED" else "DENIED"}"
                                }
                            }
                        )
                        if (userProfile != null) {
                            add(
                                DevAction(
                                    title = "Restart Notification Schedule",
                                    description = "Cancel and reschedule all notifications",
                                    icon = ImageVector.vectorResource(R.drawable.restart_alt_filled)
                                ) {
                                    runWithToast("Restart Notification Schedule") {
                                        HydroNotificationScheduler.rescheduleNotifications(context, userProfile)
                                        "Notifications rescheduled"
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Next Scheduled Notification",
                                    description = "Show when the next reminder will fire",
                                    icon = ImageVector.vectorResource(R.drawable.schedule_filled)
                                ) {
                                    runWithToast("Next Scheduled Notification") {
                                        val nextTime = HydroNotificationScheduler.getNextScheduledTime(context, userProfile)
                                        nextTime?.let { "Next notification: $it" }
                                            ?: "No notification scheduled (outside waking hours or goal achieved)"
                                    }
                                }
                            )
                        }
                        add(
                            DevAction(
                                title = "System Alarm Info",
                                description = "Check if exact alarm scheduling is available",
                                icon = ImageVector.vectorResource(R.drawable.alarm_on_filled)
                            ) {
                                runWithToast("System Alarm Info") {
                                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                                    val canSchedule = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
                                    val nextAlarm = alarmManager.nextAlarmClock
                                    buildString {
                                        append("Exact alarms: ${if (canSchedule) "allowed" else "blocked"}")
                                        append(" • API ${Build.VERSION.SDK_INT}")
                                        if (nextAlarm != null) {
                                            append(" • next system alarm ${java.util.Date(nextAlarm.triggerTime)}")
                                        } else {
                                            append(" • no system alarms")
                                        }
                                    }
                                }
                            }
                        )
                        if (userProfile != null) {
                            add(
                                DevAction(
                                    title = "Enable 1-Minute Test Interval",
                                    description = "Temporarily fire reminders every minute",
                                    icon = ImageVector.vectorResource(R.drawable.timer_filled)
                                ) {
                                    runWithToast("Enable 1-Minute Test Interval") {
                                        val testProfile = userProfile.copy(reminderInterval = 1)
                                        HydroNotificationScheduler.rescheduleNotifications(context, testProfile)
                                        "1-minute interval enabled. Remember to reset when done."
                                    }
                                }
                            )
                        }
                        if (userProfile != null) {
                            add(
                                DevAction(
                                    title = "Toggle Reminder Suspension",
                                    description = "Manually pause or resume reminders until next day",
                                    icon = ImageVector.vectorResource(R.drawable.notifications_paused_filled)
                                ) {
                                    runWithToast("Toggle Reminder Suspension") {
                                        if (HydroNotificationScheduler.isCurrentlySuspended(context)) {
                                            HydroNotificationScheduler.resumeReminders(context, userProfile)
                                            "Reminders resumed"
                                        } else {
                                            HydroNotificationScheduler.suspendRemindersUntilNextDay(context, userProfile)
                                            "Reminders suspended until next day"
                                        }
                                    }
                                }
                            )
                            add(
                                DevAction(
                                    title = "Simulate Ignored Reminders",
                                    description = "Set ignored count to 1 so the next notification is final and pauses future reminders",
                                    icon = ImageVector.vectorResource(R.drawable.notification_add_filled)
                                ) {
                                    runWithToast("Simulate Ignored Reminders") {
                                        repeat(HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT - 1) {
                                            HydroNotificationScheduler.incrementConsecutiveIgnoredCount(context)
                                        }
                                        "Ignored count set to ${HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT - 1}"
                                    }
                                }
                            )
                        }
                        add(
                            DevAction(
                                title = "Stop All Notifications",
                                description = "Cancel all scheduled notifications",
                                icon = ImageVector.vectorResource(R.drawable.notifications_paused_filled)
                            ) {
                                runWithToast("Stop All Notifications") {
                                    HydroNotificationScheduler.stopNotifications(context)
                                    "All notifications stopped"
                                }
                            }
                        )
                    }
                    DevActionList(notifActions, busy)
                }

                // Battery optimization
                DevSection("Battery optimization") {
                    val batteryActions = listOf(
                        DevAction(
                            title = "Exemption Status",
                            description = "Show whether the app is exempt from battery optimisation",
                            icon = ImageVector.vectorResource(R.drawable.info_filled)
                        ) {
                            runWithToast("Exemption Status") {
                                val exempt = BatteryOptimisationManager.isIgnoringBatteryOptimisations(context)
                                if (exempt) {
                                    "Battery optimisation: EXEMPT (app is whitelisted)"
                                } else {
                                    "Battery optimisation: ACTIVE (app is being optimised)"
                                }
                            }
                        },
                        DevAction(
                            title = "Request Exemption",
                            description = "Show the native battery optimisation dialog",
                            icon = ImageVector.vectorResource(R.drawable.battery_android_frame_alert_filled)
                        ) {
                            BatteryOptimisationManager.requestIgnoreBatteryOptimisations(context)
                        },
                        DevAction(
                            title = "Battery Optimisation Settings",
                            description = "Open the stock battery optimisation list",
                            icon = ImageVector.vectorResource(R.drawable.open_in_new_filled)
                        ) {
                            if (!BatteryOptimisationManager.openBatteryOptimisationSettings(context)) {
                                Toast.makeText(
                                    context,
                                    "Stock battery optimisation page not available on this device",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        DevAction(
                            title = "App Battery Settings",
                            description = "Open App Info",
                            icon = ImageVector.vectorResource(R.drawable.open_in_new_filled)
                        ) {
                            try {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        "package:${context.packageName}".toUri()
                                    )
                                )
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, "No settings app found to open App Info", Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                    DevActionList(batteryActions, busy)
                }

                // Update testing
                if (updateRepository != null) {
                    DevSection("Update testing") {
                        val simulatedDownloaded by updateRepository.simulatedDownloaded.collectAsState()
                        val updateActions = buildList {
                            add(
                                DevAction(
                                    title = "Open update test suite",
                                    description = "Simulate states and run local end-to-end update scenarios",
                                    icon = ImageVector.vectorResource(R.drawable.update_filled)
                                ) {
                                    onNavigateToUpdateTesting()
                                }
                            )
                            add(
                                DevAction(
                                    title = "Simulate update available",
                                    description = "Force the update status to Available for UI testing",
                                    icon = ImageVector.vectorResource(R.drawable.update_filled)
                                ) {
                                    updateRepository.simulateUpdateAvailable()
                                    Toast.makeText(context, "Simulated update available", Toast.LENGTH_SHORT).show()
                                }
                            )
                            add(
                                DevAction(
                                    title = "Reset What's New",
                                    description = "Trigger the What's New bottom sheet on next launch",
                                    icon = ImageVector.vectorResource(R.drawable.reset_exposure_filled)
                                ) {
                                    updateRepository.resetWhatsNew()
                                    Toast.makeText(context, "What's New reset — sheet will appear", Toast.LENGTH_SHORT).show()
                                }
                            )
                            if (BuildConfig.HAS_PLAY_STORE) {
                                add(
                                    DevAction(
                                        title = if (simulatedDownloaded) "Simulate downloaded: ON" else "Simulate downloaded: OFF",
                                        description = "Toggle the \"Restart to install\" button state",
                                        icon = ImageVector.vectorResource(R.drawable.cloud_download_filled)
                                    ) {
                                        updateRepository.setSimulatedDownloaded(!simulatedDownloaded)
                                    }
                                )
                            }
                        }
                        DevActionList(updateActions, busy)
                    }
                }

                // Status
                DevSection("Status") {
                    val onboardingCompleted = userProfile?.isOnboardingCompleted == true
                    StatusInfoCard(
                        index = 0,
                        size = if (userProfile != null) 2 else 1,
                        title = "App state",
                        lines = listOf(
                            "Onboarding completed" to onboardingCompleted.toString(),
                            "User profile exists" to (userProfile != null).toString(),
                            "Daily goal" to (userProfile?.let {
                                VolumeUnitConverter.format(context, it.dailyWaterGoal, it.volumeUnit)
                            } ?: "—")
                        )
                    )
                    if (userProfile != null) {
                        val permission = if (isPreview) "—" else
                            if (NotificationPermissionManager.hasNotificationPermission(context)) "Granted" else "Denied"
                        val shouldEnable = if (isPreview) "—" else
                            HydroNotificationScheduler.shouldEnableNotifications(context, userProfile).toString()
                        StatusInfoCard(
                            index = 1,
                            size = 2,
                            title = "Notification state",
                            lines = listOf(
                                "Permission" to permission,
                                "Should enable" to shouldEnable,
                                "Reminder interval" to "${userProfile.reminderInterval} min",
                                "Reminder style" to userProfile.reminderStyle.getDisplayName(),
                                "Active hours" to "${DateTimeFormatters.formatTimeString(context, userProfile.wakeUpTime, themePreferences.timeFormat)} – ${DateTimeFormatters.formatTimeString(context, userProfile.sleepTime, themePreferences.timeFormat)}"
                            )
                        )
                    }
                }
            }
        }

        if (scrimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.3f)
                    .background(scrimColor.copy(alpha = scrimAlpha))
            )
        }
    }

    // Dialogs
    if (showResetDialog) {
        ConfirmActionDialog(
            title = "Reset onboarding?",
            message = "This clears your profile and preferences, then restarts the onboarding flow.",
            confirmLabel = "Reset",
            onConfirm = {
                showResetDialog = false
                scope.launch {
                    userRepository?.resetOnboarding()
                    onNavigateToOnboarding()
                }
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showClearDialog) {
        ConfirmActionDialog(
            title = "Clear all data?",
            message = "This permanently removes all stored preferences, water intake data, container presets and custom beverages. This cannot be undone.",
            confirmLabel = "Clear",
            onConfirm = {
                showClearDialog = false
                runWithToast("Clear All Data") {
                    userRepository?.clearUserProfile()
                    waterIntakeRepository?.clearAllData()
                    containerPresetRepository?.resetToDefaults()
                    customBeverageRepository?.deleteAll()
                    "All data cleared"
                }
            },
            onDismiss = { showClearDialog = false }
        )
    }

    if (showInjectDialog) {
        InjectSampleDataDialog(
            selectedDays = injectDays,
            onDaysChange = { injectDays = it },
            isInjecting = isInjecting,
            onConfirm = {
                if (waterIntakeRepository == null) {
                    Toast.makeText(context, "Injection unavailable: repository missing", Toast.LENGTH_LONG).show()
                    showInjectDialog = false
                } else {
                    isInjecting = true
                    scope.launch {
                        val result = try {
                            waterIntakeRepository.injectDebugData(injectDays)
                        } catch (e: Exception) {
                            Result.failure(e)
                        }
                        isInjecting = false
                        showInjectDialog = false
                        val message = if (result.isSuccess) {
                            "Injected $injectDays days of sample data"
                        } else {
                            "Error: ${result.exceptionOrNull()?.message}"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                }
            },
            onDismiss = { showInjectDialog = false }
        )
    }
}

@Composable
private fun DeviceInfoSection(
    themePreferences: ThemePreferences
) {
    val isDark = when (themePreferences.darkMode) {
        DarkModePreference.DARK -> true
        DarkModePreference.LIGHT -> false
        DarkModePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val border = if (themePreferences.usePureBlack && isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    } else {
        null
    }

    val context = LocalContext.current

    // Which tier SmartHaptics will actually route to on this device — straight from the engine,
    // so the readout always matches real behaviour. Uses a representative token (Confirm).
    val resolvedTier = remember { SmartHaptics.resolveTierLabel(context) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        shape = RoundedCornerShape(size = 30.dp),
        tonalElevation = 2.dp,
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoRow("Brand", Build.BRAND)
            HorizontalDivider()
            InfoRow("Model", Build.MODEL)
            HorizontalDivider()
            InfoRow("Device", Build.DEVICE)
            HorizontalDivider()
            InfoRow("Manufacturer", Build.MANUFACTURER)
            HorizontalDivider()
            InfoRow("API Level", Build.VERSION.SDK_INT.toString())
            HorizontalDivider()
            InfoRow("Android Version", Build.VERSION.RELEASE)
            HorizontalDivider()
            InfoRow("Haptics Tier", resolvedTier)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmallEmphasized,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun DevSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSectionHeader(title)
        Column(content = content)
    }
}

private class DevAction(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val showChevron: Boolean = false,
    val onClick: () -> Unit
)

@Composable
private fun DevActionList(actions: List<DevAction>, busy: String?) {
    actions.forEachIndexed { index, action ->
        DeveloperActionCard(
            index = index,
            size = actions.size,
            title = action.title,
            description = action.description,
            icon = action.icon,
            showChevron = action.showChevron,
            isLoading = busy == action.title,
            onClick = action.onClick
        )
    }
}

@Composable
private fun DeveloperActionCard(
    index: Int,
    size: Int,
    title: String,
    description: String,
    icon: ImageVector,
    isLoading: Boolean = false,
    showChevron: Boolean = false,
    onClick: () -> Unit
) {
    SettingsGroupCard(index = index, size = size, onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatusInfoCard(
    index: Int,
    size: Int,
    title: String,
    lines: List<Pair<String, String>>
) {
    SettingsGroupCard(index = index, size = size) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            lines.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onConfirm()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onDismiss()
                }
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun InjectSampleDataDialog(
    selectedDays: Int,
    onDaysChange: (Int) -> Unit,
    isInjecting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = { if (!isInjecting) onDismiss() },
        title = { Text("Inject sample data") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Generate realistic water intake history. Choose a range:")
                val options = listOf(30 to "Last 30 days", 90 to "Last 90 days")
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEachIndexed { index, (value, label) ->
                        SelectableOptionCard(
                            index = index,
                            size = options.size,
                            selected = selectedDays == value,
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            tonalElevation = 0.dp,
                            onClick = {
                                if (!isInjecting) {
                                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                    onDaysChange(value)
                                }
                            }
                        ) { contentColor ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = contentColor
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onConfirm()
                },
                enabled = !isInjecting
            ) {
                if (isInjecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Inject")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (!isInjecting) {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onDismiss()
                    }
                },
                enabled = !isInjecting
            ) {
                Text("Cancel")
            }
        }
    )
}

private fun fallbackProfile(): UserProfile = UserProfile(
    name = "Test User",
    gender = Gender.MALE,
    ageGroup = AgeGroup.ADULT_31_50,
    activityLevel = ActivityLevel.MODERATE,
    wakeUpTime = "07:00",
    sleepTime = "23:00",
    dailyWaterGoal = 2700.0,
    reminderInterval = 120,
    isOnboardingCompleted = true
)

private fun fallbackProgress(profile: UserProfile): WaterProgress = WaterProgress(
    currentIntake = 1134.0,
    dailyGoal = profile.dailyWaterGoal,
    progress = 0.42f,
    isGoalAchieved = false,
    remainingAmount = (profile.dailyWaterGoal - 1134.0).coerceAtLeast(0.0)
)

@Preview(showBackground = true)
@Composable
fun DeveloperOptionsScreenPreview() {
    val sampleProfile = UserProfile(
        name = "Preview",
        gender = Gender.MALE,
        ageGroup = AgeGroup.ADULT_31_50,
        activityLevel = ActivityLevel.MODERATE,
        wakeUpTime = "07:00",
        sleepTime = "23:00",
        dailyWaterGoal = 2500.0,
        reminderInterval = 60,
        isOnboardingCompleted = true,
        healthConnectSyncEnabled = true
    )
    HydroTrackerTheme {
        DeveloperOptionsScreen(userProfile = sampleProfile)
    }
}
