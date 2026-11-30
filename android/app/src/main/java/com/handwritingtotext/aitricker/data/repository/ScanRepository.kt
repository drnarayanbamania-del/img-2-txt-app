package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.handwritingtotext.aitricker.core.image.ImageEncoder
import com.handwritingtotext.aitricker.core.ocr.OcrEngine
import com.handwritingtotext.aitricker.core.ocr.OcrEngineException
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
    /** On-device reader; both scripts are merged inside it. */
    private val engine: OcrEngine,
    /** Identifies the language of the recognised text so it is stored with the scan. */
    private val detector: LanguageDetector,
    /** Seam for tests: production always goes through [ImageEncoder]. */
    private val loadBitmap: suspend (Uri) -> Bitmap = { uri -> ImageEncoder.toBitmap(context, uri) },
) {

    /** Handed to collaborators (the PDF writer) that need a cache directory. */
    val appContext: Context = context.applicationContext

    fun observeScans(): Flow<List<ScanEntity>> = scanDao.observeActive()

    fun observeFolderScans(folderId: Long): Flow<List<ScanEntity>> = scanDao.observeByFolder(folderId)

    fun observeTrash(): Flow<List<ScanEntity>> = scanDao.observeTrash()

    /**
     * Reads the picked page on device and stores the result. Throws [OcrException] when the
     * page has no readable text.
     */
    suspend fun recognize(uri: Uri): ScanEntity = withContext(Dispatchers.IO) {
        val bitmap = loadBitmap(uri)
        val result = try {
            engine.recognize(bitmap)
        } catch (error: OcrEngineException) {
            throw OcrException(error.message ?: "No text was found in that image.")
        } finally {
            if (!bitmap.isRecycled) bitmap.recycle()
        }

        val text = result.text.trim()
        if (text.isEmpty()) throw OcrException("No text was found in that image.")

        val scan = ScanEntity(
            title = TextMetrics.titleOf(text),
            extractedText = text,
            language = result.language,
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
