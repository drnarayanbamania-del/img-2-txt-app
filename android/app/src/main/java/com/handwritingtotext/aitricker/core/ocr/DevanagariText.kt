package com.handwritingtotext.aitricker.core.ocr

/**
 * Tidies what the Devanagari recogniser returns without changing the words themselves.
 *
 * ML Kit splits Hindi in two ways:
 *
 * 1. a space between a consonant and the matra or virama that belongs to it
 *    ("क ा म"), and
 * 2. sometimes a space between every letter of a word ("न म स ् ते").
 *
 * Both are rejoined, but only when that cannot collide with a real word boundary:
 *
 * - a matra/virama/nukta/joiner is always put back on the character before it, because it
 *   cannot stand on its own;
 * - whole letters are joined only when **every** Devanagari token on that line is a single
 *   letter plus its marks. Real Hindi words are two or more letters ("हम", "ने", "कहा"), so a
 *   line that still contains one of those is left exactly as recognised. Tokens carrying
 *   anything else (punctuation, digits, Latin) turn the rule off too, so "क, ख, ग" survives.
 *
 * Nothing else in the text is rewritten. Pure Kotlin, so it is unit-testable without ML Kit.
 */
object DevanagariText {

    /**
     * Joins each combining mark to the character before it, rejoins per-letter splitting when
     * the whole line is split that way, collapses runs of spaces and trims the ends. Line
     * breaks are kept as single breaks.
     */
    fun normalize(text: String): String {
        if (text.isEmpty()) return text
        return text.split('\n', '\r')
            .map { line -> rejoinLetters(attachMarks(line)) }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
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

    /** A Devanagari letter or digit, i.e. a character that can start a word. */
    fun isDevanagariLetter(character: Char): Boolean =
        character.isLetter() &&
            character.code in ScriptMerger.DEVANAGARI_START..ScriptMerger.DEVANAGARI_END

    /**
     * Puts every joining mark back on the character before it and turns runs of whitespace
     * into one space. This is the part that only ever fixes what cannot stand alone.
     */
    private fun attachMarks(line: String): String {
        val out = StringBuilder(line.length)
        var pendingSpace = false

        for (character in line) {
            when {
                character.isWhitespace() -> pendingSpace = out.isNotEmpty()

                isJoiningMark(character) -> {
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

    /**
     * Rejoins a line whose letters were all split apart: "क ा म" is already "का म" after
     * [attachMarks], and becomes "काम" here. A line that still holds a real word is not
     * touched, so "हम ने कहा" keeps its spaces.
     */
    private fun rejoinLetters(line: String): String {
        val tokens = line.split(' ').filter { it.isNotEmpty() }
        if (tokens.size < 2) return line

        val devanagariTokens = tokens.filter { token -> token.any(::isDevanagariLetter) }
        if (devanagariTokens.size < 2) return line
        if (devanagariTokens.any { !isSingleLetterToken(it) }) return line
        // A bare consonant line ("क ख ग", letters being listed) carries no half-finished
        // syllable, so it is a list of separate letters and stays as it is. At least one
        // token has to end in a matra, virama or nukta for the split to be an artefact.
        if (devanagariTokens.none { isJoiningMark(it.last()) }) return line

        val out = StringBuilder(line.length)
        var joinNext = false
        for (token in tokens) {
            val syllable = isSingleLetterToken(token)
            if (out.isNotEmpty() && !(joinNext && syllable)) out.append(' ')
            out.append(token)
            joinNext = syllable
        }
        return out.toString()
    }

    /** One Devanagari letter plus its marks, and nothing else — a split half of a word. */
    private fun isSingleLetterToken(token: String): Boolean {
        if (token.count(::isDevanagariLetter) != 1) return false
        return token.all { isDevanagariLetter(it) || isJoiningMark(it) }
    }
}
