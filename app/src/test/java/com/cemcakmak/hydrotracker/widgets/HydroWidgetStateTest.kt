package com.cemcakmak.hydrotracker.widgets

import androidx.datastore.preferences.core.mutablePreferencesOf
import com.cemcakmak.hydrotracker.data.models.VolumeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HydroWidgetStateTest {

    @Test
    fun `immersive preferences and segments round trip through Glance state`() {
        val original = HydroWidgetState(
            currentIntake = 650.0,
            dailyGoal = 3000.0,
            progress = 650f / 3000f,
            isGoalAchieved = false,
            remainingAmount = 2350.0,
            volumeUnit = VolumeUnit.MILLILITRES,
            useSquircleContainer = false,
            showBeverageSegments = true,
            showBeverageSegmentGaps = false,
            useVibrantColors = true,
            showSuccessAtGoal = false,
            immersiveSegments = listOf(
                ImmersiveFillSegment("WATER", 500.0),
                ImmersiveFillSegment("TEA", 150.0),
            ),
        )
        val preferences = mutablePreferencesOf()

        original.writeTo(preferences)
        val restored = preferences.toHydroWidgetState()

        assertFalse(restored.useSquircleContainer)
        assertTrue(restored.showBeverageSegments)
        assertFalse(restored.showBeverageSegmentGaps)
        assertTrue(restored.useVibrantColors)
        assertFalse(restored.showSuccessAtGoal)
        assertEquals(original.immersiveSegments, restored.immersiveSegments)
    }

    @Test
    fun `missing Immersive state uses the agreed defaults`() {
        val restored = mutablePreferencesOf().toHydroWidgetState()

        assertTrue(restored.useSquircleContainer)
        assertFalse(restored.showBeverageSegments)
        assertTrue(restored.showBeverageSegmentGaps)
        assertFalse(restored.useVibrantColors)
        assertTrue(restored.showSuccessAtGoal)
        assertTrue(restored.immersiveSegments.isEmpty())
    }
}
