package com.handwritingtotext.aitricker.core.ocr

/**
 * Rebuilds the page's visual layout from the line boxes ML Kit reports, so a table or a
 * two-column page does not collapse into a paragraph.
 *
 * Rules, matching what the released app's prompt asked for: one visual row per output line,
 * and cells of the same row are kept apart with ` | ` in left-to-right order. Lines that hold
 * no letter or digit at all (a rule, a stray mark, the `| |` a table gutter leaves behind) are
 * dropped rather than saved as text. Nothing else about a line's text is changed. Pure Kotlin,
 * so the layout is unit-testable without ML Kit.
 */
object LayoutFormatter {

    /** Separator between cells that share a row. */
    const val CELL_SEPARATOR = " | "

    /** Lines overlap this much (of the shorter one's height) and they are the same row. */
    private const val SAME_ROW_OVERLAP = 0.5f

    fun toText(lines: List<OcrLine>): String =
        toRows(lines).joinToString("\n") { row ->
            row.joinToString(CELL_SEPARATOR) { it.text.trim() }
        }

    /**
     * Groups lines into visual rows, top to bottom, each row left to right. A line with no
     * box cannot be placed, so it keeps its own row instead of being attached to a guess.
     */
    fun toRows(lines: List<OcrLine>): List<List<OcrLine>> {
        val visible = lines
            .filter { carriesWords(it.text) }
            .sortedWith(compareBy({ it.top }, { it.left }))

        val rows = mutableListOf<MutableList<OcrLine>>()
        for (line in visible) {
            val row = rows.firstOrNull { row -> row.any { sameRow(it, line) } }
            if (row != null) {
                row.add(line)
            } else {
                rows.add(mutableListOf(line))
            }
        }
        return rows.map { row -> row.sortedBy { it.left } }
    }

    /** False for a line that is only punctuation or stray marks, which is never real text. */
    private fun carriesWords(text: String): Boolean = text.any { it.isLetterOrDigit() }

    private fun sameRow(first: OcrLine, second: OcrLine): Boolean {
        val firstHeight = first.bottom - first.top
        val secondHeight = second.bottom - second.top
        if (firstHeight <= 0 || secondHeight <= 0) return false
        val overlap = minOf(first.bottom, second.bottom) - maxOf(first.top, second.top)
        return overlap >= SAME_ROW_OVERLAP * minOf(firstHeight, secondHeight)
    }
}
