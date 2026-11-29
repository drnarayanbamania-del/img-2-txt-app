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

    @Query(
        "SELECT * FROM scans WHERE folderId = :folderId AND isDeleted = 0 " +
            "ORDER BY pageOrder ASC, createdAt ASC",
    )
    fun observeByFolder(folderId: Long): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scans WHERE id = :id")
    suspend fun findById(id: Long): ScanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(scan: ScanEntity): Long

    @Update
    suspend fun update(scan: ScanEntity)

    @Query("UPDATE scans SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDelete(id: Long, deletedAt: Long)

    @Query("UPDATE scans SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM scans WHERE id = :id")
    suspend fun deleteHard(id: Long)

    @Query("SELECT COUNT(*) FROM scans WHERE folderId = :folderId AND isDeleted = 0")
    suspend fun countInFolder(folderId: Long): Int
}
