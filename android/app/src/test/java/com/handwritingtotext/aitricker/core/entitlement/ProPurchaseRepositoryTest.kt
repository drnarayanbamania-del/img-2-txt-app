package com.handwritingtotext.aitricker.core.entitlement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProPurchaseRepositoryTest {

    private val store = FakeProStore()
    private var now = 1_000L
    private val repository = ProPurchaseRepository(
        store = store,
        clock = { now },
        upiId = "owner@okaxis",
    )

    @Test
    fun aFreshInstallIsFreeWithNoPaymentReported() {
        val state = repository.state.value

        assertEquals(Plan.FREE, state.plan)
        assertNull(state.paymentReportedAt)
        assertFalse(state.isPro)
        assertFalse(state.awaitingConfirmation)
    }

    @Test
    fun reportingAPaymentIsRememberedUntilThePinConfirmsIt() {
        val state = repository.reportPayment()

        assertEquals(1_000L, state.paymentReportedAt)
        assertTrue(state.awaitingConfirmation)
        assertEquals(1_000L, store.storedPaidAt)
        assertEquals(Plan.FREE, store.storedPlan)
    }

    @Test
    fun aSecondTapKeepsTheFirstTimestamp() {
        repository.reportPayment()
        now = 5_000L

        val state = repository.reportPayment()

        assertEquals(1_000L, state.paymentReportedAt)
        assertEquals(1_000L, store.storedPaidAt)
    }

    @Test
    fun theAdminPinUnlocksProAndClearsThePayment() {
        repository.reportPayment()

        assertEquals(UnlockResult.UNLOCKED, repository.unlockWithPin(ProPurchaseRepository.ADMIN_PIN))

        assertEquals(Plan.PRO, repository.state.value.plan)
        assertNull(repository.state.value.paymentReportedAt)
        assertEquals(Plan.PRO, store.storedPlan)
        assertNull(store.storedPaidAt)
    }

    @Test
    fun thePinIsTrimmedBeforeItIsCompared() {
        assertEquals(UnlockResult.UNLOCKED, repository.unlockWithPin(" 141279 "))
        assertEquals(Plan.PRO, repository.state.value.plan)
    }

    @Test
    fun aWrongPinChangesNothing() {
        assertEquals(UnlockResult.WRONG_PIN, repository.unlockWithPin("000000"))

        assertEquals(Plan.FREE, repository.state.value.plan)
        assertEquals(Plan.FREE, store.storedPlan)
    }

    @Test
    fun blankPartialAndOverlongPinsAreRefused() {
        assertEquals(UnlockResult.WRONG_PIN, repository.unlockWithPin(""))
        assertEquals(UnlockResult.WRONG_PIN, repository.unlockWithPin("   "))
        assertEquals(UnlockResult.WRONG_PIN, repository.unlockWithPin("14127"))
        assertEquals(UnlockResult.WRONG_PIN, repository.unlockWithPin("1412790"))
        assertEquals(Plan.FREE, store.storedPlan)
    }

    @Test
    fun unlockingASecondTimeSaysItIsAlreadyPro() {
        repository.unlockWithPin(ProPurchaseRepository.ADMIN_PIN)

        assertEquals(UnlockResult.ALREADY_PRO, repository.unlockWithPin(ProPurchaseRepository.ADMIN_PIN))
    }

    @Test
    fun theUnlockSurvivesANewRepositoryOnTheSameStore() {
        repository.unlockWithPin(ProPurchaseRepository.ADMIN_PIN)

        val reopened = ProPurchaseRepository(store = store)

        assertTrue(reopened.state.value.isPro)
    }

    @Test
    fun aStoredPaymentIsPublishedOnStartup() {
        store.storedPaidAt = 500L

        val reopened = ProPurchaseRepository(store = store)

        assertEquals(500L, reopened.state.value.paymentReportedAt)
        assertTrue(reopened.state.value.awaitingConfirmation)
    }

    @Test
    fun reportingAPaymentOnAProInstallDoesNothing() {
        repository.unlockWithPin(ProPurchaseRepository.ADMIN_PIN)
        now = 9_000L

        val state = repository.reportPayment()

        assertNull(state.paymentReportedAt)
        assertNull(store.storedPaidAt)
    }

    @Test
    fun thePlaceholderUpiIdHidesThePayButtons() {
        assertFalse(ProPurchaseRepository(store = store).upiConfigured)
        assertFalse(ProPurchaseRepository(store = store, upiId = "not-a-upi-id").upiConfigured)
        assertTrue(repository.upiConfigured)
    }

    @Test
    fun thePaymentLinkUsesTheConfiguredId() {
        assertTrue(repository.upiLink().startsWith("upi://pay?pa=owner%40okaxis&"))
    }

    @Test
    fun thePaymentLinkCarriesTheConfiguredBuildPrice() {
        val priced = ProPurchaseRepository(store = store, upiId = "owner@okaxis", priceInRupees = "299")

        assertEquals("299", priced.priceInRupees)
        assertTrue(priced.upiLink(), priced.upiLink().contains("&am=299"))
    }

    @Test
    fun thePriceDefaultsToTheAppsPlaceholder() {
        val unpriced = ProPurchaseRepository(store = store)

        assertEquals(ProPurchaseRepository.DEFAULT_PRICE_INR, unpriced.priceInRupees)
        assertTrue(unpriced.upiLink(), unpriced.upiLink().contains("&am=${ProPurchaseRepository.DEFAULT_PRICE_INR}"))
    }

    private class FakeProStore : ProStore {

        var storedPlan: Plan = Plan.FREE
        var storedPaidAt: Long? = null

        override fun plan(): Plan = storedPlan

        override fun setPlan(plan: Plan) {
            storedPlan = plan
        }

        override fun paymentReportedAt(): Long? = storedPaidAt

        override fun setPaymentReportedAt(at: Long?) {
            storedPaidAt = at
        }
    }
}
