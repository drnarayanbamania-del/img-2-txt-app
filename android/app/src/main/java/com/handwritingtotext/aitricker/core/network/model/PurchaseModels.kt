package com.handwritingtotext.aitricker.core.network.model

import com.google.gson.annotations.SerializedName

data class VerifyPurchaseRequest(
    @SerializedName("deviceId") val deviceId: String,
    @SerializedName("productId") val productId: String,
    @SerializedName("purchaseToken") val purchaseToken: String,
)

data class VerifyPurchaseResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("tier") val tier: String? = null,
)
