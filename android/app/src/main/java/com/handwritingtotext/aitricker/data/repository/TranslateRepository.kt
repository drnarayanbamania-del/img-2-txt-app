package com.handwritingtotext.aitricker.data.repository

import com.handwritingtotext.aitricker.core.translate.LanguageDetector
import com.handwritingtotext.aitricker.core.translate.LanguageIdentifier
import com.handwritingtotext.aitricker.core.translate.TranslationEngine
import com.handwritingtotext.aitricker.core.translate.TranslationLanguages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TranslationException(message: String, cause: Throwable? = null) : Exception(message, cause)

data class Translation(
    val source: String,
    val target: String,
    val text: String,
    /** True when source and target match, so nothing was translated. */
    val unchanged: Boolean = false,
)

/**
 * Decides which language pair to use and turns engine failures into messages a user can
 * act on. The engine downloads the pair's model on first use; later calls run offline.
 */
class TranslateRepository(
    private val engine: TranslationEngine,
    private val identifier: LanguageIdentifier,
) : LanguageDetector {

    /**
     * The supported language of [text] as ML Kit identifies it, or null when the language is
     * undetermined, unsupported or detection fails. Detection never breaks a scan.
     */
    override suspend fun detect(text: String): String? {
        val body = text.trim()
        if (body.isEmpty()) return null
        return withContext(Dispatchers.IO) {
            runCatching { identifier.identify(body) }
                .getOrNull()
                ?.let { TranslationLanguages.matchSupported(it) }
        }
    }

    suspend fun translate(
        text: String,
        sourceLanguage: String?,
        targetCode: String,
    ): Translation {
        val body = text.trim()
        if (body.isEmpty()) throw TranslationException("There is no text to translate.")

        val target = TranslationLanguages.find(targetCode)?.code
            ?: throw TranslationException("That language is not supported.")
        val source = TranslationLanguages.sourceFor(sourceLanguage)

        if (source == target) {
            return Translation(source = source, target = target, text = body, unchanged = true)
        }

        return withContext(Dispatchers.IO) {
            try {
                engine.prepare(source, target)
                Translation(
                    source = source,
                    target = target,
                    text = engine.translate(body, source, target),
                )
            } catch (error: Exception) {
                throw TranslationException(
                    error.message?.takeIf { it.isNotBlank() }
                        ?: "Translation failed. Check the language pack and try again.",
                    error,
                )
            }
        }
    }

    /** Frees the ML Kit clients; the next translation or detection opens new ones. */
    fun release() {
        engine.release()
        identifier.release()
    }
}
