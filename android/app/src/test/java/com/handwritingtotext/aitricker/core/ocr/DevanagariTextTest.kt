package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Devanagari tidy-up: split matras and split letters rejoined, real words untouched. */
class DevanagariTextTest {

    @Test
    fun aSpaceBeforeAMatraIsRemoved() {
        assertEquals("का", DevanagariText.normalize("क ा"))
        assertEquals("रुपये", DevanagariText.normalize("रु प य े"))
        assertEquals("हिन्दी", DevanagariText.normalize("हि न ् दी"))
    }

    @Test
    fun aViramaIsJoinedToItsConsonant() {
        assertEquals("नमस् ते", DevanagariText.normalize("नमस ् ते"))
        assertEquals("कर्म", DevanagariText.normalize("क र ् म"))
    }

    @Test
    fun aWordSplitIntoEveryLetterIsRejoined() {
        assertEquals("काम", DevanagariText.normalize("क ा म"))
        assertEquals("नमस्ते", DevanagariText.normalize("न म स ् त े"))
        assertEquals("रुपये", DevanagariText.normalize("र ु प य े"))
    }

    @Test
    fun realWordsAreNeverMerged() {
        // "हम" and "ने" are two letters each: a real boundary, so nothing is joined.
        assertEquals("हम ने कहा", DevanagariText.normalize("हम ने कहा"))
        assertEquals("मेरा नाम राम है", DevanagariText.normalize("मेरा नाम राम है"))
        assertEquals("काम पूरा करो", DevanagariText.normalize("काम  पूरा   करो"))
    }

    @Test
    fun aLineWithOneRealWordIsLeftAlone() {
        // Mixed split and real text: the rule stays off so nothing can be merged wrongly.
        assertEquals("का म आज", DevanagariText.normalize("क ा म आज"))
    }

    @Test
    fun aListOfSeparatedLettersIsNotJoined() {
        assertEquals("क, ख, ग", DevanagariText.normalize("क,  ख,  ग"))
        // Bare consonants, none of them half a syllable: a written list, left as it is.
        assertEquals("क ख ग", DevanagariText.normalize("क ख ग"))
        assertEquals("कु ल: 500", DevanagariText.normalize("क ु ल: 500"))
    }

    @Test
    fun latinTextOnlyLosesExtraSpaces() {
        assertEquals("Total 500 rupees", DevanagariText.normalize("  Total   500   rupees "))
    }

    @Test
    fun aMixedLineKeepsBothScripts() {
        assertEquals("Total कुल 500", DevanagariText.normalize("Total क ु ल 500"))
        assertEquals("Invoice नंबर 42", DevanagariText.normalize("Invoice नं ब र 42"))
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
        assertEquals("काम\nकाम", DevanagariText.normalize("क ा म\nक ा म"))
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
