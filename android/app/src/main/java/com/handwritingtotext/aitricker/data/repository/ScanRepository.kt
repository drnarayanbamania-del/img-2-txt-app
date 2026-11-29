package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.net.Uri
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.image.ImageEncoder
import com.handwritingtotext.aitricker.core.network.OcrApiService
import com.handwritingtotext.aitricker.core.network.model.OcrRequest
import com.handwritingtotext.aitricker.core.network.model.OcrStatusRequest
import com.handwritingtotext.aitricker.core.network.model.OcrStatusResponse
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
) {

    fun observeScans(): Flow<List<ScanEntity>> = scanDao.observeActive()

    fun observeFolderScans(folderId: Long): Flow<List<ScanEntity>> = scanDao.observeByFolder(folderId)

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
        val imageBase64 = ImageEncoder.toBase64Jpeg(context, uri)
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
            title = titleOf(text),
            extractedText = text,
            language = language,
            wordCount = countWords(text),
            charCount = text.length,
            imageUri = uri.toString(),
            createdAt = System.currentTimeMillis(),
        )
        val id = scanDao.upsert(scan)
        scan.copy(id = id)
    }

    suspend fun softDelete(id: Long) = withContext(Dispatchers.IO) {
        scanDao.softDelete(id, System.currentTimeMillis())
    }

    suspend fun restore(id: Long) = withContext(Dispatchers.IO) { scanDao.restore(id) }

    suspend fun deleteHard(id: Long) = withContext(Dispatchers.IO) { scanDao.deleteHard(id) }

    private fun titleOf(text: String): String =
        text.lineSequence().firstOrNull { it.isNotBlank() }?.trim()?.take(48) ?: "Untitled scan"

    private fun countWords(text: String): Int =
        text.split(WHITESPACE).count { it.isNotBlank() }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}
