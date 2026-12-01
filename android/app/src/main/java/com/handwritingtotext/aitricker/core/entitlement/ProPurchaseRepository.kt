package com.handwritingtotext.aitricker.core.entitlement

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the app knows about the purchase right now. */
data class ProState(
    val plan: Plan = Plan.FREE,
    /** Set when the user says they paid; cleared once Pro is unlocked. */
    val paymentReportedAt: Long? = null,
) {
    val isPro: Boolean get() = plan == Plan.PRO
    val awaitingConfirmation: Boolean get() = plan == Plan.FREE && paymentReportedAt != null
}

/** Outcome of typing the admin PIN. */
enum class UnlockResult { UNLOCKED, ALREADY_PRO, WRONG_PIN }

/**
 * The sideloaded purchase path.
 *
 * Play Billing needs a Play install, so it cannot sell anything to a phone that installed the
 * APK from the download page. Instead:
 *
 * 1. the buyer pays the owner over UPI (the app shows the UPI ID and can open a UPI app);
 *    the ID and the price come from the build (`-PproUpiId`, `-PproPriceInr`),
 * 2. "I have paid" records that claim on this phone and keeps showing it after a restart,
 * 3. whoever knows the admin PIN types it, which unlocks Pro on this phone for good.
 *
 * Nothing is charged by the app and no server is involved.
 */
class ProPurchaseRepository(
    private val store: ProStore,
    private val clock: () -> Long = System::currentTimeMillis,
    val upiId: String = PLACEHOLDER_UPI_ID,
    val payeeName: String = PAYEE_NAME,
    /** Rupees shown on the card and put in the UPI link; a published build sets it. */
    val priceInRupees: String = DEFAULT_PRICE_INR,
    private val adminPin: String = ADMIN_PIN,
) {

    private val _state = MutableStateFlow(
        ProState(plan = store.plan(), paymentReportedAt = store.paymentReportedAt()),
    )
    val state: StateFlow<ProState> = _state.asStateFlow()

    /** False until the owner puts their real UPI ID here; the pay buttons hide meanwhile. */
    val upiConfigured: Boolean
        get() = upiId != PLACEHOLDER_UPI_ID && upiId.contains('@') && upiId.length > 3

    /** The link a UPI app can open, with the price filled in. */
    fun upiLink(): String = UpiLink.build(
        upiId = upiId,
        payeeName = payeeName,
        amountInRupees = priceInRupees,
    )

    /** Records "I have paid" on this phone. A second tap keeps the first timestamp. */
    fun reportPayment(): ProState {
        if (_state.value.isPro) return _state.value
        val at = _state.value.paymentReportedAt ?: clock()
        store.setPaymentReportedAt(at)
        return publish(paymentReportedAt = at)
    }

    /** Unlocks Pro when [pin] is the admin PIN. A wrong, blank or partial PIN changes nothing. */
    fun unlockWithPin(pin: String): UnlockResult {
        if (_state.value.isPro) return UnlockResult.ALREADY_PRO
        if (pin.trim() != adminPin) return UnlockResult.WRONG_PIN

        store.setPlan(Plan.PRO)
        // The payment is settled now, so the "I have paid" note goes away.
        store.setPaymentReportedAt(null)
        publish(plan = Plan.PRO, paymentReportedAt = null)
        return UnlockResult.UNLOCKED
    }

    private fun publish(
        plan: Plan = _state.value.plan,
        paymentReportedAt: Long? = _state.value.paymentReportedAt,
    ): ProState = ProState(plan, paymentReportedAt).also { _state.value = it }

    companion object {
        /** The owner's admin PIN; the distributed build reads the same one. */
        const val ADMIN_PIN = "141279"

        /** Replaced by `-PproUpiId=` in a build that is meant to sell Pro. */
        const val PLACEHOLDER_UPI_ID = "SET-YOUR-UPI-ID@bank"

        /** Replaced by `-PproPriceInr=` in a build that is meant to sell Pro. */
        const val DEFAULT_PRICE_INR = "149"

        const val PAYEE_NAME = "BAMANIA'S WRITING TO TEXT"
    }
}
