package com.handwritingtotext.aitricker.core.subscription

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single source of truth for Pro.
 *
 * The rules it enforces:
 * - a subscription exists only as a server-signed token, verified here on every restore;
 * - the signed expiry date decides access, so an expired subscription turns Pro off offline;
 * - a UPI claim only makes the state [SubscriptionStatus.PENDING] until the owner approves it.
 */
class SubscriptionRepository(
    private val api: SubscriptionApi,
    private val store: SubscriptionStore,
    private val verifier: SubscriptionVerifier = SubscriptionVerifier(),
    private val clock: () -> Long = System::currentTimeMillis,
) {

    val deviceId: String
        get() = store.deviceId()

    private val _state = MutableStateFlow(restore())
    val state: StateFlow<SubscriptionState> = _state.asStateFlow()

    /** The gate every Pro feature asks. Time-based, so it closes on its own at expiry. */
    fun isPro(): Boolean = _state.value.isProAt(clock())

    /** Rebuilds the state from the stored token; an edited token yields no subscription. */
    fun restore(): SubscriptionState {
        val token = store.token() ?: return SubscriptionState()
        val signed = verifier.verify(token, deviceId)
        if (signed == null) {
            store.setToken(null)
            return SubscriptionState(note = "The saved Pro token is not valid, so Pro is off.")
        }
        return fromSigned(signed)
    }

    suspend fun refresh(): SubscriptionState {
        val snapshot = try {
            api.fetch(deviceId)
        } catch (error: SubscriptionException) {
            return publish(
                _state.value.copy(
                    note = error.message ?: "Could not check the subscription.",
                ),
            )
        }
        return apply(snapshot)
    }

    /**
     * Reports the UPI reference of a payment. Nothing is unlocked here: the state only becomes
     * pending until the owner approves the payment on the server.
     */
    suspend fun reportPayment(utr: String): SubscriptionState {
        val cleaned = utr.trim().replace(" ", "").uppercase()
        if (!UTR_PATTERN.matches(cleaned)) {
            throw SubscriptionException(
                "The UPI reference (UTR) looks wrong; it is 8-30 letters or digits.",
            )
        }
        val snapshot = try {
            api.claim(deviceId, cleaned)
        } catch (error: SubscriptionException) {
            throw error
        }
        return apply(snapshot.copy(status = "pending", pendingUtr = cleaned))
    }

    /** Turns renewals off; the signed expiry date keeps working until it passes. */
    suspend fun cancelRenewal(): SubscriptionState {
        val snapshot = try {
            api.cancel(deviceId)
        } catch (error: SubscriptionException) {
            return publish(_state.value.copy(note = error.message ?: "Could not reach the server."))
        }
        return apply(snapshot)
    }

    private fun apply(snapshot: SubscriptionSnapshot): SubscriptionState {
        val token = snapshot.token
        if (token == null) {
            val pending = snapshot.pendingClaimId != null || snapshot.status == "pending"
            return publish(
                SubscriptionState(
                    status = if (pending) SubscriptionStatus.PENDING else SubscriptionStatus.NONE,
                    pendingClaimId = snapshot.pendingClaimId,
                    pendingUtr = snapshot.pendingUtr,
                    lastSyncedAt = clock(),
                ),
            )
        }

        val signed = verifier.verify(token, deviceId)
        if (signed == null) {
            store.setToken(null)
            return publish(
                SubscriptionState(note = "The Pro token could not be verified, so Pro is off."),
            )
        }

        store.setToken(token)
        return publish(fromSigned(signed, snapshot))
    }

    private fun fromSigned(
        signed: SignedSubscription,
        snapshot: SubscriptionSnapshot? = null,
    ): SubscriptionState {
        val now = clock()
        return SubscriptionState(
            status = if (now < signed.expiresAt) {
                SubscriptionStatus.ACTIVE
            } else {
                SubscriptionStatus.EXPIRED
            },
            plan = signed.plan,
            startAt = signed.startAt,
            expiresAt = signed.expiresAt,
            autoRenew = signed.autoRenew,
            cancelledAt = signed.cancelledAt,
            pendingClaimId = snapshot?.pendingClaimId,
            pendingUtr = snapshot?.pendingUtr,
            lastSyncedAt = now,
        )
    }

    private fun publish(state: SubscriptionState): SubscriptionState {
        _state.value = state
        return state
    }

    private companion object {
        val UTR_PATTERN = Regex("^[A-Za-z0-9]{8,30}$")
    }
}