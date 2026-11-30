package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.handwritingtotext.aitricker.core.image.ImageEncoder
import com.handwritingtotext.aitricker.core.ocr.OcrEngine
import com.handwritingtotext.aitricker.core.ocr.OcrEngineException
import com.handwritingtotext.aitricker.core.text.TextMetrics
import com.handwritingtotext.aitricker.core.translate.LanguageDetector
import com.handwritingtotext.aitricker.data.db.FolderDao
import com.handwritingtotext.aitricker.data.db.FolderEntity
import com.handwritingtotext.aitricker.data.db.ScanDao
import com.handwritingtotext.aitricker.data.db.ScanEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** What one batch scan produced. */
data class BatchResult(
    val folderId: Long,
    val folderName: String,
    val savedPages: Int,
    val failedPages: Int,
    val firstError: String? = null,
)

/**
 * Reads every picked page on device, one at a time so memory stays flat, and keeps the pages
 * in the order they were picked — which is what the released app's folders show.
 */
class BatchRepository(
    private val context: Context,
    private val folderDao: FolderDao,
    private val scanDao: ScanDao,
    private val folderRepository: FolderRepository,
    /** On-device reader; each page is merged on its own, so a batch may mix scripts. */
    private val engine: OcrEngine,
    /** Identifies each page's language so every saved page carries its own detection. */
    private val detector: LanguageDetector,
    /** Seam for tests: production always goes through [ImageEncoder]. */
    private val loadBitmap: suspend (Uri) -> Bitmap = { uri -> ImageEncoder.toBitmap(context, uri) },
) {

    /**
     * Recognises [pages] into one folder. Throws [OcrException] when nothing could be read, in
     * which case the empty folder is removed again; single failed pages are counted in
     * [BatchResult.failedPages] and the rest are kept.
     */
    suspend fun scanBatch(
        pages: List<Uri>,
        name: String = defaultName(),
    ): BatchResult = withContext(Dispatchers.IO) {
        if (pages.isEmpty()) throw OcrException("Pick at least one page.")
        if (pages.size > MAX_PAGES) throw OcrException("A batch can hold at most $MAX_PAGES pages.")

        val folder = FolderEntity(
            name = name,
            createdAt = System.currentTimeMillis(),
            serverKey = folderRepository.newServerKey(),
            pool = FolderEntity.Pool.BATCH,
        )
        val folderId = folderDao.upsert(folder)

        var saved = 0
        var failed = 0
        var firstError: String? = null

        pages.forEachIndexed { index, uri ->
            val result = runCatching { readPage(uri) }
            result.exceptionOrNull()?.let { error ->
                failed++
                if (firstError == null) {
                    firstError = (error as? OcrException)?.message ?: error.message ?: "unreadable"
                }
                return@forEachIndexed
            }

            val page = result.getOrNull() ?: return@forEachIndexed
            val text = page.text
            val pageLanguage = page.language
            scanDao.upsert(
                ScanEntity(
                    title = TextMetrics.titleOf(text),
                    extractedText = text,
                    language = pageLanguage,
                    // Per page: a batch can mix English and Hindi pages.
                    detectedLanguage = detector.detect(text),
                    wordCount = TextMetrics.wordCount(text),
                    charCount = TextMetrics.charCount(text),
                    imageUri = uri.toString(),
                    createdAt = System.currentTimeMillis() + index,
                    folderId = folderId,
                    pageOrder = index,
                ),
            )
            saved++
        }

        if (saved == 0) {
            folderDao.deleteHard(folderId)
            throw OcrException(firstError ?: "No text was found in those pages.")
        }

        BatchResult(
            folderId = folderId,
            folderName = name,
            savedPages = saved,
            failedPages = failed,
            firstError = firstError,
        )
    }

    private suspend fun readPage(uri: Uri): com.handwritingtotext.aitricker.core.ocr.OcrResult {
        val bitmap = loadBitmap(uri)
        return try {
            val result = engine.recognize(bitmap)
            if (result.text.isBlank()) throw OcrException("unreadable")
            result.copy(text = result.text.trim())
        } catch (error: OcrEngineException) {
            throw OcrException(error.message ?: "unreadable")
        } finally {
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    companion object {
        /** The Play listing's batch limit. */
        const val MAX_PAGES = 20

        fun defaultName(now: Long = System.currentTimeMillis()): String =
            "Batch " + SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(now))
    }
}
