package com.handwritingtotext.aitricker.core.ocr

/**
 * Turns the two recognisers' views of one page into the result the app saves: merged, tidied,
 * trimmed, with its language hint.
 *
 * One implementation, used by the real engine ([MlKitOcrEngine]) and by the test reader, so a
 * pipeline test exercises the same composition the phone runs instead of a copy of it.
 */
object PageComposer {

    /** What the app says when a page holds no readable text. */
    const val NO_TEXT_MESSAGE = "No text was found in that image."

    /**
     * The composed page, or null when the two readings hold nothing worth saving. Returning
     * null keeps the caller in charge of the failure — the engine tries another rotation
     * before giving up.
     */
    fun compose(latin: OcrPage, devanagari: OcrPage): OcrResult? {
        val text = ScriptMerger.merge(latin = latin, devanagari = devanagari).trim()
        if (text.isEmpty()) return null
        return OcrResult(text = text, language = ScriptMerger.hintLanguage(text))
    }

    /** The composed page, failing with [OcrEngineException] when there is no text. */
    fun require(latin: OcrPage, devanagari: OcrPage): OcrResult =
        compose(latin = latin, devanagari = devanagari)
            ?: throw OcrEngineException(NO_TEXT_MESSAGE)
}
