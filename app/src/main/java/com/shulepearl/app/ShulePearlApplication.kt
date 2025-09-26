package com.shulepearl.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ShulePearlApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
    }
}
