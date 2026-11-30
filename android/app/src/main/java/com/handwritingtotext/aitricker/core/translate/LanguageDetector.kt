package com.handwritingtotext.aitricker.core.translate

/**
 * The one thing the scan repositories need from translation: "what language is this text?".
 * A single method keeps them independent of the ML Kit clients and makes them testable with
 * a lambda.
 */
fun interface LanguageDetector {

    /** A supported language code, or null when the language cannot be decided. */
    suspend fun detect(text: String): String?
}
