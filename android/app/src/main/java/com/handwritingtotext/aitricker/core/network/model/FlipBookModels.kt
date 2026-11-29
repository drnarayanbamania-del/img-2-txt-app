package com.handwritingtotext.aitricker.core.network.model

import com.google.gson.annotations.SerializedName

data class FlipBookCreateRequest(
    @SerializedName("deviceId") val deviceId: String,
    @SerializedName("folderId") val folderId: Long? = null,
    @SerializedName("serverKey") val serverKey: String? = null,
)

data class FlipBookCreateResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("tier") val tier: String? = null,
    @SerializedName("alreadyBuilt") val alreadyBuilt: Boolean? = null,
    @SerializedName("flipBooksUsed") val flipBooksUsed: Int? = null,
    @SerializedName("flipBooksRemaining") val flipBooksRemaining: Int? = null,
    @SerializedName("flipBookTrialLimit") val flipBookTrialLimit: Int? = null,
    @SerializedName("dailyFlipBookFolders") val dailyFlipBookFolders: Int? = null,
    @SerializedName("dailyFlipBookFolderLimit") val dailyFlipBookFolderLimit: Int? = null,
)
