package com.cemcakmak.hydrotracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.cemcakmak.hydrotracker.data.database.DatabaseInitializer
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver that handles scheduled notification alarms
 * Triggered by AlarmManager to show hydration reminders
 */
class HydroNotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "HydroNotificationReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Notification alarm received")
        // Handle the notification in a coroutine since we need to access database
        CoroutineScope(Dispatchers.IO).launch {
            handleNotificationTrigger(context)
        }
    }

    private suspend fun handleNotificationTrigger(context: Context) {
        try {
            Log.d(TAG, "Handling notification trigger")
            
            // Initialize repositories
            val userRepository = UserRepository(context)
            val userProfile = userRepository.userProfile.first()

            // Check if user profile exists and notifications should be sent
            if (userProfile == null || !userProfile.isOnboardingCompleted) {
                Log.w(TAG, "User profile not found or onboarding not completed")
                return
            }

            if (!NotificationPermissionManager.hasNotificationPermission(context)) {
                Log.w(TAG, "Notification permission not granted")
                return
            }

            // If reminders are suspended, do not show anything. The resume alarm is already set.
            if (HydroNotificationScheduler.isCurrentlySuspended(context)) {
                Log.d(TAG, "Reminders are suspended, skipping notification display")
                return
            }

            val waterIntakeRepository = DatabaseInitializer.getWaterIntakeRepository(
                context = context,
                userRepository = userRepository
            )

            // Get current progress
            val currentProgress = waterIntakeRepository.getTodayProgress().first()
            Log.d(TAG, "Current progress: ${currentProgress.progress}, goal achieved: ${currentProgress.isGoalAchieved}")

            // Don't send notification if goal is already achieved
            if (currentProgress.isGoalAchieved) {
                Log.d(TAG, "Goal already achieved, not showing notification")
                return
            }

            // Check if we're within waking hours (double-check)
            if (!isWithinWakingHours(userProfile)) {
                Log.d(TAG, "Outside waking hours, rescheduling for appropriate time")
                // Schedule for next appropriate time using the improved scheduling method
                HydroNotificationScheduler.scheduleNextFromTriggered(context, userProfile)
                return
            }

            Log.d(TAG, "Showing hydration reminder notification")
            // Count this reminder as ignored until the user logs water. The second consecutive
            // reminder includes a manual pause action and, when opted in, is the final one.
            val ignoredCount = HydroNotificationScheduler.incrementConsecutiveIgnoredCount(context)
            val showPauseAction = ignoredCount >=
                HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT
            val quickAddPresets = waterIntakeRepository.getQuickAddPresets()
            val presetsForNotification = listOfNotNull(
                quickAddPresets.primary,
                quickAddPresets.secondary
            )
            Log.d(
                TAG,
                "Quick-add presets: primary=${quickAddPresets.primary?.let { "${it.name}/${it.volume}" } ?: "none"}, " +
                    "secondary=${quickAddPresets.secondary?.let { "${it.name}/${it.volume}" } ?: "none"}, " +
                    "ignoredCount=$ignoredCount, showPauseAction=$showPauseAction"
            )

            val notificationService = HydroNotificationService(context)
            notificationService.showHydrationReminder(
                userProfile,
                currentProgress,
                presetsForNotification,
                showPauseAction
            )

            if (HydroNotificationScheduler.shouldAutomaticallySuspend(userProfile, ignoredCount)) {
                Log.d(TAG, "Automatic reminder limit reached and automatic pause enabled, suspending future reminders")
                HydroNotificationScheduler.suspendRemindersUntilNextDay(
                    context = context,
                    userProfile = userProfile,
                    cancelVisibleNotification = false
                )
                return
            }

            // Schedule the next reminder using the new method that ensures continuous operation
            Log.d(TAG, "Scheduling next reminder from triggered time")
            HydroNotificationScheduler.scheduleNextFromTriggered(context, userProfile)

        } catch (e: Exception) {
            Log.e(TAG, "Error handling notification trigger", e)
        }
    }

    private fun isWithinWakingHours(userProfile: com.cemcakmak.hydrotracker.data.models.UserProfile): Boolean {
        return try {
            val currentTime = java.time.LocalTime.now()
            val wakeUpTime = java.time.LocalTime.parse(userProfile.wakeUpTime, java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
            val sleepTime = java.time.LocalTime.parse(userProfile.sleepTime, java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

            val isInSleepHours = if (sleepTime.isAfter(wakeUpTime)) {
                currentTime.isBefore(wakeUpTime) || currentTime.isAfter(sleepTime)
            } else {
                !currentTime.isBefore(sleepTime) && currentTime.isBefore(wakeUpTime)
            }
            !isInSleepHours
        } catch (_: Exception) {
            true // Default to allowing if parsing fails
        }
    }
}