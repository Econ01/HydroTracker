package com.cemcakmak.hydrotracker

import android.app.Activity
import android.app.Application
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.cemcakmak.hydrotracker.data.database.DatabaseInitializer
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import com.cemcakmak.hydrotracker.utils.LauncherIconManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Coordinates launcher-icon updates without changing aliases while an activity is visible. */
class HydroTrackerApplication : Application(), Application.ActivityLifecycleCallbacks {
    private data class LauncherPreferences(
        val useDynamicColor: Boolean,
        val showProgress: Boolean,
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val userRepository by lazy { UserRepository(this) }
    private val waterRepository by lazy {
        DatabaseInitializer.getWaterIntakeRepository(this, userRepository)
    }
    private var startedActivityCount = 0
    private var launcherPreferences: LauncherPreferences? = null
    private var syncJob: Job? = null

    private val backgroundSync = Runnable {
        if (startedActivityCount == 0) {
            syncLauncherIconIfReady()
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)

        applicationScope.launch {
            userRepository.themePreferences
                .map {
                    LauncherPreferences(
                        useDynamicColor = it.useDynamicLauncherIconColor,
                        showProgress = it.showLauncherIconProgress,
                    )
                }
                .distinctUntilChanged()
                .collect { preferences ->
                    launcherPreferences = preferences
                    if (startedActivityCount == 0) {
                        scheduleBackgroundSync()
                    }
                    // While visible, onActivityStopped uses the latest persisted preferences.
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

    /** Requests a debounced sync after hydration data changes, unless an activity is still visible. */
    fun requestLauncherIconSync() {
        mainHandler.post {
            if (startedActivityCount == 0) {
                scheduleBackgroundSync()
            }
        }
    }

    override fun onActivityStarted(activity: Activity) {
        startedActivityCount++
        mainHandler.removeCallbacks(backgroundSync)
        syncJob?.cancel()
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
        if (startedActivityCount == 0) {
            scheduleBackgroundSync()
        }
    }

    private fun syncLauncherIconIfReady() {
        val preferences = launcherPreferences ?: return
        syncJob?.cancel()
        syncJob = applicationScope.launch {
            val progressBucket = if (preferences.showProgress) {
                loadProgressBucket()
            } else {
                100 // The bucket is ignored for the full, progress-disabled icon.
            }
            if (progressBucket == null) return@launch

            LauncherIconManager.syncWithSystemTheme(
                context = this@HydroTrackerApplication,
                useDynamicColor = preferences.useDynamicColor,
                showProgress = preferences.showProgress,
                progressBucket = progressBucket,
            )
        }
    }

    /** Returns null after a read failure so the current icon remains untouched. */
    private suspend fun loadProgressBucket(): Int? = withContext(Dispatchers.IO) {
        try {
            val profile = userRepository.userProfile.first()
            if (profile?.isOnboardingCompleted != true) {
                return@withContext 100 // Use the established full icon before onboarding.
            }
            val progress = waterRepository.getTodayProgress().first()
            LauncherIconManager.progressBucket(progress.progress, progress.isGoalAchieved)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(TAG, "❌ Unable to load launcher-icon progress", error)
            null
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
        const val TAG = "HydroTrackerApp"
        const val BACKGROUND_SYNC_DELAY_MILLIS = 500L
    }
}
