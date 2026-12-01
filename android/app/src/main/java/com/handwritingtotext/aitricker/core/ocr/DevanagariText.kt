package com.handwritingtotext.aitricker.core.ocr

/**
 * Tidies what the Devanagari recogniser returns without changing the words themselves.
 *
 * ML Kit often leaves a space between a consonant and the matra or virama that belongs to it
 * ("क ा म" instead of "काम", "न म स ् त े" instead of "नमस्ते"), and Hindi written that way
 * looks broken as soon as it is copied out or translated. Those marks are put back on their
 * consonant, runs of spaces become one, and nothing else is touched — Latin text, digits,
 * punctuation and the order of the words stay exactly as recognised. Pure Kotlin, so it is
 * unit-testable without ML Kit.
 */
object DevanagariText {

    /**
     * Joins each combining mark to the character before it, collapses runs of spaces and
     * trims the ends. Line breaks are kept as single breaks.
     */
    fun normalize(text: String): String {
        if (text.isEmpty()) return text

        val out = StringBuilder(text.length)
        var pendingSpace = false

        for (character in text) {
            when {
                character == '\n' || character == '\r' -> {
                    while (out.isNotEmpty() && out.last().isWhitespace()) out.setLength(out.length - 1)
                    if (out.isNotEmpty()) out.append('\n')
                    pendingSpace = false
                }

                character.isWhitespace() -> {
                    pendingSpace = out.isNotEmpty()
                }

                isJoiningMark(character) -> {
                    // The mark belongs to the character before it, even when a space or a
                    // line break got in between.
                    pendingSpace = false
                    while (out.isNotEmpty() && out.last().isWhitespace()) out.setLength(out.length - 1)
                    out.append(character)
                }

                else -> {
                    if (pendingSpace && out.isNotEmpty()) out.append(' ')
                    pendingSpace = false
                    out.append(character)
                }
            }
        }

        return out.toString().trim()
    }

    /** Matras, viramas, nukta and the joiners all belong to the letter before them. */
    fun isJoiningMark(character: Char): Boolean = when (character) {
        '\u200C', '\u200D' -> true // ZWNJ, ZWJ
        else -> when (Character.getType(character)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            -> true
            else -> false
        }
    }
}
