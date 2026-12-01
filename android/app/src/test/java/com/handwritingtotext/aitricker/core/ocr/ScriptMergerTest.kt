package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The merge rule that lets one page hold Hindi and English at once. */
class ScriptMergerTest {

    private fun line(text: String, top: Int = 0, left: Int = 0, height: Int = 20, width: Int = 400) =
        OcrLine(text = text, top = top, left = left, bottom = top + height, right = left + width)

    private fun page(vararg lines: OcrLine) = OcrPage(lines.toList())

    @Test
    fun anEnglishOnlyPageKeepsTheLatinResult() {
        val merged = ScriptMerger.merge(
            latin = page(line("Hello world", top = 10)),
            devanagari = page(),
        )

        assertEquals("Hello world", merged)
    }

    @Test
    fun aHindiOnlyPageKeepsTheDevanagariResult() {
        val merged = ScriptMerger.merge(
            latin = page(),
            devanagari = page(line("नमस्ते दोस्त", top = 10)),
        )

        assertEquals("नमस्ते दोस्त", merged)
    }

    @Test
    fun aMixedPageKeepsBothScripts() {
        val merged = ScriptMerger.merge(
            latin = page(
                line("Finish the report by 5", top = 200),
                line("नमस्ते दोस्त", top = 10),
            ),
            devanagari = page(
                line("नमस्ते दोस्त", top = 10),
                line("Finish the report by 5", top = 200),
            ),
        )

        assertEquals("नमस्ते दोस्त\nFinish the report by 5", merged)
    }

    @Test
    fun linesComeBackInReadingOrderNotRecogniserOrder() {
        val merged = ScriptMerger.merge(
            latin = page(line("third", top = 300), line("first", top = 100)),
            devanagari = page(line("दूसरा", top = 200)),
        )

        assertEquals("first\nदूसरा\nthird", merged)
    }

    @Test
    fun aMixedRowKeepsItsCellsSideBySide() {
        val merged = ScriptMerger.merge(
            latin = page(line("Invoice total", top = 12, left = 600)),
            devanagari = page(line("\u0928\u092e\u0938\u094d\u0924\u0947 \u0926\u094b\u0938\u094d\u0924", top = 10, left = 0)),
        )

        assertEquals("\u0928\u092e\u0938\u094d\u0924\u0947 \u0926\u094b\u0938\u094d\u0924 | Invoice total", merged)
    }

    @Test
    fun aTableFromBothScriptsKeepsItsColumns() {
        val merged = ScriptMerger.merge(
            latin = page(
                line("Item", top = 10, left = 0),
                line("Qty", top = 10, left = 500),
                line("Pen", top = 50, left = 0),
                line("3", top = 50, left = 500),
            ),
            devanagari = page(
                line("\u0935\u0938\u094d\u0924\u0941", top = 50, left = 0),
            ),
        )

        assertEquals("Item | Qty\n\u0935\u0938\u094d\u0924\u0941 | 3", merged)
    }

    @Test
    fun aLatinLineWithDevanagariIsNotPrintedTwice() {
        val mixedLine = "Invoice नम्बर 42"
        val merged = ScriptMerger.merge(
            latin = page(line(mixedLine, top = 10)),
            devanagari = page(line(mixedLine, top = 10)),
        )

        assertEquals(mixedLine, merged)
    }

    @Test
    fun fallsBackToTheLongerResultWhenTheMergeLostText() {
        // The Latin recogniser read the whole page as Devanagari, so every one of its lines is
        // dropped from the Latin side and the merge is left with a single short line. The
        // guard has to reject that merge and keep the longer single result.
        val longLatin = (1..10).joinToString("\n") { "\u0939\u093f\u0928\u094d\u0926\u0940 \u0932\u093e\u0907\u0928 $it" }
        val merged = ScriptMerger.merge(
            latin = OcrPage(longLatin.split("\n").mapIndexed { index, text -> line(text, top = index * 30) }),
            devanagari = page(line("\u0915", top = 0)),
        )

        assertEquals(longLatin, merged)
    }

    @Test
    fun anEnglishWordInsideAHindiLineIsKept() {
        // The Devanagari model read only "कुल" of "Total 500 कुल"; the Latin model had the
        // numbers and the English word but not the Hindi one.
        val merged = ScriptMerger.merge(
            latin = page(
                OcrLine(
                    text = "Total 500",
                    top = 10,
                    left = 0,
                    bottom = 30,
                    right = 800,
                    words = listOf(
                        OcrWord("Total", left = 0, right = 90),
                        OcrWord("500", left = 300, right = 370),
                    ),
                ),
            ),
            devanagari = page(
                OcrLine(
                    text = "कुल",
                    top = 10,
                    left = 600,
                    bottom = 30,
                    right = 800,
                    words = listOf(OcrWord("कुल", left = 600, right = 700)),
                ),
            ),
        )

        assertEquals("Total 500 कुल", merged)
    }

    @Test
    fun aWordTheHindiLineAlreadyCoversIsNotAddedTwice() {
        val latin = OcrPage(
            listOf(
                OcrLine(
                    text = "500",
                    top = 10,
                    bottom = 30,
                    right = 400,
                    words = listOf(OcrWord("500", left = 300, right = 370)),
                ),
            ),
        )
        val devanagari = OcrPage(
            listOf(
                OcrLine(
                    text = "कुल 500",
                    top = 10,
                    bottom = 30,
                    right = 400,
                    words = listOf(
                        OcrWord("कुल", left = 0, right = 100),
                        OcrWord("500", left = 300, right = 370),
                    ),
                ),
            ),
        )

        assertEquals("कुल 500", ScriptMerger.merge(latin, devanagari))
    }

    @Test
    fun anInsertedWordKeepsTheLeftToRightOrder() {
        val latin = OcrPage(
            listOf(
                OcrLine(
                    text = "500",
                    top = 10,
                    bottom = 30,
                    right = 800,
                    words = listOf(OcrWord("500", left = 300, right = 370)),
                ),
            ),
        )
        val devanagari = OcrPage(
            listOf(
                OcrLine(
                    text = "कुल रुपये",
                    top = 10,
                    bottom = 30,
                    right = 800,
                    words = listOf(
                        OcrWord("कुल", left = 0, right = 100),
                        OcrWord("रुपये", left = 600, right = 750),
                    ),
                ),
            ),
        )

        assertEquals("कुल 500 रुपये", ScriptMerger.merge(latin, devanagari))
    }

    @Test
    fun aHindiWordReadAsLatinJunkIsNotDuplicated() {
        val latin = OcrPage(
            listOf(
                OcrLine(
                    text = "qRr",
                    top = 10,
                    bottom = 30,
                    right = 120,
                    words = listOf(OcrWord("qRr", left = 10, right = 110)),
                ),
            ),
        )
        val devanagari = OcrPage(
            listOf(
                OcrLine(
                    text = "काम",
                    top = 10,
                    bottom = 30,
                    right = 120,
                    words = listOf(OcrWord("काम", left = 10, right = 110)),
                ),
            ),
        )

        assertEquals("काम", ScriptMerger.merge(latin, devanagari))
    }

    @Test
    fun aWordWithoutABoxIsNotPushedToTheStartOfTheLine() {
        // The Latin model returned one element with no bounding box. It has no place in the
        // line, so it is dropped instead of sorting to the front and breaking the order.
        val merged = ScriptMerger.merge(
            latin = page(
                OcrLine(
                    text = "Stray Total 500",
                    top = 10,
                    left = 0,
                    bottom = 30,
                    right = 800,
                    words = listOf(
                        OcrWord("Stray", left = 0, right = 0),
                        OcrWord("Total", left = 0, right = 90),
                        OcrWord("500", left = 300, right = 370),
                    ),
                ),
            ),
            devanagari = page(
                OcrLine(
                    text = "\u0915\u0941\u0932",
                    top = 10,
                    left = 600,
                    bottom = 30,
                    right = 800,
                    words = listOf(OcrWord("\u0915\u0941\u0932", left = 600, right = 700)),
                ),
            ),
        )

        assertEquals("Total 500 \u0915\u0941\u0932", merged)
    }

    @Test
    fun aLineWithoutWordBoxesIsLeftAsItIs() {
        val latin = line("Extra words", top = 10, left = 0)
        val devanagari = line("\u0915\u0941\u0932", top = 10, left = 0)

        assertEquals(devanagari, ScriptMerger.fillGaps(latin, devanagari))
        assertEquals(devanagari, ScriptMerger.fillGaps(devanagari, devanagari))
    }

    @Test
    fun brokenMatrasAreRepairedOnTheWayOut() {
        val merged = ScriptMerger.merge(
            latin = page(),
            devanagari = page(line("\u0915 \u093e \u092e", top = 10)),
        )

        assertEquals("\u0915\u093e \u092e", merged)
    }

    @Test
    fun anEmptyPageMergesToAnEmptyString() {
        assertEquals("", ScriptMerger.merge(latin = page(), devanagari = page()))
    }

    @Test
    fun devanagariDetectionUsesTheUnicodeBlockOnly() {
        assertTrue(ScriptMerger.hasDevanagari("नमस्ते"))
        assertTrue(ScriptMerger.hasDevanagari("hello न"))
        assertFalse(ScriptMerger.hasDevanagari("hello world"))
        assertFalse(ScriptMerger.hasDevanagari("١٢٣"))
        assertEquals(2, ScriptMerger.devanagariLetterCount("नम"))
    }

    @Test
    fun theLanguageHintFollowsTheScript() {
        assertEquals("hi", ScriptMerger.hintLanguage("नमस्ते hello"))
        assertEquals("en", ScriptMerger.hintLanguage("hello world"))
        assertEquals("en", ScriptMerger.hintLanguage("123 456"))
    }
}
