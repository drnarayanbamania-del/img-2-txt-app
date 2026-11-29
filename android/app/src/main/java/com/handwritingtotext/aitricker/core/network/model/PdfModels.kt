package com.handwritingtotext.aitricker.core.network.model

import com.google.gson.annotations.SerializedName

data class PdfExportRequest(
    @SerializedName("deviceId") val deviceId: String,
)

data class PdfExportResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("error") val error: String? = null,
    @SerializedName("pdfUsedToday") val pdfUsedToday: Int? = null,
    @SerializedName("pdfRemaining") val pdfRemaining: Int? = null,
)
