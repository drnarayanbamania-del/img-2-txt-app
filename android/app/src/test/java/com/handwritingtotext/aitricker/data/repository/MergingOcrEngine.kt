package com.handwritingtotext.aitricker.data.repository

import android.graphics.Bitmap
import com.handwritingtotext.aitricker.core.ocr.OcrEngine
import com.handwritingtotext.aitricker.core.ocr.OcrEngineException
import com.handwritingtotext.aitricker.core.ocr.OcrPage
import com.handwritingtotext.aitricker.core.ocr.OcrResult
import com.handwritingtotext.aitricker.core.ocr.ScriptMerger

/**
 * An [OcrEngine] that is handed a page the way ML Kit describes it — lines with boxes and words
 * with boxes — and composes the result with the **real** merge, word filling, layout and
 * Devanagari repair. Repositories can then be tested against the text that actually gets saved,
 * instead of a hand-written string that skips that whole path.
 */
class MergingOcrEngine : OcrEngine {

    private val queue = ArrayDeque<OcrPages>()

    var calls = 0
        private set

    override suspend fun recognize(bitmap: Bitmap): OcrResult {
        calls++
        val next = queue.removeFirstOrNull()
            ?: throw OcrEngineException("No text was found in that image.")
        val text = ScriptMerger.merge(latin = next.latin, devanagari = next.devanagari).trim()
        if (text.isEmpty()) throw OcrEngineException("No text was found in that image.")
        return OcrResult(text = text, language = ScriptMerger.hintLanguage(text))
    }

    /** Queues one page per call, in order: what the Latin model returned and the Devanagari one. */
    fun script(vararg pages: Pair<OcrPage, OcrPage>) {
        queue.clear()
        pages.forEach { (latin, devanagari) -> queue.addLast(OcrPages(latin, devanagari)) }
    }

    private data class OcrPages(val latin: OcrPage, val devanagari: OcrPage)
}
