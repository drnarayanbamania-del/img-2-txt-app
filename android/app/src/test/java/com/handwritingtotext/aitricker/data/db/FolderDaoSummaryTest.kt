package com.handwritingtotext.aitricker.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FolderDaoSummaryTest {

    private lateinit var database: AppDatabase
    private lateinit var folderDao: FolderDao
    private lateinit var scanDao: ScanDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        folderDao = database.folderDao()
        scanDao = database.scanDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun summaryCountsOnlyLivePagesAndSumsTheirWords() = runTest {
        val folderId = newFolder("Batch 1")
        insertPage(folderId, pageOrder = 0, words = 2, imageUri = "content://page-1")
        insertPage(folderId, pageOrder = 1, words = 3, imageUri = "content://page-2")
        insertPage(folderId, pageOrder = 2, words = 99, imageUri = "content://deleted", deleted = true)

        val summaries = folderDao.observeSummaries().first()

        assertEquals(1, summaries.size)
        val summary = summaries.single()
        assertEquals(folderId, summary.folderId)
        assertEquals(2, summary.pageCount)
        assertEquals(5, summary.wordCount)
        assertEquals("content://page-1", summary.previewImageUri)
    }

    @Test
    fun summaryIsEmptyForAFolderWithNoPages() = runTest {
        newFolder("Empty folder")

        val summary = folderDao.observeSummaries().first().single()

        assertEquals(0, summary.pageCount)
        assertEquals(0, summary.wordCount)
        assertNull(summary.previewImageUri)
    }

    @Test
    fun softDeletedFolderLeavesTheSummaryList() = runTest {
        val folderId = newFolder("Batch 1")
        insertPage(folderId, pageOrder = 0, words = 1, imageUri = "content://page-1")

        folderDao.softDelete(folderId, deletedAt = 1_000L)

        assertTrue(folderDao.observeSummaries().first().isEmpty())
    }

    @Test
    fun restoredFolderAndPagesComeBack() = runTest {
        val folderId = newFolder("Batch 1")
        val scanId = insertPage(folderId, pageOrder = 0, words = 1, imageUri = "content://page-1")

        scanDao.softDelete(scanId, deletedAt = 1_000L)
        assertTrue(scanDao.observeActive().first().isEmpty())

        scanDao.restore(scanId)

        assertEquals(1, scanDao.observeActive().first().size)
        assertEquals(1, folderDao.observeSummaries().first().single().pageCount)
    }

    @Test
    fun pagesAreReturnedInPageOrder() = runTest {
        val folderId = newFolder("Batch 1")
        insertPage(folderId, pageOrder = 2, words = 1, imageUri = "content://third")
        insertPage(folderId, pageOrder = 0, words = 1, imageUri = "content://first")
        insertPage(folderId, pageOrder = 1, words = 1, imageUri = "content://second")

        val pages = scanDao.observeByFolder(folderId).first()

        assertEquals(
            listOf("content://first", "content://second", "content://third"),
            pages.map { it.imageUri },
        )
    }

    private suspend fun newFolder(name: String): Long = folderDao.upsert(
        FolderEntity(name = name, createdAt = 1L, serverKey = name.lowercase().replace(" ", "-")),
    )

    @Test
    fun summaryListsTheDistinctLanguagesOfItsPages() = runTest {
        val folderId = newFolder("Batch 2")
        insertPage(folderId, pageOrder = 0, words = 1, imageUri = "content://p1", detected = "hi")
        insertPage(folderId, pageOrder = 1, words = 1, imageUri = "content://p2", detected = "hi")
        insertPage(folderId, pageOrder = 2, words = 1, imageUri = "content://p3", detected = "en")

        val summary = folderDao.observeSummaries().first().single()

        val codes = summary.languageCodes.orEmpty().split(",").map { it.trim() }.toSet()
        assertEquals(setOf("hi", "en"), codes)
    }

    @Test
    fun summaryFallsBackToTheStoredLanguageWhenNothingWasDetected() = runTest {
        val folderId = newFolder("Batch 3")
        insertPage(folderId, pageOrder = 0, words = 1, imageUri = "content://p1")

        assertEquals("en", folderDao.observeSummaries().first().single().languageCodes)
    }

    private suspend fun insertPage(
        folderId: Long,
        pageOrder: Int,
        words: Int,
        imageUri: String,
        deleted: Boolean = false,
        detected: String? = null,
    ): Long = scanDao.upsert(
        ScanEntity(
            title = "Page $pageOrder",
            extractedText = "word ".repeat(words).trim(),
            language = "en",
            detectedLanguage = detected,
            wordCount = words,
            charCount = 5 * words,
            imageUri = imageUri,
            createdAt = pageOrder.toLong(),
            isDeleted = deleted,
            deletedAt = if (deleted) 1_000L else null,
            folderId = folderId,
            pageOrder = pageOrder,
        ),
    )
}
