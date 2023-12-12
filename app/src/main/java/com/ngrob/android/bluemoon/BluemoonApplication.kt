package com.ngrob.android.bluemoon

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * [Application] class for Bluemoon
 */
@HiltAndroidApp
class BluemoonApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}