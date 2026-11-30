package com.handwritingtotext.aitricker.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scans",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("folderId")],
)
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val extractedText: String,
    val language: String,
    /** What ML Kit identified from the text itself; null when it could not decide. */
    val detectedLanguage: String? = null,
    val wordCount: Int,
    val charCount: Int,
    val imageUri: String,
    val createdAt: Long,
    @ColumnInfo(defaultValue = "0") val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val folderId: Long? = null,
    @ColumnInfo(defaultValue = "0") val pageOrder: Int = 0,
)
