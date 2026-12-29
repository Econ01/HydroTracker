package com.cemcakmak.hydrotracker.data.database

import android.app.Application
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.data.database.dao.WaterIntakeDao
import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class WaterIntakeDaoTest {

    private lateinit var database: HydroTrackerDatabase
    private lateinit var dao: WaterIntakeDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HydroTrackerDatabase::class.java
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        dao = database.waterIntakeDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `tracked days count returns zero for empty history`() = runBlocking {
        assertEquals(0, dao.getTrackedDaysCount().first())
    }

    @Test
    fun `tracked days count includes all visible dates exactly once`() = runBlocking {
        dao.insertEntries(
            listOf(
                entry(date = "2026-12-24"),
                entry(date = "2026-12-24"),
                entry(date = "2026-11-01"),
                entry(date = "2000-01-01"),
                entry(date = "1999-01-01", isHidden = true)
            )
        )

        assertEquals(3, dao.getTrackedDaysCount().first())
    }

    @Test
    fun `tracked days count emits when visible history changes`() = runBlocking {
        val emissions = Channel<Int>(Channel.UNLIMITED)
        val collector = launch {
            dao.getTrackedDaysCount()
                .distinctUntilChanged()
                .collect { emissions.send(it) }
        }

        try {
            assertEquals(0, emissions.receiveWithTimeout())

            val firstEntryId = dao.insertEntry(entry(date = "2026-12-24"))
            assertEquals(1, emissions.receiveWithTimeout())

            val duplicateDateEntryId = dao.insertEntry(entry(date = "2026-12-24"))
            dao.insertEntry(entry(date = "2000-01-01"))
            assertEquals(2, emissions.receiveWithTimeout())

            dao.hideEntry(duplicateDateEntryId)
            dao.hideEntry(firstEntryId)
            assertEquals(1, emissions.receiveWithTimeout())

            dao.unhideEntry(firstEntryId)
            assertEquals(2, emissions.receiveWithTimeout())
        } finally {
            collector.cancel()
        }
    }

    @Test
    fun `Health Connect ID lookup includes hidden entries on every user-day`() = runBlocking {
        dao.insertEntry(
            entry(date = "2026-12-24", isHidden = true).copy(
                healthConnectRecordId = "stable-record-id"
            )
        )

        assertTrue(dao.hasHealthConnectRecordId("stable-record-id"))
        assertFalse(dao.hasHealthConnectRecordId("different-record-id"))
    }

    private suspend fun Channel<Int>.receiveWithTimeout(): Int = withTimeout(5.seconds) {
        receive()
    }

    private fun entry(date: String, isHidden: Boolean = false) = WaterIntakeEntry(
        amount = 250.0,
        timestamp = 0L,
        date = date,
        containerType = "Glass",
        containerVolume = 250.0,
        beverageType = "WATER",
        isHidden = isHidden
    )
}
