package com.handwritingtotext.aitricker.core.ocr

/**
 * Rebuilds one page from two recognisers — a Latin one and a Devanagari one — so a page that
 * mixes Hindi and English keeps both halves.
 *
 * This is the rule the released app used (`j3/j`): take the Devanagari lines that really
 * contain Devanagari, take the Latin lines that contain none, put them back in reading order,
 * and only accept the merge when it is not much shorter than the best single result. Pure
 * Kotlin, so all of it is unit-testable without ML Kit.
 */
object ScriptMerger {

    /** Devanagari block in Unicode; the released app tested the same range. */
    const val DEVANAGARI_START = 0x0900
    const val DEVANAGARI_END = 0x097F

    private const val HINDI = "hi"
    private const val ENGLISH = "en"

    fun isDevanagari(character: Char): Boolean =
        character.code in DEVANAGARI_START..DEVANAGARI_END && character.isLetterOrDigit()

    fun devanagariLetterCount(text: String): Int = text.count(::isDevanagari)

    /** True as soon as a line has a real Devanagari letter or digit. */
    fun hasDevanagari(text: String): Boolean = text.any(::isDevanagari)

    /** Language hint for the saved scan: Hindi only when the page actually has Devanagari. */
    fun hintLanguage(text: String): String = if (devanagariLetterCount(text) > 0) HINDI else ENGLISH

    /**
     * Merges both recognitions and lays them out as the page looks: rows on their own lines,
     * cells of one row separated by [LayoutFormatter.CELL_SEPARATOR]. Falls back to the longer
     * single result when the merge lost too much text, which is what the released app did
     * with its `merged * 2 >= max(...)` guard.
     */
    fun merge(latin: OcrPage, devanagari: OcrPage): String =
        LayoutFormatter.toText(mergeLines(latin, devanagari))

    /**
     * The merged lines in reading order, before layout: Devanagari lines that contain
     * Devanagari plus the Latin lines that contain none.
     */
    fun mergeLines(latin: OcrPage, devanagari: OcrPage): List<OcrLine> {
        val latinLines = latin.lines.filter { it.text.isNotBlank() }
        val devanagariLines = devanagari.lines.filter { it.text.isNotBlank() }

        val latinText = latinLines.joinToString("\n") { it.text }
        val devanagariText = devanagariLines.joinToString("\n") { it.text }

        if (devanagariLines.isEmpty()) return latinLines
        if (latinLines.isEmpty()) return devanagariLines

        val devanagariOnly = devanagariLines.filter { hasDevanagari(it.text) }
        if (devanagariOnly.isEmpty()) return pickLonger(latinLines, devanagariLines, latinText, devanagariText)

        // A Devanagari-capable recogniser also returns the Latin lines, so drop the Latin
        // copies instead of printing those lines twice.
        val latinOnly = latinLines.filter { line ->
            !hasDevanagari(line.text) && devanagariOnly.none { overlaps(line, it) }
        }

        val merged = (devanagariOnly + latinOnly)
            .sortedWith(compareBy({ it.top }, { it.left }))

        if (merged.isEmpty()) return pickLonger(latinLines, devanagariLines, latinText, devanagariText)

        val mergedText = merged.joinToString("\n") { it.text }

        // Same guard as the released app: a merge that kept less than half of the longer
        // single result means the two recognisers disagreed about the page.
        return if (mergedText.length * 2 >= maxOf(latinText.length, devanagariText.length)) {
            merged
        } else {
            pickLonger(latinLines, devanagariLines, latinText, devanagariText)
        }
    }

    private fun pickLonger(
        latinLines: List<OcrLine>,
        devanagariLines: List<OcrLine>,
        latinText: String,
        devanagariText: String,
    ): List<OcrLine> =
        if (devanagariText.length > latinText.length) devanagariLines else latinLines

    private fun overlaps(first: OcrLine, second: OcrLine): Boolean {
        val horizontal = first.left < second.right && second.left < first.right
        val vertical = first.top < second.bottom && second.top < first.bottom
        if (!horizontal || !vertical) return false
        // Lines with no box (both zero-sized) cannot be compared; keep both of them.
        return first.right > first.left && second.right > second.left
    }
}
