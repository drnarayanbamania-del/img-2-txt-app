package com.handwritingtotext.aitricker.core.translate

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * ML Kit's on-device translator. The model for a language pair is downloaded once
 * (`downloadModelIfNeeded`) and then reused offline; one [Translator] stays open for the
 * active pair and is closed when the pair changes.
 *
 * Every call is blocking on a worker thread (Tasks.await), so the repository runs this on
 * Dispatchers.IO.
 */
class MlKitTranslationEngine(
    private val downloadTimeoutSeconds: Long = 120L,
    private val translateTimeoutSeconds: Long = 60L,
) : TranslationEngine {

    private var source: String? = null
    private var target: String? = null
    private var translator: Translator? = null

    override suspend fun prepare(source: String, target: String) {
        val client = clientFor(source, target)
        try {
            Tasks.await(client.downloadModelIfNeeded(), downloadTimeoutSeconds, TimeUnit.SECONDS)
        } catch (error: Exception) {
            // The download needs one internet connection per language pair.
            release()
            throw IOException("The language pack could not be downloaded.", error)
        }
    }

    override suspend fun translate(text: String, source: String, target: String): String =
        Tasks.await(clientFor(source, target).translate(text), translateTimeoutSeconds, TimeUnit.SECONDS)

    override fun release() {
        translator?.close()
        translator = null
        source = null
        target = null
    }

    private fun clientFor(sourceCode: String, targetCode: String): Translator {
        val existing = translator
        if (existing != null && source == sourceCode && target == targetCode) return existing

        existing?.close()
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(sourceCode)
            .setTargetLanguage(targetCode)
            .build()
        return Translation.getClient(options).also {
            translator = it
            source = sourceCode
            target = targetCode
        }
    }
}
