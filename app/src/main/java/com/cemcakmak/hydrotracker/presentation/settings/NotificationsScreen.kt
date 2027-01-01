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

import android.app.Activity
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.presentation.common.shapes.SquircleShape
import com.cemcakmak.hydrotracker.data.models.ActivityLevel
import com.cemcakmak.hydrotracker.data.models.AgeGroup
import com.cemcakmak.hydrotracker.data.models.DarkModePreference
import com.cemcakmak.hydrotracker.data.models.Gender
import com.cemcakmak.hydrotracker.data.models.ReminderStyle
import com.cemcakmak.hydrotracker.data.models.ThemePreferences
import com.cemcakmak.hydrotracker.data.models.UserProfile
import com.cemcakmak.hydrotracker.data.update.UpdateRepository
import com.cemcakmak.hydrotracker.notifications.BatteryOptimisationManager
import com.cemcakmak.hydrotracker.notifications.HydroNotificationScheduler
import com.cemcakmak.hydrotracker.notifications.NotificationContentProvider
import com.cemcakmak.hydrotracker.notifications.NotificationPermissionManager
import com.cemcakmak.hydrotracker.presentation.common.BlurMorph
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme
import com.cemcakmak.hydrotracker.ui.theme.extendedColorScheme
import com.cemcakmak.hydrotracker.utils.DateTimeFormatters
import com.cemcakmak.hydrotracker.utils.WaterCalculator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

private const val URL_DO_NOT_KILL_MY_APP = "https://dontkillmyapp.com"

@Composable
fun NotificationsScreen(
    wasPop: Boolean = false,
    onNavigateToReminderInterval: () -> Unit = {},
    themePreferences: ThemePreferences = ThemePreferences(),
    userProfile: UserProfile? = null,
    onNavigateBack: () -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {},
    onUserProfileUpdate: (UserProfile) -> Unit = {},
    updateRepository: UpdateRepository? = null
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val coroutineScope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    
    val isPreview = LocalInspectionMode.current
    val shouldApplyDepth = !isPreview && wasPop && !LocalSettingsInDetailPane.current

    val blur by if (shouldApplyDepth) {
        val animatedContentScope = LocalNavAnimatedContentScope.current
        animatedContentScope.transition.animateDp(
            transitionSpec = { tween(400) },
            label = "notificationsEnterBlur"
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
            label = "notificationsEnterBlur"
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

        // Permission state
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var hasNotificationPermission by remember {
        mutableStateOf(isPreview || NotificationPermissionManager.hasNotificationPermission(context))
    }
    var hasExactAlarmPermission by remember {
        mutableStateOf(isPreview || NotificationPermissionManager.hasExactAlarmPermission(context))
    }
    var isBatteryExempt by remember {
        mutableStateOf(isPreview || BatteryOptimisationManager.isIgnoringBatteryOptimisations(context))
    }

    // Hard permissions only — battery exemption is a recommendation and must
    // not block enabling reminders (see the reminders toggle below)
    val allPermissionsGranted = hasNotificationPermission && hasExactAlarmPermission

    val liveUpdatesSupported = updateRepository?.liveUpdatesSupported == true
    val liveUpdatesEnabled = updateRepository?.liveUpdatesEnabled?.collectAsState()?.value ?: true
    val liveUpdatesSystemAllowed = updateRepository?.liveUpdatesSystemAllowed?.collectAsState()?.value ?: false

    // Show reminders as active only when the user opted in and Android allows notifications.
    val isRemindersEnabled = userProfile?.notificationsEnabled == true && hasNotificationPermission

    // Time picker sheet state
    var showWakeUpPicker by remember { mutableStateOf(false) }
    var showSleepPicker by remember { mutableStateOf(false) }

    // Refresh permissions when returning from system settings
    DisposableEffect(Unit) {
        if (isPreview) return@DisposableEffect onDispose { }
        val activity = context as? ComponentActivity
        val listener = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                if (activity == context) refreshTrigger++
            }
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        }
        activity?.application?.registerActivityLifecycleCallbacks(listener)
        onDispose { activity?.application?.unregisterActivityLifecycleCallbacks(listener) }
    }

    LaunchedEffect(refreshTrigger, userProfile) {
        if (!isPreview) {
            hasNotificationPermission = NotificationPermissionManager.hasNotificationPermission(context)
            hasExactAlarmPermission = NotificationPermissionManager.hasExactAlarmPermission(context)
            isBatteryExempt = BatteryOptimisationManager.isIgnoringBatteryOptimisations(context)
            updateRepository?.refreshLiveUpdatesSystemAllowed()
        }
    }

    var isSuspended by remember { mutableStateOf(false) }

    LaunchedEffect(isPreview) {
        if (!isPreview) {
            HydroNotificationScheduler.getSuspensionState(context).collectLatest { suspended ->
                isSuspended = suspended
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().blur(blur)) {
            SettingsDetailScaffold(
                title = stringResource(R.string.screen_notifications_title),
                onNavigateBack = onNavigateBack,
                themePreferences = themePreferences
            ) {
                // Notification preview
                if (userProfile != null) {
                    NotificationPreviewCard(
                        currentStyle = userProfile.reminderStyle,
                        themePreferences = themePreferences,
                        funFactsEnabled = userProfile.funFactsEnabled
                    )
                }

                // Permission status banner
                if (!allPermissionsGranted || !isBatteryExempt ||
                    (liveUpdatesSupported && !liveUpdatesSystemAllowed)
                ) {
                    PermissionStatusBanner(
                        hasNotificationPermission = hasNotificationPermission,
                        hasExactAlarmPermission = hasExactAlarmPermission,
                        isBatteryExempt = isBatteryExempt,
                        liveUpdatesSupported = liveUpdatesSupported,
                        liveUpdatesSystemAllowed = liveUpdatesSystemAllowed,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onRequestExactAlarmPermission = {
                            NotificationPermissionManager.requestExactAlarmPermission(context)
                        },
                        onRequestBatteryOptimisation = {
                            BatteryOptimisationManager.requestIgnoreBatteryOptimisations(context)
                        },
                        onOpenLiveUpdatesSettings = {
                            if (updateRepository?.openLiveUpdatesSettings() != true) {
                                Toast.makeText(
                                    context,
                                    resources.getString(R.string.toast_no_app_to_open_link),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }

                if (liveUpdatesSupported) {
                    LiveUpdatesSettingsSection(
                        enabledPreference = liveUpdatesEnabled,
                        systemAllowed = liveUpdatesSystemAllowed,
                        onToggle = { enabled -> updateRepository.setLiveUpdatesEnabled(enabled) }
                    )
                }

                // Reminders toggle
                if (userProfile != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsSectionHeader(stringResource(R.string.notif_reminders_header))

                        Column {
                            SettingsGroupCard(index = 0, size = 3) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Crossfade(
                                        targetState = isRemindersEnabled,
                                        animationSpec = tween(400),
                                        label = "reminderIcon"
                                    ) { enabled ->
                                        Icon(
                                            imageVector = if (enabled) {
                                                ImageVector.vectorResource(R.drawable.notifications_filled)
                                            } else {
                                                ImageVector.vectorResource(R.drawable.notifications)
                                            },
                                            contentDescription = null,
                                            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.notif_hydration_reminders),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isRemindersEnabled) stringResource(R.string.notif_reminders_active) else stringResource(R.string.notif_reminders_paused),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = isRemindersEnabled,
                                        onCheckedChange = label@{ enabled ->
                                            val hapticType = if (enabled) {
                                                HapticFeedbackType.ToggleOn
                                            } else {
                                                HapticFeedbackType.ToggleOff
                                            }
                                            haptics.performHapticFeedback(hapticType)
                                            if (enabled && !isPreview && !allPermissionsGranted) {
                                                // Request the missing permissions first; the toggle
                                                // stays off until they have been granted
                                                if (!hasNotificationPermission) {
                                                    onRequestNotificationPermission()
                                                }
                                                if (!hasExactAlarmPermission) {
                                                    NotificationPermissionManager.requestExactAlarmPermission(context)
                                                }
                                                return@label
                                            }
                                            val updated = userProfile.copy(notificationsEnabled = enabled)
                                            onUserProfileUpdate(updated)
                                            if (!isPreview) {
                                                coroutineScope.launch {
                                                    if (enabled) {
                                                        HydroNotificationScheduler.startNotifications(context, updated)
                                                    } else {
                                                        HydroNotificationScheduler.stopNotifications(context)
                                                    }
                                                }
                                            }
                                        },
                                        thumbContent = if (isRemindersEnabled) {
                                            {
                                                Icon(
                                                    imageVector = ImageVector.vectorResource(R.drawable.check_filled),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(SwitchDefaults.IconSize)
                                                )
                                            }
                                        } else null
                                    )
                                }
                            }

                            SettingsGroupCard(index = 1, size = 3) {
                                val isPauseEnabled = userProfile.autoPauseRemindersEnabled
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Crossfade(
                                        targetState = isPauseEnabled,
                                        animationSpec = tween(400),
                                        label = "reminderIcon"
                                    ) { enabled ->
                                        Icon(
                                            imageVector = if (enabled) {
                                                ImageVector.vectorResource(R.drawable.notifications_paused_filled)
                                            } else {
                                                ImageVector.vectorResource(R.drawable.notifications_paused)
                                            },
                                            contentDescription = null,
                                            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.notif_auto_pause),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.notif_auto_pause_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = isPauseEnabled,
                                        onCheckedChange = { enabled ->
                                            val hapticType = if (enabled) {
                                                HapticFeedbackType.ToggleOn
                                            } else {
                                                HapticFeedbackType.ToggleOff
                                            }
                                            haptics.performHapticFeedback(hapticType)
                                            val updated = userProfile.copy(autoPauseRemindersEnabled = enabled)
                                            onUserProfileUpdate(updated)
                                        },
                                        thumbContent = if (isPauseEnabled) {
                                            {
                                                Icon(
                                                    imageVector = ImageVector.vectorResource(R.drawable.check_filled),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(SwitchDefaults.IconSize)
                                                )
                                            }
                                        } else null
                                    )
                                }
                            }

                            SettingsGroupCard(index = 2, size = 3) {
                                val isEnabled = userProfile.funFactsEnabled
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Crossfade(
                                        targetState = isEnabled,
                                        animationSpec = tween(400),
                                        label = "funFactIcon"
                                    ) { enabled ->
                                        Icon(
                                            imageVector = if (enabled) {
                                                ImageVector.vectorResource(R.drawable.notification_add_filled)
                                            } else {
                                                ImageVector.vectorResource(R.drawable.notification_add)
                                            },
                                            contentDescription = null,
                                            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.notif_fun_facts),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isEnabled) stringResource(R.string.notif_fun_facts_active) else stringResource(R.string.notif_fun_facts_paused),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = isEnabled,
                                        onCheckedChange = label@{ enabled ->
                                            val hapticType = if (enabled) {
                                                HapticFeedbackType.ToggleOn
                                            } else {
                                                HapticFeedbackType.ToggleOff
                                            }
                                            haptics.performHapticFeedback(hapticType)
                                            if (enabled && !isPreview && !hasNotificationPermission) {
                                                // Request the permission first; the toggle stays
                                                // off until it has been granted
                                                onRequestNotificationPermission()
                                                return@label
                                            }
                                            val updated = userProfile.copy(funFactsEnabled = enabled)
                                            onUserProfileUpdate(updated)
                                            if (!isPreview) {
                                                coroutineScope.launch {
                                                    if (enabled) {
                                                        HydroNotificationScheduler.scheduleFunFact(context, updated)
                                                    } else {
                                                        HydroNotificationScheduler.cancelFunFacts(context)
                                                    }
                                                }
                                            }
                                        },
                                        thumbContent = if (isEnabled) {
                                            {
                                                Icon(
                                                    imageVector = ImageVector.vectorResource(R.drawable.check_filled),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(SwitchDefaults.IconSize)
                                                )
                                            }
                                        } else null
                                    )
                                }
                            }
                        }
                    }

                    // Reminder style
                    ReminderStyleSection(
                        currentStyle = userProfile.reminderStyle,
                        onStyleChange = { newStyle ->
                            haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                            val updated = userProfile.copy(reminderStyle = newStyle)
                            onUserProfileUpdate(updated)
                            if (isRemindersEnabled && !isPreview) {
                                HydroNotificationScheduler.rescheduleNotifications(context, updated)
                            }
                        }
                    )

                    // Active hours
                    ActiveHoursSection(
                        wakeUpTime = userProfile.wakeUpTime,
                        sleepTime = userProfile.sleepTime,
                        themePreferences = themePreferences,
                        onWakeUpClick = { showWakeUpPicker = true },
                        onSleepClick = { showSleepPicker = true }
                    )

                    val nextTime = remember(userProfile, isRemindersEnabled, isSuspended, themePreferences) {
                        when {
                            !isRemindersEnabled -> null
                            isPreview -> "Preview mode"
                            else -> HydroNotificationScheduler.getNextScheduledTime(
                                context,
                                userProfile,
                                themePreferences.timeFormat,
                                themePreferences.dateFormat
                            )
                        }
                    }

                    ScheduleSection(
                        intervalMinutes = userProfile.reminderInterval,
                        nextTime = nextTime,
                        isSuspended = isSuspended,
                        onToggleSuspended = {
                            coroutineScope.launch {
                                if (isSuspended) {
                                    HydroNotificationScheduler.resumeReminders(context, userProfile)
                                } else {
                                    HydroNotificationScheduler.suspendRemindersUntilNextDay(context, userProfile)
                                }
                            }
                        },
                        onConfigureClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onNavigateToReminderInterval()
                        }
                    )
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


    // Time pickers
    if (showWakeUpPicker && userProfile != null) {
        TimePickerBottomSheet(
            title = stringResource(R.string.notif_wake_up_time),
            initialTime = userProfile.wakeUpTime,
            onConfirm = { newTime ->
                if (newTime != userProfile.wakeUpTime) {
                    val newInterval = WaterCalculator.calculateReminderInterval(
                        wakeUpTime = newTime,
                        sleepTime = userProfile.sleepTime,
                        dailyGoal = userProfile.dailyWaterGoal,
                        reminderIntervalMode = userProfile.reminderIntervalMode,
                        customReminderInterval = userProfile.customReminderInterval
                    )
                    val updated = userProfile.copy(
                        wakeUpTime = newTime,
                        reminderInterval = newInterval
                    )
                    onUserProfileUpdate(updated)
                    if (!isPreview) {
                        if (isRemindersEnabled) {
                            HydroNotificationScheduler.rescheduleNotifications(context, updated)
                        }
                        if (updated.funFactsEnabled) {
                            HydroNotificationScheduler.scheduleFunFact(context, updated)
                        }
                    }
                }
                showWakeUpPicker = false
            },
            onDismiss = { showWakeUpPicker = false }
        )
    }

    if (showSleepPicker && userProfile != null) {
        TimePickerBottomSheet(
            title = stringResource(R.string.notif_sleep_time),
            initialTime = userProfile.sleepTime,
            onConfirm = { newTime ->
                if (newTime != userProfile.sleepTime) {
                    val newInterval = WaterCalculator.calculateReminderInterval(
                        wakeUpTime = userProfile.wakeUpTime,
                        sleepTime = newTime,
                        dailyGoal = userProfile.dailyWaterGoal,
                        reminderIntervalMode = userProfile.reminderIntervalMode,
                        customReminderInterval = userProfile.customReminderInterval
                    )
                    val updated = userProfile.copy(
                        sleepTime = newTime,
                        reminderInterval = newInterval
                    )
                    onUserProfileUpdate(updated)
                    if (!isPreview) {
                        if (isRemindersEnabled) {
                            HydroNotificationScheduler.rescheduleNotifications(context, updated)
                        }
                        if (updated.funFactsEnabled) {
                            HydroNotificationScheduler.scheduleFunFact(context, updated)
                        }
                    }
                }
                showSleepPicker = false
            },
            onDismiss = { showSleepPicker = false }
        )
    }
}

@Composable
private fun NotificationPreviewCard(
    currentStyle: ReminderStyle,
    themePreferences: ThemePreferences,
    funFactsEnabled: Boolean
) {
    val context = LocalContext.current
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
            BlurMorph(targetState = currentStyle) { style, blurModifier ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(blurModifier)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Style name
                    Text(
                        text = stringResource(style.labelResId),
                        style = MaterialTheme.typography.headlineSmall
                    )

                    // Style description
                    Text(
                        text = when (style) {
                            ReminderStyle.GENTLE -> stringResource(R.string.notif_style_gentle_desc)
                            ReminderStyle.MOTIVATING -> stringResource(R.string.notif_style_motivating_desc)
                            ReminderStyle.MINIMAL -> stringResource(R.string.notif_style_minimal_desc)
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))

                Text(
                    text = stringResource(R.string.notif_sample_notification),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            BlurMorph(targetState = currentStyle) { style, blurModifier ->
                val preview = remember(style) {
                    NotificationContentProvider.getNotificationPreview(context, style)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(blurModifier)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = preview.title,
                        style = MaterialTheme.typography.titleSmallEmphasized
                    )
                    Text(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        text = preview.message,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }


            val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()
            val effectsSpec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()

            AnimatedContent(
                targetState = funFactsEnabled,
                transitionSpec = {
                    val enter = slideInVertically(animationSpec = spatialSpec) { -it } +
                            scaleIn(animationSpec = effectsSpec) +
                            fadeIn(animationSpec = effectsSpec)
                    val exit = slideOutVertically(animationSpec = spatialSpec) { -it } +
                            scaleOut(animationSpec = effectsSpec) +
                            fadeOut(animationSpec = effectsSpec)
                    enter togetherWith exit using SizeTransform(clip = false) { _, _ ->
                        spring()
                    }
                },
                label = "funFactVisibility"
            ) { enabled ->
                if (enabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f))

                            Text(
                                text = stringResource(R.string.notif_fun_fact),
                                modifier = Modifier.padding(horizontal = 16.dp),
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )

                            HorizontalDivider(modifier = Modifier.weight(1f))
                        }

                        BlurMorph(targetState = currentStyle) { _, blurModifier ->
                            val funFact = remember {
                                NotificationContentProvider.getFunFactContent(context).message
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(blurModifier)
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = funFact,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun LiveUpdatesSettingsSection(
    enabledPreference: Boolean,
    systemAllowed: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSectionHeader(stringResource(R.string.updates_live_updates_title))
        SettingsGroupCard(index = 0, size = 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Crossfade(
                    targetState = enabledPreference && systemAllowed,
                    animationSpec = tween(400),
                    label = "reminderIcon"
                ) { enabled ->
                    Icon(
                        imageVector = if (enabled) {
                            ImageVector.vectorResource(R.drawable.view_stream_filled)
                        } else {
                            ImageVector.vectorResource(R.drawable.view_stream)
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.updates_live_updates_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.updates_live_updates_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabledPreference && systemAllowed,
                    onCheckedChange = { enabled ->
                        haptics.performHapticFeedback(
                            if (enabled) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
                        )
                        onToggle(enabled)
                    },
                    enabled = systemAllowed,
                    thumbContent = if (enabledPreference && systemAllowed) {
                        {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.check_filled),
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize)
                            )
                        }
                    } else null
                )
            }
        }
    }
}

private enum class MissingPermission { NOTIFICATION, EXACT_ALARM, BATTERY_OPTIMISATION, LIVE_UPDATES }

@Composable
private fun PermissionStatusBanner(
    hasNotificationPermission: Boolean,
    hasExactAlarmPermission: Boolean,
    isBatteryExempt: Boolean,
    liveUpdatesSupported: Boolean,
    liveUpdatesSystemAllowed: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onRequestBatteryOptimisation: () -> Unit,
    onOpenLiveUpdatesSettings: () -> Unit
) {
    // Collected in display order so the group shapes adapt to 1–3 cards
    val missing = buildList {
        if (!hasNotificationPermission) add(MissingPermission.NOTIFICATION)
        if (!hasExactAlarmPermission) add(MissingPermission.EXACT_ALARM)
        if (!isBatteryExempt) add(MissingPermission.BATTERY_OPTIMISATION)
        if (liveUpdatesSupported && !liveUpdatesSystemAllowed) add(MissingPermission.LIVE_UPDATES)
    }

    Column(
        modifier = Modifier.padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSectionHeader(stringResource(R.string.notif_permissions_header))
        Column {
            missing.forEachIndexed { index, permission ->
                SettingsGroupCard(index = index, size = missing.size) {
                    when (permission) {
                        MissingPermission.NOTIFICATION -> MissingPermissionRow(
                            icon = ImageVector.vectorResource(R.drawable.notifications_filled),
                            tint = MaterialTheme.colorScheme.error,
                            title = stringResource(R.string.notif_permission_title),
                            description = stringResource(R.string.notif_permission_desc),
                            onAction = onRequestNotificationPermission
                        )
                        MissingPermission.EXACT_ALARM -> MissingPermissionRow(
                            icon = ImageVector.vectorResource(R.drawable.schedule_filled),
                            tint = MaterialTheme.colorScheme.error,
                            title = stringResource(R.string.notif_exact_alarm_title),
                            description = stringResource(R.string.notif_exact_alarm_desc),
                            onAction = onRequestExactAlarmPermission
                        )
                        MissingPermission.BATTERY_OPTIMISATION -> MissingPermissionRow(
                            icon = ImageVector.vectorResource(R.drawable.battery_android_frame_alert_filled),
                            tint = MaterialTheme.extendedColorScheme.warning,
                            title = stringResource(R.string.notif_battery_optimisation_title),
                            description = stringResource(R.string.notif_battery_optimisation_desc),
                            onAction = onRequestBatteryOptimisation
                        )
                        MissingPermission.LIVE_UPDATES -> MissingPermissionRow(
                            icon = ImageVector.vectorResource(R.drawable.view_stream_filled),
                            tint = MaterialTheme.extendedColorScheme.warning,
                            title = stringResource(R.string.updates_live_updates_title),
                            description = stringResource(R.string.updates_live_updates_disabled_desc),
                            onAction = onOpenLiveUpdatesSettings
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissingPermissionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    description: String,
    onAction: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                onAction()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = tint
            )
        ) {
            Text(stringResource(R.string.action_allow))
        }
    }
}

private fun openUrl(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, URL_DO_NOT_KILL_MY_APP.toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, context.getString(R.string.toast_no_app_to_open_link), Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun ReminderStyleSection(
    currentStyle: ReminderStyle,
    onStyleChange: (ReminderStyle) -> Unit
) {
    val haptics = LocalHapticFeedback.current

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSectionHeader(stringResource(R.string.notif_reminder_style_header))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReminderStyle.entries.forEach { style ->
                val isSelected = currentStyle == style

                ToggleButton(
                    checked = isSelected,
                    onCheckedChange = {
                        onStyleChange(style)
                        haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Crossfade(
                            targetState = isSelected,
                            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                            label = "darkModeToggleIcon_${style.name}"
                        ) { selected ->
                            Icon(
                                imageVector = when (style) {
                                    ReminderStyle.GENTLE -> if (selected) ImageVector.vectorResource(R.drawable.spa_filled) else ImageVector.vectorResource(R.drawable.spa)
                                    ReminderStyle.MOTIVATING -> if (selected) ImageVector.vectorResource(R.drawable.bolt_filled) else ImageVector.vectorResource(R.drawable.bolt)
                                    ReminderStyle.MINIMAL -> if (selected) ImageVector.vectorResource(R.drawable.abc_filled) else ImageVector.vectorResource(R.drawable.abc)
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = when (style) {
                                ReminderStyle.GENTLE -> stringResource(R.string.notif_style_gentle_short)
                                ReminderStyle.MOTIVATING -> stringResource(R.string.notif_style_motivating_short)
                                ReminderStyle.MINIMAL -> stringResource(R.string.notif_style_minimal_short)
                            },
                            style = if (isSelected) {
                                MaterialTheme.typography.labelLargeEmphasized
                            } else {
                                MaterialTheme.typography.labelLarge
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveHoursSection(
    wakeUpTime: String,
    sleepTime: String,
    themePreferences: ThemePreferences,
    onWakeUpClick: () -> Unit,
    onSleepClick: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSectionHeader(stringResource(R.string.notif_active_hours_header))
        Column {
            SettingsGroupCard(
                index = 0,
                size = 2,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onWakeUpClick()
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.sunny_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.notif_wake_up),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = DateTimeFormatters.formatTimeString(context, wakeUpTime, themePreferences.timeFormat),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SettingsGroupCard(
                index = 1,
                size = 2,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onSleepClick()
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.bedtime_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.notif_sleep),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = DateTimeFormatters.formatTimeString(context, sleepTime, themePreferences.timeFormat),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleSection(
    intervalMinutes: Int,
    nextTime: String?,
    isSuspended: Boolean,
    onToggleSuspended: () -> Unit,
    onConfigureClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSectionHeader(stringResource(R.string.notif_schedule_header))

        Column {
            val totalSize = if (nextTime != null) 4 else 3

            SettingsGroupCard(
                index = 0,
                size = totalSize,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onConfigureClick()
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.notif_configure_schedule),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.notif_configure_schedule_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SettingsGroupCard(index = 1, size = totalSize) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.notif_reminder_interval),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = pluralStringResource(R.plurals.every_x_minutes, intervalMinutes, intervalMinutes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (nextTime != null) {
                SettingsGroupCard(index = 2, size = totalSize) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.notif_scheduled_for),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = nextTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            SettingsGroupCard(
                index = if (nextTime != null) 3 else 2,
                size = totalSize,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    openUrl(context)
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.info_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.notif_troubleshooting_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.notif_troubleshooting_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.open_in_new_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                onToggleSuspended()
            },
            shapes = ButtonDefaults.shapes(),
            colors = ButtonColors(
                containerColor = if (isSuspended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                contentColor = if (isSuspended) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onTertiary,
                disabledContainerColor = ButtonDefaults.buttonColors().disabledContainerColor,
                disabledContentColor = ButtonDefaults.buttonColors().disabledContentColor
            ),
            contentPadding = PaddingValues(20.dp),
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (isSuspended) R.string.notif_resume_reminders else R.string.notif_pause_reminders
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerBottomSheet(
    title: String,
    initialTime: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded
        )
    )
    val parts = initialTime.split(":")
    val initialHour = parts.getOrNull(0)?.toIntOrNull() ?: 7
    val initialMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = DateFormat.is24HourFormat(context)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SquircleShape()
    ) {
        TimePickerSheetContent(
            title = title,
            timeState = timeState,
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun TimePickerSheetContent(
    title: String,
    timeState: TimePickerState,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    var lastHour by remember { mutableIntStateOf(timeState.hour) }
    var lastMinute by remember { mutableIntStateOf(timeState.minute) }

    LaunchedEffect(timeState.hour) {
        if (timeState.hour != lastHour) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            lastHour = timeState.hour
        }
    }
    LaunchedEffect(timeState.minute) {
        if (timeState.minute != lastMinute) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            lastMinute = timeState.minute
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        TimePicker(state = timeState)

        val cancelInteractionSource = remember { MutableInteractionSource() }
        val saveInteractionSource = remember { MutableInteractionSource() }

        LaunchedEffect(cancelInteractionSource) {
            cancelInteractionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    is PressInteraction.Release -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    else -> {  }
                }
            }
        }

        LaunchedEffect(saveInteractionSource) {
            saveInteractionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    is PressInteraction.Release -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    else -> {  }
                }
            }
        }

        ButtonGroup(
            modifier = Modifier.fillMaxWidth(),
            overflowIndicator = {}
        ) {
            val scope = this
            customItem(
                buttonGroupContent = {
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                        },
                        shapes = ButtonDefaults.shapes(),
                        interactionSource = cancelInteractionSource,
                        modifier = with(scope) {
                            Modifier
                                .weight(1f)
                                .height(56.dp)
                                .animateWidth(interactionSource = cancelInteractionSource)
                        }
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.cancel_filled),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_cancel),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                },
                menuContent = {}
            )

            customItem(
                buttonGroupContent = {
                    Button(
                        onClick = {
                            val formatted = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                timeState.hour,
                                timeState.minute
                            )
                            onConfirm(formatted)
                        },
                        shapes = ButtonDefaults.shapes(),
                        interactionSource = saveInteractionSource,
                        modifier = with(scope) {
                            Modifier
                                .weight(1f)
                                .height(56.dp)
                                .animateWidth(interactionSource = saveInteractionSource)
                        }
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.save_fill),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_save),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                },
                menuContent = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    var previewProfile by remember {
        mutableStateOf(
            UserProfile(
                name = "Preview",
                gender = Gender.MALE,
                ageGroup = AgeGroup.ADULT_31_50,
                activityLevel = ActivityLevel.MODERATE,
                wakeUpTime = "07:00",
                sleepTime = "23:00",
                dailyWaterGoal = 2500.0,
                reminderInterval = 60,
                isOnboardingCompleted = true,
                reminderStyle = ReminderStyle.GENTLE
            )
        )
    }

    HydroTrackerTheme {
        NotificationsScreen(
            userProfile = previewProfile,
            onUserProfileUpdate = { previewProfile = it },
            onNavigateToReminderInterval = {}
        )
    }
}

@Preview(showBackground = true, name = "Schedule Section - Both States")
@Composable
fun ScheduleSectionPreview() {
    val previewProfile = remember {
        UserProfile(
            name = "Preview",
            gender = Gender.MALE,
            ageGroup = AgeGroup.ADULT_31_50,
            activityLevel = ActivityLevel.MODERATE,
            wakeUpTime = "07:00",
            sleepTime = "23:00",
            dailyWaterGoal = 2500.0,
            reminderInterval = 60,
            isOnboardingCompleted = true,
            reminderStyle = ReminderStyle.GENTLE
        )
    }

    var activeSuspended by remember { mutableStateOf(false) }
    var suspendedSuspended by remember { mutableStateOf(true) }

    HydroTrackerTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScheduleSection(
                intervalMinutes = previewProfile.reminderInterval,
                nextTime = "08:00",
                isSuspended = activeSuspended,
                onToggleSuspended = { activeSuspended = !activeSuspended },
                onConfigureClick = {}
            )

            ScheduleSection(
                intervalMinutes = previewProfile.reminderInterval,
                nextTime = null,
                isSuspended = suspendedSuspended,
                onToggleSuspended = { suspendedSuspended = !suspendedSuspended },
                onConfigureClick = {}
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun SleepTimePickerPreview() {
    HydroTrackerTheme {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BottomSheetDefaults.DragHandle()
                val timeState = rememberTimePickerState(
                    initialHour = 23,
                    initialMinute = 0,
                    is24Hour = true
                )
                TimePickerSheetContent(
                    title = "Sleep time",
                    timeState = timeState,
                    onConfirm = {},
                    onDismiss = {}
                )
            }
        }
    }
}
