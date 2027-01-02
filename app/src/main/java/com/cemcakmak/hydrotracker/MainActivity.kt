/*
 *
 *  * HydroTracker - A modern and private water intake tracking application
 *  * Copyright (c) 2026 Ali Cem Çakmak
 *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.cemcakmak.hydrotracker

import android.app.Application
import android.app.UiModeManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.SideEffect
import com.cemcakmak.hydrotracker.utils.AppLocale
import com.cemcakmak.hydrotracker.utils.SmartComposeHapticFeedback
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.cemcakmak.hydrotracker.data.repository.*
import com.cemcakmak.hydrotracker.data.update.ACTION_SHOW_UPDATE
import com.cemcakmak.hydrotracker.data.update.EXTRA_SHOW_UPDATE
import com.cemcakmak.hydrotracker.data.update.UpdateRepository
import com.cemcakmak.hydrotracker.data.update.UpdateRepositoryFactory
import com.cemcakmak.hydrotracker.data.update.UpdateStatus
import com.cemcakmak.hydrotracker.data.update.UpdateUiVisibility
import com.cemcakmak.hydrotracker.data.database.DatabaseInitializer
import com.cemcakmak.hydrotracker.data.database.DatabaseMigrationHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.lifecycle.lifecycleScope
import com.cemcakmak.hydrotracker.data.models.BeveragePreferences
import com.cemcakmak.hydrotracker.data.models.ContainerPreset
import com.cemcakmak.hydrotracker.data.models.VolumeUnit
import com.cemcakmak.hydrotracker.data.models.WidgetPreferences
import com.cemcakmak.hydrotracker.widgets.HydroWidgetStateLoader
import com.cemcakmak.hydrotracker.widgets.writeTo
import androidx.navigationevent.NavigationEvent
import com.cemcakmak.hydrotracker.data.database.repository.WaterIntakeRepository
import com.cemcakmak.hydrotracker.data.database.repository.ContainerPresetRepository
import com.cemcakmak.hydrotracker.data.database.repository.CustomBeverageRepository
import com.cemcakmak.hydrotracker.presentation.common.*
import com.cemcakmak.hydrotracker.presentation.common.ripple.LiquidRippleHost
import com.cemcakmak.hydrotracker.presentation.common.ripple.isLiquidRippleSupported
import com.cemcakmak.hydrotracker.presentation.common.ripple.rememberIsPowerSaveMode
import com.cemcakmak.hydrotracker.presentation.common.ripple.rememberLiquidRippleController
import com.cemcakmak.hydrotracker.presentation.home.HomeScreen
import com.cemcakmak.hydrotracker.presentation.history.HistoryScreen
import com.cemcakmak.hydrotracker.presentation.history.HistoryViewModel
import com.cemcakmak.hydrotracker.presentation.history.HistoryViewModelFactory
import com.cemcakmak.hydrotracker.presentation.statistics.StatisticsScreen
import com.cemcakmak.hydrotracker.presentation.statistics.StatisticsViewModel
import com.cemcakmak.hydrotracker.presentation.statistics.StatisticsViewModelFactory
import com.cemcakmak.hydrotracker.presentation.settings.SettingsHubScreen
import com.cemcakmak.hydrotracker.presentation.settings.AboutScreen
import com.cemcakmak.hydrotracker.presentation.settings.UpdatesScreen
import com.cemcakmak.hydrotracker.presentation.settings.UpdateTestingScreen
import com.cemcakmak.hydrotracker.presentation.settings.WhatsNewBottomSheet
import com.cemcakmak.hydrotracker.presentation.settings.UpdateAvailableDialog
import com.cemcakmak.hydrotracker.presentation.settings.AppearanceScreen
import com.cemcakmak.hydrotracker.presentation.settings.DisplayLocaleScreen
import com.cemcakmak.hydrotracker.presentation.settings.LanguageScreen
import com.cemcakmak.hydrotracker.presentation.settings.DataManagementScreen
import com.cemcakmak.hydrotracker.presentation.settings.HydrationHealthScreen
import com.cemcakmak.hydrotracker.presentation.settings.QuickAddCustomizationScreen
import com.cemcakmak.hydrotracker.presentation.settings.ContainerPresetsScreen
import com.cemcakmak.hydrotracker.presentation.settings.BeverageTypesEditScreen
import com.cemcakmak.hydrotracker.presentation.settings.NotificationsScreen
import com.cemcakmak.hydrotracker.presentation.settings.ReminderIntervalScreen
import com.cemcakmak.hydrotracker.presentation.settings.DeveloperOptionsScreen
import com.cemcakmak.hydrotracker.presentation.settings.HapticsLabScreen
import com.cemcakmak.hydrotracker.presentation.settings.HapticsTestScreen
import com.cemcakmak.hydrotracker.presentation.settings.AnimationMotionLabScreen
import com.cemcakmak.hydrotracker.presentation.settings.LiquidRippleLabScreen
import com.cemcakmak.hydrotracker.presentation.settings.LicensesScreen
import com.cemcakmak.hydrotracker.presentation.settings.SupportDevelopmentScreen
import com.cemcakmak.hydrotracker.presentation.settings.WidgetQuickAddScreen
import com.cemcakmak.hydrotracker.presentation.settings.WidgetSettingsScreen
import com.cemcakmak.hydrotracker.presentation.settings.LocalSettingsRootDetail
import com.cemcakmak.hydrotracker.presentation.settings.SettingsDetailPlaceholder
import com.cemcakmak.hydrotracker.presentation.settings.isRootSettingsDetail
import com.cemcakmak.hydrotracker.presentation.settings.rememberSettingsListDetailSceneStrategy
import com.cemcakmak.hydrotracker.presentation.settings.settingsBackStackAfterCategorySelection
import com.cemcakmak.hydrotracker.presentation.settings.settingsDetailPaneMetadata
import com.cemcakmak.hydrotracker.presentation.settings.settingsListPaneMetadata
import com.cemcakmak.hydrotracker.presentation.settings.profile.ProfileSettingsScreen
import com.cemcakmak.hydrotracker.presentation.settings.profile.crop.CropProfileImageScreen
import com.cemcakmak.hydrotracker.presentation.common.dialogs.CustomWaterDialog
import com.cemcakmak.hydrotracker.presentation.common.sheets.AddCustomBeverageBottomSheet
import com.cemcakmak.hydrotracker.presentation.common.sheets.AddContainerPresetBottomSheet
import com.cemcakmak.hydrotracker.presentation.onboarding.*
import com.cemcakmak.hydrotracker.notifications.*
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme
import com.cemcakmak.hydrotracker.health.HealthConnectManager
import androidx.core.net.toUri

// Navigation animation tuning
internal const val TAB_SWITCH_DURATION = 400

private const val TAB_ROUTE_METADATA = "hydrotracker.top_level_tab"

private fun tabRouteMetadata(route: NavigationRoutes): Map<String, Any> =
    mapOf(TAB_ROUTE_METADATA to route)

class MainActivity : ComponentActivity() {
    private lateinit var userRepository: UserRepository
    private lateinit var waterIntakeRepository: WaterIntakeRepository
    private lateinit var containerPresetRepository: ContainerPresetRepository
    private lateinit var customBeverageRepository: CustomBeverageRepository
    private lateinit var updateRepository: UpdateRepository

    // Modern permission launcher
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            lifecycleScope.launch {
                val userProfile = userRepository.userProfile.first()
                userProfile?.takeIf { it.isOnboardingCompleted }?.let {
                    HydroNotificationScheduler.startNotifications(this@MainActivity, it)
                }
            }
        }
        // Handle denied case if needed - currently no-op as per original logic
    }

    // Health Connect permission launcher - using proper Activity context
    private lateinit var healthConnectPermissionLauncher: ActivityResultLauncher<Set<String>>

    private val updateModalRequests = mutableIntStateOf(0)

    // Listener so a system contrast change (Android 14+) re-applies the dynamic colours live
    private var contrastChangeListener: UiModeManager.ContrastChangeListener? = null

    override fun attachBaseContext(newBase: Context) {
        // Apply the user-selected per-app language before any resources are resolved.
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Set navigation bar contrast enforcement - only available on Android 10+ (API 29)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        // Follow the system contrast setting (Android 14+). The platform bakes contrast into the
        // dynamic colour palette, so recreate on change to reload it immediately while the app is open.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val uiModeManager = getSystemService(UiModeManager::class.java)
            val listener = UiModeManager.ContrastChangeListener { recreate() }
            uiModeManager.addContrastChangeListener(mainExecutor, listener)
            contrastChangeListener = listener
        }

        // Init
        userRepository = UserRepository(applicationContext)
        updateRepository = UpdateRepositoryFactory.create(applicationContext)

        // Perform comprehensive database health check (critical for Room 2.8.1 compatibility)
        lifecycleScope.launch {
            val healthResult = DatabaseMigrationHelper.performStartupDatabaseCheck(applicationContext)
            val healthMessage = DatabaseMigrationHelper.getHealthMessage(healthResult)

            android.util.Log.i("MainActivity", "Database health: $healthMessage")

            // Clear notification cache if database was recovered or reset
            when (healthResult) {
                is com.cemcakmak.hydrotracker.data.database.DatabaseHealthResult.RecoveredWithDataLoss -> {
                    android.util.Log.i("MainActivity", "Database was recovered - clearing notification cache")
                    HydroNotificationScheduler.clearCacheOnSchemaChange(applicationContext)
                }
                is com.cemcakmak.hydrotracker.data.database.DatabaseHealthResult.CriticalFailure -> {
                    android.util.Log.w("MainActivity", "Database critical failure - clearing notification cache")
                    HydroNotificationScheduler.clearCacheOnSchemaChange(applicationContext)
                }
                else -> {
                    // For healthy or fresh install, validate notification state
                    val userProfile = userRepository.userProfile.first()
                    if (userProfile != null) {
                        val notificationStateValid = HydroNotificationScheduler.validateAndRepairNotificationState(
                            applicationContext, userProfile
                        )
                        android.util.Log.d("MainActivity", "Notification state validation: $notificationStateValid")
                    }
                }
            }

            // Notify user if there were issues
            if (DatabaseMigrationHelper.shouldNotifyUser(healthResult)) {
                android.util.Log.w("MainActivity", "Database migration issue: $healthMessage")
                // You can add a toast or dialogue here if needed for critical failures
            }
        }

        waterIntakeRepository = DatabaseInitializer.getWaterIntakeRepository(
            applicationContext, userRepository
        )

        containerPresetRepository = DatabaseInitializer.getContainerPresetRepository(
            applicationContext
        )

        customBeverageRepository = DatabaseInitializer.getCustomBeverageRepository(
            applicationContext
        )

        // Publish live widget picker previews (Android 15+); no-op if already published
        lifecycleScope.launch {
            com.cemcakmak.hydrotracker.widgets.WidgetPreviewPublisher.publishIfNeeded(
                applicationContext, userRepository
            )
        }

        // Refresh home-screen widgets so their Glance state is populated (e.g. after an app
        // upgrade) even before the next data change
        lifecycleScope.launch {
            com.cemcakmak.hydrotracker.widgets.HydroWidgetUpdater.updateAll(applicationContext)
        }

        // Debug builds only: `adb shell am start -n ... --es debug_pin_widget large`
        // pins the given widget on the home screen for UI testing.
        if (BuildConfig.DEBUG) {
            handleDebugPinIntent(intent)
        }

        handleUpdateIntent(intent)

        // Seed default container presets if needed
        lifecycleScope.launch {
            containerPresetRepository.seedDefaultsIfNeeded()
        }

        // Create Health Connect permission launcher using the proper method from the manager
        healthConnectPermissionLauncher = HealthConnectManager.createPermissionRequestLauncher(this) { grantedPermissions ->
            // This callback will be called when user responds to permission request
            android.util.Log.d("MainActivity", "Health Connect permission result: $grantedPermissions")
        }

        setContent {
            CompositionLocalProvider(
                LocalHapticFeedback provides SmartComposeHapticFeedback(this)
            ) {
                HydroTrackerApp(
                    userRepository,
                    waterIntakeRepository,
                    containerPresetRepository,
                    customBeverageRepository,
                    updateRepository,
                    updateModalRequests,
                    notificationPermissionLauncher,
                    healthConnectPermissionLauncher
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        UpdateUiVisibility.isAppInForeground = true
        updateRepository.refreshLiveUpdatesSystemAllowed()
        if (updateRepository.updateStatus.value is UpdateStatus.PermissionRequired) {
            updateRepository.resumeUpdate()
        }
    }

    override fun onPause() {
        UpdateUiVisibility.isAppInForeground = false
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            contrastChangeListener?.let {
                getSystemService(UiModeManager::class.java).removeContrastChangeListener(it)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateIntent(intent)
        if (BuildConfig.DEBUG) {
            handleDebugPinIntent(intent)
        }
    }

    private fun handleUpdateIntent(intent: android.content.Intent) {
        if (intent.action == ACTION_SHOW_UPDATE && intent.getBooleanExtra(EXTRA_SHOW_UPDATE, false)) {
            updateModalRequests.intValue += 1
            intent.removeExtra(EXTRA_SHOW_UPDATE)
        }
    }

    /**
     * Debug-only helper: triggers the system widget pin dialogue for the widget named in the
     * `debug_pin_widget` extra ("large", "quick_add" or "immersive"). Used for emulator UI testing.
     */
    private fun handleDebugPinIntent(intent: android.content.Intent) {
        intent.getStringExtra("debug_pin_widget")?.let { name ->
            val receiver = when (name.lowercase()) {
                "large" -> com.cemcakmak.hydrotracker.widgets.HydroLargeWidget::class.java
                "quick_add" -> com.cemcakmak.hydrotracker.widgets.HydroQuickAddWidget::class.java
                "immersive" -> com.cemcakmak.hydrotracker.widgets.HydroImmersiveWidget::class.java
                else -> null
            }
            val preview = when (name.lowercase()) {
                "large" -> com.cemcakmak.hydrotracker.widgets.HydroLargeGlanceWidget()
                "quick_add" -> com.cemcakmak.hydrotracker.widgets.HydroQuickAddGlanceWidget()
                "immersive" -> com.cemcakmak.hydrotracker.widgets.HydroImmersiveGlanceWidget()
                else -> null
            }
            val previewSize = when (name.lowercase()) {
                "large" -> DpSize(330.dp, 180.dp)
                "quick_add" -> DpSize(180.dp, 180.dp)
                "immersive" -> DpSize(250.dp, 110.dp)
                else -> null
            }
            if (receiver != null && preview != null && previewSize != null) {
                lifecycleScope.launch {
                    // Pin previews use an invalid, unbound widget ID. Supply fresh state explicitly
                    // rather than reusing that ID's cached preferences from an earlier dialogue.
                    val previewState = mutablePreferencesOf().apply {
                        HydroWidgetStateLoader.load(applicationContext).writeTo(this)
                    }
                    val pinned = androidx.glance.appwidget.GlanceAppWidgetManager(applicationContext)
                        .requestPinGlanceAppWidget(
                            receiver = receiver,
                            preview = preview,
                            previewSize = previewSize,
                            previewState = previewState,
                        )
                    android.util.Log.d("MainActivity", "📌 Pin request for $name widget: $pinned")
                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HydroTrackerApp(
    userRepository: UserRepository,
    waterIntakeRepository: WaterIntakeRepository,
    containerPresetRepository: ContainerPresetRepository,
    customBeverageRepository: CustomBeverageRepository,
    updateRepository: UpdateRepository,
    updateModalRequests: State<Int>,
    notificationPermissionLauncher: ActivityResultLauncher<String>,
    healthConnectPermissionLauncher: ActivityResultLauncher<Set<String>>
) {
    val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModelFactory(userRepository))
    val themePreferences by themeViewModel.themePreferences.collectAsState()

    val historyViewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModelFactory(waterIntakeRepository, userRepository)
    )
    val historyUiState by historyViewModel.uiState.collectAsState()

    val statisticsViewModel: StatisticsViewModel = viewModel(
        factory = StatisticsViewModelFactory(waterIntakeRepository, userRepository, containerPresetRepository)
    )
    val statisticsUiState by statisticsViewModel.uiState.collectAsState()

    val appPreferences by userRepository.appPreferences.collectAsState(initial = null)
    val userProfile = appPreferences?.profile
    val isOnboardingCompleted = appPreferences?.onboardingCompleted ?: false
    val beveragePreferences = appPreferences?.beverages ?: BeveragePreferences.default()
    val customBeverages by customBeverageRepository.getAll().collectAsState(initial = emptyList())
    val activeBeverages = remember(beveragePreferences, customBeverages) {
        buildActiveBeverages(beveragePreferences, customBeverages)
    }
    // Loading until the first persisted snapshot arrives, so existing users are never briefly routed
    // to onboarding while DataStore performs its first read (and its one-time SharedPreferences import).
    val isLoading = appPreferences == null
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var wasPop by remember { mutableStateOf(false) }
    var appearanceWasPop by remember { mutableStateOf(false) }
    var widgetScreenWasPop by remember { mutableStateOf(false) }
    var displayLocaleWasPop by remember { mutableStateOf(false) }
    var quickAddWasPop by remember { mutableStateOf(false) }
    var notificationsWasPop by remember { mutableStateOf(false) }
    var developerOptionsWasPop by remember { mutableStateOf(false) }
    var aboutWasPop by remember { mutableStateOf(false) }

    LaunchedEffect(isOnboardingCompleted, userProfile) {
        if (isOnboardingCompleted && userProfile != null) {
            // One-time repair: SLEEP_TIME previously used wake-up time as the boundary.
            waterIntakeRepository.repairUserDayBoundariesIfNeeded()

            // Check for new user day when app starts
            waterIntakeRepository.checkAndHandleNewUserDay()

            // Perform app launch sync to import any missed external Health Connect data
            waterIntakeRepository.getSyncManager().performAppLaunchSync(context, userRepository, waterIntakeRepository)
        }
    }

    val systemHaptics = LocalHapticFeedback.current
    val isHapticsEnabled = appPreferences?.hapticsEnabled ?: true

    com.cemcakmak.hydrotracker.utils.SmartHaptics.isGloballyEnabled = isHapticsEnabled
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            view.isHapticFeedbackEnabled = isHapticsEnabled
        }
    }
    val proxyHaptics = remember(systemHaptics, isHapticsEnabled) {
        object : androidx.compose.ui.hapticfeedback.HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: androidx.compose.ui.hapticfeedback.HapticFeedbackType) {
                if (isHapticsEnabled) {
                    systemHaptics.performHapticFeedback(hapticFeedbackType)
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalHapticFeedback provides proxyHaptics
    ) {
        HydroTrackerTheme(themePreferences = themePreferences) {
            val liquidRippleController = rememberLiquidRippleController()
            val isPowerSaveMode = rememberIsPowerSaveMode()
            LiquidRippleHost(
                controller = liquidRippleController,
                enabled = themePreferences.liquidRippleEnabled,
                modifier = Modifier.fillMaxSize(),
                isPowerSaveMode = isPowerSaveMode
            ) {
        if (isLoading) {
            LoadingScreen()
        } else {
            val startKey: NavigationRoutes = if (isOnboardingCompleted && userProfile != null)
                NavigationRoutes.Home else NavigationRoutes.Onboarding
            val backStack = rememberNavBackStack(startKey)
            val currentKey = backStack.lastOrNull() as? NavigationRoutes ?: startKey
            val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()

            // Shared onboarding ViewModel so the cropper can update it.
            val onboardingViewModel: OnboardingViewModel = viewModel(
                factory = OnboardingViewModelFactory(
                    LocalContext.current.applicationContext as Application,
                    userRepository
                )
            )
            var homeShowCustomDialog by remember { mutableStateOf(false) }
            var showAddBeverageSheet by remember { mutableStateOf(false) }
            var showAddContainerSheet by remember { mutableStateOf(false) }
            var showPastEntryDialog by remember { mutableStateOf(false) }
            var pastEntryDate by remember { mutableStateOf<String?>(null) }
            var pastEntrySelectedBeverage by remember(activeBeverages) {
                mutableStateOf(activeBeverages.firstOrNull { it.isWater } ?: activeBeverages.first())
            }

            // Auto-check for updates on launch (throttled to once per 24h inside the repository).
            LaunchedEffect(Unit) {
                updateRepository.maybeAutoCheck()
            }

            // Home-screen update dialogue — retained throughout the active update flow.
            var showUpdateDialog by remember { mutableStateOf(false) }
            var updateDialogDismissed by remember { mutableStateOf(false) }
            val updateStatus by updateRepository.updateStatus.collectAsState()
            val activeUpdate by updateRepository.activeUpdate.collectAsState()
            LaunchedEffect(currentKey, updateStatus) {
                if (updateStatus is UpdateStatus.Checking) {
                    updateDialogDismissed = false
                }
                if (currentKey == NavigationRoutes.Home &&
                    updateStatus is UpdateStatus.Available && !updateDialogDismissed
                ) {
                    showUpdateDialog = true
                }
                if (updateStatus is UpdateStatus.UpToDate) {
                    showUpdateDialog = false
                    updateDialogDismissed = false
                }
            }
            val updateModalRequest = updateModalRequests.value
            LaunchedEffect(updateModalRequest, isOnboardingCompleted) {
                if (updateModalRequest > 0 && isOnboardingCompleted) {
                    backStack.clear()
                    backStack.add(NavigationRoutes.Home)
                    showUpdateDialog = true
                }
            }
            if (showUpdateDialog && currentKey == NavigationRoutes.Home) {
                UpdateAvailableDialog(
                    status = updateStatus,
                    installSource = updateRepository.installSource,
                    updateRepository = updateRepository,
                    themePreferences = themePreferences,
                    onDismiss = {
                        showUpdateDialog = false
                        updateDialogDismissed = true
                    }
                )
            }

            // Show "What's New?" once after the user updates and onboarding is complete.
            val whatsNewAvailable by updateRepository.whatsNewAvailable.collectAsState()
            var showWhatsNew by remember { mutableStateOf(false) }
            LaunchedEffect(isOnboardingCompleted, whatsNewAvailable) {
                if (isOnboardingCompleted && whatsNewAvailable) {
                    showWhatsNew = true
                }
            }
            if (showWhatsNew) {
                val whatsNewContent = remember { updateRepository.loadWhatsNewContent() }
                if (whatsNewContent.isNotBlank()) {
                    WhatsNewBottomSheet(
                        versionName = BuildConfig.VERSION_NAME,
                        content = whatsNewContent,
                        onDismiss = {
                            showWhatsNew = false
                            updateRepository.markWhatsNewSeen()
                        }
                    )
                } else {
                    updateRepository.markWhatsNewSeen()
                    showWhatsNew = false
                }
            }

            MainNavigationScaffold(
                backStack = backStack,
                currentKey = currentKey,
                isHistoryDaySelected = historyUiState.selectedDate != null,
                onAddCustomClick = {
                    when (currentKey) {
                        NavigationRoutes.Home -> homeShowCustomDialog = true
                        NavigationRoutes.History -> {
                            pastEntryDate = historyUiState.selectedDate
                            showPastEntryDialog = true
                        }
                        else -> {}
                    }
                },
                onAddBeverageClick = { showAddBeverageSheet = true },
                onAddContainerClick = { showAddContainerSheet = true },
                onTabSwitch = { wasPop = false },
                autoHideNavBar = themePreferences.autoHideNavBar,
                navBarStyle = themePreferences.navBarStyle,
                navBarLabelMode = themePreferences.navBarLabelMode,
                navBarColorMode = themePreferences.navBarColorMode,
                edgeEffect = themePreferences.edgeEffect,
                windowAdaptiveInfo = windowAdaptiveInfo
            ) { paddingValues ->
                val popBackStack = {
                    wasPop = true
                    if (backStack.size > 1) backStack.removeLastOrNull()
                }

                val useVerticalTabTransitions = shouldUseWideNavigation(
                    windowAdaptiveInfo.windowSizeClass
                )

                val isSettingsDualPane = shouldUseTwoPaneLayout(
                    windowAdaptiveInfo.windowSizeClass
                )
                val settingsSceneStrategy = rememberSettingsListDetailSceneStrategy<NavKey>(
                    directive = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(
                        windowAdaptiveInfo
                    )
                )

                SharedTransitionLayout {
                    CompositionLocalProvider(
                        LocalSettingsRootDetail provides currentKey.isRootSettingsDetail()
                    ) {
                    NavDisplay(
                        backStack = backStack,
                        // Settings keeps one scene identity while its detail content changes.
                        sceneStrategies = listOf(settingsSceneStrategy),
                    onBack = popBackStack,
                    transitionSpec = {
                        // Tab entries carry their typed route in metadata; contentKey strings are not routes.
                        val initialRoute = initialState.entries.firstOrNull()
                            ?.metadata?.get(TAB_ROUTE_METADATA) as? NavigationRoutes
                        val targetRoute = targetState.entries.firstOrNull()
                            ?.metadata?.get(TAB_ROUTE_METADATA) as? NavigationRoutes
                        val direction = tabTransitionDirection(initialRoute, targetRoute)
                        // Adaptive scenes may contain a list and detail while switching tabs.
                        // Same-route scene changes are detail navigation, not tab switches.
                        val isTabSwitch = direction != null && direction != 0

                        if (isTabSwitch) {
                            val goingForward = direction == 1

                            val targetContentEnter = if (useVerticalTabTransitions) {
                                slideInVertically(tween(TAB_SWITCH_DURATION)) {
                                    if (goingForward) it else -it
                                }
                            } else {
                                slideInHorizontally(tween(TAB_SWITCH_DURATION)) {
                                    if (goingForward) it else -it
                                }
                            }
                            val initialContentExit = if (useVerticalTabTransitions) {
                                slideOutVertically(tween(TAB_SWITCH_DURATION)) {
                                    if (goingForward) -it else it
                                }
                            } else {
                                slideOutHorizontally(tween(TAB_SWITCH_DURATION)) {
                                    if (goingForward) -it else it
                                }
                            }

                            ContentTransform(
                                targetContentEnter = targetContentEnter + fadeIn(),
                                initialContentExit = initialContentExit + fadeOut(),
                            )
                        } else {
                            ContentTransform(
                                targetContentEnter = slideInHorizontally(tween(TAB_SWITCH_DURATION)) { it } + fadeIn(),
                                initialContentExit = slideOutHorizontally(tween(TAB_SWITCH_DURATION)) { -it } + fadeOut(),
                            )
                        }
                    },
                    popTransitionSpec = {
                        ContentTransform(
                            targetContentEnter = fadeIn(tween(TAB_SWITCH_DURATION)) +
                                scaleIn(tween(TAB_SWITCH_DURATION), initialScale = 0.95f),
                            initialContentExit = fadeOut(tween(TAB_SWITCH_DURATION)) +
                                scaleOut(tween(TAB_SWITCH_DURATION), targetScale = 0.90f),
                        )
                    },
                    predictivePopTransitionSpec = { swipeEdge ->
                        val slideDirection = if (swipeEdge == NavigationEvent.EDGE_LEFT) 1 else -1

                        ContentTransform(
                            targetContentEnter = scaleIn(tween(400), initialScale = 0.8f),
                            initialContentExit = scaleOut(
                                targetScale = 0.8f,
                                transformOrigin = TransformOrigin(
                                    pivotFractionX = if (slideDirection == 1) 0f else 1f,
                                    pivotFractionY = 0.5f
                                )
                            ) + slideOutHorizontally(animationSpec = tween(400)) { it * slideDirection }
                        )
                    },
                    entryProvider = entryProvider {
                        entry<NavigationRoutes.Onboarding> {
                            OnboardingScreen(
                                onNavigateToHome = {
                                    backStack.apply {
                                        clear()
                                        add(NavigationRoutes.Home)
                                    }
                                },
                                onNavigateToCrop = { uri ->
                                    wasPop = true
                                    backStack.add(
                                        NavigationRoutes.CropProfileImage(
                                            sourceUri = uri.toString(),
                                            caller = NavigationRoutes.CropCaller.ONBOARDING
                                        )
                                    )
                                },
                                themePreferences = themePreferences,
                                viewModel = onboardingViewModel
                            )
                        }

                        entry<NavigationRoutes.Home>(
                            metadata = tabRouteMetadata(NavigationRoutes.Home)
                        ) {
                            userProfile?.let { profile ->
                                HomeScreen(
                                    userProfile = profile,
                                    themePreferences = themePreferences,
                                    waterIntakeRepository = waterIntakeRepository,
                                    containerPresetRepository = containerPresetRepository,
                                    activeBeverages = activeBeverages,
                                    paddingValues = paddingValues,
                                    windowAdaptiveInfo = windowAdaptiveInfo,
                                    showCustomDialog = homeShowCustomDialog,
                                    onCustomDialogChange = { homeShowCustomDialog = it },
                                    onCheckForUpdates = { updateRepository.checkForUpdates() },
                                    activeUpdateVersion = if (updateStatus !is UpdateStatus.Failed) {
                                        activeUpdate?.versionName
                                    } else {
                                        null
                                    },
                                    onGoalAchieved = { request ->
                                        val animationsEnabled = Settings.Global.getFloat(
                                            context.contentResolver,
                                            Settings.Global.ANIMATOR_DURATION_SCALE,
                                            1f
                                        ) > 0f
                                        val playFullMotion = themePreferences.liquidRippleEnabled &&
                                            isLiquidRippleSupported() && !isPowerSaveMode && animationsEnabled
                                        if (playFullMotion) {
                                            liquidRippleController.play(origin = request.origin)
                                        }
                                        playFullMotion
                                    }
                                )
                            } ?: LoadingScreen()
                        }

                        entry<NavigationRoutes.History>(
                            metadata = tabRouteMetadata(NavigationRoutes.History)
                        ) {
                            HistoryScreen(
                                uiState = historyUiState,
                                themePreferences = themePreferences,
                                userProfile = userProfile,
                                activeBeverages = activeBeverages,
                                paddingValues = paddingValues,
                                onPeriodSelected = historyViewModel::selectPeriod,
                                onPreviousPeriod = historyViewModel::previousPeriod,
                                onNextPeriod = historyViewModel::nextPeriod,
                                onDaySelected = historyViewModel::selectDate,
                                onUpdateEntry = { oldEntry, updatedEntry ->
                                    coroutineScope.launch {
                                        waterIntakeRepository.updateWaterIntake(oldEntry, updatedEntry)
                                    }
                                },
                                onDeleteEntry = { entry ->
                                    coroutineScope.launch {
                                        waterIntakeRepository.deleteWaterIntake(entry)
                                    }
                                },
                                windowAdaptiveInfo = windowAdaptiveInfo
                            )
                        }

                        entry<NavigationRoutes.Statistics>(
                            metadata = tabRouteMetadata(NavigationRoutes.Statistics)
                        ) {
                            StatisticsScreen(
                                uiState = statisticsUiState,
                                themePreferences = themePreferences,
                                userProfile = userProfile,
                                activeBeverages = activeBeverages,
                                paddingValues = paddingValues,
                                windowAdaptiveInfo = windowAdaptiveInfo
                            )
                        }

                        entry<NavigationRoutes.Settings>(
                            metadata = tabRouteMetadata(NavigationRoutes.Settings) +
                                settingsListPaneMetadata(
                                    detailPlaceholder = { SettingsDetailPlaceholder() }
                                )
                        ) {
                            CompositionLocalProvider(
                                LocalSharedTransitionScope provides if (isSettingsDualPane) {
                                    null
                                } else {
                                    this@SharedTransitionLayout
                                },
                                LocalNavAnimatedVisibilityScope provides if (isSettingsDualPane) {
                                    null
                                } else {
                                    LocalNavAnimatedContentScope.current
                                }
                            ) {
                                SettingsHubScreen(
                                    userProfile = userProfile,
                                    themePreferences = themePreferences,
                                    wasPop = wasPop,
                                    developerOptionsEnabled = BuildConfig.DEBUG,
                                    paddingValues = paddingValues,
                                    updateStatus = updateStatus,
                                    onNavigateTo = { key ->
                                        wasPop = true
                                        quickAddWasPop = false
                                        val updatedStack = settingsBackStackAfterCategorySelection(
                                            currentStack = backStack.filterIsInstance<NavigationRoutes>(),
                                            selectedRoute = key
                                        )
                                        backStack.clear()
                                        updatedStack.forEach(backStack::add)
                                    }
                                )
                            }
                        }

                        entry<NavigationRoutes.SettingsAppearance>(metadata = settingsDetailPaneMetadata()) {
                            AppearanceScreen(
                                themePreferences = themePreferences,
                                wasPop = appearanceWasPop,
                                isHapticsEnabled = isHapticsEnabled,
                                onHapticsEnabledChange = { enabled ->
                                    coroutineScope.launch {
                                        userRepository.updateHapticsEnabled(enabled)
                                    }
                                },
                                isDynamicColorAvailable = themeViewModel.isDynamicColorAvailable(),
                                onColorSourceChange = themeViewModel::setColorSource,
                                onDynamicLauncherIconColorChange = themeViewModel::setDynamicLauncherIconColor,
                                onShowLauncherIconProgressChange = themeViewModel::setShowLauncherIconProgress,
                                onDarkModeChange = themeViewModel::updateDarkModePreference,
                                onPureBlackChange = themeViewModel::updatePureBlackPreference,
                                onAmoledBordersChange = themeViewModel::updateAmoledBordersPreference,
                                onAppFontChange = themeViewModel::setAppFont,
                                onAutoHideNavBarChange = themeViewModel::setAutoHideNavBar,
                                onNavBarLabelModeChange = themeViewModel::setNavBarLabelMode,
                                onNavBarColorModeChange = themeViewModel::setNavBarColorMode,
                                onNavBarStyleChange = themeViewModel::setNavBarStyle,
                                isBlurSupported = themeViewModel.isBlurSupported(),
                                onEdgeEffectChange = themeViewModel::setEdgeEffect,
                                onUseBeverageColorsChange = themeViewModel::setUseBeverageColors,
                                onNumberAnimationStyleChange = themeViewModel::setNumberAnimationStyle,
                                isLiquidRippleSupported = isLiquidRippleSupported(),
                                onLiquidRippleEnabledChange = themeViewModel::setLiquidRippleEnabled,
                                onNavigateToWidget = {
                                    appearanceWasPop = true
                                    backStack.add(NavigationRoutes.SettingsWidget)
                                                     },
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsWidget>(metadata = settingsDetailPaneMetadata()) {
                            WidgetSettingsScreen(
                                themePreferences = themePreferences,
                                wasPop = widgetScreenWasPop,
                                widgetPreferences = appPreferences?.widget ?: WidgetPreferences(),
                                isDynamicColorAvailable = themeViewModel.isDynamicColorAvailable(),
                                onWidgetPreferencesChange = { prefs ->
                                    coroutineScope.launch {
                                        userRepository.updateWidgetPreferences(prefs)
                                        com.cemcakmak.hydrotracker.widgets.HydroWidgetUpdater
                                            .updateAll(context)
                                    }
                                },
                                onNavigateToQuickAdd = {
                                    widgetScreenWasPop = true
                                    backStack.add(NavigationRoutes.SettingsWidgetQuickAdd) },
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsWidgetQuickAdd>(metadata = settingsDetailPaneMetadata()) {
                            WidgetQuickAddScreen(
                                themePreferences = themePreferences,
                                widgetPreferences = appPreferences?.widget ?: WidgetPreferences(),
                                containerPresetRepository = containerPresetRepository,
                                customBeverages = customBeverages,
                                waterIntakeRepository = waterIntakeRepository,
                                volumeUnit = userProfile?.volumeUnit ?: VolumeUnit.MILLILITRES,
                                onWidgetPreferencesChange = { prefs ->
                                    coroutineScope.launch {
                                        userRepository.updateWidgetPreferences(prefs)
                                        com.cemcakmak.hydrotracker.widgets.HydroWidgetUpdater
                                            .updateAll(context)
                                    }
                                },
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsDisplay>(metadata = settingsDetailPaneMetadata()) {
                            DisplayLocaleScreen(
                                themePreferences = themePreferences,
                                wasPop = displayLocaleWasPop,
                                userProfile = userProfile,
                                onWeekStartDayChange = themeViewModel::updateWeekStartDay,
                                onTimeFormatChange = themeViewModel::updateTimeFormat,
                                onDateFormatChange = themeViewModel::updateDateFormat,
                                onVolumeUnitChange = { unit ->
                                    userProfile?.let { profile ->
                                        coroutineScope.launch {
                                            userRepository.saveUserProfile(profile.copy(volumeUnit = unit))
                                        }
                                    }
                                },
                                onNavigateToLanguage = {
                                    displayLocaleWasPop = true
                                    backStack.add(NavigationRoutes.SettingsLanguage)
                                                       },
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsLanguage>(metadata = settingsDetailPaneMetadata()) {
                            LanguageScreen(
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsHydration>(metadata = settingsDetailPaneMetadata()) {
                            HydrationHealthScreen(
                                userProfile = userProfile,
                                userRepository = userRepository,
                                waterIntakeRepository = waterIntakeRepository,
                                healthConnectPermissionLauncher = healthConnectPermissionLauncher,
                                themePreferences = themePreferences,
                                onHydrationStandardChange = { newStandard ->
                                    userProfile?.let { profile ->
                                        val newGoal = com.cemcakmak.hydrotracker.utils.WaterCalculator.calculateDailyWaterGoal(
                                            gender = profile.gender,
                                            activityLevel = profile.activityLevel,
                                            weight = profile.weight,
                                            hydrationStandard = newStandard
                                        )
                                        val updatedProfile = profile.copy(
                                            hydrationStandard = newStandard,
                                            dailyWaterGoal = newGoal
                                        )
                                        coroutineScope.launch { userRepository.saveUserProfile(updatedProfile) }
                                    }
                                },
                                onHealthConnectSyncChange = { enabled ->
                                    userProfile?.let { profile ->
                                        coroutineScope.launch { userRepository.saveUserProfile(profile.copy(healthConnectSyncEnabled = enabled)) }
                                    }
                                },
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsContainers>(metadata = settingsDetailPaneMetadata()) {
                            QuickAddCustomizationScreen(
                                themePreferences = themePreferences,
                                wasPop = quickAddWasPop,
                                onNavigateToContainerPresets = {
                                    quickAddWasPop = true
                                    backStack.add(NavigationRoutes.SettingsContainerPresets)
                                },
                                onNavigateToBeverageTypes = {
                                    quickAddWasPop = true
                                    backStack.add(NavigationRoutes.SettingsBeverageTypes)
                                },
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsContainerPresets>(metadata = settingsDetailPaneMetadata()) {
                            ContainerPresetsScreen(
                                themePreferences = themePreferences,
                                containerPresetRepository = containerPresetRepository,
                                userProfile = userProfile,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsBeverageTypes>(metadata = settingsDetailPaneMetadata()) {
                            BeverageTypesEditScreen(
                                themePreferences = themePreferences,
                                userRepository = userRepository,
                                customBeverageRepository = customBeverageRepository,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsNotifications>(metadata = settingsDetailPaneMetadata()) {
                            NotificationsScreen(
                                wasPop = notificationsWasPop,
                                onNavigateToReminderInterval = {
                                    notificationsWasPop = true
                                    backStack.add(NavigationRoutes.SettingsReminderInterval)
                                },
                                themePreferences = themePreferences,
                                userProfile = userProfile,
                                onNavigateBack = popBackStack,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onUserProfileUpdate = { updatedProfile ->
                                    coroutineScope.launch {
                                        userRepository.saveUserProfile(updatedProfile)
                                        HydroNotificationScheduler.rescheduleNotifications(context, updatedProfile)
                                    }
                                },
                                updateRepository = updateRepository
                            )
                        }
                        entry<NavigationRoutes.SettingsReminderInterval>(metadata = settingsDetailPaneMetadata()) {
                            ReminderIntervalScreen(
                                userProfile = userProfile,
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack,
                                onUserProfileUpdate = { updatedProfile ->
                                    coroutineScope.launch {
                                        userRepository.saveUserProfile(updatedProfile)
                                        HydroNotificationScheduler.rescheduleNotifications(context, updatedProfile)
                                    }
                                }
                            )
                        }
                        entry<NavigationRoutes.SettingsSupport>(metadata = settingsDetailPaneMetadata()) {
                            SupportDevelopmentScreen(
                                themePreferences = themePreferences,
                                installSource = updateRepository.installSource,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsAbout>(metadata = settingsDetailPaneMetadata()) {
                            AboutScreen(
                                themePreferences = themePreferences,
                                wasPop = aboutWasPop,
                                updateStatus = updateStatus,
                                onNavigateToUpdates = {
                                    aboutWasPop = true
                                    backStack.add(NavigationRoutes.SettingsUpdates)
                                },
                                onNavigateBack = popBackStack,
                                onNavigateToLicenses = {
                                    aboutWasPop = true
                                    backStack.add(NavigationRoutes.SettingsLicenses)
                                }
                            )
                        }
                        entry<NavigationRoutes.SettingsUpdates>(metadata = settingsDetailPaneMetadata()) {
                            UpdatesScreen(
                                updateRepository = updateRepository,
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsLicenses>(metadata = settingsDetailPaneMetadata()) {
                            LicensesScreen(
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsDeveloper>(metadata = settingsDetailPaneMetadata()) {
                            DeveloperOptionsScreen(
                                themePreferences = themePreferences,
                                wasPop = developerOptionsWasPop,
                                userProfile = userProfile,
                                userRepository = userRepository,
                                waterIntakeRepository = waterIntakeRepository,
                                containerPresetRepository = containerPresetRepository,
                                customBeverageRepository = customBeverageRepository,
                                updateRepository = updateRepository,
                                onNavigateBack = popBackStack,
                                onNavigateToOnboarding = {
                                    backStack.apply {
                                        clear()
                                        add(NavigationRoutes.Onboarding)
                                    }
                                },
                                onNavigateToHapticsTest = {
                                    developerOptionsWasPop = true
                                    backStack.add(NavigationRoutes.SettingsDeveloperHaptics)
                                },
                                onNavigateToHapticsLab = {
                                    developerOptionsWasPop = true
                                    backStack.add(NavigationRoutes.SettingsDeveloperHapticsLab)
                                },
                                onNavigateToAnimationMotionLab = {
                                    developerOptionsWasPop = true
                                    backStack.add(NavigationRoutes.SettingsDeveloperMotion)
                                },
                                onNavigateToLiquidRippleLab = {
                                    developerOptionsWasPop = true
                                    backStack.add(NavigationRoutes.SettingsDeveloperRippleLab)
                                },
                                onNavigateToUpdateTesting = {
                                    developerOptionsWasPop = true
                                    backStack.add(NavigationRoutes.SettingsDeveloperUpdates)
                                }
                            )
                        }
                        entry<NavigationRoutes.SettingsDeveloperUpdates>(metadata = settingsDetailPaneMetadata()) {
                            UpdateTestingScreen(
                                updateRepository = updateRepository,
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsDeveloperHaptics>(metadata = settingsDetailPaneMetadata()) {
                            HapticsTestScreen(
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsDeveloperHapticsLab>(metadata = settingsDetailPaneMetadata()) {
                            HapticsLabScreen(
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsDeveloperMotion>(metadata = settingsDetailPaneMetadata()) {
                            AnimationMotionLabScreen(
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }
                        entry<NavigationRoutes.SettingsDeveloperRippleLab>(metadata = settingsDetailPaneMetadata()) {
                            LiquidRippleLabScreen(
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }

                        entry<NavigationRoutes.SettingsDataManagement>(metadata = settingsDetailPaneMetadata()) {
                            DataManagementScreen(
                                waterIntakeRepository = waterIntakeRepository,
                                containerPresetRepository = containerPresetRepository,
                                customBeverageRepository = customBeverageRepository,
                                userRepository = userRepository,
                                themePreferences = themePreferences,
                                onNavigateBack = popBackStack
                            )
                        }

                        entry<NavigationRoutes.SettingsProfile>(metadata = settingsDetailPaneMetadata()) {
                            CompositionLocalProvider(
                                LocalSharedTransitionScope provides if (isSettingsDualPane) {
                                    null
                                } else {
                                    this@SharedTransitionLayout
                                },
                                LocalNavAnimatedVisibilityScope provides if (isSettingsDualPane) {
                                    null
                                } else {
                                    LocalNavAnimatedContentScope.current
                                }
                            ) {
                                userProfile?.let { profile ->
                                    (val goalProgress, val entryCount) = waterIntakeRepository
                                        .getTodayStatistics()
                                        .collectAsState(
                                            initial = com.cemcakmak.hydrotracker.data.database.repository.TodayStatistics(
                                                0.0, 0f, 0, 0.0, 0.0, null, null, false, 0.0
                                            )
                                        ).value
                                    val daysTracked by waterIntakeRepository.getTrackedDaysCount().collectAsState(
                                        initial = 0
                                    )

                                    ProfileSettingsScreen(
                                        userProfile = profile,
                                        themePreferences = themePreferences,
                                        userRepository = userRepository,
                                        todayEntryCount = entryCount,
                                        daysTracked = daysTracked,
                                        todayGoalProgress = goalProgress,
                                        onNavigateToCrop = { uri ->
                                            wasPop = true
                                            backStack.add(
                                                NavigationRoutes.CropProfileImage(
                                                    sourceUri = uri.toString(),
                                                    caller = NavigationRoutes.CropCaller.PROFILE_SETTINGS
                                                )
                                            )
                                        },
                                        onNavigateBack = popBackStack
                                    )
                                } ?: LoadingScreen()
                            }
                        }

                        entry<NavigationRoutes.CropProfileImage> { (sourceUri, caller) ->
                            val scope = rememberCoroutineScope()

                            CropProfileImageScreen(
                                sourceUri = sourceUri.toUri(),
                                onCropCompleted = { croppedUri ->
                                    when (caller) {
                                        NavigationRoutes.CropCaller.PROFILE_SETTINGS -> {
                                            userProfile?.let { profile ->
                                                scope.launch {
                                                    userRepository.saveUserProfile(
                                                        profile.copy(profileImagePath = croppedUri?.toString())
                                                    )
                                                }
                                            }
                                        }
                                        NavigationRoutes.CropCaller.ONBOARDING -> {
                                            onboardingViewModel.updateProfileImage(croppedUri)
                                        }
                                    }
                                    popBackStack()
                                },
                                onNavigateBack = popBackStack
                            )
                        }

                        
                    }
                )
                    }
                }

                // FAB sheets / dialogues hosted at the scaffold level so they work from any tab.
                if (showAddBeverageSheet) {
                    AddCustomBeverageBottomSheet(
                        onDismiss = { showAddBeverageSheet = false },
                        onAdd = { name, hydrationMultiplier, iconKey ->
                            coroutineScope.launch {
                                customBeverageRepository.addBeverage(name, hydrationMultiplier, iconKey)
                                showAddBeverageSheet = false
                            }
                        }
                    )
                }

                if (showAddContainerSheet) {
                    AddContainerPresetBottomSheet(
                        volumeUnit = userProfile?.volumeUnit ?: VolumeUnit.MILLILITRES,
                        onDismiss = { showAddContainerSheet = false },
                        onAdd = { name, volume, iconType, iconName ->
                            coroutineScope.launch {
                                containerPresetRepository.addPreset(name, volume, iconType, iconName)
                                showAddContainerSheet = false
                            }
                        }
                    )
                }

                if (showPastEntryDialog && pastEntryDate != null && userProfile != null) {
                    CustomWaterDialog(
                        onDismiss = {
                            showPastEntryDialog = false
                            pastEntryDate = null
                        },
                        onConfirm = { amount ->
                            coroutineScope.launch {
                                val containerPreset = ContainerPreset(
                                    name = "Custom",
                                    volume = amount,
                                    iconType = "DRAWABLE",
                                    iconName = "water_filled"
                                )
                                waterIntakeRepository.addWaterIntake(
                                    amount = amount,
                                    containerPreset = containerPreset,
                                    beverageKey = pastEntrySelectedBeverage.storageKey,
                                    beverageMultiplier = pastEntrySelectedBeverage.storedMultiplier,
                                    date = pastEntryDate
                                )
                                showPastEntryDialog = false
                                pastEntryDate = null
                            }
                        },
                        selectedBeverage = pastEntrySelectedBeverage,
                        onBeverageChange = { pastEntrySelectedBeverage = it },
                        volumeUnit = userProfile.volumeUnit,
                        beverages = activeBeverages,
                        useBeverageColors = themePreferences.useBeverageColors
                    )
                }
            }
            }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                stringResource(R.string.loading_hydrotracker),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(R.string.loading_hydration_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
