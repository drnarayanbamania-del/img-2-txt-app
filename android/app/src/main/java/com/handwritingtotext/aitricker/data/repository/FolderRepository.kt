package com.handwritingtotext.aitricker.data.repository

import com.handwritingtotext.aitricker.data.db.FolderDao
import com.handwritingtotext.aitricker.data.db.FolderEntity
import com.handwritingtotext.aitricker.data.db.FolderSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class FolderRepository(private val folderDao: FolderDao) {

    fun observeSummaries(): Flow<List<FolderSummary>> = folderDao.observeSummaries()

    suspend fun create(name: String, pool: String = FolderEntity.Pool.BATCH): Long = withContext(Dispatchers.IO) {
        folderDao.upsert(
            FolderEntity(
                name = name,
                createdAt = System.currentTimeMillis(),
                serverKey = newServerKey(),
                pool = pool,
            ),
        )
    }

    suspend fun findById(id: Long): FolderEntity? = withContext(Dispatchers.IO) {
        folderDao.findById(id)
    }

    suspend fun rename(id: Long, name: String) = withContext(Dispatchers.IO) {
        val folder = folderDao.findById(id) ?: return@withContext
        folderDao.update(folder.copy(name = name))
    }

    suspend fun softDelete(id: Long) = withContext(Dispatchers.IO) {
        folderDao.softDelete(id, System.currentTimeMillis())
    }

    suspend fun restore(id: Long) = withContext(Dispatchers.IO) { folderDao.restore(id) }

    suspend fun deleteHard(id: Long) = withContext(Dispatchers.IO) { folderDao.deleteHard(id) }

    suspend fun purgeExpiredTrash(now: Long = System.currentTimeMillis()): Int = withContext(Dispatchers.IO) {
        folderDao.purgeDeletedBefore(ScanRepository.trashCutoff(now))
    }

    /** The server identifies a folder by this key, so it is generated once and kept. */
    fun newServerKey(): String = UUID.randomUUID().toString().replace("-", "")
}
