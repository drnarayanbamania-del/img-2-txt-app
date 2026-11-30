package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.translate.LanguageDetector
import com.handwritingtotext.aitricker.core.network.OcrApiService
import com.handwritingtotext.aitricker.core.network.model.BatchScanRequest
import com.handwritingtotext.aitricker.core.network.model.BatchScanResponse
import com.handwritingtotext.aitricker.core.network.model.FlipBookCreateRequest
import com.handwritingtotext.aitricker.core.network.model.FlipBookCreateResponse
import com.handwritingtotext.aitricker.core.network.model.OcrRequest
import com.handwritingtotext.aitricker.core.network.model.OcrResponse
import com.handwritingtotext.aitricker.core.network.model.OcrStatusRequest
import com.handwritingtotext.aitricker.core.network.model.OcrStatusResponse
import com.handwritingtotext.aitricker.core.network.model.PdfExportRequest
import com.handwritingtotext.aitricker.core.network.model.PdfExportResponse
import com.handwritingtotext.aitricker.core.network.model.VerifyPurchaseRequest
import com.handwritingtotext.aitricker.core.network.model.VerifyPurchaseResponse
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
    private lateinit var api: FakeOcrApiService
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
        api = FakeOcrApiService()
        repository = ScanRepository(context, scanDao, api, DeviceIdStore(context), detector) {
            "ZmFrZS1pbWFnZQ=="
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savesTheRecognisedTextWithWordAndCharacterCounts() = runTest {
        api.response = OcrResponse(success = true, text = "Hello world\nsecond line")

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
    fun sendsTheEncodedImageLanguageAndDeviceIdToTheService() = runTest {
        api.response = OcrResponse(success = true, text = "ok")

        repository.recognize(page, language = "hi")

        val request = requireNotNull(api.lastRequest)
        assertEquals("ZmFrZS1pbWFnZQ==", request.imageBase64)
        assertEquals("hi", request.language)
        assertTrue(request.deviceId.isNotBlank())
    }

    @Test
    fun throwsTheServerErrorAndSavesNothingWhenTheScanFails() = runTest {
        api.response = OcrResponse(success = false, error = "Daily limit reached")

        val thrown = runCatching { repository.recognize(page) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("Daily limit reached", thrown?.message)
        assertTrue(scanDao.observeActive().first().isEmpty())
    }

    @Test
    fun throwsAndSavesNothingWhenTheServiceReturnsNoText() = runTest {
        api.response = OcrResponse(success = true, text = "   \n ")

        val thrown = runCatching { repository.recognize(page) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("No text was found in that image.", thrown?.message)
        assertTrue(scanDao.observeActive().first().isEmpty())
    }

    @Test
    fun fallsBackToTheGenericMessageWhenTheServerSendsNoError() = runTest {
        api.response = OcrResponse(success = false, error = null)

        val thrown = runCatching { repository.recognize(page) }.exceptionOrNull()

        assertEquals("No text was found in that image.", thrown?.message)
    }

    @Test
    fun editingTheTextRefreshesTitleAndCounts() = runTest {
        api.response = OcrResponse(success = true, text = "first")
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
        api.response = OcrResponse(success = true, text = "first")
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
        api.response = OcrResponse(success = true, text = "\u0928\u092e\u0938\u094d\u0924\u0947")

        val saved = repository.recognize(page)

        assertEquals("hi", saved.detectedLanguage)
        assertEquals("hi", scanDao.observeActive().first().single().detectedLanguage)
        assertEquals(listOf("\u0928\u092e\u0938\u094d\u0924\u0947"), detector.seen)
    }

    @Test
    fun anUndetectedLanguageIsStoredAsNull() = runTest {
        detector.language = null
        api.response = OcrResponse(success = true, text = "hello")

        val saved = repository.recognize(page)

        assertNull(saved.detectedLanguage)
        assertNull(scanDao.observeActive().first().single().detectedLanguage)
    }

    @Test
    fun editingTheTextDetectsTheLanguageAgain() = runTest {
        detector.language = "en"
        api.response = OcrResponse(success = true, text = "hello")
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
}

private class FakeOcrApiService(var response: OcrResponse = OcrResponse()) : OcrApiService {

    var lastRequest: OcrRequest? = null

    override suspend fun ocrScan(request: OcrRequest): OcrResponse {
        lastRequest = request
        return response
    }

    override suspend fun ocrStatus(request: OcrStatusRequest): OcrStatusResponse =
        error("ocrStatus is not used by ScanRepository.recognize")

    override suspend fun batchScan(request: BatchScanRequest): BatchScanResponse =
        error("batchScan is not used by ScanRepository.recognize")

    override suspend fun flipBookCreate(request: FlipBookCreateRequest): FlipBookCreateResponse =
        error("flipBookCreate is not used by ScanRepository.recognize")

    override suspend fun pdfExport(request: PdfExportRequest): PdfExportResponse =
        error("pdfExport is not used by ScanRepository.recognize")

    override suspend fun verifyPurchase(request: VerifyPurchaseRequest): VerifyPurchaseResponse =
        error("verifyPurchase is not used by ScanRepository.recognize")
}

private class RecordingDetector(var language: String? = "en") : LanguageDetector {

    val seen = mutableListOf<String>()

    override suspend fun detect(text: String): String? {
        seen.add(text)
        return language
    }
}
