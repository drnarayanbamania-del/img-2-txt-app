package com.handwritingtotext.aitricker.core.ocr

/**
 * Decides which reading of a photo to keep.
 *
 * A page is read upright first. If that reading looks like real text it is kept and no
 * rotation is tried — the fast path that keeps a 20-page batch quick. Only a weak upright
 * reading falls back to the other three angles, and then the one with the most recognisable
 * characters wins (the released app's retry).
 *
 * Pure Kotlin, so the choice is unit-testable while the rotation itself needs a device.
 */
object RotationPolicy {

    /** The four angles, upright first. */
    val ROTATIONS = intArrayOf(0, 90, 180, 270)

    /** Angles to try after a weak upright reading. */
    val FALLBACK_ROTATIONS = listOf(90, 180, 270)

    /** Below this many letters/digits an upright reading is not trusted. */
    const val CONFIDENT_MIN_CHARACTERS = 8

    /** ... and it also has to be mostly text, not punctuation or stray marks. */
    const val CONFIDENT_MIN_RATIO = 0.6f

    /**
     * A tilted reading has to find this many more readable characters — and this much more
     * again — before it replaces the upright one. A sideways pass that adds a stray letter or
     * two is usually a misread, so keeping the upright reading is the safer text.
     */
    const val ROTATION_IMPROVEMENT_CHARS = 8
    const val ROTATION_IMPROVEMENT_RATIO = 1.2f

    /** One angle's reading. */
    data class Candidate(val text: String, val rotation: Int)

    /**
     * How much of the page came through: letters, digits and the combining marks Hindi needs
     * (matras are not letters, and counting only letters would make every Hindi page look
     * weak). A wrongly rotated page loses these first — ML Kit returns punctuation, boxes or
     * nothing instead of words — while plain text length would reward stray marks.
     */
    fun score(text: String): Int = text.count(::isReadable)

    /** Letters, digits, and the combining marks that carry Devanagari vowels. */
    fun isReadable(character: Char): Boolean {
        if (character.isLetterOrDigit()) return true
        return when (Character.getType(character)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            -> true
            else -> false
        }
    }

    /**
     * True when an upright reading is good enough to stop: enough letters and digits, and
     * they make up most of the visible characters. A sideways page fails both, because ML Kit
     * returns punctuation, boxes or nothing instead of words.
     */
    fun isConfident(text: String): Boolean {
        val visible = text.count { !it.isWhitespace() }
        if (visible == 0) return false
        val readable = score(text)
        return readable >= CONFIDENT_MIN_CHARACTERS &&
            readable.toFloat() / visible >= CONFIDENT_MIN_RATIO
    }

    /**
     * The angles to read after the upright pass: none when it was good, otherwise the rest.
     * The upright reading itself is not repeated.
     */
    fun plan(uprightText: String): List<Int> =
        if (isConfident(uprightText)) emptyList() else FALLBACK_ROTATIONS

    /**
     * The reading to keep: the upright one unless another angle is clearly better. Ties keep
     * the earlier (less rotated) one, and a blank reading never wins.
     */
    fun bestOf(candidates: List<Candidate>): Candidate? {
        val readings = candidates.filter { it.text.isNotBlank() }
        if (readings.isEmpty()) return null

        val best = readings.reduce { winner, candidate ->
            if (score(candidate.text) > score(winner.text)) candidate else winner
        }
        val upright = readings.firstOrNull { it.rotation == 0 }
        if (upright == null || best === upright) return best

        val uprightScore = score(upright.text)
        val bestScore = score(best.text)
        val clearlyBetter = if (uprightScore < CONFIDENT_MIN_CHARACTERS) {
            // The upright pass barely read anything, so any better angle is worth taking.
            bestScore > uprightScore
        } else {
            bestScore >= uprightScore + ROTATION_IMPROVEMENT_CHARS &&
                bestScore >= uprightScore * ROTATION_IMPROVEMENT_RATIO
        }
        return if (clearlyBetter) best else upright
    }
}
