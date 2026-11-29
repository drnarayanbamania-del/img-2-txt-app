package com.handwritingtotext.aitricker.core.network.model

import com.google.gson.Gson
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The field names here were recovered from the released build; a rename in the data
 * classes would silently break the API, so they are pinned by these tests.
 */
class ApiContractTest {

    private val gson = Gson()

    @Test
    fun ocrRequestSendsTheDocumentedKeys() {
        val json = JsonParser
            .parseString(gson.toJson(OcrRequest(imageBase64 = "QUJD", language = "hi", deviceId = "dev-1")))
            .asJsonObject

        assertEquals("QUJD", json["imageBase64"].asString)
        assertEquals("hi", json["language"].asString)
        assertEquals("dev-1", json["deviceId"].asString)
    }

    @Test
    fun statusResponseMapsTheUsageFields() {
        val response = gson.fromJson(STATUS_JSON, OcrStatusResponse::class.java)

        assertEquals(23, response.minVersionCode)
        assertEquals("pro", response.tier)
        assertEquals(12, response.scanCount)
        assertEquals(100, response.scanLimit)
        assertEquals(88, response.scansRemaining)
        assertEquals(4, response.pdfRemaining)
        assertEquals(50, response.batchPagesRemaining)
        assertEquals(55, response.flipBookPagesRemaining)
        assertEquals(60, response.dailyBatchPageLimit)
    }

    @Test
    fun ocrResponseCarriesTextAndRemainingScans() {
        val response = gson.fromJson(
            """{"success":true,"text":"hello","tier":"free","scanCount":1,"scansRemaining":4}""",
            OcrResponse::class.java,
        )

        assertTrue(response.success)
        assertEquals("hello", response.text)
        assertEquals("free", response.tier)
        assertEquals(4, response.scansRemaining)
    }

    @Test
    fun failedOcrResponseKeepsTheServerError() {
        val response = gson.fromJson(
            """{"success":false,"error":"Daily limit reached"}""",
            OcrResponse::class.java,
        )

        assertFalse(response.success)
        assertEquals("Daily limit reached", response.error)
    }

    @Test
    fun batchRequestKeepsOptionalFieldsOut() {
        val json = JsonParser
            .parseString(gson.toJson(BatchScanRequest(images = listOf("a", "b"), language = "en", deviceId = "d")))
            .asJsonObject

        assertEquals(2, json["images"].asJsonArray.size())
        assertTrue(json["isFirstPage"].asBoolean)
        assertFalse(json["isExistingBatch"].asBoolean)
    }

    private companion object {
        const val STATUS_JSON = """
            {"minVersionCode":23,"tier":"pro","scanCount":12,"scanLimit":100,
             "scansRemaining":88,"pdfUsedToday":1,"pdfLimit":5,"pdfRemaining":4,
             "batchesUsed":2,"batchTrialLimit":3,"batchesRemaining":1,
             "flipBooksUsed":0,"flipBookTrialLimit":3,"flipBooksRemaining":3,
             "batchPagesUsed":10,"batchPageLimit":60,"batchPagesRemaining":50,
             "flipBookPagesUsed":5,"flipBookPageLimit":60,"flipBookPagesRemaining":55,
             "dailyScansUsed":12,"dailyScanLimit":100,"dailyBatchFolders":1,
             "dailyBatchFolderLimit":3,"dailyBatchPages":10,"dailyBatchPageLimit":60,
             "dailyFlipBookFolders":1,"dailyFlipBookFolderLimit":3,
             "dailyFlipBookPages":5,"dailyFlipBookPageLimit":60}
        """
    }
}
