package com.handwritingtotext.aitricker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {

    @Query("SELECT * FROM scans WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scans WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeTrash(): Flow<List<ScanEntity>>

    @Query(
        "SELECT * FROM scans WHERE folderId = :folderId AND isDeleted = 0 " +
            "ORDER BY pageOrder ASC, createdAt ASC",
    )
    fun observeByFolder(folderId: Long): Flow<List<ScanEntity>>

    @Query(
        "SELECT * FROM scans WHERE folderId = :folderId AND isDeleted = 0 " +
            "ORDER BY pageOrder ASC, createdAt ASC",
    )
    suspend fun listByFolder(folderId: Long): List<ScanEntity>

    /** Every row, deleted ones included, for the JSON backup. */
    @Query("SELECT * FROM scans ORDER BY createdAt ASC")
    suspend fun all(): List<ScanEntity>

    @Query("SELECT * FROM scans WHERE id = :id")
    suspend fun findById(id: Long): ScanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(scan: ScanEntity): Long

    @Update
    suspend fun update(scan: ScanEntity)

    /** Editing the recognised text keeps the stored counts and detected language in step. */
    @Query(
        "UPDATE scans SET extractedText = :text, title = :title, " +
            "wordCount = :wordCount, charCount = :charCount, " +
            "detectedLanguage = :detectedLanguage WHERE id = :id",
    )
    suspend fun updateText(
        id: Long,
        title: String,
        text: String,
        wordCount: Int,
        charCount: Int,
        detectedLanguage: String?,
    )

    @Query("SELECT COUNT(*) FROM scans WHERE createdAt = :createdAt AND title = :title")
    suspend fun countByCreatedAtAndTitle(createdAt: Long, title: String): Int

    @Query("UPDATE scans SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDelete(id: Long, deletedAt: Long)

    @Query("UPDATE scans SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM scans WHERE id = :id")
    suspend fun deleteHard(id: Long)

    /** Rows in the trash older than the retention cutoff. */
    @Query("DELETE FROM scans WHERE isDeleted = 1 AND deletedAt IS NOT NULL AND deletedAt <= :cutoff")
    suspend fun purgeDeletedBefore(cutoff: Long): Int

    @Query("SELECT COUNT(*) FROM scans WHERE folderId = :folderId AND isDeleted = 0")
    suspend fun countInFolder(folderId: Long): Int
}
