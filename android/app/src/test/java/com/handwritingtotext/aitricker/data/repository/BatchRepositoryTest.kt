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
import com.handwritingtotext.aitricker.data.db.FolderDao
import com.handwritingtotext.aitricker.data.db.ScanDao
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
class BatchRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var folderDao: FolderDao
    private lateinit var scanDao: ScanDao
    private lateinit var engine: ScriptedEngine
    private lateinit var repository: BatchRepository

    /** Hindi text is detected as Hindi, text starting with "Readable" as English, rest null. */
    private val detector = LanguageDetector { text ->
        when {
            text.contains("\u0928\u092e\u0938\u094d\u0924\u0947") -> "hi"
            text.startsWith("Readable") -> "en"
            else -> null
        }
    }

    private val pages = listOf(
        Uri.parse("content://test/page-1"),
        Uri.parse("content://test/page-2"),
        Uri.parse("content://test/page-3"),
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        folderDao = database.folderDao()
        scanDao = database.scanDao()
        engine = ScriptedEngine()
        repository = BatchRepository(
            context = context,
            folderDao = folderDao,
            scanDao = scanDao,
            folderRepository = FolderRepository(folderDao),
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
    fun savesEveryPageIntoOneFolderInPickOrder() = runTest {
        engine.script("First page", "Second page")

        val result = repository.scanBatch(pages.take(2), name = "Lecture notes")

        assertEquals("Lecture notes", result.folderName)
        assertEquals(2, result.savedPages)
        assertEquals(0, result.failedPages)

        val folder = requireNotNull(folderDao.findById(result.folderId))
        assertEquals("Lecture notes", folder.name)
        assertEquals("batch", folder.pool)
        assertTrue(folder.serverKey.isNotBlank())

        val saved = scanDao.listByFolder(result.folderId)
        assertEquals(listOf("First page", "Second page"), saved.map { it.extractedText })
        assertEquals(listOf(0, 1), saved.map { it.pageOrder })
        assertEquals(2, scanDao.observeActive().first().size)
    }

    @Test
    fun readsEachPageOnDeviceOnce() = runTest {
        engine.script("Only page")

        repository.scanBatch(pages.take(1))

        assertEquals(1, engine.calls)
    }

    @Test
    fun keepsTheReadablePagesWhenSomeFail() = runTest {
        engine.script("Readable", Failure, "Also readable")

        val result = repository.scanBatch(pages)

        assertEquals(2, result.savedPages)
        assertEquals(1, result.failedPages)
        assertEquals("unreadable", result.firstError)
        assertEquals(listOf(0, 2), scanDao.listByFolder(result.folderId).map { it.pageOrder })
    }

    @Test
    fun removesTheFolderWhenNoPageHasText() = runTest {
        engine.script(Failure, Failure)

        val thrown = runCatching { repository.scanBatch(pages.take(2)) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("unreadable", thrown?.message)
        assertTrue(folderDao.observeActive().first().isEmpty())
    }

    @Test
    fun removesTheFolderWhenThePageComesBackBlank() = runTest {
        engine.script("   ", "  \n ")

        val thrown = runCatching { repository.scanBatch(pages.take(2)) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertTrue(folderDao.observeActive().first().isEmpty())
    }

    @Test
    fun refusesMorePagesThanTheBatchLimit() = runTest {
        val tooMany = (0..BatchRepository.MAX_PAGES).map { Uri.parse("content://test/$it") }

        val thrown = runCatching { repository.scanBatch(tooMany) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("A batch can hold at most 20 pages.", thrown?.message)
        assertEquals(0, engine.calls)
    }

    @Test
    fun detectsEachPagesLanguageAndStoresItOnThatPage() = runTest {
        engine.script("Readable page", "\u0928\u092e\u0938\u094d\u0924\u0947", "Readable again")

        val result = repository.scanBatch(pages)

        val saved = scanDao.listByFolder(result.folderId)
        assertEquals(
            listOf("Readable page", "\u0928\u092e\u0938\u094d\u0924\u0947", "Readable again"),
            saved.map { it.extractedText },
        )
        assertEquals(listOf("en", "hi", "en"), saved.map { it.detectedLanguage })
    }

    @Test
    fun aPageWhoseLanguageCannotBeDetectedIsStillSaved() = runTest {
        engine.script("???", "Readable")

        val result = repository.scanBatch(pages.take(2))

        assertEquals(2, result.savedPages)
        assertEquals(listOf(null, "en"), scanDao.listByFolder(result.folderId).map { it.detectedLanguage })
    }

    /**
     * A mixed page comes out of the reader already merged; the batch keeps it as one page and
     * records Hindi because the page has Devanagari.
     */
    @Test
    fun keepsAMixedHindiEnglishPageAsOnePage() = runTest {
        engine.script(OcrResult("\u0928\u092e\u0938\u094d\u0924\u0947\nInvoice total", "hi"))

        val result = repository.scanBatch(pages.take(1))

        val saved = scanDao.listByFolder(result.folderId).single()
        assertEquals("\u0928\u092e\u0938\u094d\u0924\u0947\nInvoice total", saved.extractedText)
        assertEquals("hi", saved.language)
        assertEquals("hi", saved.detectedLanguage)
    }

    private fun bitmap(): Bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
}

/** One scripted result (or failure) per page, consumed in pick order. */
private class ScriptedEngine : OcrEngine {

    private val queue = ArrayDeque<Any>()

    var calls = 0

    override suspend fun recognize(bitmap: Bitmap): OcrResult {
        calls++
        if (queue.isEmpty()) throw OcrEngineException("unreadable")
        return when (val next = queue.removeFirst()) {
            is OcrResult -> next
            is String -> OcrResult(next, if (next.any { it.code in 0x0900..0x097F }) "hi" else "en")
            else -> throw OcrEngineException("unreadable")
        }
    }

    fun script(vararg results: Any) {
        queue.clear()
        results.forEach { queue.addLast(it) }
    }
}

/** Marker used by [ScriptedEngine] to fail a page. */
private object Failure
