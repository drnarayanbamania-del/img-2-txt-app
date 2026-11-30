package com.handwritingtotext.aitricker.core.translate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationLanguagesTest {

    @Test
    fun offersAtLeastTheTwentyLanguagesTheListingPromises() {
        assertTrue(
            "the listing promises 20+ languages, found ${TranslationLanguages.SUPPORTED.size}",
            TranslationLanguages.SUPPORTED.size >= 20,
        )
    }

    @Test
    fun everyCodeIsAUniqueTwoLetterTag() {
        val codes = TranslationLanguages.SUPPORTED.map { it.code }

        assertEquals(codes.size, codes.toSet().size)
        codes.forEach { code ->
            assertTrue("unexpected code $code", Regex("^[a-z]{2}$").matches(code))
        }
    }

    @Test
    fun coversTheLanguagesNamedInTheListing() {
        val promised = listOf(
            "en", "hi", "es", "fr", "de", "ar", "zh", "ja", "ko", "ru", "pt",
            "bn", "ur", "ta", "te", "mr", "gu", "it", "nl", "tr",
        )

        promised.forEach { code ->
            assertTrue("$code is missing", TranslationLanguages.isSupported(code))
            assertFalse(TranslationLanguages.labelOf(code) == code)
        }
    }

    @Test
    fun findsCodesCaseInsensitivelyAndIgnoresUnknownOnes() {
        assertEquals("Hindi", TranslationLanguages.find("HI")?.label)
        assertNull(TranslationLanguages.find("xx"))
        assertFalse(TranslationLanguages.isSupported("xx"))
    }

    @Test
    fun suggestsHindiAndNeverTheSourceItself() {
        assertEquals("hi", TranslationLanguages.defaultTargetFor("en"))
        assertEquals("hi", TranslationLanguages.defaultTargetFor("es"))
        assertFalse(TranslationLanguages.defaultTargetFor("hi") == "hi")
        assertTrue(TranslationLanguages.isSupported(TranslationLanguages.defaultTargetFor("hi")))
    }

    @Test
    fun matchesDetectedTagsToSupportedCodes() {
        assertEquals("hi", TranslationLanguages.matchSupported("hi"))
        assertEquals("hi", TranslationLanguages.matchSupported("hi-IN"))
        assertEquals("en", TranslationLanguages.matchSupported("en_US"))
        assertEquals("zh", TranslationLanguages.matchSupported("ZH"))
        assertNull(TranslationLanguages.matchSupported("und"))
        assertNull(TranslationLanguages.matchSupported("sv"))
        assertNull(TranslationLanguages.matchSupported(null))
        assertNull(TranslationLanguages.matchSupported("  "))
    }

    @Test
    fun normalisesTheStoredScanLanguage() {
        assertEquals("en", TranslationLanguages.sourceFor("en"))
        assertEquals("en", TranslationLanguages.sourceFor("en-US"))
        assertEquals("hi", TranslationLanguages.sourceFor("HI"))
        assertEquals("en", TranslationLanguages.sourceFor("xx"))
        assertEquals("en", TranslationLanguages.sourceFor(null))
        assertEquals("en", TranslationLanguages.sourceFor("  "))
    }
}
