package com.cemcakmak.hydrotracker.data.preferences

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.data.models.ActivityLevel
import com.cemcakmak.hydrotracker.data.models.AgeGroup
import com.cemcakmak.hydrotracker.data.models.ColorSource
import com.cemcakmak.hydrotracker.data.models.Gender
import com.cemcakmak.hydrotracker.data.models.ThemePreferences
import com.cemcakmak.hydrotracker.data.models.UserProfile
import com.cemcakmak.hydrotracker.data.models.WidgetPreferences
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class AppPreferencesSerializerTest {

    @Test
    fun `stored profile without automatic pause option defaults to disabled`() = runBlocking {
        val preferences = AppPreferencesSerializer.readFrom(
            ByteArrayInputStream(EXISTING_PROFILE_JSON.toByteArray())
        )

        assertFalse(requireNotNull(preferences.profile).autoPauseRemindersEnabled)
    }

    @Test
    fun `automatic pause opt in survives preference serialisation`() = runBlocking {
        val original = AppPreferences(
            profile = testProfile().copy(autoPauseRemindersEnabled = true)
        )
        val output = ByteArrayOutputStream()

        AppPreferencesSerializer.writeTo(original, output)
        val restored = AppPreferencesSerializer.readFrom(
            ByteArrayInputStream(output.toByteArray())
        )

        assertTrue(requireNotNull(restored.profile).autoPauseRemindersEnabled)
    }

    @Test
    fun `immersive widget preferences use defaults and survive serialisation`() = runBlocking {
        val defaults = WidgetPreferences()
        assertTrue(defaults.useSquircleContainer)
        assertFalse(defaults.showBeverageSegments)
        assertTrue(defaults.showBeverageSegmentGaps)
        assertFalse(defaults.useVibrantColors)
        assertTrue(defaults.showSuccessAtGoal)

        val original = AppPreferences(
            widget = defaults.copy(
                useSquircleContainer = false,
                showBeverageSegments = true,
                showBeverageSegmentGaps = false,
                useVibrantColors = true,
                showSuccessAtGoal = false,
            )
        )
        val output = ByteArrayOutputStream()
        AppPreferencesSerializer.writeTo(original, output)
        val restored = AppPreferencesSerializer.readFrom(
            ByteArrayInputStream(output.toByteArray())
        )

        assertFalse(restored.widget.useSquircleContainer)
        assertTrue(restored.widget.showBeverageSegments)
        assertFalse(restored.widget.showBeverageSegmentGaps)
        assertTrue(restored.widget.useVibrantColors)
        assertFalse(restored.widget.showSuccessAtGoal)
    }

    @Test
    fun `existing documents enable launcher dynamic colour and progress by default`() = runBlocking {
        val preferences = AppPreferencesSerializer.readFrom(
            ByteArrayInputStream(EXISTING_PROFILE_JSON.toByteArray())
        )

        assertTrue(preferences.theme.useDynamicLauncherIconColor)
        assertTrue(preferences.theme.showLauncherIconProgress)
    }

    @Test
    fun `launcher colour opt out is independent of app colour source`() = runBlocking {
        val original = AppPreferences(
            theme = ThemePreferences(
                colorSource = ColorSource.HYDRO_THEME,
                useDynamicLauncherIconColor = false,
                showLauncherIconProgress = false,
            )
        )
        val output = ByteArrayOutputStream()

        AppPreferencesSerializer.writeTo(original, output)
        val restored = AppPreferencesSerializer.readFrom(
            ByteArrayInputStream(output.toByteArray())
        )

        assertEquals(ColorSource.HYDRO_THEME, restored.theme.colorSource)
        assertFalse(restored.theme.useDynamicLauncherIconColor)
        assertFalse(restored.theme.showLauncherIconProgress)
    }

    private fun testProfile() = UserProfile(
        name = "Test",
        gender = Gender.MALE,
        ageGroup = AgeGroup.ADULT_31_50,
        activityLevel = ActivityLevel.MODERATE,
        wakeUpTime = "07:00",
        sleepTime = "23:00",
        dailyWaterGoal = 2700.0,
        reminderInterval = 120,
        isOnboardingCompleted = true
    )

    private companion object {
        const val EXISTING_PROFILE_JSON = """
            {
              "onboardingCompleted": true,
              "profile": {
                "name": "Existing User",
                "gender": "FEMALE",
                "ageGroup": "ADULT_31_50",
                "activityLevel": "LIGHT",
                "wakeUpTime": "06:30",
                "sleepTime": "22:30",
                "dailyWaterGoal": 2400.0,
                "reminderInterval": 90,
                "isOnboardingCompleted": true
              }
            }
        """.trimIndent()
    }
}
