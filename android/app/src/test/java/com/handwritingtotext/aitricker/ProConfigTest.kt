package com.handwritingtotext.aitricker

import com.handwritingtotext.aitricker.core.entitlement.Plan
import com.handwritingtotext.aitricker.core.entitlement.ProPurchaseRepository
import com.handwritingtotext.aitricker.core.entitlement.ProStore
import com.handwritingtotext.aitricker.core.entitlement.UpiLink
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Pro values come from `BuildConfig`, so a published build can carry the owner's real UPI
 * ID and price (`-PproUpiId=` / `-PproPriceInr=`) while a plain build keeps the placeholder.
 * These checks hold for both, which is why they test the shape rather than exact values.
 */
class ProConfigTest {

    @Test
    fun theBuildCarriesAUpiId() {
        val id = BuildConfig.PRO_UPI_ID

        assertTrue("UPI ID must not be blank", id.isNotBlank())
        assertTrue(
            "a UPI ID is either the placeholder or a payee address ($id)",
            id == ProPurchaseRepository.PLACEHOLDER_UPI_ID || id.contains('@'),
        )
    }

    @Test
    fun thePlaceholderIsWhatHidesThePayButtons() {
        val placeholderBuild = ProPurchaseRepository(
            store = NoProStore,
            upiId = ProPurchaseRepository.PLACEHOLDER_UPI_ID,
        )

        assertFalse(placeholderBuild.upiConfigured)
    }

    @Test
    fun theBuildCarriesAPriceTheUpiLinkCanCarry() {
        val price = BuildConfig.PRO_PRICE_INR

        assertTrue("price must be rupees with up to two decimals ($price)", price.matches(PRICE))

        val link = UpiLink.build("id@bank", "Payee", amountInRupees = price)
        assertTrue(link, link.contains("&am=$price&"))
    }

    private object NoProStore : ProStore {
        override fun plan(): Plan = Plan.FREE
        override fun setPlan(plan: Plan) = Unit
        override fun paymentReportedAt(): Long? = null
        override fun setPaymentReportedAt(at: Long?) = Unit
    }

    private companion object {
        val PRICE = Regex("""\d+(\.\d{1,2})?""")
    }
}
