package com.cemcakmak.hydrotracker.data.backup

import android.app.Application
import android.net.Uri
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.data.database.HydroTrackerDatabase
import com.cemcakmak.hydrotracker.data.database.dao.WaterIntakeDao
import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import com.cemcakmak.hydrotracker.data.database.repository.WaterIntakeRepository
import com.cemcakmak.hydrotracker.data.models.EntrySource
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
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
class DataBackupManagerTest {

    private lateinit var context: Application
    private lateinit var database: HydroTrackerDatabase
    private lateinit var repository: WaterIntakeRepository
    private val backupFiles = mutableListOf<File>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            HydroTrackerDatabase::class.java
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        repository = WaterIntakeRepository(
            waterIntakeDao = database.waterIntakeDao(),
            dailySummaryDao = database.dailySummaryDao(),
            userRepository = UserRepository(context),
            context = context
        )
    }

    @After
    fun tearDown() {
        database.close()
        backupFiles.forEach(File::delete)
    }

    @Test
    fun `JSON restore preserves close entries and repeated restore is idempotent`() = runBlocking {
        val uri = export(
            entries = listOf(
                entry(timestamp = BASE_TIMESTAMP),
                entry(timestamp = BASE_TIMESTAMP + 3 * 60 * 1000L)
            ),
            format = DataBackupManager.BackupFormat.JSON
        )
        database.waterIntakeDao().deleteAllEntries()

        val firstImport = import(uri)
        val secondImport = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 2, skipped = 0), firstImport)
        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 2), secondImport)
        assertStoredEntries(expectedCount = 2, expectedAmount = 500.0)
    }

    @Test
    fun `CSV restore preserves entries at the old fuzzy boundaries`() = runBlocking {
        val uri = export(
            entries = listOf(
                entry(timestamp = BASE_TIMESTAMP, amount = 250.0),
                entry(timestamp = BASE_TIMESTAMP + 5 * 60 * 1000L, amount = 260.0)
            ),
            format = DataBackupManager.BackupFormat.CSV
        )
        database.waterIntakeDao().deleteAllEntries()

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 2, skipped = 0), result)
        assertStoredEntries(expectedCount = 2, expectedAmount = 510.0)
    }

    @Test
    fun `CSV identical rows survive a fresh restore and repeated restore`() = runBlocking {
        val identicalEntry = entry(timestamp = BASE_TIMESTAMP, note = "Same contents")
        val uri = export(
            entries = listOf(identicalEntry, identicalEntry),
            format = DataBackupManager.BackupFormat.CSV
        )
        database.waterIntakeDao().deleteAllEntries()

        val firstImport = import(uri)
        val secondImport = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 2, skipped = 0), firstImport)
        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 2), secondImport)
        assertStoredEntries(expectedCount = 2, expectedAmount = 500.0)
    }

    @Test
    fun `CSV CRLF record separators remain compatible`() = runBlocking {
        val uri = export(
            entries = listOf(
                entry(timestamp = BASE_TIMESTAMP, note = "First"),
                entry(timestamp = BASE_TIMESTAMP + 1000L, note = "Second, with comma")
            ),
            format = DataBackupManager.BackupFormat.CSV
        )
        val csvFile = backupFiles.last()
        csvFile.writeText(csvFile.readText().replace("\n", "\r\n"))
        database.waterIntakeDao().deleteAllEntries()

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 2, skipped = 0), result)
        assertStoredEntries(expectedCount = 2, expectedAmount = 500.0)
    }

    @Test
    fun `restore preserves identical rows using occurrence counts`() = runBlocking {
        val identicalEntry = entry(timestamp = BASE_TIMESTAMP, note = "Same contents")
        val uri = export(
            entries = listOf(identicalEntry, identicalEntry),
            format = DataBackupManager.BackupFormat.JSON
        )
        database.waterIntakeDao().deleteAllEntries()
        database.waterIntakeDao().insertEntry(identicalEntry)

        val mergeResult = import(uri)
        val repeatedResult = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 1, skipped = 1), mergeResult)
        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 2), repeatedResult)
        assertStoredEntries(expectedCount = 2, expectedAmount = 500.0)
    }

    @Test
    fun `interrupted restore can be resumed without duplicates or data loss`() = runBlocking {
        val identicalEntry = entry(timestamp = BASE_TIMESTAMP, note = "Identical")
        val uri = export(
            entries = listOf(identicalEntry, identicalEntry),
            format = DataBackupManager.BackupFormat.JSON
        )
        database.waterIntakeDao().deleteAllEntries()
        val workingDao = database.waterIntakeDao()
        var insertAttempts = 0
        val interruptedDao = object : WaterIntakeDao by workingDao {
            override suspend fun insertEntry(entry: WaterIntakeEntry): Long {
                insertAttempts++
                if (insertAttempts == 2) {
                    throw IllegalStateException("Expected interrupted restore")
                }
                return workingDao.insertEntry(entry)
            }
        }
        val interruptedRepository = WaterIntakeRepository(
            waterIntakeDao = interruptedDao,
            dailySummaryDao = database.dailySummaryDao(),
            userRepository = UserRepository(context),
            context = context
        )

        val interruptedResult = DataBackupManager.import(context, interruptedRepository, uri)
        val resumedResult = import(uri)

        assertTrue(interruptedResult.isFailure)
        assertEquals(DataBackupManager.DataImportResult(imported = 1, skipped = 1), resumedResult)
        assertStoredEntries(expectedCount = 2, expectedAmount = 500.0)
    }

    @Test
    fun `CSV reimport recognises null and blank notes without duplicating entries`() = runBlocking {
        val uri = export(
            entries = listOf(
                entry(timestamp = BASE_TIMESTAMP, note = null),
                entry(timestamp = BASE_TIMESTAMP + 1, note = ""),
                entry(timestamp = BASE_TIMESTAMP + 2, note = "   ")
            ),
            format = DataBackupManager.BackupFormat.CSV
        )

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 3), result)
        assertStoredEntries(expectedCount = 3, expectedAmount = 750.0)
    }

    @Test
    fun `CSV quoted multiline fields round trip without splitting records`() = runBlocking {
        val multilineNote = "First line\nSecond, \"quoted\"\r\nThird line"
        val original = entry(
            timestamp = BASE_TIMESTAMP,
            note = multilineNote,
            containerType = "Glass\nLarge"
        )
        val uri = export(
            entries = listOf(original),
            format = DataBackupManager.BackupFormat.CSV
        )
        database.waterIntakeDao().deleteAllEntries()

        val firstImport = import(uri)
        val secondImport = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 1, skipped = 0), firstImport)
        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 1), secondImport)
        val restored = database.waterIntakeDao().getAllEntriesSync().single()
        assertEquals(multilineNote, restored.note)
        assertEquals("Glass\nLarge", restored.containerType)
    }

    @Test
    fun `external existing entries keep their source and visibility during restore`() = runBlocking {
        val visible = entry(timestamp = BASE_TIMESTAMP)
        val hidden = entry(timestamp = BASE_TIMESTAMP + 1000L)
        val uri = export(
            entries = listOf(visible, hidden),
            format = DataBackupManager.BackupFormat.JSON
        )
        database.waterIntakeDao().deleteAllEntries()
        database.waterIntakeDao().insertEntries(
            listOf(
                visible.copy(source = EntrySource.HEALTH_CONNECT_EXTERNAL),
                hidden.copy(source = EntrySource.HEALTH_CONNECT_EXTERNAL, isHidden = true)
            )
        )

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 2), result)
        val storedEntries = database.waterIntakeDao().getAllEntriesSync()
        assertEquals(2, storedEntries.size)
        assertTrue(storedEntries.all { it.source == EntrySource.HEALTH_CONNECT_EXTERNAL })
        assertFalse(storedEntries.single { it.timestamp == visible.timestamp }.isHidden)
        assertTrue(storedEntries.single { it.timestamp == hidden.timestamp }.isHidden)
    }

    @Test
    fun `export excludes external and hidden entries before a fresh restore`() = runBlocking {
        val local = entry(timestamp = BASE_TIMESTAMP)
        val restored = entry(timestamp = BASE_TIMESTAMP + 1000L).copy(
            source = EntrySource.HEALTH_CONNECT_RESTORED
        )
        val external = entry(timestamp = BASE_TIMESTAMP + 2000L).copy(
            source = EntrySource.HEALTH_CONNECT_EXTERNAL
        )
        val hidden = entry(timestamp = BASE_TIMESTAMP + 3000L, isHidden = true)
        val uri = export(
            entries = listOf(local, restored, external, hidden),
            format = DataBackupManager.BackupFormat.JSON,
            expectedExportCount = 2
        )
        database.waterIntakeDao().deleteAllEntries()

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 2, skipped = 0), result)
        val storedEntries = database.waterIntakeDao().getAllEntriesSync()
        assertEquals(setOf(local.timestamp, restored.timestamp), storedEntries.map { it.timestamp }.toSet())
        assertTrue(storedEntries.all { it.source == EntrySource.LOCAL })
    }

    @Test
    fun `recalculated user day does not cause a repeated restore to duplicate an entry`() = runBlocking {
        val uri = export(
            entries = listOf(entry(timestamp = BASE_TIMESTAMP)),
            format = DataBackupManager.BackupFormat.JSON
        )
        database.waterIntakeDao().deleteAllEntries()
        import(uri)
        val recalculatedEntries = database.waterIntakeDao().getAllEntriesSync().map {
            it.copy(date = "2026-12-23")
        }
        database.waterIntakeDao().updateEntries(recalculatedEntries)

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 0, skipped = 1), result)
        assertStoredEntries(expectedCount = 1, expectedAmount = 250.0)
    }

    @Test
    fun `same timestamp and amount with different metadata remain distinct`() = runBlocking {
        val uri = export(
            entries = listOf(
                entry(timestamp = BASE_TIMESTAMP, note = "First", containerType = "Glass"),
                entry(timestamp = BASE_TIMESTAMP, note = "Second", containerType = "Bottle")
            ),
            format = DataBackupManager.BackupFormat.JSON
        )
        database.waterIntakeDao().deleteAllEntries()

        val result = import(uri)

        assertEquals(DataBackupManager.DataImportResult(imported = 2, skipped = 0), result)
        assertStoredEntries(expectedCount = 2, expectedAmount = 500.0)
    }

    private suspend fun export(
        entries: List<WaterIntakeEntry>,
        format: DataBackupManager.BackupFormat,
        expectedExportCount: Int = entries.size
    ): Uri {
        database.waterIntakeDao().insertEntries(entries)
        val extension = if (format == DataBackupManager.BackupFormat.JSON) "json" else "csv"
        val file = File(context.cacheDir, "backup-${System.nanoTime()}.$extension")
        backupFiles += file
        val uri = Uri.fromFile(file)
        val result = DataBackupManager.export(context, repository, uri, format).getOrThrow()
        assertEquals(expectedExportCount, result)
        return uri
    }

    private suspend fun import(uri: Uri): DataBackupManager.DataImportResult =
        DataBackupManager.import(context, repository, uri).getOrThrow()

    private suspend fun assertStoredEntries(expectedCount: Int, expectedAmount: Double) {
        val storedEntries = database.waterIntakeDao().getAllEntriesSync()
        assertEquals(expectedCount, storedEntries.size)
        assertEquals(expectedAmount, storedEntries.sumOf { it.amount }, 0.0)
    }

    private fun entry(
        timestamp: Long,
        amount: Double = 250.0,
        note: String? = null,
        containerType: String = "Glass",
        isHidden: Boolean = false
    ) = WaterIntakeEntry(
        amount = amount,
        timestamp = timestamp,
        date = "2026-12-24",
        containerType = containerType,
        containerVolume = amount,
        note = note,
        beverageType = "WATER",
        isHidden = isHidden
    )

    private companion object {
        const val BASE_TIMESTAMP = 1_780_000_000_000L
    }
}
