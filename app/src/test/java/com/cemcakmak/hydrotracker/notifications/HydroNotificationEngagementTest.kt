package com.cemcakmak.hydrotracker.notifications

import android.app.AlarmManager
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.models.ActivityLevel
import com.cemcakmak.hydrotracker.data.models.AgeGroup
import com.cemcakmak.hydrotracker.data.models.Gender
import com.cemcakmak.hydrotracker.data.models.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class HydroNotificationEngagementTest {

    private lateinit var context: Context
    private lateinit var alarmManager: AlarmManager
    private lateinit var notificationManager: NotificationManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        alarmManager = context.getSystemService(AlarmManager::class.java)
        notificationManager = context.getSystemService(NotificationManager::class.java)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        HydroNotificationScheduler.resetNotificationEngagementState(context)
        HydroNotificationScheduler.stopNotifications(context)
        notificationManager.cancelAll()
    }

    @Test
    fun `second consecutive reminder reaches the automatic suspension threshold`() {
        val firstCount = HydroNotificationScheduler.incrementConsecutiveIgnoredCount(context)
        val secondCount = HydroNotificationScheduler.incrementConsecutiveIgnoredCount(context)

        assertTrue(firstCount < HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT)
        assertEquals(HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT, secondCount)
    }

    @Test
    fun `automatic suspension requires opt in even above the threshold`() {
        val profile = testProfile()

        assertFalse(
            HydroNotificationScheduler.shouldAutomaticallySuspend(
                userProfile = profile,
                ignoredCount = HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT
            )
        )
        assertFalse(
            HydroNotificationScheduler.shouldAutomaticallySuspend(
                userProfile = profile,
                ignoredCount = HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT + 1
            )
        )
    }

    @Test
    fun `opted in automatic suspension starts at the threshold`() {
        val profile = testProfile().copy(autoPauseRemindersEnabled = true)

        assertFalse(
            HydroNotificationScheduler.shouldAutomaticallySuspend(
                userProfile = profile,
                ignoredCount = HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT - 1
            )
        )
        assertTrue(
            HydroNotificationScheduler.shouldAutomaticallySuspend(
                userProfile = profile,
                ignoredCount = HydroNotificationScheduler.AUTOMATIC_SUSPEND_IGNORED_COUNT
            )
        )
    }

    @Test
    @Suppress("DEPRECATION")
    fun `automatic suspension preserves the final reminder and only schedules resume`() {
        scheduleHydrationAlarm()
        showReminderNotification()
        assertTrue(isReminderVisible())

        HydroNotificationScheduler.suspendRemindersUntilNextDay(
            context = context,
            userProfile = testProfile(),
            cancelVisibleNotification = false
        )

        assertTrue(isReminderVisible())
        assertTrue(HydroNotificationScheduler.isCurrentlySuspended(context))
        assertNotNull(HydroNotificationScheduler.getSuspendUntilMillis(context))
        assertEquals(0, HydroNotificationScheduler.getConsecutiveIgnoredCount(context))

        val scheduledAlarms = shadowOf(alarmManager).scheduledAlarms
        assertEquals(1, scheduledAlarms.size)
        assertEquals(createResumePendingIntent(), scheduledAlarms.single().operation)
    }

    @Test
    fun `manual suspension dismisses the visible reminder`() {
        showReminderNotification()

        HydroNotificationScheduler.suspendRemindersUntilNextDay(context, testProfile())

        assertFalse(isReminderVisible())
    }

    @Test
    fun `engagement reset clears the ignored count suspension and resume alarm`() {
        HydroNotificationScheduler.incrementConsecutiveIgnoredCount(context)
        HydroNotificationScheduler.suspendRemindersUntilNextDay(
            context = context,
            userProfile = testProfile(),
            cancelVisibleNotification = false
        )

        HydroNotificationScheduler.resetNotificationEngagementState(context)

        assertFalse(HydroNotificationScheduler.isCurrentlySuspended(context))
        assertEquals(0, HydroNotificationScheduler.getConsecutiveIgnoredCount(context))
        assertTrue(shadowOf(alarmManager).scheduledAlarms.isEmpty())
    }

    @Test
    fun `observable suspension state follows automatic and manual state changes`() {
        val state = HydroNotificationScheduler.getSuspensionState(context)
        assertFalse(state.value)

        HydroNotificationScheduler.suspendRemindersUntilNextDay(
            context = context,
            userProfile = testProfile(),
            cancelVisibleNotification = false
        )
        assertTrue(state.value)

        HydroNotificationScheduler.resetNotificationEngagementState(context)
        assertFalse(state.value)
    }

    @Test
    fun `triggered scheduling cannot re-arm hydration alarms while suspended`() {
        HydroNotificationScheduler.suspendRemindersUntilNextDay(
            context = context,
            userProfile = testProfile(),
            cancelVisibleNotification = false
        )
        val alarmsBefore = shadowOf(alarmManager).scheduledAlarms.size

        HydroNotificationScheduler.scheduleNextFromTriggered(
            context = context,
            userProfile = testProfile().copy(notificationsEnabled = true)
        )

        assertEquals(alarmsBefore, shadowOf(alarmManager).scheduledAlarms.size)
    }

    private fun scheduleHydrationAlarm() {
        val intent = Intent(context, HydroNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + 60_000L,
            pendingIntent
        )
    }

    private fun createResumePendingIntent(): PendingIntent {
        val intent = Intent(context, ResumeNotificationsReceiver::class.java).apply {
            action = ResumeNotificationsReceiver.ACTION_RESUME_NOTIFICATIONS
        }
        return PendingIntent.getBroadcast(
            context,
            2003,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun showReminderNotification() {
        notificationManager.createNotificationChannel(
            NotificationChannel(
                HydroNotificationService.REMINDER_CHANNEL_ID,
                "Test reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        val notification = NotificationCompat.Builder(
            context,
            HydroNotificationService.REMINDER_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle("Test reminder")
            .build()
        notificationManager.notify(HydroNotificationService.NOTIFICATION_ID, notification)
    }

    private fun isReminderVisible(): Boolean {
        return notificationManager.activeNotifications.any {
            it.id == HydroNotificationService.NOTIFICATION_ID
        }
    }

    private fun testProfile() = UserProfile(
        name = "Test",
        gender = Gender.MALE,
        ageGroup = AgeGroup.ADULT_31_50,
        activityLevel = ActivityLevel.MODERATE,
        wakeUpTime = "06:00",
        sleepTime = "22:00",
        dailyWaterGoal = 2400.0,
        reminderInterval = 120
    )
}
