package com.handwritingtotext.aitricker.core.entitlement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiLinkTest {

    @Test
    fun theLinkCarriesThePayeeCurrencyAmountAndNote() {
        val link = UpiLink.build(
            upiId = "bamania@okhdfcbank",
            payeeName = "BAMANIA'S WRITING TO TEXT",
            amountInRupees = "149",
        )

        assertTrue(link.startsWith("upi://pay?pa=bamania%40okhdfcbank&pn=BAMANIA%27S%20WRITING%20TO%20TEXT"))
        assertTrue(link.contains("&cu=INR"))
        assertTrue(link.contains("&am=149"))
        assertTrue(link.contains("&tn=BAMANIA%27S%20WRITING%20TO%20TEXT%20Pro"))
    }

    @Test
    fun spacesBecomePercentTwentyNotPlus() {
        assertEquals("BAMANIA%27S%20WRITING", UpiLink.encode("BAMANIA'S WRITING"))
    }

    @Test
    fun devanagariIsEncodedAsUtf8Bytes() {
        assertEquals("%E0%A4%95%E0%A4%BE%E0%A4%AE", UpiLink.encode("\u0915\u093e\u092e"))
    }

    @Test
    fun unreservedCharactersStayReadable() {
        assertEquals("aZ0-._~", UpiLink.encode("aZ0-._~"))
    }

    @Test
    fun anOmittedAmountAndNoteAreLeftOut() {
        val link = UpiLink.build("id@bank", "Payee", amountInRupees = null, note = null)

        assertEquals("upi://pay?pa=id%40bank&pn=Payee&cu=INR", link)
    }

    @Test
    fun withoutAnAmountTheUpiAppAsksForIt() {
        val link = UpiLink.build("id@bank", "Payee")

        assertTrue(link, !link.contains("&am="))
    }

    @Test
    fun aPriceWithPaiseSurvivesUnchanged() {
        val link = UpiLink.build("id@bank", "Payee", amountInRupees = "99.50")

        assertTrue(link, link.contains("&am=99.50"))
    }

    @Test
    fun theIdIsTrimmed() {
        assertTrue(UpiLink.build("  id@bank  ", "Payee").startsWith("upi://pay?pa=id%40bank&"))
    }

    @Test
    fun aBlankIdIsRefused() {
        val thrown = runCatching { UpiLink.build("   ", "Payee") }.exceptionOrNull()

        assertTrue(thrown is IllegalArgumentException)
    }
}
