package com.handwritingtotext.aitricker.core.network.model

import com.google.gson.annotations.SerializedName

data class BatchScanRequest(
    @SerializedName("images") val images: List<String>,
    @SerializedName("language") val language: String,
    @SerializedName("deviceId") val deviceId: String,
    @SerializedName("isFirstPage") val isFirstPage: Boolean = true,
    @SerializedName("isExistingBatch") val isExistingBatch: Boolean = false,
    @SerializedName("targetFolderId") val targetFolderId: Long? = null,
    @SerializedName("folderKey") val folderKey: String? = null,
    @SerializedName("pool") val pool: String? = null,
)

data class BatchPageResult(
    @SerializedName("pageIndex") val pageIndex: Int = 0,
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("text") val text: String? = null,
    @SerializedName("error") val error: String? = null,
)

data class BatchScanResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("pages") val pages: List<BatchPageResult>? = null,
    @SerializedName("tier") val tier: String? = null,
    @SerializedName("pool") val pool: String? = null,
    @SerializedName("batchesUsed") val batchesUsed: Int? = null,
    @SerializedName("batchesRemaining") val batchesRemaining: Int? = null,
    @SerializedName("maxPages") val maxPages: Int? = null,
    @SerializedName("batchPagesUsed") val batchPagesUsed: Int? = null,
    @SerializedName("batchPagesRemaining") val batchPagesRemaining: Int? = null,
    @SerializedName("flipBookPagesUsed") val flipBookPagesUsed: Int? = null,
    @SerializedName("flipBookPagesRemaining") val flipBookPagesRemaining: Int? = null,
    @SerializedName("flipBooksUsed") val flipBooksUsed: Int? = null,
    @SerializedName("flipBookTrialLimit") val flipBookTrialLimit: Int? = null,
    @SerializedName("flipBooksRemaining") val flipBooksRemaining: Int? = null,
    @SerializedName("dailyBatchFolders") val dailyBatchFolders: Int? = null,
    @SerializedName("dailyBatchFolderLimit") val dailyBatchFolderLimit: Int? = null,
    @SerializedName("dailyBatchPages") val dailyBatchPages: Int? = null,
    @SerializedName("dailyBatchPageLimit") val dailyBatchPageLimit: Int? = null,
    @SerializedName("dailyFlipBookFolders") val dailyFlipBookFolders: Int? = null,
    @SerializedName("dailyFlipBookFolderLimit") val dailyFlipBookFolderLimit: Int? = null,
    @SerializedName("dailyFlipBookPages") val dailyFlipBookPages: Int? = null,
    @SerializedName("dailyFlipBookPageLimit") val dailyFlipBookPageLimit: Int? = null,
    @SerializedName("dailyFoldersUsed") val dailyFoldersUsed: Int? = null,
    @SerializedName("dailyFolderLimit") val dailyFolderLimit: Int? = null,
    @SerializedName("pagesUsed") val pagesUsed: Int? = null,
    @SerializedName("pageLimit") val pageLimit: Int? = null,
    @SerializedName("pagesRemaining") val pagesRemaining: Int? = null,
)
