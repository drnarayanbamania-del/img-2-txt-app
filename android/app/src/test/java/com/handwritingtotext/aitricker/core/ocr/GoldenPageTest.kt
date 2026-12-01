package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * One whole page, the way [MlKitOcrEngine] sees it: two recognisers' blocks of lines and
 * elements, mapped through [OcrPageMapper] and composed by [PageComposer] — the same calls the
 * phone makes. Nothing here stubs the merger or the layout, so this is the saved text of a
 * realistic page: two Hindi paragraphs, a 2-column table and an English paragraph.
 *
 * The page is laid out with a 24 px line height, so [LayoutFormatter]'s paragraph threshold is
 * 0.8 x 24 = 19.2 px of gap.
 */
class GoldenPageTest {

    @Test
    fun aMixedPageWithATableComposesToTheTextTheAppSaves() {
        val latin = OcrPageMapper.toPage(
            listOf(
                // The line the Devanagari model read only half of: it sits exactly on the
                // Hindi line at top = 160, so the merger must fold "500 rupees" into it.
                RecognizedBlock(
                    listOf(
                        line(
                            "500 rupees",
                            top = 160,
                            left = 140,
                            right = 400,
                            elements = arrayOf(
                                element("500", left = 140, right = 190),
                                element("rupees", left = 200, right = 300),
                            ),
                        ),
                    ),
                ),
                // One row per pair of cell lines, 44 px apart: a gap well over the 19.2 px
                // paragraph threshold, which the table must not turn into blank lines.
                RecognizedBlock(
                    listOf(
                        cell("Item", top = 380, left = 40, right = 140),
                        cell("Qty", top = 380, left = 560, right = 620),
                        cell("Pen", top = 424, left = 40, right = 100),
                        cell("3", top = 424, left = 560, right = 580),
                        cell("Book", top = 468, left = 40, right = 120),
                        cell("1", top = 468, left = 560, right = 580),
                    ),
                ),
                RecognizedBlock(
                    listOf(
                        line(
                            "The total comes to 4 rupees.",
                            top = 560,
                            elements = arrayOf(
                                element("The", left = 40, right = 80),
                                element("total", left = 90, right = 140),
                                element("comes", left = 150, right = 210),
                                element("to", left = 220, right = 240),
                                element("4", left = 250, right = 262),
                                element("rupees.", left = 272, right = 340),
                            ),
                        ),
                        line("Please check the figures.", top = 590),
                    ),
                ),
            ),
        )

        val devanagari = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(
                    listOf(
                        line("पहला पैराग्राफ यहाँ से शुरू होता है।", top = 100),
                        line("इसकी दूसरी पंक्ति है।", top = 130),
                        line(
                            "कुल",
                            top = 160,
                            elements = arrayOf(element("कुल", left = 40, right = 110)),
                        ),
                    ),
                ),
                RecognizedBlock(
                    listOf(
                        line("दूसरा पैराग्राफ अंत में है।", top = 240),
                        line("यह भी दो पंक्तियों का है।", top = 270),
                    ),
                ),
            ),
        )

        val result = PageComposer.require(latin = latin, devanagari = devanagari)

        assertEquals(
            """
            पहला पैराग्राफ यहाँ से शुरू होता है।
            इसकी दूसरी पंक्ति है।
            कुल 500 rupees

            दूसरा पैराग्राफ अंत में है।
            यह भी दो पंक्तियों का है।
            Item | Qty
            Pen | 3
            Book | 1
            The total comes to 4 rupees.
            Please check the figures.
            """.trimIndent(),
            result.text,
        )
        assertEquals("hi", result.language)
    }

    /** A 24 px-tall line; the page's paragraph threshold is derived from this height. */
    private fun line(
        text: String,
        top: Int,
        left: Int = 40,
        right: Int = 740,
        vararg elements: RecognizedElement,
    ) = RecognizedLine(
        text = text,
        box = TextBox(left = left, top = top, right = right, bottom = top + 24),
        elements = elements.toList(),
    )

    private fun element(text: String, left: Int, right: Int) =
        RecognizedElement(text = text, box = TextBox(left = left, top = 0, right = right, bottom = 24))

    /** One cell of a table row: a line of its own, which the layout must join with ` | `. */
    private fun cell(text: String, top: Int, left: Int, right: Int) = line(
        text = text,
        top = top,
        left = left,
        right = right,
        elements = arrayOf(element(text, left = left, right = right)),
    )
}
