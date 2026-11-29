package com.handwritingtotext.aitricker.core.text

/**
 * Measurements stored with every saved scan. Kept free of Android and network types so
 * the counting rules can be tested directly.
 */
object TextMetrics {

    private val WHITESPACE = Regex("\\s+")
    private const val TITLE_MAX_LENGTH = 48
    private const val FALLBACK_TITLE = "Untitled scan"

    /** Words separated by any run of whitespace, including newlines and tabs. */
    fun wordCount(text: String): Int = text.split(WHITESPACE).count { it.isNotBlank() }

    fun charCount(text: String): Int = text.length

    /** The first non-blank line, trimmed and shortened, used as the scan title. */
    fun titleOf(text: String): String =
        text.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?.take(TITLE_MAX_LENGTH)
            ?: FALLBACK_TITLE
}
