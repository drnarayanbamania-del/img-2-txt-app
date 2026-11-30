package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.net.Uri
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.image.ImageEncoder
import com.handwritingtotext.aitricker.core.network.OcrApiService
import com.handwritingtotext.aitricker.core.network.model.OcrRequest
import com.handwritingtotext.aitricker.core.network.model.OcrStatusRequest
import com.handwritingtotext.aitricker.core.network.model.OcrStatusResponse
import com.handwritingtotext.aitricker.core.network.model.PdfExportRequest
import com.handwritingtotext.aitricker.core.network.model.PdfExportResponse
import com.handwritingtotext.aitricker.core.text.TextMetrics
import com.handwritingtotext.aitricker.core.translate.LanguageDetector
import com.handwritingtotext.aitricker.data.db.ScanDao
import com.handwritingtotext.aitricker.data.db.ScanEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class OcrException(message: String) : Exception(message)

class ScanRepository(
    private val context: Context,
    private val scanDao: ScanDao,
    private val api: OcrApiService,
    private val deviceIds: DeviceIdStore,
    /** Identifies the language of the recognised text so it is stored with the scan. */
    private val detector: LanguageDetector,
    /** Seam for tests: production always goes through [ImageEncoder]. */
    private val encodeImage: suspend (Uri) -> String = { uri -> ImageEncoder.toBase64Jpeg(context, uri) },
) {

    /** Handed to collaborators (the PDF writer) that need a cache directory. */
    val appContext: Context = context.applicationContext

    fun observeScans(): Flow<List<ScanEntity>> = scanDao.observeActive()

    fun observeFolderScans(folderId: Long): Flow<List<ScanEntity>> = scanDao.observeByFolder(folderId)

    fun observeTrash(): Flow<List<ScanEntity>> = scanDao.observeTrash()

    suspend fun status(hasActivePurchase: Boolean? = null): OcrStatusResponse = withContext(Dispatchers.IO) {
        api.ocrStatus(
            OcrStatusRequest(
                deviceId = deviceIds.current(),
                legacyDeviceId = deviceIds.legacy(),
                hasActivePurchase = hasActivePurchase,
            ),
        )
    }

    /**
     * Encodes the picked page, sends it for OCR and stores the result. Throws
     * [OcrException] when the service reports a failure or returns no text.
     */
    suspend fun recognize(uri: Uri, language: String = "en"): ScanEntity = withContext(Dispatchers.IO) {
        val imageBase64 = encodeImage(uri)
        val response = api.ocrScan(
            OcrRequest(
                imageBase64 = imageBase64,
                language = language,
                deviceId = deviceIds.current(),
            ),
        )

        val text = response.text?.trim().orEmpty()
        if (!response.success || text.isEmpty()) {
            throw OcrException(response.error ?: "No text was found in that image.")
        }

        val scan = ScanEntity(
            title = TextMetrics.titleOf(text),
            extractedText = text,
            language = language,
            detectedLanguage = detector.detect(text),
            wordCount = TextMetrics.wordCount(text),
            charCount = TextMetrics.charCount(text),
            imageUri = uri.toString(),
            createdAt = System.currentTimeMillis(),
        )
        val id = scanDao.upsert(scan)
        scan.copy(id = id)
    }

    /**
     * Saves the edited text of a scan, refreshing title and counts with it. Returns null
     * when the scan no longer exists.
     */
    suspend fun updateText(id: Long, text: String): ScanEntity? = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) throw OcrException("The text cannot be empty.")
        val existing = scanDao.findById(id) ?: return@withContext null
        val title = TextMetrics.titleOf(trimmed)
        val detected = detector.detect(trimmed)
        scanDao.updateText(
            id = id,
            title = title,
            text = trimmed,
            wordCount = TextMetrics.wordCount(trimmed),
            charCount = TextMetrics.charCount(trimmed),
            detectedLanguage = detected,
        )
        existing.copy(
            title = title,
            extractedText = trimmed,
            detectedLanguage = detected,
            wordCount = TextMetrics.wordCount(trimmed),
            charCount = TextMetrics.charCount(trimmed),
        )
    }

    suspend fun scansInFolder(folderId: Long): List<ScanEntity> = withContext(Dispatchers.IO) {
        scanDao.listByFolder(folderId)
    }

    suspend fun findById(id: Long): ScanEntity? = withContext(Dispatchers.IO) { scanDao.findById(id) }

    /** The server owns the per-day PDF allowance, so ask it before rendering a file. */
    suspend fun reservePdfExport(): PdfExportResponse = withContext(Dispatchers.IO) {
        api.pdfExport(PdfExportRequest(deviceId = deviceIds.current()))
    }

    suspend fun softDelete(id: Long) = withContext(Dispatchers.IO) {
        scanDao.softDelete(id, System.currentTimeMillis())
    }

    suspend fun restore(id: Long) = withContext(Dispatchers.IO) { scanDao.restore(id) }

    suspend fun deleteHard(id: Long) = withContext(Dispatchers.IO) { scanDao.deleteHard(id) }

    /** Drops trash older than the 30-day retention window. Returns how many rows went. */
    suspend fun purgeExpiredTrash(now: Long = System.currentTimeMillis()): Int = withContext(Dispatchers.IO) {
        scanDao.purgeDeletedBefore(trashCutoff(now))
    }

    companion object {
        const val TRASH_RETENTION_DAYS = 30

        private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

        fun trashCutoff(now: Long = System.currentTimeMillis()): Long =
            now - TRASH_RETENTION_DAYS * DAY_MILLIS
    }
}
