package com.handwritingtotext.aitricker.core.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/** Raised when the on-device reader cannot make sense of the page. */
class OcrEngineException(message: String) : Exception(message)

/**
 * Reads a page with both bundled ML Kit models — Latin and Devanagari — and merges them, so a
 * page that mixes Hindi and English keeps both. Nothing leaves the device.
 *
 * The recognisers are created on first use: ML Kit needs an initialised application context,
 * which is not available when the container is constructed in tests.
 */
class MlKitOcrEngine : OcrEngine {

    private var latinRecognizer: TextRecognizer? = null
    private var devanagariRecognizer: TextRecognizer? = null

    override suspend fun recognize(bitmap: Bitmap): OcrResult {
        val image = InputImage.fromBitmap(bitmap, 0)
        val latin = read(latinRecognizer(), image)
        val devanagari = read(devanagariRecognizer(), image)

        if (latin == null && devanagari == null) {
            throw OcrEngineException("The page could not be read. Try a sharper photo.")
        }

        val text = ScriptMerger.merge(
            latin = latin.toPage(),
            devanagari = devanagari.toPage(),
        ).trim()

        if (text.isEmpty()) throw OcrEngineException("No text was found in that image.")

        return OcrResult(text = text, language = ScriptMerger.hintLanguage(text))
    }

    private suspend fun read(recognizer: TextRecognizer, image: InputImage): Text? =
        withTimeoutOrNull(READ_TIMEOUT_MILLIS) {
            runCatching { recognizer.process(image).await() }.getOrNull()
        }

    private fun latinRecognizer(): TextRecognizer =
        latinRecognizer ?: TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .also { latinRecognizer = it }

    private fun devanagariRecognizer(): TextRecognizer =
        devanagariRecognizer
            ?: TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
                .also { devanagariRecognizer = it }

    private fun Text?.toPage(): OcrPage =
        OcrPage(
            lines = this?.textBlocks.orEmpty().flatMap { block ->
                block.lines.map { line ->
                    val box = line.boundingBox
                    OcrLine(
                        text = line.text,
                        top = box?.top ?: 0,
                        left = box?.left ?: 0,
                        bottom = box?.bottom ?: 0,
                        right = box?.right ?: 0,
                    )
                }
            },
        )

    private companion object {
        const val READ_TIMEOUT_MILLIS = 60_000L
    }
}
