package com.handwritingtotext.aitricker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {

    @Query("SELECT * FROM folders WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<FolderEntity>>

    /** Every folder, deleted ones included, for the JSON backup. */
    @Query("SELECT * FROM folders ORDER BY createdAt ASC")
    suspend fun all(): List<FolderEntity>

    @Query("SELECT * FROM folders WHERE id = :id")
    suspend fun findById(id: Long): FolderEntity?

    @Query("SELECT * FROM folders WHERE serverKey = :serverKey LIMIT 1")
    suspend fun findByServerKey(serverKey: String): FolderEntity?

    @Query(
        """
        SELECT f.id AS folderId,
               f.name AS name,
               COUNT(s.id) AS pageCount,
               COALESCE(SUM(s.wordCount), 0) AS wordCount,
               (SELECT s2.imageUri FROM scans s2
                 WHERE s2.folderId = f.id AND s2.isDeleted = 0
                 ORDER BY s2.pageOrder ASC, s2.createdAt ASC LIMIT 1) AS previewImageUri,
               (SELECT GROUP_CONCAT(DISTINCT COALESCE(s3.detectedLanguage, s3.language))
                  FROM scans s3
                 WHERE s3.folderId = f.id AND s3.isDeleted = 0) AS languageCodes
        FROM folders f
        LEFT JOIN scans s ON s.folderId = f.id AND s.isDeleted = 0
        WHERE f.isDeleted = 0
        GROUP BY f.id
        ORDER BY f.createdAt DESC
        """,
    )
    fun observeSummaries(): Flow<List<FolderSummary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(folder: FolderEntity): Long

    @Update
    suspend fun update(folder: FolderEntity)

    @Query("UPDATE folders SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDelete(id: Long, deletedAt: Long)

    @Query("UPDATE folders SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteHard(id: Long)

    @Query("DELETE FROM folders WHERE isDeleted = 1 AND deletedAt IS NOT NULL AND deletedAt <= :cutoff")
    suspend fun purgeDeletedBefore(cutoff: Long): Int
}
