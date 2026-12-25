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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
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
}
