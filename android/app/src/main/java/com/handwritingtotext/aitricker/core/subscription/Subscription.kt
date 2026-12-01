package com.handwritingtotext.aitricker.core.subscription

/** What the signed subscription token says, as of right now. */
enum class SubscriptionStatus {
    /** Nothing bought on this phone. */
    NONE,

    /** A UPI payment was reported; the owner has not confirmed it yet. */
    PENDING,

    /** Paid and not expired: Pro features are on. */
    ACTIVE,

    /** The signed expiry date has passed; Pro features are off until renewal. */
    EXPIRED,
}

/**
 * Pro is a monthly subscription (Rs 350). The app never decides this by itself: [expiresAt]
 * comes from a server-signed token, and [isProAt] is the single gate every Pro feature asks.
 */
data class SubscriptionState(
    val status: SubscriptionStatus = SubscriptionStatus.NONE,
    val plan: String = "pro-monthly",
    val startAt: Long? = null,
    val expiresAt: Long? = null,
    val autoRenew: Boolean = false,
    val cancelledAt: Long? = null,
    val pendingClaimId: Long? = null,
    val pendingUtr: String? = null,
    val lastSyncedAt: Long? = null,
    /** Shown to the user (offline, rejected token, …); never used for gating. */
    val note: String? = null,
) {
    fun isProAt(now: Long): Boolean =
        status == SubscriptionStatus.ACTIVE && expiresAt != null && now < expiresAt

    /** Days left, rounded up; null when there is no subscription. */
    fun daysLeftAt(now: Long): Long? =
        expiresAt?.let { ((it - now + DAY_MILLIS - 1) / DAY_MILLIS).coerceAtLeast(0) }

    companion object {
        const val DAY_MILLIS = 24L * 60 * 60 * 1000
    }
}