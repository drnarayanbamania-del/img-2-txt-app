package com.handwritingtotext.aitricker.data.repository

import com.handwritingtotext.aitricker.core.translate.LanguageIdentifier
import com.handwritingtotext.aitricker.core.translate.TranslationEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TranslateRepositoryTest {

    private val engine = FakeTranslationEngine()
    private val identifier = FakeLanguageIdentifier()
    private val repository = TranslateRepository(engine, identifier)

    @Test
    fun preparesTheModelThenTranslates() = runTest {
        engine.result = "नमस्ते"

        val translation = repository.translate("hello", "en", "hi")

        assertEquals(listOf("en->hi"), engine.prepared)
        assertEquals("नमस्ते", translation.text)
        assertEquals("en", translation.source)
        assertEquals("hi", translation.target)
        assertEquals(false, translation.unchanged)
    }

    @Test
    fun usesTheEnglishFallbackForAnUnsupportedStoredLanguage() = runTest {
        engine.result = "bonjour"

        repository.translate("hello", "xx", "fr")

        assertEquals(listOf("en->fr"), engine.prepared)
    }

    @Test
    fun anUnsupportedTargetIsRefusedBeforeTouchingTheEngine() = runTest {
        val thrown = runCatching { repository.translate("hello", "en", "xx") }.exceptionOrNull()

        assertTrue(thrown is TranslationException)
        assertEquals("That language is not supported.", thrown?.message)
        assertTrue(engine.prepared.isEmpty())
    }

    @Test
    fun blankTextIsRefused() = runTest {
        val thrown = runCatching { repository.translate("  \n ", "en", "hi") }.exceptionOrNull()

        assertEquals("There is no text to translate.", thrown?.message)
        assertTrue(engine.prepared.isEmpty())
    }

    @Test
    fun translatingIntoSameLanguageSkipsTheEngine() = runTest {
        val translation = repository.translate("hello", "en", "en")

        assertTrue(translation.unchanged)
        assertEquals("hello", translation.text)
        assertTrue(engine.prepared.isEmpty())
    }

    @Test
    fun theTrimmedTextIsWhatGetsTranslated() = runTest {
        engine.result = "ok"

        repository.translate("  hello  ", "en", "hi")

        assertEquals("hello", engine.lastTranslated)
    }

    @Test
    fun aFailedModelDownloadBecomesAFriendlyError() = runTest {
        engine.prepareError = IOException("The language pack could not be downloaded.")

        val thrown = runCatching { repository.translate("hello", "en", "hi") }.exceptionOrNull()

        assertTrue(thrown is TranslationException)
        assertEquals("The language pack could not be downloaded.", thrown?.message)
        assertEquals(null, engine.lastTranslated)
    }

    @Test
    fun anEngineFailureWithNoMessageGetsTheGenericError() = runTest {
        engine.translateError = IllegalStateException("")

        val thrown = runCatching { repository.translate("hello", "en", "hi") }.exceptionOrNull()

        assertEquals("Translation failed. Check the language pack and try again.", thrown?.message)
    }

    @Test
    fun releaseIsForwardedToBothMlKitClients() {
        repository.release()

        assertTrue(engine.released)
        assertTrue(identifier.released)
    }

    @Test
    fun detectsTheLanguageOfTheText() = runTest {
        identifier.tag = "hi-IN"

        assertEquals("hi", repository.detect("\u0928\u092e\u0938\u094d\u0924\u0947"))
        assertEquals("\u0928\u092e\u0938\u094d\u0924\u0947", identifier.lastText)
    }

    @Test
    fun anUndeterminedOrUnsupportedDetectionGivesNull() = runTest {
        identifier.tag = "und"
        assertEquals(null, repository.detect("hello"))

        identifier.tag = "sv"
        assertEquals(null, repository.detect("hej"))
    }

    @Test
    fun aDetectionFailureIsSwallowed() = runTest {
        identifier.error = IllegalStateException("model busy")

        assertEquals(null, repository.detect("hello"))
    }

    @Test
    fun blankTextIsNotSentForDetection() = runTest {
        identifier.tag = "hi"

        assertEquals(null, repository.detect("   "))
        assertEquals(null, identifier.lastText)
    }

    @Test
    fun theDetectedLanguageCanBeUsedAsTheTranslationSource() = runTest {
        identifier.tag = "hi"
        engine.result = "hello"

        val detected = repository.detect("\u0928\u092e\u0938\u094d\u0924\u0947")
        repository.translate("\u0928\u092e\u0938\u094d\u0924\u0947", detected, "en")

        assertEquals(listOf("hi->en"), engine.prepared)
    }

    private class FakeLanguageIdentifier : LanguageIdentifier {

        var tag: String? = null
        var error: Exception? = null
        var lastText: String? = null
        var released = false

        override suspend fun identify(text: String): String? {
            error?.let { throw it }
            lastText = text
            return tag
        }

        override fun release() {
            released = true
        }
    }

    private class FakeTranslationEngine : TranslationEngine {

        var result: String = "translated"
        var prepareError: Exception? = null
        var translateError: Exception? = null
        var lastTranslated: String? = null
        var released = false
        val prepared = mutableListOf<String>()

        override suspend fun prepare(source: String, target: String) {
            prepareError?.let { throw it }
            prepared.add("$source->$target")
        }

        override suspend fun translate(text: String, source: String, target: String): String {
            translateError?.let { throw it }
            lastTranslated = text
            return result
        }

        override fun release() {
            released = true
        }
    }
}
