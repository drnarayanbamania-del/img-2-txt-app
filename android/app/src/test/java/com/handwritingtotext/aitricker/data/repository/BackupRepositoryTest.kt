package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.handwritingtotext.aitricker.data.db.AppDatabase
import com.handwritingtotext.aitricker.data.db.FolderDao
import com.handwritingtotext.aitricker.data.db.FolderEntity
import com.handwritingtotext.aitricker.data.db.ScanDao
import com.handwritingtotext.aitricker.data.db.ScanEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var scanDao: ScanDao
    private lateinit var folderDao: FolderDao
    private lateinit var repository: BackupRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        scanDao = database.scanDao()
        folderDao = database.folderDao()
        repository = BackupRepository(context, scanDao, folderDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun aBackupRestoresScansFoldersAndTheirPages() = runTest {
        val folderId = folderDao.upsert(
            FolderEntity(name = "Lecture notes", createdAt = 5L, serverKey = "key-1"),
        )
        scanDao.upsert(
            ScanEntity(
                title = "Page one",
                extractedText = "hello world",
                language = "en",
                detectedLanguage = "hi",
                wordCount = 2,
                charCount = 11,
                imageUri = "content://page-1",
                createdAt = 10L,
                folderId = folderId,
                pageOrder = 0,
            ),
        )

        val json = repository.exportJson().readText()
        assertTrue(json.contains("\"version\": 1"))
        assertTrue(json.contains("Lecture notes"))

        clearDatabase()

        val result = repository.importFromText(json)

        assertEquals(1, result.folders)
        assertEquals(1, result.scans)
        assertEquals(0, result.skipped)

        val folder = folderDao.observeActive().first().single()
        val scan = scanDao.observeActive().first().single()
        assertEquals("Lecture notes", folder.name)
        assertEquals("hello world", scan.extractedText)
        assertEquals("hi", scan.detectedLanguage)
        assertEquals(folder.id, scan.folderId)
        assertEquals(2, scan.wordCount)
        assertEquals(11, scan.charCount)
    }

    @Test
    fun restoringTheSameBackupTwiceAddsNothing() = runTest {
        scanDao.upsert(
            ScanEntity(
                title = "Page one",
                extractedText = "hello",
                language = "en",
                wordCount = 1,
                charCount = 5,
                imageUri = "",
                createdAt = 10L,
            ),
        )
        val json = repository.exportJson().readText()
        clearDatabase()

        val first = repository.importFromText(json)
        val second = repository.importFromText(json)

        assertEquals(1, first.scans)
        assertEquals(0, second.scans)
        assertEquals(1, second.skipped)
        assertEquals(1, scanDao.all().size)
    }

    @Test
    fun deletedScansComeBackIntoTheTrash() = runTest {
        val id = scanDao.upsert(
            ScanEntity(
                title = "Old page",
                extractedText = "bye",
                language = "en",
                wordCount = 1,
                charCount = 3,
                imageUri = "",
                createdAt = 10L,
            ),
        )
        scanDao.softDelete(id, deletedAt = 99L)
        val json = repository.exportJson().readText()

        clearDatabase()
        repository.importFromText(json)

        assertTrue(scanDao.observeActive().first().isEmpty())
        assertEquals(1, scanDao.observeTrash().first().size)
    }

    @Test
    fun refusesAFileThatIsNotABackup() = runTest {
        val thrown = runCatching { repository.importFromText("not a backup") }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("That file is not a backup this app can read.", thrown?.message)
    }

    @Test
    fun refusesABackupFromANewerVersion() = runTest {
        val thrown = runCatching {
            repository.importFromText("{\"version\":99,\"scans\":[]}")
        }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("That backup was made by a newer version of the app.", thrown?.message)
    }

    private suspend fun clearDatabase() {
        scanDao.all().forEach { scanDao.deleteHard(it.id) }
        folderDao.all().forEach { folderDao.deleteHard(it.id) }
    }
}
