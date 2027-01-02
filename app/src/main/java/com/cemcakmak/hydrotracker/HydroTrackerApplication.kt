package com.cemcakmak.hydrotracker

import android.app.Activity
import android.app.Application
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import com.cemcakmak.hydrotracker.utils.LauncherIconManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Coordinates launcher-icon updates without changing aliases while an activity is visible. */
class HydroTrackerApplication : Application(), Application.ActivityLifecycleCallbacks {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var startedActivityCount = 0
    private var preferencesLoaded = false
    private var useDynamicLauncherIconColor = true

    private val backgroundSync = Runnable {
        if (startedActivityCount == 0) {
            syncLauncherIconIfReady()
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)

        applicationScope.launch {
            UserRepository(this@HydroTrackerApplication).themePreferences
                .map { it.useDynamicLauncherIconColor }
                .distinctUntilChanged()
                .collect { useDynamicColor ->
                    useDynamicLauncherIconColor = useDynamicColor
                    preferencesLoaded = true
                    if (startedActivityCount == 0) {
                        scheduleBackgroundSync()
                    }
                    // While visible, onActivityStopped uses the latest persisted preference.
                }
        }

        // If this is an activity launch, onActivityStarted cancels the post. If a receiver or
        // provider started the process in the background, the current theme is applied shortly.
        scheduleBackgroundSync()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (startedActivityCount == 0) {
            mainHandler.removeCallbacks(backgroundSync)
            syncLauncherIconIfReady()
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

    private fun syncLauncherIconIfReady() {
        if (!preferencesLoaded) return
        LauncherIconManager.syncWithSystemTheme(
            context = this,
            useDynamicColor = useDynamicLauncherIconColor,
        )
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
