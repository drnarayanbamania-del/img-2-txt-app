package com.handwritingtotext.aitricker

import android.app.Application

class HandwritingApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
