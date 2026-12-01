package com.handwritingtotext.aitricker.core.ocr

/**
 * Rebuilds the page's visual layout from the line boxes ML Kit reports, so a table or a
 * two-column page does not collapse into a paragraph and paragraphs do not run together.
 *
 * Rules, matching what the released app's prompt asked for: one visual row per output line,
 * cells of the same row are kept apart with ` | ` in left-to-right order, and a paragraph gap
 * becomes a blank line. Lines that hold no letter or digit at all (a rule, a stray mark, the
 * `| |` a table gutter leaves behind) are dropped rather than saved as text. Nothing else about
 * a line's text is changed. Pure Kotlin, so the layout is unit-testable without ML Kit.
 */
object LayoutFormatter {

    /** Separator between cells that share a row. */
    const val CELL_SEPARATOR = " | "

    /** Lines overlap this much (of the shorter one's height) and they are the same row. */
    private const val SAME_ROW_OVERLAP = 0.5f

    /**
     * A vertical gap this large (as a fraction of the usual line height) is a paragraph break,
     * not line spacing. Real pages sit around 0.2-0.5 of the line height between lines.
     */
    private const val PARAGRAPH_GAP = 0.8f

    fun toText(lines: List<OcrLine>): String {
        val rows = toRows(lines)
        val lineHeight = medianHeight(rows.flatten())

        val out = StringBuilder()
        rows.forEachIndexed { index, row ->
            if (index > 0 && startsParagraph(rows[index - 1], row, lineHeight)) {
                out.append("\n\n")
            } else if (index > 0) {
                out.append('\n')
            }
            out.append(row.joinToString(CELL_SEPARATOR) { it.text.trim() })
        }
        return out.toString()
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

    /**
     * True when the page starts a new paragraph before [current]: a larger vertical gap, or a
     * new recogniser block. Only rows that are a single cell take part, so a table never gets
     * blank lines between its rows, and a block change only counts inside one recogniser.
     */
    private fun startsParagraph(previous: List<OcrLine>, current: List<OcrLine>, lineHeight: Int): Boolean {
        if (previous.size != 1 || current.size != 1) return false
        val before = previous.single()
        val after = current.single()

        if (before.source == after.source && before.block != after.block) return true
        if (lineHeight <= 0) return false
        return after.top - before.bottom >= PARAGRAPH_GAP * lineHeight
    }

    /** Usual line height on the page; 0 when nothing has a box. */
    private fun medianHeight(lines: List<OcrLine>): Int {
        val heights = lines.map { it.bottom - it.top }.filter { it > 0 }.sorted()
        if (heights.isEmpty()) return 0
        return heights[heights.size / 2]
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
