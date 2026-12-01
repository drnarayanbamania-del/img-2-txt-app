package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.handwritingtotext.aitricker.core.ocr.OcrLine
import com.handwritingtotext.aitricker.core.ocr.OcrPage
import com.handwritingtotext.aitricker.core.ocr.OcrWord
import com.handwritingtotext.aitricker.core.ocr.PageComposer
import com.handwritingtotext.aitricker.core.ocr.ScriptMerger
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

/**
 * The whole saving path with a reader that returns word/box data: the text asserted here is the
 * text the merger, the row layout and the Devanagari repair produced, after the repository
 * trimmed it and stored it. Everything above [MergingOcrEngine] is production code.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MergedScanPipelineTest {

    private lateinit var database: AppDatabase
    private lateinit var folderDao: FolderDao
    private lateinit var scanDao: ScanDao
    private lateinit var engine: MergingOcrEngine
    private lateinit var scans: ScanRepository
    private lateinit var batches: BatchRepository

    private val detector = LanguageDetector { text ->
        if (ScriptMerger.hasDevanagari(text)) "hi" else "en"
    }

    private val page: Uri = Uri.parse("content://test/mixed-page")

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        folderDao = database.folderDao()
        scanDao = database.scanDao()
        engine = MergingOcrEngine()
        scans = ScanRepository(
            context = context,
            scanDao = scanDao,
            engine = engine,
            detector = detector,
            loadBitmap = { bitmap() },
        )
        batches = BatchRepository(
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
    fun aMixedPageIsSavedWithItsEnglishWordsInsideTheHindiLine() = runTest {
        engine.script(mixedPage())

        val saved = scans.recognize(page)

        // "Total 500" only came from the Latin model, "क ु ल" only from the Devanagari one.
        assertEquals("Total 500 कुल\nInvoice total", saved.extractedText)
        assertEquals("hi", saved.language)
        assertEquals("Total 500 कुल", saved.title)
        assertEquals(5, saved.wordCount)
        assertEquals(27, saved.charCount)
        assertEquals("hi", saved.detectedLanguage)

        val stored = scanDao.observeActive().first().single()
        assertEquals(saved.id, stored.id)
        assertEquals("Total 500 कुल\nInvoice total", stored.extractedText)
        assertEquals(5, stored.wordCount)
        assertEquals(27, stored.charCount)
        assertEquals("hi", stored.detectedLanguage)
    }

    @Test
    fun aSplitDevanagariWordIsSavedRejoined() = runTest {
        engine.script(hindiPage("न म स ् त े"))

        val saved = scans.recognize(page)

        assertEquals("नमस्ते", saved.extractedText)
        assertEquals("hi", saved.language)
        assertEquals("नमस्ते", scanDao.observeActive().first().single().extractedText)
    }

    @Test
    fun realHindiWordsOnThePageAreNotMergedOnTheWayIn() = runTest {
        engine.script(hindiPage("हम ने कहा"))

        val saved = scans.recognize(page)

        assertEquals("हम ने कहा", saved.extractedText)
    }

    @Test
    fun aPageWithNothingReadableFailsInsteadOfSavingBlankText() = runTest {
        engine.script(OcrPage(emptyList()) to OcrPage(emptyList()))

        val thrown = runCatching { scans.recognize(page) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals(PageComposer.NO_TEXT_MESSAGE, thrown?.message)
        assertTrue(scanDao.observeActive().first().isEmpty())
    }

    @Test
    fun everyBatchPageKeepsItsOwnMergedTextAndLanguage() = runTest {
        engine.script(mixedPage(), hindiPage("न म स ् त े"))

        val result = batches.scanBatch(
            listOf(Uri.parse("content://test/one"), Uri.parse("content://test/two")),
            name = "Mixed notes",
        )

        assertEquals(2, result.savedPages)
        assertEquals(0, result.failedPages)

        val saved = scanDao.listByFolder(result.folderId)
        assertEquals(
            listOf("Total 500 कुल\nInvoice total", "नमस्ते"),
            saved.map { it.extractedText },
        )
        assertEquals(listOf("hi", "hi"), saved.map { it.language })
        assertEquals(listOf("hi", "hi"), saved.map { it.detectedLanguage })
        assertEquals(listOf(0, 1), saved.map { it.pageOrder })
    }

    @Test
    fun aPageWithTwoParagraphsIsSavedWithABlankLineBetweenThem() = runTest {
        engine.script(
            OcrPage(emptyList()) to OcrPage(
                listOf(
                    line(text = "पहला पैराग्राफ", top = 10, left = 0, right = 400),
                    line(text = "दूसरा पैराग्राफ", top = 90, left = 0, right = 400),
                ),
            ),
        )

        val saved = scans.recognize(page)

        assertEquals(
            "पहला पैराग्राफ\n\nदूसरा पैराग्राफ",
            saved.extractedText,
        )
    }

    @Test
    fun theMergedTextIsWhatTheCountsAndTitleAreBuiltFrom() = runTest {
        engine.script(mixedPage(), hindiPage("हम ने कहा"))

        val result = batches.scanBatch(
            listOf(Uri.parse("content://test/one"), Uri.parse("content://test/two")),
        )
        val saved = scanDao.listByFolder(result.folderId)

        assertEquals(listOf("Total 500 कुल", "हम ने कहा"), saved.map { it.title })
        assertEquals(listOf(5, 3), saved.map { it.wordCount })
        assertEquals(listOf(27, 9), saved.map { it.charCount })
        assertTrue(saved.all { it.imageUri.startsWith("content://test/") })
    }

    /**
     * One page as the two recognisers return it: the same row read twice. The Latin model has
     * the English words and the numbers, the Devanagari model has the Hindi word — split into
     * letters — plus the line below, which only the Latin model read.
     */
    private fun mixedPage(): Pair<OcrPage, OcrPage> {
        val latin = OcrPage(
            listOf(
                line(
                    text = "Total 500",
                    top = 12,
                    left = 0,
                    right = 800,
                    words = listOf(OcrWord("Total", 0, 90), OcrWord("500", 300, 370)),
                ),
                line(
                    text = "Invoice total",
                    top = 40,
                    left = 0,
                    right = 400,
                    words = listOf(OcrWord("Invoice", 0, 60), OcrWord("total", 70, 130)),
                ),
            ),
        )
        val devanagari = OcrPage(
            listOf(
                line(
                    text = "क ु ल",
                    top = 10,
                    left = 600,
                    right = 700,
                    words = listOf(OcrWord("कु", 600, 650), OcrWord("ल", 650, 700)),
                ),
            ),
        )
        return latin to devanagari
    }

    private fun hindiPage(text: String): Pair<OcrPage, OcrPage> =
        OcrPage(emptyList()) to OcrPage(listOf(line(text = text, top = 10, left = 0, right = 400)))

    private fun line(
        text: String,
        top: Int,
        left: Int,
        right: Int,
        bottom: Int = top + 24,
        words: List<OcrWord> = emptyList(),
    ): OcrLine = OcrLine(
        text = text,
        top = top,
        left = left,
        bottom = bottom,
        right = right,
        words = words,
    )

    private fun bitmap(): Bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
}
