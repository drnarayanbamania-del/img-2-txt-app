package com.handwritingtotext.aitricker.core.network.model

import com.google.gson.annotations.SerializedName

data class OcrRequest(
    @SerializedName("imageBase64") val imageBase64: String,
    @SerializedName("language") val language: String,
    @SerializedName("deviceId") val deviceId: String,
)

data class OcrResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("text") val text: String? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("tier") val tier: String? = null,
    @SerializedName("scanCount") val scanCount: Int? = null,
    @SerializedName("scansRemaining") val scansRemaining: Int? = null,
    @SerializedName("dailyScansUsed") val dailyScansUsed: Int? = null,
    @SerializedName("dailyScanLimit") val dailyScanLimit: Int? = null,
)

data class OcrStatusRequest(
    @SerializedName("deviceId") val deviceId: String,
    @SerializedName("legacyDeviceId") val legacyDeviceId: String? = null,
    @SerializedName("hasActivePurchase") val hasActivePurchase: Boolean? = null,
)

/**
 * Field set and defaults are taken from the released build, which is what the
 * server sends for a free-tier device with no usage yet.
 */
data class OcrStatusResponse(
    @SerializedName("minVersionCode") val minVersionCode: Int = 0,
    @SerializedName("tier") val tier: String = "free",
    @SerializedName("scanCount") val scanCount: Int = 0,
    @SerializedName("scanLimit") val scanLimit: Int = 5,
    @SerializedName("scansRemaining") val scansRemaining: Int = 5,
    @SerializedName("pdfUsedToday") val pdfUsedToday: Int = 0,
    @SerializedName("pdfLimit") val pdfLimit: Int = 1,
    @SerializedName("pdfRemaining") val pdfRemaining: Int = 1,
    @SerializedName("batchesUsed") val batchesUsed: Int = 0,
    @SerializedName("batchTrialLimit") val batchTrialLimit: Int = 3,
    @SerializedName("batchesRemaining") val batchesRemaining: Int = 0,
    @SerializedName("flipBooksUsed") val flipBooksUsed: Int = 0,
    @SerializedName("flipBookTrialLimit") val flipBookTrialLimit: Int = 3,
    @SerializedName("flipBooksRemaining") val flipBooksRemaining: Int = 0,
    @SerializedName("batchPagesUsed") val batchPagesUsed: Int = 0,
    @SerializedName("batchPageLimit") val batchPageLimit: Int = 60,
    @SerializedName("batchPagesRemaining") val batchPagesRemaining: Int = 60,
    @SerializedName("flipBookPagesUsed") val flipBookPagesUsed: Int = 0,
    @SerializedName("flipBookPageLimit") val flipBookPageLimit: Int = 60,
    @SerializedName("flipBookPagesRemaining") val flipBookPagesRemaining: Int = 60,
    @SerializedName("dailyScansUsed") val dailyScansUsed: Int = 0,
    @SerializedName("dailyScanLimit") val dailyScanLimit: Int = 0,
    @SerializedName("dailyBatchFolders") val dailyBatchFolders: Int = 0,
    @SerializedName("dailyBatchFolderLimit") val dailyBatchFolderLimit: Int = 0,
    @SerializedName("dailyBatchPages") val dailyBatchPages: Int = 0,
    @SerializedName("dailyBatchPageLimit") val dailyBatchPageLimit: Int = 0,
    @SerializedName("dailyFlipBookFolders") val dailyFlipBookFolders: Int = 0,
    @SerializedName("dailyFlipBookFolderLimit") val dailyFlipBookFolderLimit: Int = 0,
    @SerializedName("dailyFlipBookPages") val dailyFlipBookPages: Int = 0,
    @SerializedName("dailyFlipBookPageLimit") val dailyFlipBookPageLimit: Int = 0,
)
