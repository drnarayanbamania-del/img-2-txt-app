package com.handwritingtotext.aitricker.core.ocr

import android.graphics.Bitmap

/**
 * On-device text recognition. Behind an interface so the repositories can be tested with a
 * fake and the ML Kit models (which only exist on a device) stay out of unit tests.
 */
fun interface OcrEngine {

    /** Reads the whole page, mixing scripts when both appear. Bitmap is owned by the caller. */
    suspend fun recognize(bitmap: Bitmap): OcrResult
}
