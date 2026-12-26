package com.cemcakmak.hydrotracker.notifications

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.data.models.ActivityLevel
import com.cemcakmak.hydrotracker.data.models.AgeGroup
import com.cemcakmak.hydrotracker.data.models.Gender
import com.cemcakmak.hydrotracker.data.models.ReminderIntervalMode
import com.cemcakmak.hydrotracker.data.models.UserProfile
import com.cemcakmak.hydrotracker.utils.WaterCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class HydroNotificationSchedulerTest {

    @Test
    fun `first morning reminder ignores dynamic intervals resolved overnight`() {
        val profile = testProfile()
        val overnightIntervals = mapOf(
            "fresh user day" to WaterCalculator.calculateDynamicReminderInterval(
                remainingAmountMl = 2400.0,
                remainingAwakeMinutes = 1380.0
            ),
            "incomplete previous day" to WaterCalculator.calculateDynamicReminderInterval(
                remainingAmountMl = 1200.0,
                remainingAwakeMinutes = 1380.0
            )
        )

        overnightIntervals.forEach { (scenario, intervalMinutes) ->
            val result = calculateNextReminder(
                profile = profile,
                intervalMinutes = intervalMinutes,
                fromTime = calendar(day = 15, hour = 23, minute = 0)
            )

            assertReminder(
                message = scenario,
                result = result,
                day = 16,
                hour = 8,
                minute = 0
            )
        }
    }

    @Test
    fun `crossing sleep resets the first morning reminder to the full day interval`() {
        val result = calculateNextReminder(
            profile = testProfile(),
            intervalMinutes = 180,
            fromTime = calendar(day = 15, hour = 20, minute = 0)
        )

        assertReminder(result, day = 16, hour = 8, minute = 0)
    }

    @Test
    fun `same day reminders retain their dynamic interval`() {
        val result = calculateNextReminder(
            profile = testProfile(),
            intervalMinutes = 75,
            fromTime = calendar(day = 15, hour = 12, minute = 0)
        )

        assertReminder(result, day = 15, hour = 13, minute = 15)
    }

    @Test
    fun `overnight waking schedule uses the full day interval after the same day wake up`() {
        val profile = testProfile(
            wakeUpTime = "07:00",
            sleepTime = "01:00",
            reminderInterval = 105
        )

        val result = calculateNextReminder(
            profile = profile,
            intervalMinutes = 180,
            fromTime = calendar(day = 16, hour = 2, minute = 0)
        )

        assertReminder(result, day = 16, hour = 8, minute = 45)
    }

    @Test
    fun `custom interval remains unchanged after wake up`() {
        val profile = testProfile(
            reminderInterval = 90,
            reminderIntervalMode = ReminderIntervalMode.CUSTOM,
            customReminderInterval = 90
        )

        val result = calculateNextReminder(
            profile = profile,
            intervalMinutes = 90,
            fromTime = calendar(day = 15, hour = 23, minute = 0)
        )

        assertReminder(result, day = 16, hour = 7, minute = 30)
    }

    private fun calculateNextReminder(
        profile: UserProfile,
        intervalMinutes: Int,
        fromTime: Calendar
    ): Calendar {
        val result = HydroNotificationScheduler.calculateNextReminderTime(
            userProfile = profile,
            intervalMinutes = intervalMinutes,
            fromTime = fromTime
        )
        assertNotNull(result)
        return requireNotNull(result)
    }

    private fun assertReminder(
        result: Calendar,
        day: Int,
        hour: Int,
        minute: Int,
        message: String? = null
    ) {
        val expected = calendar(day, hour, minute)
        assertEquals(message, expected.timeInMillis, result.timeInMillis)
    }

    private fun calendar(day: Int, hour: Int, minute: Int): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(2024, Calendar.JANUARY, day, hour, minute, 0)
        }
    }

    private fun testProfile(
        wakeUpTime: String = "06:00",
        sleepTime: String = "22:00",
        reminderInterval: Int = 120,
        reminderIntervalMode: ReminderIntervalMode = ReminderIntervalMode.AUTOMATIC,
        customReminderInterval: Int = 60
    ) = UserProfile(
        name = "Test",
        gender = Gender.MALE,
        ageGroup = AgeGroup.ADULT_31_50,
        activityLevel = ActivityLevel.MODERATE,
        wakeUpTime = wakeUpTime,
        sleepTime = sleepTime,
        dailyWaterGoal = 2400.0,
        reminderInterval = reminderInterval,
        reminderIntervalMode = reminderIntervalMode,
        customReminderInterval = customReminderInterval
    )
}
