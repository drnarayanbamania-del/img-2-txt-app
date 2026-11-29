package com.handwritingtotext.aitricker.core.network

import com.handwritingtotext.aitricker.core.network.model.BatchScanRequest
import com.handwritingtotext.aitricker.core.network.model.BatchScanResponse
import com.handwritingtotext.aitricker.core.network.model.FlipBookCreateRequest
import com.handwritingtotext.aitricker.core.network.model.FlipBookCreateResponse
import com.handwritingtotext.aitricker.core.network.model.OcrRequest
import com.handwritingtotext.aitricker.core.network.model.OcrResponse
import com.handwritingtotext.aitricker.core.network.model.OcrStatusRequest
import com.handwritingtotext.aitricker.core.network.model.OcrStatusResponse
import com.handwritingtotext.aitricker.core.network.model.PdfExportRequest
import com.handwritingtotext.aitricker.core.network.model.PdfExportResponse
import com.handwritingtotext.aitricker.core.network.model.VerifyPurchaseRequest
import com.handwritingtotext.aitricker.core.network.model.VerifyPurchaseResponse
import retrofit2.http.Body
import retrofit2.http.POST

/** The six endpoints the released app calls, all JSON bodies on a POST. */
interface OcrApiService {

    @POST("ocrScan")
    suspend fun ocrScan(@Body request: OcrRequest): OcrResponse

    @POST("ocrStatus")
    suspend fun ocrStatus(@Body request: OcrStatusRequest): OcrStatusResponse

    @POST("batchScan")
    suspend fun batchScan(@Body request: BatchScanRequest): BatchScanResponse

    @POST("flipBookCreate")
    suspend fun flipBookCreate(@Body request: FlipBookCreateRequest): FlipBookCreateResponse

    @POST("pdfExport")
    suspend fun pdfExport(@Body request: PdfExportRequest): PdfExportResponse

    @POST("verifyPurchase")
    suspend fun verifyPurchase(@Body request: VerifyPurchaseRequest): VerifyPurchaseResponse
}
