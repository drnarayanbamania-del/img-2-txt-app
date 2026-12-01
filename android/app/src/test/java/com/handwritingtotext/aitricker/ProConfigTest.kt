package com.handwritingtotext.aitricker

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Pro values come from `BuildConfig`, so a published build can carry the owner's real UPI
 * ID, price and verifier URL (`-PproUpiId=`, `-PproPriceInr=`, `-PproApiBaseUrl=`) while a
 * plain build keeps the defaults. These checks hold for both, so they test the shape.
 */
class ProConfigTest {

    @Test
    fun theBuildCarriesAUpiId() {
        val id = BuildConfig.PRO_UPI_ID

        assertTrue("UPI ID must not be blank", id.isNotBlank())
        assertTrue(
            "a UPI ID is either the placeholder or a payee address ($id)",
            id.startsWith("SET-") || id.contains('@'),
        )
    }

    @Test
    fun thePriceIsMonthlyRupees() {
        val price = BuildConfig.PRO_PRICE_INR

        assertTrue("price must be rupees with up to two decimals ($price)", price.matches(PRICE))
    }

    @Test
    fun theBuildPointsAtTheSubscriptionVerifier() {
        val url = BuildConfig.PRO_API_BASE_URL

        assertTrue("the verifier URL must be https ($url)", url.startsWith("https://"))
        assertFalse("no trailing slash ($url)", url.endsWith("/"))
    }

    private companion object {
        val PRICE = Regex("""\d+(\.\d{1,2})?""")
    }
}