package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Keeps the page's rows and columns instead of flattening them into paragraphs. */
class LayoutFormatterTest {

    private fun line(
        text: String,
        top: Int = 0,
        left: Int = 0,
        height: Int = 20,
        width: Int = 200,
        block: Int = 0,
        source: Int = OcrLine.SOURCE_LATIN,
    ) = OcrLine(
        text = text,
        top = top,
        left = left,
        bottom = top + height,
        right = left + width,
        block = block,
        source = source,
    )

    @Test
    fun oneLinePerRowInTopOrder() {
        val text = LayoutFormatter.toText(
            listOf(
                line("third", top = 160),
                line("first", top = 100),
                line("second", top = 130),
            ),
        )

        assertEquals("first\nsecond\nthird", text)
    }

    @Test
    fun cellsSharingARowAreKeptApart() {
        val text = LayoutFormatter.toText(
            listOf(
                line("Name", top = 10, left = 0),
                line("Amount", top = 12, left = 400),
            ),
        )

        assertEquals("Name | Amount", text)
    }

    @Test
    fun threeColumnsKeepLeftToRightOrder() {
        val text = LayoutFormatter.toText(
            listOf(
                line("Qty", top = 10, left = 600),
                line("Item", top = 10, left = 0),
                line("Price", top = 10, left = 300),
            ),
        )

        assertEquals("Item | Price | Qty", text)
    }

    @Test
    fun aTableKeepsItsRowsAndColumns() {
        val lines = listOf(
            line("Item", top = 10, left = 0),
            line("Qty", top = 10, left = 400),
            line("Pen", top = 50, left = 0),
            line("3", top = 50, left = 400),
            line("Book", top = 90, left = 0),
            line("1", top = 90, left = 400),
        )

        assertEquals("Item | Qty\nPen | 3\nBook | 1", LayoutFormatter.toText(lines))
    }

    @Test
    fun slightBaselineJitterStaysOneRow() {
        val text = LayoutFormatter.toText(
            listOf(
                line("Left", top = 100, left = 0),
                line("Right", top = 106, left = 500),
            ),
        )

        assertEquals("Left | Right", text)
    }

    @Test
    fun linesThatOnlyTouchAreNotARow() {
        val text = LayoutFormatter.toText(
            listOf(
                line("above", top = 100, height = 20),
                line("below", top = 125, height = 20),
            ),
        )

        assertEquals("above\nbelow", text)
    }

    @Test
    fun aLineWithoutABoxKeepsItsOwnRow() {
        val text = LayoutFormatter.toText(
            listOf(
                OcrLine("no box"),
                line("boxed", top = 0, left = 0),
            ),
        )

        assertEquals("no box\nboxed", text)
    }

    @Test
    fun blankLinesAreDropped() {
        val text = LayoutFormatter.toText(
            listOf(
                line("kept", top = 10),
                line("   ", top = 50),
            ),
        )

        assertEquals("kept", text)
    }

    @Test
    fun aLineWithNoLetterOrDigitIsDropped() {
        val text = LayoutFormatter.toText(
            listOf(
                line("Total", top = 10),
                line("| |", top = 10, left = 400),
                line("— · ·", top = 40),
                line("500", top = 40),
            ),
        )

        assertEquals("Total\n500", text)
    }

    @Test
    fun digitsAndDevanagariCountAsText() {
        val text = LayoutFormatter.toText(
            listOf(
                line("\u0967\u0968\u0969", top = 10, left = 0),
                line("\u0915\u0941\u0932", top = 10, left = 300),
                line("| |", top = 10, left = 600),
            ),
        )

        assertEquals("\u0967\u0968\u0969 | \u0915\u0941\u0932", text)
    }

    @Test
    fun aParagraphGapBecomesABlankLine() {
        val text = LayoutFormatter.toText(
            listOf(
                line("\u092a\u0939\u0932\u093e \u092a\u0948\u0930\u093e\u0917\u094d\u0930\u093e\u092b", top = 10),
                line("\u0926\u0942\u0938\u0930\u093e \u092a\u0948\u0930\u093e\u0917\u094d\u0930\u093e\u092b", top = 100),
            ),
        )

        assertEquals(
            "\u092a\u0939\u0932\u093e \u092a\u0948\u0930\u093e\u0917\u094d\u0930\u093e\u092b\n\n\u0926\u0942\u0938\u0930\u093e \u092a\u0948\u0930\u093e\u0917\u094d\u0930\u093e\u092b",
            text,
        )
    }

    @Test
    fun normalLineSpacingStaysASingleBreak() {
        val text = LayoutFormatter.toText(
            (0..3).map { index -> line("line $index", top = 10 + index * 28) },
        )

        assertEquals("line 0\nline 1\nline 2\nline 3", text)
    }

    @Test
    fun aNewBlockStartsAParagraphEvenWithoutAGap() {
        val text = LayoutFormatter.toText(
            listOf(
                line("first block", top = 10, block = 0),
                line("second block", top = 40, block = 1),
            ),
        )

        assertEquals("first block\n\nsecond block", text)
    }

    @Test
    fun aBlockChangeBetweenTheTwoRecognisersIsNotAParagraph() {
        // The two models number their blocks independently, so this pair is still one
        // paragraph: a Hindi line with the English line under it.
        val text = LayoutFormatter.toText(
            listOf(
                line("\u0915\u0941\u0932", top = 10, block = 2, source = OcrLine.SOURCE_DEVANAGARI),
                line("Invoice total", top = 40, block = 0, source = OcrLine.SOURCE_LATIN),
            ),
        )

        assertEquals("\u0915\u0941\u0932\nInvoice total", text)
    }

    @Test
    fun aTableKeepsOneLinePerRowEvenWhenRowsAreFarApart() {
        val text = LayoutFormatter.toText(
            listOf(
                line("Item", top = 10, left = 0),
                line("Qty", top = 10, left = 400),
                line("Pen", top = 100, left = 0),
                line("3", top = 100, left = 400),
            ),
        )

        assertEquals("Item | Qty\nPen | 3", text)
    }

    @Test
    fun rowsAreTheGroupingTheTextShows() {
        val rows = LayoutFormatter.toRows(
            listOf(
                line("A", top = 10, left = 0),
                line("B", top = 10, left = 300),
                line("C", top = 60, left = 0),
            ),
        )

        assertEquals(listOf(listOf("A", "B"), listOf("C")), rows.map { row -> row.map { it.text } })
        assertTrue(rows.first().all { it.top == 10 })
    }
}
