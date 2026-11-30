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
