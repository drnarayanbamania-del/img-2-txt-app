package com.handwritingtotext.aitricker.core.ocr

/**
 * Rebuilds one page from two recognisers — a Latin one and a Devanagari one — so a page that
 * mixes Hindi and English keeps both halves.
 *
 * This is the rule the released app used (`j3/j`): take the Devanagari lines that really
 * contain Devanagari, take the Latin lines that contain none, put them back in reading order,
 * and only accept the merge when it is not much shorter than the best single result.
 *
 * On top of that, an English word inside a Hindi line is not lost any more: the Latin
 * reading's words are folded into the matching Devanagari line wherever it left a gap, so
 * "कुल 500 rupees" keeps whichever half only one model could read. Pure Kotlin, so all of it
 * is unit-testable without ML Kit.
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
        // Tag where each line came from: block numbers are only comparable inside one
        // recogniser, so the layout must not read a cross-model block change as a paragraph.
        val latinLines = latin.lines.filter { it.text.isNotBlank() }
            .map { it.copy(source = OcrLine.SOURCE_LATIN) }
        val devanagariLines = devanagari.lines.filter { it.text.isNotBlank() }
            .map { it.copy(source = OcrLine.SOURCE_DEVANAGARI) }

        val latinText = latinLines.joinToString("\n") { it.text }
        val devanagariText = devanagariLines.joinToString("\n") { it.text }

        if (devanagariLines.isEmpty()) return tidy(latinLines)
        if (latinLines.isEmpty()) return tidy(devanagariLines)

        val devanagariOnly = devanagariLines.filter { hasDevanagari(it.text) }
        if (devanagariOnly.isEmpty()) {
            return tidy(pickLonger(latinLines, devanagariLines, latinText, devanagariText))
        }

        // A Devanagari-capable recogniser also returns the Latin lines, so drop the Latin
        // copies instead of printing those lines twice. Before dropping one, its English
        // words are folded into the Hindi line it belongs to, because a line that is mostly
        // Hindi often comes back from the Devanagari model with its English half missing.
        val filled = devanagariOnly.map { line ->
            latinLines
                .filter { overlaps(it, line) }
                .fold(line) { mergedLine, latinLine -> fillGaps(latinLine, mergedLine) }
        }
        val latinOnly = latinLines.filter { line ->
            !hasDevanagari(line.text) && devanagariOnly.none { overlaps(line, it) }
        }

        val merged = (filled + latinOnly)
            .sortedWith(compareBy({ it.top }, { it.left }))

        if (merged.isEmpty()) return tidy(pickLonger(latinLines, devanagariLines, latinText, devanagariText))

        val mergedText = merged.joinToString("\n") { it.text }

        // Same guard as the released app: a merge that kept less than half of the longer
        // single result means the two recognisers disagreed about the page.
        return if (mergedText.length * 2 >= maxOf(latinText.length, devanagariText.length)) {
            tidy(merged)
        } else {
            tidy(pickLonger(latinLines, devanagariLines, latinText, devanagariText))
        }
    }

    /**
     * Adds the Latin words that sit where the Hindi line has nothing, keeping the line's own
     * words and their order. A word the Hindi line already covers is skipped, so a page that
     * both models read fully is not printed twice.
     */
    fun fillGaps(latinLine: OcrLine, devanagariLine: OcrLine): OcrLine {
        if (devanagariLine.words.isEmpty() || latinLine.words.isEmpty()) return devanagariLine

        val words = devanagariLine.words.toMutableList()
        for (word in latinLine.words) {
            if (word.text.isBlank() || hasDevanagari(word.text)) continue
            // A word without a box cannot be placed: ML Kit reports left/right as 0 when it
            // has no geometry, and sorting that would push it to the start of the line.
            if (!hasBox(word)) continue
            if (words.any { it.text.isNotBlank() && covers(it, word) }) continue
            words += word
        }
        if (words.size == devanagariLine.words.size) return devanagariLine

        val ordered = words.sortedWith(compareBy({ it.left }, { it.right }))
        return devanagariLine.copy(
            text = ordered.joinToString(" ") { it.text.trim() },
            words = ordered,
        )
    }

    /** False when ML Kit gave no geometry for the element (left and right both 0). */
    private fun hasBox(word: OcrWord): Boolean = word.right > word.left

    /** True when the two words occupy the same stretch of the line. */
    private fun covers(existing: OcrWord, other: OcrWord): Boolean {
        val width = existing.right - existing.left
        val otherWidth = other.right - other.left
        if (width <= 0 || otherWidth <= 0) return existing.text == other.text
        val overlap = minOf(existing.right, other.right) - maxOf(existing.left, other.left)
        return overlap > 0 && overlap >= 0.3f * minOf(width, otherWidth)
    }

    /** Puts the matras back on their consonants, line by line. */
    private fun tidy(lines: List<OcrLine>): List<OcrLine> =
        lines.map { line ->
            val fixed = DevanagariText.normalize(line.text)
            if (fixed == line.text) line else line.copy(text = fixed)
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
