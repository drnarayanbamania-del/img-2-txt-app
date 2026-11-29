package com.handwritingtotext.aitricker.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A batch ("batch") or flip book ("flipBook") folder of scanned pages. */
@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
    @ColumnInfo(defaultValue = "0") val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    @ColumnInfo(defaultValue = "") val serverKey: String = "",
    @ColumnInfo(defaultValue = "batch") val pool: String = Pool.BATCH,
) {
    object Pool {
        const val BATCH = "batch"
        const val FLIP_BOOK = "flipBook"
    }
}
