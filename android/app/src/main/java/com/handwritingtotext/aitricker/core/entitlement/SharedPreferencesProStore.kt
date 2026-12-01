package com.handwritingtotext.aitricker.core.entitlement

import android.content.Context

/**
 * Keeps the entitlement in this app's private SharedPreferences. Nothing leaves the phone
 * and no account is involved, which is all a sideloaded unlock needs.
 */
class SharedPreferencesProStore(context: Context) : ProStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun plan(): Plan = if (prefs.getBoolean(KEY_PRO, false)) Plan.PRO else Plan.FREE

    override fun setPlan(plan: Plan) {
        prefs.edit().putBoolean(KEY_PRO, plan == Plan.PRO).apply()
    }

    override fun paymentReportedAt(): Long? = prefs.getLong(KEY_PAID_AT, 0L).takeIf { it > 0L }

    override fun setPaymentReportedAt(at: Long?) {
        prefs.edit().apply {
            if (at == null) remove(KEY_PAID_AT) else putLong(KEY_PAID_AT, at)
        }.apply()
    }

    private companion object {
        const val FILE_NAME = "pro_entitlement"
        const val KEY_PRO = "plan_pro"
        const val KEY_PAID_AT = "payment_reported_at"
    }
}
