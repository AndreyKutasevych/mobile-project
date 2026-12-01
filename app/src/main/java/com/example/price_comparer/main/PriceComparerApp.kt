package com.example.price_comparer.main

import android.app.Application
import com.example.price_comparer.helpers.ThemeSettings
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber
import org.osmdroid.config.Configuration

class PriceComparerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }
        Configuration.getInstance().userAgentValue =
            "PriceComparer/1.0 (SETU student project; github.com/AndreyKutasevych/mobile-project)"
        ThemeSettings.applySaved(this)
        FirebaseAuth.getInstance().currentUser?.let { user ->
            AppData.initialize(this, user.uid)
        }
    }
}