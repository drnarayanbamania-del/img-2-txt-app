package com.handwritingtotext.aitricker.core.text

import org.junit.Assert.assertEquals
import org.junit.Test

class TextMetricsTest {

    @Test
    fun countsWordsSeparatedBySingleSpaces() {
        assertEquals(2, TextMetrics.wordCount("hello world"))
    }

    @Test
    fun collapsesRunsOfWhitespaceIncludingNewlinesAndTabs() {
        assertEquals(4, TextMetrics.wordCount("one   two\n\nthree\tfour"))
        assertEquals(3, TextMetrics.wordCount("  leading and trailing  "))
    }

    @Test
    fun countsNothingForBlankText() {
        assertEquals(0, TextMetrics.wordCount(""))
        assertEquals(0, TextMetrics.wordCount("   \n\t "))
    }

    @Test
    fun countsHindiWords() {
        assertEquals(3, TextMetrics.wordCount("नमस्ते दुनिया आपका"))
        assertEquals(2, TextMetrics.wordCount("शुभ  प्रभात"))
    }

    @Test
    fun countsCharactersIncludingWhitespace() {
        assertEquals(11, TextMetrics.charCount("hello world"))
        assertEquals(0, TextMetrics.charCount(""))
        assertEquals(4, TextMetrics.charCount("abc\n"))
    }

    @Test
    fun takesTheFirstNonBlankLineAsTitle() {
        assertEquals("Handwritten note", TextMetrics.titleOf("\n\n   Handwritten note  \nsecond line"))
    }

    @Test
    fun shortensLongTitlesToFortyEightCharacters() {
        val longLine = "a".repeat(120)

        val title = TextMetrics.titleOf(longLine)

        assertEquals(48, title.length)
        assertEquals("a".repeat(48), title)
    }

    @Test
    fun fallsBackWhenThereIsNoText() {
        assertEquals("Untitled scan", TextMetrics.titleOf("   \n\n  "))
    }
}
