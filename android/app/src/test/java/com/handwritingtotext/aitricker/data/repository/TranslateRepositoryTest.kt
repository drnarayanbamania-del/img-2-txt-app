package com.handwritingtotext.aitricker.data.repository

import com.handwritingtotext.aitricker.core.translate.TranslationEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TranslateRepositoryTest {

    private val engine = FakeTranslationEngine()
    private val repository = TranslateRepository(engine)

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
    fun releaseIsForwardedToTheEngine() {
        repository.release()

        assertTrue(engine.released)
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
