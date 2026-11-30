package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.handwritingtotext.aitricker.core.ocr.OcrEngine
import com.handwritingtotext.aitricker.core.ocr.OcrEngineException
import com.handwritingtotext.aitricker.core.ocr.OcrResult
import com.handwritingtotext.aitricker.core.translate.LanguageDetector
import com.handwritingtotext.aitricker.data.db.AppDatabase
import com.handwritingtotext.aitricker.data.db.ScanDao
import com.handwritingtotext.aitricker.data.db.ScanEntity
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
class ScanRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var scanDao: ScanDao
    private lateinit var engine: FakeOcrEngine
    private val detector = RecordingDetector()
    private lateinit var repository: ScanRepository

    private val page: Uri = Uri.parse("content://test/page-1")

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        scanDao = database.scanDao()
        engine = FakeOcrEngine()
        repository = ScanRepository(
            context = context,
            scanDao = scanDao,
            engine = engine,
            detector = detector,
            loadBitmap = { bitmap() },
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savesTheRecognisedTextWithWordAndCharacterCounts() = runTest {
        engine.result = OcrResult("Hello world\nsecond line", "en")

        val saved = repository.recognize(page)

        assertEquals("Hello world", saved.title)
        assertEquals(4, saved.wordCount)
        assertEquals(23, saved.charCount)
        assertEquals("en", saved.language)
        assertEquals(page.toString(), saved.imageUri)
        assertTrue(saved.id > 0)

        val stored = scanDao.observeActive().first().single()
        assertEquals(saved.id, stored.id)
        assertEquals("Hello world\nsecond line", stored.extractedText)
        assertEquals(4, stored.wordCount)
        assertEquals(23, stored.charCount)
        assertNull(stored.folderId)
    }

    @Test
    fun readsThePageOnDeviceAndKeepsBothScripts() = runTest {
        val mixed = "आज का काम\nFinish the report by 5"
        engine.result = OcrResult(mixed, "hi")

        val saved = repository.recognize(page)

        assertEquals(1, engine.calls)
        assertEquals(mixed, saved.extractedText)
        assertEquals("hi", saved.language)
        assertEquals(mixed, scanDao.observeActive().first().single().extractedText)
    }

    @Test
    fun throwsWhenNoTextIsFoundAndSavesNothing() = runTest {
        engine.result = OcrResult("   \n ", "en")

        val thrown = runCatching { repository.recognize(page) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("No text was found in that image.", thrown?.message)
        assertTrue(scanDao.observeActive().first().isEmpty())
    }

    @Test
    fun surfacesTheReadersMessageWhenThePageCannotBeRead() = runTest {
        engine.failure = OcrEngineException("The page could not be read. Try a sharper photo.")

        val thrown = runCatching { repository.recognize(page) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("The page could not be read. Try a sharper photo.", thrown?.message)
        assertTrue(scanDao.observeActive().first().isEmpty())
    }

    @Test
    fun editingTheTextRefreshesTitleAndCounts() = runTest {
        engine.result = OcrResult("first", "en")
        val saved = repository.recognize(page)

        val updated = repository.updateText(saved.id, "  edited title line\nsecond line ")

        assertEquals("edited title line", updated?.title)
        assertEquals("edited title line\nsecond line", updated?.extractedText)
        assertEquals(5, updated?.wordCount)
        assertEquals(29, updated?.charCount)

        val stored = scanDao.observeActive().first().single()
        assertEquals("edited title line", stored.title)
        assertEquals(5, stored.wordCount)
        assertEquals(29, stored.charCount)
    }

    @Test
    fun editingRefusesEmptyText() = runTest {
        engine.result = OcrResult("first", "en")
        val saved = repository.recognize(page)

        val thrown = runCatching { repository.updateText(saved.id, "   ") }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("The text cannot be empty.", thrown?.message)
        assertEquals("first", scanDao.observeActive().first().single().extractedText)
    }

    @Test
    fun purgeDropsOnlyTrashOlderThanThirtyDays() = runTest {
        val oldId = insertScan("old")
        val recentId = insertScan("recent")
        val cutoff = ScanRepository.trashCutoff()
        scanDao.softDelete(oldId, deletedAt = cutoff - 1_000L)
        scanDao.softDelete(recentId, deletedAt = cutoff + 1_000L)

        val purged = repository.purgeExpiredTrash()

        assertEquals(1, purged)
        assertNull(scanDao.findById(oldId))
        assertEquals("recent", scanDao.findById(recentId)?.extractedText)
    }

    @Test
    fun storesTheDetectedLanguageWithTheScan() = runTest {
        detector.language = "hi"
        engine.result = OcrResult("\u0928\u092e\u0938\u094d\u0924\u0947", "hi")

        val saved = repository.recognize(page)

        assertEquals("hi", saved.detectedLanguage)
        assertEquals("hi", scanDao.observeActive().first().single().detectedLanguage)
        assertEquals(listOf("\u0928\u092e\u0938\u094d\u0924\u0947"), detector.seen)
    }

    @Test
    fun anUndetectedLanguageIsStoredAsNull() = runTest {
        detector.language = null
        engine.result = OcrResult("hello", "en")

        val saved = repository.recognize(page)

        assertNull(saved.detectedLanguage)
        assertNull(scanDao.observeActive().first().single().detectedLanguage)
    }

    @Test
    fun editingTheTextDetectsTheLanguageAgain() = runTest {
        detector.language = "en"
        engine.result = OcrResult("hello", "en")
        val saved = repository.recognize(page)
        detector.language = "hi"

        val updated = repository.updateText(saved.id, "\u0928\u092e\u0938\u094d\u0924\u0947 \u0926\u094b\u0938\u094d\u0924")

        assertEquals("hi", updated?.detectedLanguage)
        assertEquals("hi", scanDao.observeActive().first().single().detectedLanguage)
    }

    private suspend fun insertScan(text: String): Long = scanDao.upsert(
        ScanEntity(
            title = text,
            extractedText = text,
            language = "en",
            wordCount = 1,
            charCount = text.length,
            imageUri = "content://test/$text",
            createdAt = 1L,
        ),
    )

    private fun bitmap(): Bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
}

/** Returns the scripted result, or throws the scripted failure. */
private class FakeOcrEngine(
    var result: OcrResult = OcrResult("", "en"),
    var failure: Throwable? = null,
) : OcrEngine {

    var calls = 0

    override suspend fun recognize(bitmap: Bitmap): OcrResult {
        calls++
        failure?.let { throw it }
        return result
    }
}

private class RecordingDetector(var language: String? = "en") : LanguageDetector {

    val seen = mutableListOf<String>()

    override suspend fun detect(text: String): String? {
        seen.add(text)
        return language
    }
}
