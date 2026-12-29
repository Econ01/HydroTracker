package com.cemcakmak.hydrotracker.data.database.repository

import android.app.Application
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.data.database.HydroTrackerDatabase
import com.cemcakmak.hydrotracker.data.database.dao.DailySummaryDao
import com.cemcakmak.hydrotracker.data.database.entities.DailySummary
import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import com.cemcakmak.hydrotracker.health.hasHealthConnectDuplicate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class)
class WaterIntakeRepositoryTest {

    private lateinit var database: HydroTrackerDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HydroTrackerDatabase::class.java
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `daily summary update propagates cancellation`() {
        val entry = WaterIntakeEntry(
            amount = 250.0,
            timestamp = 0L,
            date = "2026-12-24",
            containerType = "Glass",
            containerVolume = 250.0,
            beverageType = "WATER"
        )
        val entryId = runBlocking {
            database.waterIntakeDao().insertEntry(entry)
        }
        val summaryDao = object : DailySummaryDao by database.dailySummaryDao() {
            override suspend fun insertSummary(summary: DailySummary) {
                throw CancellationException("Expected test cancellation")
            }
        }
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = WaterIntakeRepository(
            waterIntakeDao = database.waterIntakeDao(),
            dailySummaryDao = summaryDao,
            userRepository = UserRepository(context),
            context = context
        )

        assertThrows(CancellationException::class.java) {
            runBlocking {
                repository.updateWaterIntakeEntry(entry.copy(id = entryId))
            }
        }
    }

    @Test
    fun `legacy Health Connect duplicate check spans recalculated user days`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = WaterIntakeRepository(
            waterIntakeDao = database.waterIntakeDao(),
            dailySummaryDao = database.dailySummaryDao(),
            userRepository = UserRepository(context),
            context = context
        )
        val existing = WaterIntakeEntry(
            amount = 250.0,
            timestamp = 1_780_000_000_000L,
            date = "2026-12-23",
            containerType = "Glass",
            containerVolume = 250.0,
            beverageType = "WATER"
        )
        val incoming = existing.copy(
            timestamp = existing.timestamp + 3 * 60 * 1000L,
            date = "2026-12-24"
        )

        runBlocking {
            database.waterIntakeDao().insertEntry(existing)
            val candidates = repository.getAllEntriesForHealthConnectDuplicateCheck(
                incoming.timestamp
            )

            assertTrue(hasHealthConnectDuplicate(candidates, incoming))
        }
    }

    @Test
    fun `Health Connect candidate query includes boundaries and saturates extremes`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = WaterIntakeRepository(
            waterIntakeDao = database.waterIntakeDao(),
            dailySummaryDao = database.dailySummaryDao(),
            userRepository = UserRepository(context),
            context = context
        )
        val baseTimestamp = 1_780_000_000_000L
        val window = WaterIntakeRepository.HEALTH_CONNECT_DUPLICATE_TIME_WINDOW_MILLIS
        fun entry(timestamp: Long) = WaterIntakeEntry(
            amount = 250.0,
            timestamp = timestamp,
            date = "2026-12-24",
            containerType = "Glass",
            containerVolume = 250.0,
            beverageType = "WATER"
        )

        runBlocking {
            database.waterIntakeDao().insertEntries(
                listOf(
                    entry(baseTimestamp - window),
                    entry(baseTimestamp + window),
                    entry(baseTimestamp + window + 1),
                    entry(Long.MIN_VALUE),
                    entry(Long.MAX_VALUE)
                )
            )

            val boundedCandidates = repository.getAllEntriesForHealthConnectDuplicateCheck(
                baseTimestamp
            )
            val minimumCandidates = repository.getAllEntriesForHealthConnectDuplicateCheck(
                Long.MIN_VALUE
            )
            val maximumCandidates = repository.getAllEntriesForHealthConnectDuplicateCheck(
                Long.MAX_VALUE
            )

            assertEquals(
                setOf(baseTimestamp - window, baseTimestamp + window),
                boundedCandidates.map { it.timestamp }.toSet()
            )
            assertEquals(listOf(Long.MIN_VALUE), minimumCandidates.map { it.timestamp })
            assertEquals(listOf(Long.MAX_VALUE), maximumCandidates.map { it.timestamp })
        }
    }
}
