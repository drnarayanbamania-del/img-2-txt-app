package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.net.Uri
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.image.ImageEncoder
import com.handwritingtotext.aitricker.core.network.OcrApiService
import com.handwritingtotext.aitricker.core.network.model.BatchScanRequest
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
 * A batch sends every picked page in one `batchScan` call and keeps the pages in the order
 * they were picked, which is what the released app's folders show.
 */
class BatchRepository(
    private val context: Context,
    private val folderDao: FolderDao,
    private val scanDao: ScanDao,
    private val api: OcrApiService,
    private val deviceIds: DeviceIdStore,
    private val folderRepository: FolderRepository,
    /** Identifies each page's language so every saved page carries its own detection. */
    private val detector: LanguageDetector,
    /** Seam for tests: production always goes through [ImageEncoder]. */
    private val encodeImage: suspend (Uri) -> String = { uri -> ImageEncoder.toBase64Jpeg(context, uri) },
) {

    /**
     * Recognises [pages] into one folder. Throws [OcrException] when the batch as a whole is
     * refused, in which case the empty folder is removed again; single failed pages are
     * counted in [BatchResult.failedPages] and the rest are kept.
     */
    suspend fun scanBatch(
        pages: List<Uri>,
        language: String = "en",
        name: String = defaultName(),
    ): BatchResult = withContext(Dispatchers.IO) {
        if (pages.isEmpty()) throw OcrException("Pick at least one page.")
        if (pages.size > MAX_PAGES) throw OcrException("A batch can hold at most $MAX_PAGES pages.")

        val encoded = pages.map { encodeImage(it) }
        val folder = FolderEntity(
            name = name,
            createdAt = System.currentTimeMillis(),
            serverKey = folderRepository.newServerKey(),
            pool = FolderEntity.Pool.BATCH,
        )
        val folderId = folderDao.upsert(folder)

        val response = runCatching {
            api.batchScan(
                BatchScanRequest(
                    images = encoded,
                    language = language,
                    deviceId = deviceIds.current(),
                    isFirstPage = true,
                    isExistingBatch = false,
                    targetFolderId = folderId,
                    folderKey = folder.serverKey,
                    pool = FolderEntity.Pool.BATCH,
                ),
            )
        }.getOrElse { error ->
            folderDao.deleteHard(folderId)
            throw OcrException(error.message ?: "The batch could not be sent.")
        }

        val results = response.pages
        if (!response.success || results.isNullOrEmpty()) {
            folderDao.deleteHard(folderId)
            throw OcrException(
                response.error ?: response.message ?: "The batch could not be recognised.",
            )
        }

        val byIndex = results.associateBy { it.pageIndex }
        var saved = 0
        var failed = 0
        var firstError: String? = null

        pages.forEachIndexed { index, uri ->
            val page = byIndex[index] ?: results.getOrNull(index)
            val text = page?.text?.trim().orEmpty()
            if (page == null || !page.success || text.isEmpty()) {
                failed++
                if (firstError == null) firstError = page?.error
                return@forEachIndexed
            }
            scanDao.upsert(
                ScanEntity(
                    title = TextMetrics.titleOf(text),
                    extractedText = text,
                    language = language,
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

    companion object {
        /** The Play listing's batch limit. */
        const val MAX_PAGES = 20

        fun defaultName(now: Long = System.currentTimeMillis()): String =
            "Batch " + SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(now))
    }
}
