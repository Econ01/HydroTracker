package com.cemcakmak.hydrotracker

import android.app.Activity
import android.app.Application
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.cemcakmak.hydrotracker.utils.LauncherIconManager

/** Coordinates launcher-icon updates without changing aliases while an activity is visible. */
class HydroTrackerApplication : Application(), Application.ActivityLifecycleCallbacks {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var startedActivityCount = 0

    private val backgroundSync = Runnable {
        if (startedActivityCount == 0) {
            LauncherIconManager.syncWithSystemTheme(this)
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
        // If this is an activity launch, onActivityStarted cancels the post. If a receiver or
        // provider started the process in the background, the current theme is applied shortly.
        scheduleBackgroundSync()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (startedActivityCount == 0) {
            mainHandler.removeCallbacks(backgroundSync)
            LauncherIconManager.syncWithSystemTheme(this)
        }
        // While visible, onActivityStopped performs the sync using the latest configuration.
    }

    override fun onActivityStarted(activity: Activity) {
        startedActivityCount++
        mainHandler.removeCallbacks(backgroundSync)
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
        if (startedActivityCount == 0) {
            scheduleBackgroundSync()
        }
    }

    private fun scheduleBackgroundSync() {
        mainHandler.removeCallbacks(backgroundSync)
        // Debounce activity recreation so it is not mistaken for the app being hidden.
        mainHandler.postDelayed(backgroundSync, BACKGROUND_SYNC_DELAY_MILLIS)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

    override fun onActivityResumed(activity: Activity) = Unit

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit

    private companion object {
        const val BACKGROUND_SYNC_DELAY_MILLIS = 500L
    }
}
