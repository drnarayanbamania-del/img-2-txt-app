package com.handwritingtotext.aitricker

import android.app.Application
import com.handwritingtotext.aitricker.core.network.AppCheck

class HandwritingApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Must run before the first API call; no-ops without google-services.json.
        AppCheck.install(this)
        container = AppContainer(this)
    }
}
