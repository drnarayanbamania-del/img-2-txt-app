package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Choosing the best of the four readings of a photo. */
class RotationPolicyTest {

    private val upright = RotationPolicy.Candidate(
        "Invoice total: 1200\nPaid on 4 March",
        rotation = 0,
    )

    /** A sideways page usually comes back as punctuation and stray marks. */
    private val sideways = RotationPolicy.Candidate("| — . ' ' · | .", rotation = 90)

    private val upsideDown = RotationPolicy.Candidate("ǝuıɔuı", rotation = 180)

    @Test
    fun theFourAnglesAreUprightFirstAndTheFallbacksAreTheOtherThree() {
        assertEquals(listOf(0, 90, 180, 270), RotationPolicy.ROTATIONS.toList())
        assertEquals(listOf(90, 180, 270), RotationPolicy.FALLBACK_ROTATIONS)
    }

    @Test
    fun aGoodUprightReadingNeedsNoRotation() {
        val text = "Invoice total: 1200\nPaid on 4 March"

        assertTrue(RotationPolicy.isConfident(text))
        assertEquals(emptyList<Int>(), RotationPolicy.plan(text))
    }

    @Test
    fun aGoodHindiReadingIsConfidentToo() {
        val text = "\u0906\u091c \u0915\u093e \u0915\u093e\u092e \u092a\u0942\u0930\u093e \u0915\u0930\u094b"

        assertTrue(RotationPolicy.isConfident(text))
        assertEquals(emptyList<Int>(), RotationPolicy.plan(text))
    }

    @Test
    fun aWeakUprightReadingFallsBackToTheOtherAngles() {
        assertEquals(listOf(90, 180, 270), RotationPolicy.plan("| — . ' ' · | ."))
        assertEquals(listOf(90, 180, 270), RotationPolicy.plan(""))
        assertEquals(listOf(90, 180, 270), RotationPolicy.plan("   "))
    }

    @Test
    fun aShortUprightReadingIsNotTrustedOnItsOwn() {
        // Seven letters is under the threshold, so this still tries the other angles.
        assertEquals(listOf(90, 180, 270), RotationPolicy.plan("Paid ok"))
        assertFalse(RotationPolicy.isConfident("Paid ok"))
    }

    @Test
    fun mostlyPunctuationIsNotConfidentEvenWhenLong() {
        val noisy = "a. b. c. d. e. f. g. h. i. j. . . . . . . . . . ."

        assertFalse(RotationPolicy.isConfident(noisy))
        assertEquals(listOf(90, 180, 270), RotationPolicy.plan(noisy))
    }

    @Test
    fun blankTextIsNeverConfident() {
        assertFalse(RotationPolicy.isConfident(""))
        assertFalse(RotationPolicy.isConfident(" \n\t "))
    }

    @Test
    fun theScoreCountsLettersAndDigitsOnly() {
        assertEquals(4, RotationPolicy.score("Hi 42!"))
        assertEquals(0, RotationPolicy.score("| — . ' "))
        assertEquals(0, RotationPolicy.score("   \n "))
        assertEquals(3, RotationPolicy.score("नमस"))
    }

    @Test
    fun theMostReadableReadingWins() {
        val best = RotationPolicy.bestOf(listOf(sideways, upright, upsideDown))

        assertEquals(upright, best)
    }

    @Test
    fun aSidewaysPageBeatsAnUnreadableUprightOne() {
        val blankUpright = RotationPolicy.Candidate("' . |", rotation = 0)
        val readableSideways = RotationPolicy.Candidate("Purchase order", rotation = 90)

        assertEquals(readableSideways, RotationPolicy.bestOf(listOf(blankUpright, readableSideways)))
    }

    @Test
    fun aTieKeepsTheLessRotatedReading() {
        val first = RotationPolicy.Candidate("same text", rotation = 0)
        val second = RotationPolicy.Candidate("same text", rotation = 180)

        assertEquals(first, RotationPolicy.bestOf(listOf(first, second)))
    }

    @Test
    fun blankReadingsAreIgnored() {
        val blank = RotationPolicy.Candidate("  \n ", rotation = 90)

        assertNull(RotationPolicy.bestOf(listOf(blank)))
        assertNull(RotationPolicy.bestOf(emptyList()))
    }

    @Test
    fun aLongerButGarbledReadingDoesNotWin() {
        val garbled = RotationPolicy.Candidate("||| -- ... ''' ',,''  ..;;", rotation = 270)
        val shorter = RotationPolicy.Candidate("Paid", rotation = 0)

        assertEquals(shorter, RotationPolicy.bestOf(listOf(garbled, shorter)))
    }

    @Test
    fun aTiltedReadingWithOnlyASmallGainKeepsTheUprightText() {
        // Two extra characters from a sideways pass are usually a misread, not more text.
        val readable = RotationPolicy.Candidate("Total 1200", rotation = 0)
        val slightlyMore = RotationPolicy.Candidate("Total 1200 ok", rotation = 90)

        assertEquals(readable, RotationPolicy.bestOf(listOf(readable, slightlyMore)))
    }

    @Test
    fun aTiltedReadingThatFindsClearlyMoreTextWins() {
        val nearlyUnreadable = RotationPolicy.Candidate("Paid", rotation = 0)
        val readable = RotationPolicy.Candidate("Purchase order 42", rotation = 180)

        assertEquals(readable, RotationPolicy.bestOf(listOf(nearlyUnreadable, readable)))
    }

    @Test
    fun aShortUprightReadingLosesToAnyReadableAngle() {
        // Under the trusted minimum the upright pass is not worth keeping on its own.
        val junk = RotationPolicy.Candidate("| . ok", rotation = 0)
        val readable = RotationPolicy.Candidate("Invoice", rotation = 270)

        assertEquals(readable, RotationPolicy.bestOf(listOf(junk, readable)))
    }

    @Test
    fun aBlankUprightReadingLetsTheTiltedOneWin() {
        val blank = RotationPolicy.Candidate("  \n ", rotation = 0)
        val readable = RotationPolicy.Candidate("Purchase order", rotation = 90)

        assertEquals(readable, RotationPolicy.bestOf(listOf(blank, readable)))
    }

    @Test
    fun theChosenReadingKeepsItsRotation() {
        val best = RotationPolicy.bestOf(listOf(sideways, RotationPolicy.Candidate("readable", 270)))

        assertEquals(270, best?.rotation)
        assertEquals("readable", best?.text)
    }
}
