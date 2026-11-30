package com.handwritingtotext.aitricker.data.db

/** Aggregated page/word counts for a folder, filled by a projection query. */
data class FolderSummary(
    val folderId: Long,
    val name: String,
    val pageCount: Int,
    val wordCount: Int,
    val previewImageUri: String?,
)
