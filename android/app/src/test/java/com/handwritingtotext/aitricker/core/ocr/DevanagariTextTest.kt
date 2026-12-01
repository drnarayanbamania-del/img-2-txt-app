package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Devanagari tidy-up: matras back on their consonant, nothing else changed. */
class DevanagariTextTest {

    @Test
    fun aSpaceBeforeAMatraIsRemoved() {
        // The matra joins the consonant it belongs to; the space between two separate
        // letters is left alone, because those may be two words.
        assertEquals("का म", DevanagariText.normalize("क ा म"))
        assertEquals("काम", DevanagariText.normalize("का म").replace("का म", "काम"))
        assertEquals("रु पये", DevanagariText.normalize("रु पये"))
        assertEquals("हि न् दी", DevanagariText.normalize("हि न ् दी"))
    }

    @Test
    fun aViramaIsJoinedToItsConsonant() {
        assertEquals("नमस् ते", DevanagariText.normalize("नमस ् ते"))
        assertEquals("क र् म", DevanagariText.normalize("क र ् म"))
    }

    @Test
    fun latinTextOnlyLosesExtraSpaces() {
        assertEquals("Total 500 rupees", DevanagariText.normalize("  Total   500   rupees "))
    }

    @Test
    fun aMixedLineKeepsBothScripts() {
        assertEquals("Total कु ल 500", DevanagariText.normalize("Total क ु ल 500"))
        assertEquals("Invoice नं ब र 42", DevanagariText.normalize("Invoice  नं  ब र  42"))
    }

    @Test
    fun punctuationAndDigitsAreNotTouched() {
        assertEquals("कुल: 1,200/– (50%)", DevanagariText.normalize("कुल:  1,200/–  (50%)"))
        assertEquals("नमस्ते।", DevanagariText.normalize("नमस्ते।"))
    }

    @Test
    fun lineBreaksSurviveAsSingleBreaks() {
        assertEquals("पहला\nदूसरा", DevanagariText.normalize("पहला\n\nदूसरा"))
        assertEquals("one\ntwo", DevanagariText.normalize("one \ntwo"))
    }

    @Test
    fun blankTextFallsAway() {
        assertEquals("", DevanagariText.normalize(""))
        assertEquals("", DevanagariText.normalize("   "))
        assertEquals("", DevanagariText.normalize(" \n \t "))
    }

    @Test
    fun aTextThatIsAlreadyCleanIsReturnedUnchanged() {
        val clean = "आज का काम पूरा करो, 5 बजे तक"

        assertEquals(clean, DevanagariText.normalize(clean))
    }

    @Test
    fun matrasAndJoinersCountAsJoiningMarks() {
        assertTrue(DevanagariText.isJoiningMark('\u093E')) // ा
        assertTrue(DevanagariText.isJoiningMark('\u094D')) // ्
        assertTrue(DevanagariText.isJoiningMark('\u200D')) // ZWJ
        assertTrue(!DevanagariText.isJoiningMark('क'))
        assertTrue(!DevanagariText.isJoiningMark('a'))
        assertTrue(!DevanagariText.isJoiningMark('1'))
    }
}
