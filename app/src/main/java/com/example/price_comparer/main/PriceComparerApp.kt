package com.example.price_comparer.main

import android.app.Application
import com.example.price_comparer.helpers.ThemeSettings
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber

class PriceComparerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }
        ThemeSettings.applySaved(this)
        FirebaseAuth.getInstance().currentUser?.let { user ->
            AppData.initialize(this, user.uid)
        }
    }
}