package com.handwritingtotext.aitricker.core.ocr

import android.graphics.Bitmap
import android.graphics.Matrix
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
 * A photo can be taken at any angle, so every page is read at all four rotations and the
 * reading with the most recognisable characters wins ([RotationPolicy]). That is what the
 * released app did, and it is the only way a sideways photo comes back as a sentence instead
 * of a line of punctuation.
 *
 * The recognisers are created on first use: ML Kit needs an initialised application context,
 * which is not available when the container is constructed in tests.
 */
class MlKitOcrEngine : OcrEngine {

    private var latinRecognizer: TextRecognizer? = null
    private var devanagariRecognizer: TextRecognizer? = null

    override suspend fun recognize(bitmap: Bitmap): OcrResult {
        val candidates = mutableListOf<RotationPolicy.Candidate>()

        for (rotation in RotationPolicy.ROTATIONS) {
            val upright = rotated(bitmap, rotation)
            try {
                val text = readPage(upright)
                if (text.isNotEmpty()) {
                    candidates += RotationPolicy.Candidate(text = text, rotation = rotation)
                }
            } finally {
                if (upright !== bitmap && !upright.isRecycled) upright.recycle()
            }
        }

        val best = RotationPolicy.bestOf(candidates)
            ?: throw OcrEngineException("No text was found in that image.")

        return OcrResult(text = best.text, language = ScriptMerger.hintLanguage(best.text))
    }

    /** Both models on one orientation, merged and laid out. Empty when nothing was read. */
    private suspend fun readPage(upright: Bitmap): String {
        val image = InputImage.fromBitmap(upright, 0)
        val latin = read(latinRecognizer(), image)
        val devanagari = read(devanagariRecognizer(), image)
        if (latin == null && devanagari == null) return ""
        return ScriptMerger.merge(
            latin = latin.toPage(),
            devanagari = devanagari.toPage(),
        ).trim()
    }

    private fun rotated(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees % 360 == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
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
