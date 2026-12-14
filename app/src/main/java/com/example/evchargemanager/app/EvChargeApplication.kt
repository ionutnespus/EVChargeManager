package com.example.evchargemanager.app

import android.app.Application
import com.example.evchargemanager.app.di.AppContainer

/** Created once by Android, before any Activity. Owns the AppContainer. */
class EvChargeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
