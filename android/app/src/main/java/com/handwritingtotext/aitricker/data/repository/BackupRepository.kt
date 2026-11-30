package com.handwritingtotext.aitricker.data.repository

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.handwritingtotext.aitricker.core.text.TextMetrics
import com.handwritingtotext.aitricker.data.db.FolderDao
import com.handwritingtotext.aitricker.data.db.FolderEntity
import com.handwritingtotext.aitricker.data.db.ScanDao
import com.handwritingtotext.aitricker.data.db.ScanEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Exports every scan and folder as one JSON file and reads it back. Folders are referenced
 * by their position in the file, because local ids mean nothing on another device.
 *
 * Restore never overwrites: a scan already present (same creation time and title) is
 * skipped, so restoring the same backup twice does not duplicate anything.
 */
class BackupRepository(
    private val context: Context,
    private val scanDao: ScanDao,
    private val folderDao: FolderDao,
) {

    /** All fields nullable: a hand-edited or older file must not crash the parser. */
    data class FolderRecord(
        val name: String? = null,
        val createdAt: Long? = null,
        val isDeleted: Boolean? = null,
        val deletedAt: Long? = null,
        val serverKey: String? = null,
        val pool: String? = null,
    )

    data class ScanRecord(
        val title: String? = null,
        val text: String? = null,
        val language: String? = null,
        val detectedLanguage: String? = null,
        val imageUri: String? = null,
        val createdAt: Long? = null,
        val isDeleted: Boolean? = null,
        val deletedAt: Long? = null,
        val folderIndex: Int? = null,
        val pageOrder: Int? = null,
    )

    data class Payload(
        val version: Int = VERSION,
        val exportedAt: Long? = null,
        val folders: List<FolderRecord>? = null,
        val scans: List<ScanRecord>? = null,
    )

    data class Result(val folders: Int, val scans: Int, val skipped: Int)

    suspend fun exportJson(): File = withContext(Dispatchers.IO) {
        val folders = folderDao.all()
        val scans = scanDao.all()
        val positionById = folders.mapIndexed { index, folder -> folder.id to index }.toMap()

        val payload = Payload(
            exportedAt = System.currentTimeMillis(),
            folders = folders.map {
                FolderRecord(
                    name = it.name,
                    createdAt = it.createdAt,
                    isDeleted = it.isDeleted,
                    deletedAt = it.deletedAt,
                    serverKey = it.serverKey,
                    pool = it.pool,
                )
            },
            scans = scans.map {
                ScanRecord(
                    title = it.title,
                    text = it.extractedText,
                    language = it.language,
                    detectedLanguage = it.detectedLanguage,
                    imageUri = it.imageUri,
                    createdAt = it.createdAt,
                    isDeleted = it.isDeleted,
                    deletedAt = it.deletedAt,
                    folderIndex = it.folderId?.let(positionById::get),
                    pageOrder = it.pageOrder,
                )
            },
        )

        val directory = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(directory, "handwriting-backup.json")
        file.writeText(GsonBuilder().setPrettyPrinting().create().toJson(payload))
        file
    }

    suspend fun importJson(uri: Uri): Result {
        val json = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes().toString(Charsets.UTF_8)
            }
        } ?: throw OcrException("That file could not be opened.")
        return importFromText(json)
    }

    /** The parser, split out so it can be exercised without a document provider. */
    suspend fun importFromText(json: String): Result = withContext(Dispatchers.IO) {

        val payload = runCatching { Gson().fromJson(json, Payload::class.java) }.getOrNull()
            ?: throw OcrException("That file is not a backup this app can read.")
        if ((payload.version ?: 0) > VERSION) {
            throw OcrException("That backup was made by a newer version of the app.")
        }

        val restoredFolderIds = ArrayList<Long>()
        payload.folders.orEmpty().forEach { record ->
            val id = folderDao.upsert(
                FolderEntity(
                    name = record.name?.trim().takeUnless { it.isNullOrEmpty() } ?: "Restored folder",
                    createdAt = record.createdAt ?: System.currentTimeMillis(),
                    isDeleted = record.isDeleted ?: false,
                    deletedAt = record.deletedAt,
                    serverKey = record.serverKey?.takeUnless { it.isBlank() } ?: newServerKey(),
                    pool = record.pool ?: FolderEntity.Pool.BATCH,
                ),
            )
            restoredFolderIds.add(id)
        }

        var restored = 0
        var skipped = 0
        payload.scans.orEmpty().forEach { record ->
            val text = record.text?.trim().orEmpty()
            if (text.isEmpty()) {
                skipped++
                return@forEach
            }
            val title = record.title?.trim().takeUnless { it.isNullOrEmpty() } ?: TextMetrics.titleOf(text)
            val createdAt = record.createdAt ?: System.currentTimeMillis()
            if (scanDao.countByCreatedAtAndTitle(createdAt, title) > 0) {
                skipped++
                return@forEach
            }
            scanDao.upsert(
                ScanEntity(
                    title = title,
                    extractedText = text,
                    language = record.language ?: "en",
                    detectedLanguage = record.detectedLanguage,
                    wordCount = TextMetrics.wordCount(text),
                    charCount = TextMetrics.charCount(text),
                    imageUri = record.imageUri.orEmpty(),
                    createdAt = createdAt,
                    isDeleted = record.isDeleted ?: false,
                    deletedAt = record.deletedAt,
                    folderId = record.folderIndex?.let(restoredFolderIds::getOrNull),
                    pageOrder = record.pageOrder ?: 0,
                ),
            )
            restored++
        }

        Result(folders = restoredFolderIds.size, scans = restored, skipped = skipped)
    }

    private fun newServerKey(): String = UUID.randomUUID().toString().replace("-", "")

    companion object {
        const val VERSION = 1
    }
}
