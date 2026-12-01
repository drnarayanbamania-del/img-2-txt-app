package com.handwritingtotext.aitricker.core.subscription

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionRepositoryTest {

    private val keys = TestTokens.keyPair()
    private var now = 1_500L
    private val store = FakeStore()
    private val api = FakeApi()
    private val repository = SubscriptionRepository(
        api = api,
        store = store,
        verifier = SubscriptionVerifier(TestTokens.publicKeyBase64(keys)),
        clock = { now },
    )

    @Test
    fun aFreshInstallHasNoSubscription() {
        assertEquals(SubscriptionStatus.NONE, repository.state.value.status)
        assertFalse(repository.isPro())
        assertNull(store.token())
    }

    @Test
    fun aVerifiedActiveTokenTurnsProOnAndIsKept() = runTest {
        val token = token(expiresAt = 5_000L)
        api.snapshot = active(token)

        val state = repository.refresh()

        assertEquals(SubscriptionStatus.ACTIVE, state.status)
        assertEquals(1_000L, state.startAt)
        assertEquals(5_000L, state.expiresAt)
        assertTrue(state.isProAt(now))
        assertTrue(repository.isPro())
        assertEquals(token, store.token())
    }

    @Test
    fun anExpiredTokenLocksProAgain() = runTest {
        api.snapshot = active(token(expiresAt = 5_000L))
        repository.refresh()

        now = 5_000L
        val state = repository.restore()

        assertEquals(SubscriptionStatus.EXPIRED, state.status)
        assertFalse(repository.isPro())
    }

    @Test
    fun theStoredTokenIsRecheckedOnRestart() {
        store.storedToken = token(expiresAt = 5_000L)
        now = 6_000L

        val restarted = repository()

        assertEquals(SubscriptionStatus.EXPIRED, restarted.state.value.status)
        assertFalse(restarted.isPro())
    }

    @Test
    fun editingTheStoredTokenCannotExtendPro() {
        val valid = token(expiresAt = 5_000L)
        val extended = TestTokens.replacePayload(valid, TestTokens.payload(expiresAt = 99_999_999_999L))
        store.storedToken = extended

        val state = repository().restore()

        assertEquals(SubscriptionStatus.NONE, state.status)
        assertNull(store.token())
        assertNull(state.expiresAt)
    }

    @Test
    fun anOfflineRefreshKeepsTheLastVerifiedPlan() = runTest {
        api.snapshot = active(token(expiresAt = 5_000L))
        repository.refresh()

        api.failure = SubscriptionException("Could not reach the subscription server.")
        val state = repository.refresh()

        assertEquals(SubscriptionStatus.ACTIVE, state.status)
        assertTrue(state.isProAt(now))
        assertEquals("Could not reach the subscription server.", state.note)
    }

    @Test
    fun anExpiredPlanStaysOffThroughAnOfflineRefresh() = runTest {
        api.snapshot = active(token(expiresAt = 5_000L))
        repository.refresh()
        now = 6_000L

        api.failure = SubscriptionException("offline")
        val state = repository.refresh()

        assertEquals(SubscriptionStatus.ACTIVE, state.status) // last known, but…
        assertFalse(state.isProAt(now)) // …the signed expiry still closes the gate
        assertFalse(repository.isPro())
    }

    @Test
    fun aReportedPaymentOnlyBecomesPending() = runTest {
        api.claimSnapshot = SubscriptionSnapshot(
            status = "pending",
            pendingClaimId = 7L,
            pendingUtr = "412345678901",
        )

        val state = repository.reportPayment("4123 4567 8901")

        assertEquals(SubscriptionStatus.PENDING, state.status)
        assertEquals("412345678901", state.pendingUtr)
        assertEquals("412345678901", api.lastClaim)
        assertFalse(state.isProAt(now))
        assertNull(store.token())
    }

    @Test
    fun aBadUpiReferenceIsRefusedBeforeTheNetwork() = runTest {
        val error = runCatching { repository.reportPayment("abc") }.exceptionOrNull()

        assertTrue(error is SubscriptionException)
        assertNull(api.lastClaim)
    }

    @Test
    fun cancellingRenewalKeepsAccessUntilTheExpiryDate() = runTest {
        api.cancelSnapshot = active(
            token(expiresAt = 5_000L, autoRenew = false, cancelledAt = 1_500L),
            cancelledAt = 1_500L,
        )

        val state = repository.cancelRenewal()

        assertEquals(SubscriptionStatus.ACTIVE, state.status)
        assertFalse(state.autoRenew)
        assertEquals(1_500L, state.cancelledAt)
        assertTrue(state.isProAt(now))
    }

    @Test
    fun aTokenForAnotherDeviceIsIgnored() = runTest {
        api.snapshot = active(token(expiresAt = 5_000L, device = "otherdevice12"))

        val state = repository.refresh()

        assertEquals(SubscriptionStatus.NONE, state.status)
        assertNull(store.token())
    }

    @Test
    fun daysLeftRoundsUp() {
        val day = SubscriptionState.DAY_MILLIS
        val state = SubscriptionState(
            status = SubscriptionStatus.ACTIVE,
            expiresAt = 2 * day + 1,
        )

        assertEquals(2L, state.daysLeftAt(day))
        assertNull(SubscriptionState(status = SubscriptionStatus.NONE).daysLeftAt(day))
    }

    private fun repository(): SubscriptionRepository = SubscriptionRepository(
        api = api,
        store = store,
        verifier = SubscriptionVerifier(TestTokens.publicKeyBase64(keys)),
        clock = { now },
    )

    private fun token(
        expiresAt: Long,
        autoRenew: Boolean = true,
        device: String = TestTokens.DEVICE,
        cancelledAt: Long? = null,
    ): String = TestTokens.token(
        TestTokens.payload(
            deviceId = device,
            startAt = 1_000L,
            expiresAt = expiresAt,
            autoRenew = autoRenew,
            cancelledAt = cancelledAt,
        ),
        keys.private,
    )

    private fun active(
        token: String,
        cancelledAt: Long? = null,
    ): SubscriptionSnapshot = SubscriptionSnapshot(
        status = "active",
        startAt = TestTokens.payloadOf(token)["startAt"] as Long?,
        expiresAt = TestTokens.payloadOf(token)["expiresAt"] as Long?,
        autoRenew = TestTokens.payloadOf(token)["autoRenew"] as Boolean? ?: true,
        cancelledAt = cancelledAt,
        token = token,
    )

    private class FakeStore(var storedToken: String? = null) : SubscriptionStore {
        override fun token(): String? = storedToken
        override fun setToken(token: String?) {
            storedToken = token
        }

        override fun deviceId(): String = TestTokens.DEVICE
    }

    private class FakeApi : SubscriptionApi {
        var snapshot: SubscriptionSnapshot? = null
        var claimSnapshot: SubscriptionSnapshot? = null
        var cancelSnapshot: SubscriptionSnapshot? = null
        var failure: SubscriptionException? = null
        var lastClaim: String? = null

        override suspend fun fetch(deviceId: String): SubscriptionSnapshot {
            failure?.let { throw it }
            return snapshot ?: SubscriptionSnapshot(status = "none")
        }

        override suspend fun claim(deviceId: String, utr: String): SubscriptionSnapshot {
            lastClaim = utr
            failure?.let { throw it }
            return claimSnapshot ?: SubscriptionSnapshot(status = "pending")
        }

        override suspend fun cancel(deviceId: String): SubscriptionSnapshot {
            failure?.let { throw it }
            return cancelSnapshot ?: SubscriptionSnapshot(status = "none")
        }
    }
}