package com.cemcakmak.hydrotracker.widgets

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class ImmersiveFillSegmentTest {

    @Test
    fun `segments are chronological and merge only consecutive beverages`() {
        val segments = buildImmersiveFillSegments(
            listOf(
                entry("TEA", 100.0, timestamp = 2),
                entry("WATER", 500.0, timestamp = 1),
                entry("TEA", 50.0, timestamp = 3),
                entry("MILK", 100.0, timestamp = 4, multiplier = 1.5),
            ),
        )

        assertEquals(listOf("WATER", "TEA", "MILK"), segments.map { it.beverageName })
        assertEquals(listOf(500.0, 150.0, 150.0), segments.map { it.effectiveAmount })
    }

    @Test
    fun `repeated beverages separated by another drink stay separate`() {
        val segments = buildImmersiveFillSegments(
            listOf(
                entry("WATER", 100.0, timestamp = 1),
                entry("TEA", 100.0, timestamp = 2),
                entry("WATER", 50.0, timestamp = 3),
            ),
        )

        assertEquals(listOf("WATER", "TEA", "WATER"), segments.map { it.beverageName })
    }

    @Test
    fun `custom beverage identity is preserved and invalid amounts are skipped`() {
        val segments = buildImmersiveFillSegments(
            listOf(
                entry("Berry electrolyte", 100.0, timestamp = 1, multiplier = 1.2),
                entry("WATER", 0.0, timestamp = 2),
                entry("TEA", -50.0, timestamp = 3),
            ),
        )

        assertEquals(1, segments.size)
        assertEquals("Berry electrolyte", segments.single().beverageName)
        assertEquals(120.0, segments.single().effectiveAmount, 0.001)
    }

    @Test
    fun `no entries produces no segments`() {
        assertTrue(buildImmersiveFillSegments(emptyList()).isEmpty())
    }

    private fun entry(
        beverage: String,
        amount: Double,
        timestamp: Long,
        multiplier: Double? = null,
    ) = WaterIntakeEntry(
        amount = amount,
        timestamp = timestamp,
        date = "2026-12-31",
        containerType = "Glass",
        containerVolume = amount,
        beverageType = beverage,
        beverageMultiplier = multiplier,
    )
}
