package com.handwritingtotext.aitricker.core.ocr

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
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
 * A photo can be taken at any angle. The page is read upright first; if that reading looks
 * like real text it is kept and no rotation is tried ([RotationPolicy.isConfident]), which is
 * what keeps a long batch quick. A weak upright reading falls back to 90°, 180° and 270°,
 * and the reading with the most recognisable characters wins — the released app's retry.
 *
 * The recognisers are created on first use: ML Kit needs an initialised application context,
 * which is not available when the container is constructed in tests.
 */
class MlKitOcrEngine : OcrEngine {

    private var latinRecognizer: TextRecognizer? = null
    private var devanagariRecognizer: TextRecognizer? = null

    override suspend fun recognize(bitmap: Bitmap): OcrResult {
        val candidates = mutableListOf<RotationPolicy.Candidate>()

        val uprightText = readPage(bitmap)
        if (uprightText.isNotEmpty()) {
            candidates += RotationPolicy.Candidate(text = uprightText, rotation = 0)
        }
        if (RotationPolicy.isConfident(uprightText)) {
            return OcrResult(
                text = uprightText,
                language = ScriptMerger.hintLanguage(uprightText),
            )
        }

        for (rotation in RotationPolicy.plan(uprightText)) {
            val turned = rotated(bitmap, rotation)
            try {
                val text = readPage(turned)
                if (text.isNotEmpty()) {
                    candidates += RotationPolicy.Candidate(text = text, rotation = rotation)
                }
            } finally {
                if (turned !== bitmap && !turned.isRecycled) turned.recycle()
            }
        }

        val best = RotationPolicy.bestOf(candidates)
            ?: throw OcrEngineException(PageComposer.NO_TEXT_MESSAGE)

        return OcrResult(text = best.text, language = ScriptMerger.hintLanguage(best.text))
    }

    /**
     * Both models on one orientation, composed the same way the tests compose a page. Empty
     * when nothing was read.
     */
    private suspend fun readPage(upright: Bitmap): String {
        val image = InputImage.fromBitmap(upright, 0)
        val latin = read(latinRecognizer(), image)
        val devanagari = read(devanagariRecognizer(), image)
        return PageComposer.compose(
            latin = latin.toPage(),
            devanagari = devanagari.toPage(),
        )?.text ?: ""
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

    /**
     * Copies ML Kit's objects into plain data; [OcrPageMapper] does the actual mapping, so the
     * shapes that reach the merger are the same ones the unit tests describe.
     */
    private fun Text?.toPage(): OcrPage =
        OcrPageMapper.toPage(
            this?.textBlocks?.map { block ->
                RecognizedBlock(
                    lines = block.lines.map { line ->
                        RecognizedLine(
                            text = line.text,
                            box = line.boundingBox?.toTextBox(),
                            elements = line.elements.map { element ->
                                RecognizedElement(
                                    text = element.text,
                                    box = element.boundingBox?.toTextBox(),
                                )
                            },
                        )
                    },
                )
            },
        )

    private fun Rect.toTextBox(): TextBox =
        TextBox(left = left, top = top, right = right, bottom = bottom)

    private companion object {
        const val READ_TIMEOUT_MILLIS = 60_000L
    }
}
