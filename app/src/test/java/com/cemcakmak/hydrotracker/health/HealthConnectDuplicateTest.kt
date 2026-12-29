package com.cemcakmak.hydrotracker.health

import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthConnectDuplicateTest {

    @Test
    fun `distinct stable IDs survive the fuzzy time and amount match`() {
        val existing = entry(timestamp = BASE_TIMESTAMP, recordId = "record-1")
        val incoming = entry(
            timestamp = BASE_TIMESTAMP + 3 * 60 * 1000L,
            recordId = "record-2"
        )

        assertFalse(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `distinct stable IDs survive identical timestamps and amounts`() {
        val existing = entry(timestamp = BASE_TIMESTAMP, recordId = "record-1")
        val incoming = entry(timestamp = BASE_TIMESTAMP, recordId = "record-2")

        assertFalse(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `same stable ID remains a duplicate when other fields differ`() {
        val existing = entry(timestamp = BASE_TIMESTAMP, amount = 250.0, recordId = "record-1")
        val incoming = entry(
            timestamp = BASE_TIMESTAMP + 24 * 60 * 60 * 1000L,
            amount = 900.0,
            date = "2026-12-25",
            recordId = "record-1"
        )

        assertTrue(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `legacy fallback includes five minute and ten millilitre boundaries`() {
        val existing = entry(timestamp = BASE_TIMESTAMP, amount = 250.0, recordId = null)
        val incoming = entry(
            timestamp = BASE_TIMESTAMP + 5 * 60 * 1000L,
            amount = 260.0,
            recordId = "new-record"
        )

        assertTrue(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `legacy fallback rejects entries outside the time window`() {
        val existing = entry(timestamp = BASE_TIMESTAMP, amount = 250.0, recordId = null)
        val incoming = entry(
            timestamp = BASE_TIMESTAMP + 5 * 60 * 1000L + 1,
            amount = 250.0,
            recordId = "new-record"
        )

        assertFalse(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `legacy fallback rejects entries outside the amount tolerance`() {
        val existing = entry(timestamp = BASE_TIMESTAMP, amount = 250.0, recordId = null)
        val incoming = entry(
            timestamp = BASE_TIMESTAMP,
            amount = 260.01,
            recordId = "new-record"
        )

        assertFalse(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `legacy incoming record is compared with existing effective hydration`() {
        val existing = entry(
            timestamp = BASE_TIMESTAMP,
            amount = 500.0,
            recordId = "record-1",
            beverageMultiplier = 0.5
        )
        val incoming = entry(
            timestamp = BASE_TIMESTAMP + 3 * 60 * 1000L,
            amount = 250.0,
            recordId = null
        )

        assertTrue(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `different stable IDs are not merged by equal effective hydration`() {
        val existing = entry(
            timestamp = BASE_TIMESTAMP,
            amount = 500.0,
            recordId = "record-1",
            beverageMultiplier = 0.5
        )
        val incoming = entry(
            timestamp = BASE_TIMESTAMP,
            amount = 250.0,
            recordId = "record-2"
        )

        assertFalse(hasHealthConnectDuplicate(listOf(existing), incoming))
    }

    @Test
    fun `empty history cannot contain a duplicate`() {
        assertFalse(hasHealthConnectDuplicate(emptyList(), entry(timestamp = BASE_TIMESTAMP)))
    }

    private fun entry(
        timestamp: Long,
        amount: Double = 250.0,
        date: String = "2026-12-24",
        recordId: String? = "record-1",
        beverageMultiplier: Double? = null
    ) = WaterIntakeEntry(
        amount = amount,
        timestamp = timestamp,
        date = date,
        containerType = "Glass",
        containerVolume = amount,
        beverageType = "WATER",
        beverageMultiplier = beverageMultiplier,
        healthConnectRecordId = recordId
    )

    private companion object {
        const val BASE_TIMESTAMP = 1_780_000_000_000L
    }
}
