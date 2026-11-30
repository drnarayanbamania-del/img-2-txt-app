package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.network.OcrApiService
import com.handwritingtotext.aitricker.core.network.model.BatchPageResult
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
import com.handwritingtotext.aitricker.core.translate.LanguageDetector
import com.handwritingtotext.aitricker.data.db.AppDatabase
import com.handwritingtotext.aitricker.data.db.FolderDao
import com.handwritingtotext.aitricker.data.db.ScanDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    private lateinit var api: FakeBatchApiService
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
        api = FakeBatchApiService()
        repository = BatchRepository(
            context = context,
            folderDao = folderDao,
            scanDao = scanDao,
            api = api,
            deviceIds = DeviceIdStore(context),
            folderRepository = FolderRepository(folderDao),
            detector = detector,
        ) { "aW1n" }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savesEveryPageIntoOneFolderInPickOrder() = runTest {
        api.response = responseWith("First page", "Second page")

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
    fun sendsTheFolderIdentityWithTheBatch() = runTest {
        api.response = responseWith("Only page")

        val result = repository.scanBatch(pages.take(1), language = "hi")

        val request = requireNotNull(api.lastRequest)
        assertEquals(1, request.images.size)
        assertEquals("hi", request.language)
        assertEquals(result.folderId, request.targetFolderId)
        assertNotNull(request.folderKey)
        assertEquals("batch", request.pool)
        assertTrue(request.isFirstPage)
        assertTrue(request.deviceId.isNotBlank())
    }

    @Test
    fun keepsTheReadablePagesWhenSomeFail() = runTest {
        api.response = responseWith("Readable", null, "Also readable")

        val result = repository.scanBatch(pages)

        assertEquals(2, result.savedPages)
        assertEquals(1, result.failedPages)
        assertEquals("unreadable", result.firstError)
        assertEquals(listOf(0, 2), scanDao.listByFolder(result.folderId).map { it.pageOrder })
    }

    @Test
    fun removesTheFolderWhenTheServiceRefusesTheBatch() = runTest {
        api.response = BatchScanResponse(success = false, error = "Daily limit reached")

        val thrown = runCatching { repository.scanBatch(pages.take(2)) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("Daily limit reached", thrown?.message)
        assertTrue(folderDao.observeActive().first().isEmpty())
        assertTrue(scanDao.observeActive().first().isEmpty())
    }

    @Test
    fun removesTheFolderWhenNoPageHasText() = runTest {
        api.response = responseWith(null, null)

        val thrown = runCatching { repository.scanBatch(pages.take(2)) }.exceptionOrNull()

        assertEquals("unreadable", thrown?.message)
        assertTrue(folderDao.observeActive().first().isEmpty())
    }

    @Test
    fun refusesMorePagesThanTheBatchLimit() = runTest {
        val tooMany = (0..BatchRepository.MAX_PAGES).map { Uri.parse("content://test/$it") }

        val thrown = runCatching { repository.scanBatch(tooMany) }.exceptionOrNull()

        assertTrue(thrown is OcrException)
        assertEquals("A batch can hold at most 20 pages.", thrown?.message)
        assertEquals(null, api.lastRequest)
    }

    @Test
    fun detectsEachPagesLanguageAndStoresItOnThatPage() = runTest {
        api.response = responseWith("Readable page", "\u0928\u092e\u0938\u094d\u0924\u0947", "Readable again")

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
        api.response = responseWith("???", "Readable")

        val result = repository.scanBatch(pages.take(2))

        assertEquals(2, result.savedPages)
        assertEquals(listOf(null, "en"), scanDao.listByFolder(result.folderId).map { it.detectedLanguage })
    }

    private fun responseWith(vararg texts: String?): BatchScanResponse = BatchScanResponse(
        success = true,
        pages = texts.mapIndexed { index, text ->
            BatchPageResult(
                pageIndex = index,
                success = text != null,
                text = text,
                error = if (text == null) "unreadable" else null,
            )
        },
    )
}

private class FakeBatchApiService : OcrApiService {

    var response: BatchScanResponse = BatchScanResponse()
    var lastRequest: BatchScanRequest? = null

    override suspend fun batchScan(request: BatchScanRequest): BatchScanResponse {
        lastRequest = request
        return response
    }

    override suspend fun ocrScan(request: OcrRequest): OcrResponse = error("not used")

    override suspend fun ocrStatus(request: OcrStatusRequest): OcrStatusResponse = error("not used")

    override suspend fun flipBookCreate(request: FlipBookCreateRequest): FlipBookCreateResponse =
        error("not used")

    override suspend fun pdfExport(request: PdfExportRequest): PdfExportResponse = error("not used")

    override suspend fun verifyPurchase(request: VerifyPurchaseRequest): VerifyPurchaseResponse =
        error("not used")
}
