package com.handwritingtotext.aitricker.core.ocr

/**
 * One word of a line, with its horizontal extent. Used to fill the gaps of a Hindi line with
 * the English words the other recogniser read there.
 */
data class OcrWord(
    val text: String,
    val left: Int = 0,
    val right: Int = left,
)

/**
 * One recognised line with the position ML Kit reported. Top/left are pixels in the
 * upright image, and are only used to put Latin and Devanagari lines back into reading
 * order.
 */
data class OcrLine(
    val text: String,
    val top: Int = 0,
    val left: Int = 0,
    val bottom: Int = top,
    val right: Int = left,
    val words: List<OcrWord> = emptyList(),
    /**
     * The recogniser block this line came from. A block change starts a new paragraph, but only
     * inside one recogniser: the Latin and Devanagari models number their blocks independently,
     * so [source] is compared first.
     */
    val block: Int = 0,
    /** Which recogniser read the line: [SOURCE_LATIN] or [SOURCE_DEVANAGARI]. */
    val source: Int = SOURCE_LATIN,
) {

    companion object {
        const val SOURCE_LATIN = 0
        const val SOURCE_DEVANAGARI = 1
    }
}

/** What one recogniser returned for a page. */
data class OcrPage(val lines: List<OcrLine>) {

    val text: String = lines.joinToString("\n") { it.text }
}

/** The merged page, ready to save. */
data class OcrResult(val text: String, val language: String)
