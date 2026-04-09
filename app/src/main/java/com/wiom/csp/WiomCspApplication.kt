package com.wiom.csp

import android.app.Application
import com.wiom.csp.core.common.labels.WiomLabels
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class WiomCspApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        WiomLabels.init(this)
    }
}
