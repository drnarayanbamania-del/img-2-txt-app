package com.handwritingtotext.aitricker.core.translate

/**
 * Detects the language of recognised text. Split out from ML Kit for the same reason as
 * [TranslationEngine]: the detection rules can then be tested without native models.
 */
interface LanguageIdentifier {

    /** A BCP-47 tag such as `en` or `hi`, or null when the language is undetermined. */
    suspend fun identify(text: String): String?

    /** Frees the detector. */
    fun release()
}
