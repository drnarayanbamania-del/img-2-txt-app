package com.handwritingtotext.aitricker.core.ocr

/**
 * Decides which rotation of a photo was read best, the way the released app did: try the
 * page at four angles and keep the reading that produced the most recognisable characters.
 *
 * Pure Kotlin, so the choice is unit-testable while the rotation itself needs a device.
 */
object RotationPolicy {

    /** The four angles tried, upright first, so a tie keeps the photo as it came. */
    val ROTATIONS = intArrayOf(0, 90, 180, 270)

    /** One angle's reading. */
    data class Candidate(val text: String, val rotation: Int)

    /**
     * How much of the page came through: letters and digits, which a wrongly rotated page
     * loses first (ML Kit returns punctuation, boxes or nothing instead of words). Text
     * length would reward a page full of stray marks, so it is not used.
     */
    fun score(text: String): Int = text.count { it.isLetterOrDigit() }

    /** The highest-scoring reading; ties keep the earlier (less rotated) one. */
    fun bestOf(candidates: List<Candidate>): Candidate? {
        var best: Candidate? = null
        var bestScore = -1
        for (candidate in candidates) {
            if (candidate.text.isBlank()) continue
            val score = score(candidate.text)
            if (score > bestScore) {
                best = candidate
                bestScore = score
            }
        }
        return best
    }
}
