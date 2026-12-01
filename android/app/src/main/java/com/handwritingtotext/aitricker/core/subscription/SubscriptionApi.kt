package com.handwritingtotext.aitricker.core.subscription

/** One answer from the verifier service. */
data class SubscriptionSnapshot(
    val status: String,
    val startAt: Long? = null,
    val expiresAt: Long? = null,
    val autoRenew: Boolean = false,
    val cancelledAt: Long? = null,
    val pendingClaimId: Long? = null,
    val pendingUtr: String? = null,
    /** `v1.<payload>.<signature>`; null when nothing was ever bought. */
    val token: String? = null,
)

class SubscriptionException(message: String) : Exception(message)

/**
 * The verifier service. Every Pro decision comes from here; the app has no way to mint a
 * subscription, which is why editing local settings cannot unlock anything.
 */
interface SubscriptionApi {

    suspend fun fetch(deviceId: String): SubscriptionSnapshot

    /** Reports a UPI reference (UTR) so the owner can check it in the bank statement. */
    suspend fun claim(deviceId: String, utr: String): SubscriptionSnapshot

    /** Turns renewals off; access continues until the signed expiry date. */
    suspend fun cancel(deviceId: String): SubscriptionSnapshot
}