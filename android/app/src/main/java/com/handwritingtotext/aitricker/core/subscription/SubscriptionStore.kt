package com.handwritingtotext.aitricker.core.subscription

import android.content.Context
import java.util.UUID

/**
 * Where the signed token lives between launches. Only the token is kept: everything the app
 * trusts is inside it and signed, so the stored value cannot be edited into a subscription.
 */
interface SubscriptionStore {
    fun token(): String?
    fun setToken(token: String?)
    fun deviceId(): String
}

class SharedPreferencesSubscriptionStore(context: Context) : SubscriptionStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val appContext = context.applicationContext

    override fun token(): String? = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }

    override fun setToken(token: String?) {
        prefs.edit().apply {
            if (token == null) remove(KEY_TOKEN) else putString(KEY_TOKEN, token)
        }.apply()
    }

    /**
     * Android ID is stable per app install and 16 hex characters, which the server accepts.
     * A random value is generated only when the system has none.
     */
    override fun deviceId(): String {
        prefs.getString(KEY_DEVICE, null)?.let { return it }
        val androidId = runCatching {
            android.provider.Settings.Secure.getString(appContext.contentResolver, android.provider.Settings.Secure.ANDROID_ID)
        }.getOrNull()
        val id = androidId?.takeIf { it.matches(DEVICE_ID) } ?: UUID.randomUUID().toString().replace("-", "")
        prefs.edit().putString(KEY_DEVICE, id).apply()
        return id
    }

    private companion object {
        const val FILE_NAME = "pro_subscription"
        const val KEY_TOKEN = "signed_token"
        const val KEY_DEVICE = "device_id"
        val DEVICE_ID = Regex("^[A-Za-z0-9_-]{8,64}$")
    }
}