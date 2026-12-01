package com.handwritingtotext.aitricker.core.entitlement

/**
 * Where the entitlement lives. Small and synchronous: two values that must survive a restart,
 * because "I have paid" has to stay visible after the app is closed.
 */
interface ProStore {

    fun plan(): Plan

    fun setPlan(plan: Plan)

    /** When the user reported a UPI payment, or null when they have not. */
    fun paymentReportedAt(): Long?

    fun setPaymentReportedAt(at: Long?)
}
