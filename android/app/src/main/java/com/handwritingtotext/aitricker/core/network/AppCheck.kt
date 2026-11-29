package com.handwritingtotext.aitricker.core.network

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.handwritingtotext.aitricker.BuildConfig
import java.util.concurrent.TimeUnit

/**
 * Firebase App Check wiring.
 *
 * The released app's backend answers `403 {"error":"Unauthorized"}` to any request that
 * does not carry an `X-Firebase-AppCheck` token, so the provider has to be installed
 * before the first OCR call.
 *
 * Every function here no-ops while `app/google-services.json` is absent, which keeps CI
 * and fresh checkouts buildable without a Firebase project.
 */
object AppCheck {

    private const val HEADER = "X-Firebase-AppCheck"
    private const val TOKEN_TIMEOUT_SECONDS = 15L

    fun install(context: Context) {
        if (!BuildConfig.HAS_GOOGLE_SERVICES) return
        if (FirebaseApp.initializeApp(context) == null) return
        val factory = if (BuildConfig.DEBUG) {
            // Sideloaded debug builds cannot pass Play Integrity. The debug provider
            // prints a secret to logcat that must be allow-listed in the Firebase
            // console (App Check -> Apps -> Manage debug tokens).
            DebugAppCheckProviderFactory.getInstance()
        } else {
            PlayIntegrityAppCheckProviderFactory.getInstance()
        }
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory)
    }

    /** A cached or freshly minted token, or null when App Check is unconfigured or failing. */
    fun token(): String? {
        if (!BuildConfig.HAS_GOOGLE_SERVICES) return null
        return runCatching {
            Tasks.await(
                FirebaseAppCheck.getInstance().getAppCheckToken(false),
                TOKEN_TIMEOUT_SECONDS,
                TimeUnit.SECONDS,
            ).token
        }.getOrNull()
    }

    fun headerName(): String = HEADER
}
