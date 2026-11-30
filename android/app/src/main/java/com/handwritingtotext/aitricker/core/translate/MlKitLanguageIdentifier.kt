package com.handwritingtotext.aitricker.core.translate

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions
import java.util.concurrent.TimeUnit
import com.google.mlkit.nl.languageid.LanguageIdentifier as MlKitLanguageId

/**
 * ML Kit's on-device language identification. Its model ships inside the library, so unlike
 * translation it needs no download and works offline from the first run.
 *
 * The client is created on first use, not in the constructor: ML Kit needs its context
 * initialised first (the library's startup provider does that), and building the client from
 * `Application.onCreate` races it.
 */
class MlKitLanguageIdentifier(
    private val confidenceThreshold: Float = 0.5f,
    private val timeoutSeconds: Long = 30L,
) : LanguageIdentifier {

    private var client: MlKitLanguageId? = null

    override suspend fun identify(text: String): String? {
        val tag = Tasks.await(
            client().identifyLanguage(text),
            timeoutSeconds,
            TimeUnit.SECONDS,
        )
        // ML Kit answers "und" when it cannot decide; that is not a language.
        return tag?.takeUnless { it.isNullOrBlank() || it == UNDETERMINED }
    }

    override fun release() {
        client?.close()
        client = null
    }

    private fun client(): MlKitLanguageId = client ?: LanguageIdentification
        .getClient(
            LanguageIdentificationOptions.Builder()
                .setConfidenceThreshold(confidenceThreshold)
                .build(),
        )
        .also { client = it }

    private companion object {
        const val UNDETERMINED = "und"
    }
}
