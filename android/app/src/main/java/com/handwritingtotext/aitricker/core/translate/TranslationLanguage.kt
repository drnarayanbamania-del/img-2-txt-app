package com.handwritingtotext.aitricker.core.translate

/** One translation target: the BCP-47 code ML Kit uses plus the label the picker shows. */
data class TranslationLanguage(val code: String, val label: String)

/**
 * The languages the Play listing promises, all of them backed by ML Kit's on-device
 * translation models. Codes are BCP-47 because both ML Kit and the OCR backend speak them.
 *
 * Kept free of ML Kit types so the catalog and its rules can be tested on the JVM.
 */
object TranslationLanguages {

    const val SOURCE_FALLBACK = "en"

    val SUPPORTED: List<TranslationLanguage> = listOf(
        TranslationLanguage("en", "English"),
        TranslationLanguage("hi", "Hindi"),
        TranslationLanguage("es", "Spanish"),
        TranslationLanguage("fr", "French"),
        TranslationLanguage("de", "German"),
        TranslationLanguage("ar", "Arabic"),
        TranslationLanguage("zh", "Chinese"),
        TranslationLanguage("ja", "Japanese"),
        TranslationLanguage("ko", "Korean"),
        TranslationLanguage("ru", "Russian"),
        TranslationLanguage("pt", "Portuguese"),
        TranslationLanguage("bn", "Bengali"),
        TranslationLanguage("ur", "Urdu"),
        TranslationLanguage("ta", "Tamil"),
        TranslationLanguage("te", "Telugu"),
        TranslationLanguage("mr", "Marathi"),
        TranslationLanguage("gu", "Gujarati"),
        TranslationLanguage("it", "Italian"),
        TranslationLanguage("nl", "Dutch"),
        TranslationLanguage("tr", "Turkish"),
        TranslationLanguage("id", "Indonesian"),
        TranslationLanguage("th", "Thai"),
        TranslationLanguage("vi", "Vietnamese"),
        TranslationLanguage("pl", "Polish"),
        TranslationLanguage("uk", "Ukrainian"),
    )

    fun find(code: String): TranslationLanguage? =
        SUPPORTED.firstOrNull { it.code.equals(code, ignoreCase = true) }

    fun isSupported(code: String): Boolean = find(code) != null

    fun labelOf(code: String): String = find(code)?.label ?: code

    /**
     * Maps a detected tag onto a supported code: `hi`, `hi-IN` and `HI` all give `hi`;
     * an unsupported or undetermined tag gives null.
     */
    fun matchSupported(tag: String?): String? {
        val raw = tag?.trim()?.lowercase().orEmpty()
        if (raw.isEmpty()) return null
        val primary = raw.substringBefore('-').substringBefore('_')
        return find(primary)?.code
    }

    /**
     * The app is Indian, so Hindi is suggested first; otherwise the first language that is
     * not the source, so picking a target always changes something.
     */
    fun defaultTargetFor(sourceCode: String): String {
        val source = sourceCode.lowercase()
        if (source != "hi") return "hi"
        return SUPPORTED.first { it.code != "hi" }.code
    }

    /** A detected or stored language may be unsupported; translation needs a real one. */
    fun sourceFor(storedLanguage: String?): String = matchSupported(storedLanguage) ?: SOURCE_FALLBACK
}
