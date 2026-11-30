package com.handwritingtotext.aitricker.core.translate

/**
 * The one thing the app asks of an on-device translator. Splitting it out keeps
 * [com.handwritingtotext.aitricker.data.repository.TranslateRepository] testable without the
 * ML Kit native models, which only exist on a device.
 */
interface TranslationEngine {

    /**
     * Makes sure the model for this language pair is on the device, downloading it once if
     * needed. Throws when the download cannot happen (offline first time).
     */
    suspend fun prepare(source: String, target: String)

    /** Translates [text] after [prepare] succeeded. */
    suspend fun translate(text: String, source: String, target: String): String

    /** Releases the current ML Kit client; a later call may create a new one. */
    fun release()
}
