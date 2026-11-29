package com.handwritingtotext.aitricker.core.device

import android.content.Context
import java.util.UUID

/**
 * The released app identifies a device by a stored UUID and can also send a legacy
 * identifier, so both keys are kept.
 */
class DeviceIdStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun current(): String {
        prefs.getString(KEY_DEVICE_ID, null)?.let { return it }
        val generated = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    fun legacy(): String? = prefs.getString(KEY_LEGACY_DEVICE_ID, null)

    private companion object {
        const val PREFS = "device_identity"
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_LEGACY_DEVICE_ID = "legacy_device_id"
    }
}
