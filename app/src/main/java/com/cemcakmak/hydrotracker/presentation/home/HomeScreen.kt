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

package com.cemcakmak.hydrotracker.presentation.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.carousel.CarouselState
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.database.dao.ContainerPresetDao
import com.cemcakmak.hydrotracker.data.database.dao.DailySummaryDao
import com.cemcakmak.hydrotracker.data.database.dao.DailyTotal
import com.cemcakmak.hydrotracker.data.database.dao.MostUsedContainer
import com.cemcakmak.hydrotracker.data.database.dao.MostUsedQuickAddCombo
import com.cemcakmak.hydrotracker.data.database.dao.WaterIntakeDao
import com.cemcakmak.hydrotracker.data.database.entities.ContainerPresetEntity
import com.cemcakmak.hydrotracker.data.database.entities.DailySummary
import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import com.cemcakmak.hydrotracker.data.database.repository.ContainerPresetRepository
import com.cemcakmak.hydrotracker.data.database.repository.TodayStatistics
import com.cemcakmak.hydrotracker.data.database.repository.WaterIntakeRepository
import com.cemcakmak.hydrotracker.data.database.repository.WaterProgress
import com.cemcakmak.hydrotracker.data.models.ActivityLevel
import com.cemcakmak.hydrotracker.data.models.AgeGroup
import com.cemcakmak.hydrotracker.data.models.BeverageType
import com.cemcakmak.hydrotracker.data.models.ContainerPreset
import com.cemcakmak.hydrotracker.data.models.DayEndMode
import com.cemcakmak.hydrotracker.data.models.Gender
import com.cemcakmak.hydrotracker.data.models.ThemePreferences
import com.cemcakmak.hydrotracker.data.models.UserProfile
import com.cemcakmak.hydrotracker.data.models.VolumeUnit
import com.cemcakmak.hydrotracker.data.repository.UserRepository
import com.cemcakmak.hydrotracker.notifications.HydroNotificationScheduler
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme
import com.cemcakmak.hydrotracker.ui.theme.rememberBeverageColorRoles
import com.cemcakmak.hydrotracker.utils.DateTimeFormatters
import com.cemcakmak.hydrotracker.utils.UserDayCalculator
import com.cemcakmak.hydrotracker.utils.VolumeUnitConverter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import android.widget.Toast
import com.cemcakmak.hydrotracker.presentation.common.sheets.AddContainerPresetBottomSheet
import com.cemcakmak.hydrotracker.presentation.common.sheets.EditContainerPresetBottomSheet
import com.cemcakmak.hydrotracker.presentation.common.BeverageOption
import com.cemcakmak.hydrotracker.presentation.common.celebration.GoalCelebrationContent
import com.cemcakmak.hydrotracker.presentation.common.celebration.GoalCelebrationRequest
import com.cemcakmak.hydrotracker.presentation.common.celebration.shouldCelebrateGoal
import com.cemcakmak.hydrotracker.presentation.common.toOption
import com.cemcakmak.hydrotracker.presentation.common.DailyEntriesSection
import com.cemcakmak.hydrotracker.presentation.common.dialogs.CustomWaterDialog
import com.cemcakmak.hydrotracker.presentation.common.dialogs.EditWaterDialog
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.cemcakmak.hydrotracker.data.models.EdgeEffect
import com.cemcakmak.hydrotracker.presentation.common.effect.BackdropBlurState
import com.cemcakmak.hydrotracker.presentation.common.effect.BackdropBlurStyle
import com.cemcakmak.hydrotracker.presentation.common.effect.BackdropProgressive
import com.cemcakmak.hydrotracker.presentation.common.effect.backdropBlur
import com.cemcakmak.hydrotracker.presentation.common.effect.backdropSource
import com.cemcakmak.hydrotracker.presentation.common.effect.rememberBackdropBlurState
import com.cemcakmak.hydrotracker.presentation.common.AnimatedNumber
import com.cemcakmak.hydrotracker.presentation.common.EntryAnimationDefaults
import com.cemcakmak.hydrotracker.presentation.common.shapes.PillShape
import com.cemcakmak.hydrotracker.presentation.common.shapes.SquircleShape
import com.cemcakmak.hydrotracker.presentation.common.shouldUseTwoPaneLayout
import com.cemcakmak.hydrotracker.presentation.common.timeBasedGreeting
import com.cemcakmak.hydrotracker.ui.theme.extendedColorScheme
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    themePreferences: ThemePreferences,
    waterIntakeRepository: WaterIntakeRepository,
    containerPresetRepository: ContainerPresetRepository,
    activeBeverages: List<BeverageOption> = BeverageType.getAllSorted().map { it.toOption() },
    paddingValues: PaddingValues,
    showCustomDialog: Boolean = false,
    onCustomDialogChange: (Boolean) -> Unit = {},
    onCheckForUpdates: (suspend () -> Unit)? = null,
    activeUpdateVersion: String? = null,
    onGoalAchieved: (GoalCelebrationRequest) -> Boolean = { true },
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfoV2()
) {
    // Check for new user day when HomeScreen is displayed
    LaunchedEffect(Unit) {
        waterIntakeRepository.checkAndHandleNewUserDay()
    }

    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Collect real-time water intake data from database. The initial value is null so the
    // progress amount is never rendered as 0 while the first emission is still pending.
    val todayProgress by waterIntakeRepository.getTodayProgress().collectAsState(initial = null)

    var dailyProgressOrigin by remember { mutableStateOf(Offset.Unspecified) }
    var previousGoalAchieved by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var activeGoalCelebration by remember { mutableStateOf<GoalCelebrationRequest?>(null) }
    var activeGoalCelebrationUsesFullMotion by remember { mutableStateOf(true) }
    var nextGoalCelebrationEventId by remember { mutableIntStateOf(0) }
    val isGoalAchieved = todayProgress?.isGoalAchieved
    LaunchedEffect(isGoalAchieved) {
        val wasGoalAchieved = previousGoalAchieved
        val progress = todayProgress
        if (isGoalAchieved == null) return@LaunchedEffect

        if (progress != null && shouldCelebrateGoal(
                previousAchieved = wasGoalAchieved,
                currentAchieved = isGoalAchieved
            )
        ) {
            nextGoalCelebrationEventId += 1
            val request = GoalCelebrationRequest(
                eventId = nextGoalCelebrationEventId,
                origin = dailyProgressOrigin,
                amountLabel = "${VolumeUnitConverter.format(context, progress.currentIntake, userProfile.volumeUnit)} / " +
                    VolumeUnitConverter.format(context, progress.dailyGoal, userProfile.volumeUnit)
            )
            activeGoalCelebration = request
            activeGoalCelebrationUsesFullMotion = onGoalAchieved(request)
        }
        previousGoalAchieved = isGoalAchieved
    }

    val todayEntries by waterIntakeRepository.getTodayEntries().collectAsState(initial = emptyList())

    val todayStatistics by waterIntakeRepository.getTodayStatistics().collectAsState(
        initial = TodayStatistics(
            totalIntake = 0.0,
            goalProgress = 0f,
            entryCount = 0,
            averageIntake = 0.0,
            largestIntake = 0.0,
            firstIntakeTime = null,
            lastIntakeTime = null,
            isGoalAchieved = false,
            remainingAmount = userProfile.dailyWaterGoal
        )
    )

    // Vibration and haptics
    val haptics = LocalHapticFeedback.current
    val resources = LocalResources.current
    val isSuspended by remember {
        HydroNotificationScheduler.getSuspensionState(context)
    }.collectAsState()

    // Coroutine scope for database operations
    val coroutineScope = rememberCoroutineScope()
    // Custom entry dialogue state managed by parent for FAB hoisting

    // Edit entry dialogue state
    var showEditDialog by remember { mutableStateOf(false) }
    var entryToEdit by remember { mutableStateOf<WaterIntakeEntry?>(null) }

    // Beverage selection state
    var selectedBeverage by remember { mutableStateOf(BeverageType.WATER.toOption()) }

    // Container preset management state
    val presets by containerPresetRepository.getAllPresets().collectAsState(initial = emptyList())
    var showAddPresetSheet by remember { mutableStateOf(false) }
    var showEditPresetSheet by remember { mutableStateOf(false) }
    var presetToEdit by remember { mutableStateOf<ContainerPreset?>(null) }

    // Pull-to-refresh state driven by Health Connect sync manager
    // Local isRefreshing enforces a minimum visible duration for smoother UX.
    var isRefreshing by remember { mutableStateOf(false) }
    val isSyncing by waterIntakeRepository.getSyncManager().isSyncing.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()

    // Message templates for toast feedback on failure or important confirmations.
    val addFailedMessageTemplate = stringResource(R.string.home_snackbar_add_failed)
    val deleteFailedMessageTemplate = stringResource(R.string.home_snackbar_delete_failed)
    val updateFailedMessageTemplate = stringResource(R.string.home_snackbar_update_failed)
    val syncedMessageTemplate = stringResource(R.string.home_snackbar_synced)
    val syncErrorsMessageTemplate = stringResource(R.string.home_snackbar_sync_errors)
    val upToDateMessage = stringResource(R.string.home_snackbar_up_to_date)
    val syncFailedMessageTemplate = stringResource(R.string.home_snackbar_sync_failed)
    val syncDisabledMessage = stringResource(R.string.home_snackbar_sync_disabled)
    val containerAddedTemplate = stringResource(R.string.home_snackbar_container_added)
    val containerUpdatedTemplate = stringResource(R.string.home_snackbar_container_updated)
    val containerDeletedTemplate = stringResource(R.string.home_snackbar_container_deleted)

    // Function to add water intake to database
    fun addWaterIntake(amount: Double, containerName: String) {
        coroutineScope.launch {
            val containerPreset = presets.find { it.name == containerName }
                ?: ContainerPreset.getDefaultPresets().find { it.name == containerName }
                ?: ContainerPreset(
                    name = containerName,
                    volume = amount,
                    iconType = "DRAWABLE",
                    iconName = "water_filled"
                )

            val result = waterIntakeRepository.addWaterIntake(
                amount = amount,
                containerPreset = containerPreset,
                beverageKey = selectedBeverage.storageKey,
                beverageMultiplier = selectedBeverage.storedMultiplier
            )

            result.onSuccess {
                // Reschedule the next reminder using a dynamically calculated interval.
                HydroNotificationScheduler.onWaterEntryAdded(context, userProfile)
            }.onFailure { error ->
                Toast.makeText(
                    context,
                    addFailedMessageTemplate.format(error.message ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Function to delete water intake entry
    fun deleteWaterIntake(entry: WaterIntakeEntry) {
        coroutineScope.launch {
            val result = waterIntakeRepository.deleteWaterIntake(entry)
            
            result.onSuccess {
                // No success toast; the updated UI provides enough feedback.
            }.onFailure { error ->
                Toast.makeText(
                    context,
                    deleteFailedMessageTemplate.format(error.message ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Function to update water intake entry
    fun updateWaterIntake(oldEntry: WaterIntakeEntry, newEntry: WaterIntakeEntry) {
        coroutineScope.launch {
            val result = waterIntakeRepository.updateWaterIntake(oldEntry, newEntry)

            result.onSuccess {
                // No success toast; the updated UI provides enough feedback.
            }.onFailure { error ->
                Toast.makeText(
                    context,
                    updateFailedMessageTemplate.format(error.message ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Function to perform manual sync with Health Connect
    fun performManualSync() {
        coroutineScope.launch {
            if (activeUpdateVersion != null) {
                Toast.makeText(
                    context,
                    resources.getString(R.string.home_update_available, activeUpdateVersion),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                onCheckForUpdates?.let { checkForUpdates ->
                    launch { checkForUpdates() }
                }
            }

            if (!userProfile.healthConnectSyncEnabled) {
                Toast.makeText(
                    context,
                    syncDisabledMessage,
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            isRefreshing = true
            val refreshStartTime = System.currentTimeMillis()

            try {
                // Import external hydration data from the last 30 days
                val since = Instant.now().minus(30, ChronoUnit.DAYS)

                waterIntakeRepository.getSyncManager().importExternalHydrationData(
                    context,
                    waterIntakeRepository.getUserRepository(),
                    waterIntakeRepository,
                    since
                ) { imported, errors ->
                    coroutineScope.launch {
                        // Keep the refresh indicator visible for at least 1.5 seconds
                        val elapsed = System.currentTimeMillis() - refreshStartTime
                        val remaining = 1500L - elapsed
                        if (remaining > 0) delay(remaining.milliseconds)

                        // Defensive: ensure the sync manager has fully idled before hiding
                        if (isSyncing) {
                            waterIntakeRepository.getSyncManager().isSyncing.first { !it }
                        }

                        when {
                            imported > 0 -> {
                                Toast.makeText(
                                    context,
                                    syncedMessageTemplate.format(imported),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            errors > 0 -> {
                                Toast.makeText(
                                    context,
                                    syncErrorsMessageTemplate.format(errors),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            else -> {
                                Toast.makeText(
                                    context,
                                    upToDateMessage,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        isRefreshing = false
                    }
                }
            } catch (e: Exception) {
                // Keep the refresh indicator visible for at least 1.5 seconds even on error
                val elapsed = System.currentTimeMillis() - refreshStartTime
                val remaining = 1500L - elapsed
                if (remaining > 0) delay(remaining.milliseconds)

                // Defensive: ensure the sync manager has fully idled before hiding
                if (isSyncing) {
                    waterIntakeRepository.getSyncManager().isSyncing.first { !it }
                }

                Toast.makeText(
                    context,
                    syncFailedMessageTemplate.format(e.message ?: ""),
                    Toast.LENGTH_LONG
                ).show()
                isRefreshing = false
            }
        }
    }

    // Animate the progress value
    val animatedProgress by animateFloatAsState(
        targetValue = todayProgress?.progress ?: 0f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "progress_animation"
    )

    val edgeEffectStyle = themePreferences.edgeEffect.let {
        if (it == EdgeEffect.BLURRED && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            EdgeEffect.TRANSPARENT
        } else {
            it
        }
    }

    // Backdrop captured for the frosted top band
    val backdropState = rememberBackdropBlurState()

    val useTwoPaneLayout = shouldUseTwoPaneLayout(
        windowSizeClass = windowAdaptiveInfo.windowSizeClass
    )
    val recentEntriesScrollState = rememberScrollState()
    val carouselState = rememberCarouselState { presets.size + 1 }
    // Keep the animation above either layout so it continues when the entry section moves panes.
    val entryTonalElevation by animateDpAsState(
        targetValue = if (useTwoPaneLayout) 2.dp else 0.dp,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "recentEntriesCardElevation"
    )

    val progressContent: @Composable (Modifier) -> Unit = { contentModifier ->
        DailyProgressSection(
            modifier = contentModifier,
            userProfile = userProfile,
            themePreferences = themePreferences,
            todayProgress = todayProgress,
            todayStatistics = todayStatistics,
            animatedProgress = animatedProgress,
            isSuspended = isSuspended,
            activeGoalCelebration = activeGoalCelebration,
            activeGoalCelebrationUsesFullMotion = activeGoalCelebrationUsesFullMotion,
            onCelebrationFinished = { celebration ->
                if (activeGoalCelebration == celebration) activeGoalCelebration = null
            },
            onProgressPositioned = { dailyProgressOrigin = it }
        )
    }
    val quickAddContent: @Composable (Modifier) -> Unit = { contentModifier ->
        QuickAddSection(
            modifier = contentModifier,
            presets = presets,
            carouselState = carouselState,
            userProfile = userProfile,
            selectedBeverage = selectedBeverage,
            activeBeverages = activeBeverages,
            useBeverageColors = themePreferences.useBeverageColors,
            onBeverageChange = { beverage ->
                selectedBeverage = beverage
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            },
            onPresetClick = { preset ->
                addWaterIntake(preset.volume, preset.name)
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            },
            onPresetLongPress = { preset ->
                presetToEdit = preset
                showEditPresetSheet = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onAddPreset = {
                showAddPresetSheet = true
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            }
        )
    }
    val recentEntriesContent: @Composable (Boolean, Dp) -> Unit = { showEmptyState, entryTonalElevation ->
        HomeRecentEntriesSection(
            entries = todayEntries,
            userProfile = userProfile,
            themePreferences = themePreferences,
            showEmptyState = showEmptyState,
            entryTonalElevation = entryTonalElevation,
            onEdit = { entry ->
                entryToEdit = entry
                showEditDialog = true
            },
            onDelete = ::deleteWaterIntake
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (useTwoPaneLayout) {
            AdaptiveHomeLayout(
                windowAdaptiveInfo = windowAdaptiveInfo,
                // TopEdgeEffect must stay outside the captured content to avoid a recursive draw.
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (edgeEffectStyle == EdgeEffect.BLURRED) {
                            Modifier
                                .backdropSource(backdropState)
                                .background(MaterialTheme.colorScheme.background)
                        } else {
                            Modifier
                        }
                    ),
                progressPane = {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        HomeRefreshContainer(
                            state = pullToRefreshState,
                            isRefreshing = isRefreshing,
                            onRefresh = ::performManualSync,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Spacer(modifier = Modifier.height(paddingValues.calculateTopPadding()))
                                progressContent(Modifier)
                                quickAddContent(Modifier.padding(top = 24.dp))
                                Spacer(
                                    modifier = Modifier.height(
                                        paddingValues.calculateBottomPadding() + 24.dp
                                    )
                                )
                            }
                        }
                    }
                },
                recentEntriesPane = {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(recentEntriesScrollState)
                        ) {
                            Spacer(
                                modifier = Modifier.height(
                                    paddingValues.calculateTopPadding() + 24.dp
                                )
                            )
                            recentEntriesContent(true, entryTonalElevation)
                            Spacer(
                                modifier = Modifier.height(
                                    paddingValues.calculateBottomPadding() + 96.dp
                                )
                            )
                        }
                    }
                }
            )
        } else {
            HomeRefreshContainer(
                state = pullToRefreshState,
                isRefreshing = isRefreshing,
                onRefresh = ::performManualSync,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    // Capture content only; the top blur effect is deliberately outside this source.
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (edgeEffectStyle == EdgeEffect.BLURRED) {
                                Modifier
                                    .backdropSource(backdropState)
                                    .background(MaterialTheme.colorScheme.background)
                            } else {
                                Modifier
                            }
                        )
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(paddingValues.calculateTopPadding()))
                    progressContent(Modifier)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(top = 24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        shape = MaterialTheme.shapes.extraLargeIncreased
                    ) {
                        quickAddContent(Modifier)
                        recentEntriesContent(false, entryTonalElevation)
                    }

                    Spacer(modifier = Modifier.height(paddingValues.calculateBottomPadding()))
                }
            }
        }

        TopEdgeEffect(
            style = edgeEffectStyle,
            backdropState = backdropState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    // Custom Water Entry Dialogue
    if (showCustomDialog) {
        CustomWaterDialog(
            onDismiss = { onCustomDialogChange(false) },
            onConfirm = { amount ->
                addWaterIntake(amount, "Custom")
                onCustomDialogChange(false)
            },
            selectedBeverage = selectedBeverage,
            onBeverageChange = { newBeverage ->
                selectedBeverage = newBeverage
            },
            volumeUnit = userProfile.volumeUnit,
            beverages = activeBeverages,
            useBeverageColors = themePreferences.useBeverageColors
        )
    }

    // Edit Water Entry Dialogue
    if (showEditDialog && entryToEdit != null) {
        EditWaterDialog(
            entry = entryToEdit!!,
            themePreferences = themePreferences,
            volumeUnit = userProfile.volumeUnit,
            onDismiss = {
                showEditDialog = false
                entryToEdit = null
            },
            onConfirm = { updatedEntry ->
                updateWaterIntake(entryToEdit!!, updatedEntry)
                showEditDialog = false
                entryToEdit = null
            },
            beverages = activeBeverages
        )
    }

    // Add Container Preset Bottom Sheet
    if (showAddPresetSheet) {
        AddContainerPresetBottomSheet(
            volumeUnit = userProfile.volumeUnit,
            onDismiss = { showAddPresetSheet = false },
            onAdd = { name, volume, iconType, iconName ->
                coroutineScope.launch {
                    containerPresetRepository.addPreset(name, volume, iconType, iconName)
                    showAddPresetSheet = false
                    Toast.makeText(
                        context,
                        containerAddedTemplate.format(name),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    // Edit Container Preset Bottom Sheet
    if (showEditPresetSheet && presetToEdit != null) {
        EditContainerPresetBottomSheet(
            preset = presetToEdit!!,
            volumeUnit = userProfile.volumeUnit,
            onDismiss = {
                showEditPresetSheet = false
                presetToEdit = null
            },
            onSave = { name, volume, iconType, iconName ->
                coroutineScope.launch {
                    containerPresetRepository.updatePreset(presetToEdit!!.id, name, volume, iconType, iconName)
                    showEditPresetSheet = false
                    presetToEdit = null
                    Toast.makeText(
                        context,
                        containerUpdatedTemplate.format(name),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDelete = {
                coroutineScope.launch {
                    val deletedName = presetToEdit!!.name
                    containerPresetRepository.deletePreset(presetToEdit!!.id)
                    showEditPresetSheet = false
                    presetToEdit = null
                    Toast.makeText(
                        context,
                        containerDeletedTemplate.format(deletedName),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}

@Composable
private fun DailyProgressSection(
    modifier: Modifier = Modifier,
    userProfile: UserProfile,
    themePreferences: ThemePreferences,
    todayProgress: WaterProgress?,
    todayStatistics: TodayStatistics,
    animatedProgress: Float,
    isSuspended: Boolean,
    activeGoalCelebration: GoalCelebrationRequest?,
    activeGoalCelebrationUsesFullMotion: Boolean,
    onCelebrationFinished: (GoalCelebrationRequest) -> Unit,
    onProgressPositioned: (Offset) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                onProgressPositioned(coordinates.boundsInRoot().center)
            }
            .padding(top = 24.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = timeBasedGreeting() + " " + userProfile.name,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.home_label_daily_progress),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.displaySmallEmphasized
            )
        }

        val fadeSpec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
        val scaleSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
        val sizeSpec = MaterialTheme.motionScheme.slowSpatialSpec<IntSize>()

        AnimatedContent(
            targetState = activeGoalCelebration,
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
            transitionSpec = {
                (fadeIn(fadeSpec) + scaleIn(scaleSpec, initialScale = 0.96f)) togetherWith
                    (fadeOut(fadeSpec) + scaleOut(scaleSpec, targetScale = 0.98f)) using
                    SizeTransform(clip = false) { _, _ -> sizeSpec }
            },
            label = "dailyGoalCelebration"
        ) { celebration ->
            if (celebration != null) {
                GoalCelebrationContent(
                    request = celebration,
                    fullMotion = activeGoalCelebrationUsesFullMotion,
                    onFinished = { onCelebrationFinished(celebration) }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (todayProgress != null) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            AnimatedNumber(
                                targetValue = todayProgress.currentIntake,
                                formatValue = { value ->
                                    VolumeUnitConverter.format(
                                        context,
                                        value.toDouble(),
                                        userProfile.volumeUnit
                                    )
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                animateEntry = false,
                                hapticsEnabled = true
                            )
                            Text(
                                text = " / ${VolumeUnitConverter.format(
                                    context,
                                    todayProgress.dailyGoal,
                                    userProfile.volumeUnit
                                )}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        CircularWavyProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer,
                            stroke = WavyProgressIndicatorDefaults.circularIndicatorStroke,
                            gapSize = WavyProgressIndicatorDefaults.CircularIndicatorTrackGapSize
                        )
                    }

                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .scale(scaleX = 2f, scaleY = 2f)
                            .padding(vertical = 16.dp),
                        progress = { animatedProgress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        stroke = WavyProgressIndicatorDefaults.linearIndicatorStroke,
                        trackStroke = WavyProgressIndicatorDefaults.linearTrackStroke,
                        gapSize = WavyProgressIndicatorDefaults.LinearIndicatorTrackGapSize,
                        amplitude = WavyProgressIndicatorDefaults.indicatorAmplitude,
                        wavelength = WavyProgressIndicatorDefaults.LinearIndeterminateWavelength,
                        waveSpeed = WavyProgressIndicatorDefaults.LinearIndeterminateWavelength
                    )

                    Text(
                        text = getMotivationalMessage(
                            todayProgress?.progress ?: 0f,
                            userProfile,
                            todayProgress?.isGoalAchieved ?: false
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (todayStatistics.entryCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedStatItem(
                                label = stringResource(R.string.home_label_entries),
                                targetValue = todayStatistics.entryCount.toDouble(),
                                formatValue = { it.toInt().toString() }
                            )
                            todayStatistics.firstIntakeTime?.let { timestamp ->
                                val firstIntakeTime = Instant.ofEpochMilli(timestamp)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalTime()
                                AnimatedStatItem(
                                    label = stringResource(R.string.home_label_first_intake),
                                    targetValue = (
                                        firstIntakeTime.hour * 60 + firstIntakeTime.minute
                                        ).toDouble(),
                                    formatValue = { minutes ->
                                        DateTimeFormatters.formatTime(
                                            context,
                                            LocalTime.of(
                                                (minutes.toInt() / 60).coerceIn(0, 23),
                                                (minutes.toInt() % 60).coerceIn(0, 59)
                                            ),
                                            themePreferences.timeFormat
                                        )
                                    }
                                )
                            }
                            if (todayStatistics.entryCount > 1) {
                                todayStatistics.lastIntakeTime?.let { timestamp ->
                                    val latestIntakeTime = Instant.ofEpochMilli(timestamp)
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalTime()
                                    AnimatedStatItem(
                                        label = stringResource(R.string.home_label_latest_intake),
                                        targetValue = (
                                            latestIntakeTime.hour * 60 + latestIntakeTime.minute
                                            ).toDouble(),
                                        formatValue = { minutes ->
                                            DateTimeFormatters.formatTime(
                                                context,
                                                LocalTime.of(
                                                    (minutes.toInt() / 60).coerceIn(0, 23),
                                                    (minutes.toInt() % 60).coerceIn(0, 59)
                                                ),
                                                themePreferences.timeFormat
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (isSuspended) {
                        SuspendedReminderIndicator(modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAddSection(
    modifier: Modifier = Modifier,
    presets: List<ContainerPreset>,
    carouselState: CarouselState,
    userProfile: UserProfile,
    selectedBeverage: BeverageOption,
    activeBeverages: List<BeverageOption>,
    useBeverageColors: Boolean,
    onBeverageChange: (BeverageOption) -> Unit,
    onPresetClick: (ContainerPreset) -> Unit,
    onPresetLongPress: (ContainerPreset) -> Unit,
    onAddPreset: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .padding(horizontal = 16.dp)
            .animateContentSize()
            .graphicsLayer(clip = false),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BeverageSelectionSection(
            selectedBeverage = selectedBeverage,
            onBeverageChange = onBeverageChange,
            beverages = activeBeverages,
            useBeverageColors = useBeverageColors,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalUncontainedCarousel(
            state = carouselState,
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp),
            itemWidth = 150.dp,
            itemSpacing = 8.dp
        ) { index ->
            if (index < presets.size) {
                val preset = presets[index]
                CarouselWaterCard(
                    preset = preset,
                    userProfile = userProfile,
                    selectedBeverageKey = selectedBeverage.storageKey,
                    useBeverageColors = useBeverageColors,
                    onClick = { onPresetClick(preset) },
                    onLongPress = { onPresetLongPress(preset) },
                    modifier = Modifier
                        .height(150.dp)
                        .maskClip(SquircleShape())
                )
            } else {
                AddContainerCard(
                    selectedBeverageKey = selectedBeverage.storageKey,
                    useBeverageColors = useBeverageColors,
                    onClick = onAddPreset,
                    modifier = Modifier
                        .height(150.dp)
                        .maskClip(SquircleShape())
                )
            }
        }

        EffectiveHydrationInfoCard(
            selectedBeverage = selectedBeverage,
            beverages = activeBeverages,
            useBeverageColors = useBeverageColors,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HomeRecentEntriesSection(
    entries: List<WaterIntakeEntry>,
    userProfile: UserProfile,
    themePreferences: ThemePreferences,
    showEmptyState: Boolean,
    entryTonalElevation: Dp,
    onEdit: (WaterIntakeEntry) -> Unit,
    onDelete: (WaterIntakeEntry) -> Unit
) {
    if (entries.isEmpty()) {
        if (showEmptyState) RecentEntriesEmptyState()
        return
    }

    DailyEntriesSection(
        modifier = Modifier.fillMaxWidth(),
        entries = entries,
        userProfile = userProfile,
        themePreferences = themePreferences,
        tonalElevation = entryTonalElevation,
        onEdit = onEdit,
        onDelete = onDelete
    )
}

@Composable
private fun RecentEntriesEmptyState(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            text = stringResource(R.string.home_section_recent_entries),
            style = MaterialTheme.typography.titleLargeEmphasized
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WaterDrop,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = stringResource(R.string.home_recent_entries_empty_title),
                style = MaterialTheme.typography.titleMediumEmphasized,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.home_recent_entries_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HomeRefreshContainer(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scaleFraction = {
        if (isRefreshing) 1f
        else LinearOutSlowInEasing.transform(state.distanceFraction).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier.pullToRefresh(
            state = state,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh
        )
    ) {
        content()
        Box(
            modifier = Modifier.align(Alignment.TopCenter).graphicsLayer {
                scaleX = scaleFraction()
                scaleY = scaleFraction()
            }
        ) {
            PullToRefreshDefaults.LoadingIndicator(
                state = state,
                isRefreshing = isRefreshing
            )
        }
    }
}

/**
 * Top-edge treatment for the Home screen, chosen by the user's [EdgeEffect] setting:
 *  - [EdgeEffect.TRANSPARENT]: nothing (content runs edge-to-edge under the status bar).
 *  - [EdgeEffect.SCRIM]: a plain surface→transparent gradient fade.
 *  - [EdgeEffect.BLURRED]: a variable-radius backdrop blur of the captured content.
 *
 * The band is fixed height (status bar + app bar area) and sits above the content but below the app bar title.
 */
@Composable
private fun TopEdgeEffect(
    style: EdgeEffect,
    backdropState: BackdropBlurState,
    modifier: Modifier = Modifier
) {
    val bandHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 40.dp

    when (style) {
        EdgeEffect.TRANSPARENT -> Unit
        EdgeEffect.SCRIM -> {
            val scrimColor = MaterialTheme.colorScheme.surface
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(bandHeight)
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(scrimColor, Color.Transparent)
                            )
                        )
                    }
            )
        }
        EdgeEffect.BLURRED -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(bandHeight)
                        .backdropBlur(
                            state = backdropState,
                            style = BackdropBlurStyle(
                                blurRadius = 10.dp,
                                progressive = BackdropProgressive(
                                    startFraction = 0f,
                                    endFraction = 1f
                                ),
                                tint = MaterialTheme.colorScheme.surface.copy(0.3f)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun CarouselWaterCard(
    modifier: Modifier = Modifier,
    preset: ContainerPreset,
    userProfile: UserProfile,
    selectedBeverageKey: String = BeverageType.WATER.name,
    useBeverageColors: Boolean = false,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val context = LocalContext.current
    val beverageColors = rememberBeverageColorRoles(
        beverageKey = selectedBeverageKey,
        useBeverageColors = useBeverageColors
    )
    val containerColor by animateColorAsState(
        targetValue = beverageColors.color,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "carousel_card_container_color"
    )
    val contentColor by animateColorAsState(
        targetValue = beverageColors.onColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "carousel_card_content_color"
    )

    Box(
        modifier = modifier
            .clip(SquircleShape())
            .background(containerColor)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
            ),
        contentAlignment = Alignment.Center,
) {
        val presetLabel = if (preset.labelResId != 0) {
            stringResource(preset.labelResId)
        } else {
            preset.name
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, alignment = Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
        ) {
            when {
                preset.iconRes != null -> {
                    Icon(
                        painter = painterResource(preset.iconRes),
                        contentDescription = presetLabel,
                        tint = contentColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = presetLabel,
                        tint = contentColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = presetLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    maxLines = 2
                )

                Text(
                    text = preset.getFormattedVolume(context, userProfile.volumeUnit),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
fun AddContainerCard(
    modifier: Modifier = Modifier,
    selectedBeverageKey: String = BeverageType.WATER.name,
    useBeverageColors: Boolean = false,
    onClick: () -> Unit
) {
    val beverageColors = rememberBeverageColorRoles(
        beverageKey = selectedBeverageKey,
        useBeverageColors = useBeverageColors
    )
    val containerColor by animateColorAsState(
        targetValue = beverageColors.containerColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "carousel_card_container_color"
    )
    val contentColor by animateColorAsState(
        targetValue = beverageColors.onContainerColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "carousel_card_content_color"
    )

    Box(
        modifier = modifier
            .clip(SquircleShape())
            .background(containerColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, alignment = Alignment.CenterVertically),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.add_filled),
                contentDescription = stringResource(R.string.cd_add_container),
                tint = contentColor,
                modifier = Modifier.size(32.dp)
            )

            Text(
                text = stringResource(R.string.home_add_container_label),
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BeverageSelectionSection(
    modifier: Modifier = Modifier,
    selectedBeverage: BeverageOption,
    onBeverageChange: (BeverageOption) -> Unit,
    beverages: List<BeverageOption> = BeverageType.getAllSorted().map { it.toOption() },
    useBeverageColors: Boolean = false,
) {
    val haptics = LocalHapticFeedback.current

    val safeSelected = if (selectedBeverage in beverages) selectedBeverage else beverages.first()
    LaunchedEffect(beverages) {
        if (selectedBeverage !in beverages) onBeverageChange(beverages.firstOrNull { it.isWater } ?: beverages.first())
    }

    // Horizontally scrollable connected toggle-button group
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        beverages.forEach { beverage ->
            val isSelected = safeSelected == beverage

            val labelText = if (beverage.hasLabelRes) {
                stringResource(beverage.labelResId)
            } else {
                beverage.displayName
            }

            val beverageColors = rememberBeverageColorRoles(
                beverageKey = beverage.storageKey,
                useBeverageColors = useBeverageColors
            )
            val checkedContainerColor by animateColorAsState(
                targetValue = beverageColors.color,
                animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                label = "beverage_toggle_container_color"
            )
            val checkedContentColor by animateColorAsState(
                targetValue = beverageColors.onColor,
                animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                label = "beverage_toggle_content_color"
            )

            ToggleButton(
                modifier = Modifier
                    .semantics { role = Role.RadioButton },
                checked = isSelected,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onBeverageChange(beverage)
                },
                colors = ToggleButtonDefaults.colors(
                    checkedContainerColor = checkedContainerColor,
                    checkedContentColor = checkedContentColor,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Crossfade(
                        targetState = isSelected,
                        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                        label = "containerSelectionToggleIcon"
                    ) { selected ->
                        Icon(
                            painter = painterResource(
                                if (selected) beverage.iconResFilled else beverage.iconRes
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = labelText,
                        style = if (isSelected) {
                            MaterialTheme.typography.labelMediumEmphasized
                        } else {
                            MaterialTheme.typography.labelMedium
                        }
                    )
                }
            }
        }
    }
}

/**
 * Displays the effective hydration percentage for the selected non-water beverage.
 * Intended to appear below the preset carousel.
 */
@Composable
private fun EffectiveHydrationInfoCard(
    modifier: Modifier = Modifier,
    selectedBeverage: BeverageOption,
    beverages: List<BeverageOption> = BeverageType.getAllSorted().map { it.toOption() },
    useBeverageColors: Boolean = false,
) {
    val safeSelected = if (selectedBeverage in beverages) selectedBeverage else beverages.first()

    AnimatedVisibility(
        modifier = modifier,
        visible = !safeSelected.isWater,
        enter = scaleIn(
            animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
            initialScale = 0.3f,
            transformOrigin = TransformOrigin(0.5f, 0f)
        ) + fadeIn(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()),
        exit = scaleOut(
            animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
            targetScale = 0.3f,
            transformOrigin = TransformOrigin(0.5f, 0f)
        ) + fadeOut(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec())
    ) {
        EffectiveHydrationCardContent(
            safeSelected = safeSelected,
            useBeverageColors = useBeverageColors
        )
    }
}

/**
 * The actual content of the effective-hydration info card.
 */
@Composable
private fun EffectiveHydrationCardContent(
    modifier: Modifier = Modifier,
    safeSelected: BeverageOption,
    useBeverageColors: Boolean = false,
) {
    val beverageColors = rememberBeverageColorRoles(
        beverageKey = safeSelected.storageKey,
        useBeverageColors = useBeverageColors
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = modifier
                .widthIn(max = 280.dp),
            shape = PillShape,
            color = beverageColors.containerColor,
            contentColor = beverageColors.onContainerColor
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.info_filled),
                    contentDescription = null,
                    tint = beverageColors.onContainerColor,
                    modifier = Modifier.size(18.dp)
                )

                AnimatedNumber(
                    targetValue = (safeSelected.hydrationMultiplier * 100),
                    formatValue = { value ->
                        stringResource(R.string.home_label_effective_hydration, "${value.toInt()}%")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    animateEntry = false,
                    hapticsEnabled = false,
                    entryDelayMillis = EntryAnimationDefaults.DELAY_MS
                )
            }
        }
    }
}

@Composable
private fun AnimatedStatItem(
    label: String,
    targetValue: Double,
    hapticsEnabled: Boolean = false,
    formatValue: @Composable (Float) -> String,
    entryDelayMillis: Int = 0
) {
    ChartStatItem(label = label) {
        AnimatedNumber(
            targetValue = targetValue,
            formatValue = formatValue,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.primary,
            hapticsEnabled = hapticsEnabled,
            animateEntry = false,
            entryDelayMillis = entryDelayMillis
        )
    }
}

@Composable
private fun ChartStatItem(
    label: String,
    value: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        value()
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun getMotivationalMessage(progress: Float, userProfile: UserProfile, isGoalAchieved: Boolean): String {
    return when {
        isGoalAchieved -> stringResource(R.string.home_motivation_goal_achieved)
        progress >= 0.75f -> stringResource(R.string.home_motivation_almost_there)
        progress >= 0.5f -> stringResource(R.string.home_motivation_halfway)
        progress >= 0.25f -> stringResource(R.string.home_motivation_good_start)
        else -> stringResource(userProfile.activityLevel.hydrationTipResId)
    }
}
//region Preview

/** Static user profile used by the HomeScreen preview. */
private val previewUserProfile = UserProfile(
    name = "Preview User",
    gender = Gender.MALE,
    ageGroup = AgeGroup.ADULT_31_50,
    activityLevel = ActivityLevel.MODERATE,
    wakeUpTime = "07:00",
    sleepTime = "23:00",
    dailyWaterGoal = 2700.0,
    reminderInterval = 60,
    volumeUnit = VolumeUnit.MILLILITRES,
    healthConnectSyncEnabled = false
)

/** Fixed sample entries shown in the preview. */
private val previewEntries: List<WaterIntakeEntry>
    get() {
        val now = System.currentTimeMillis()
        val date = UserDayCalculator.getCurrentUserDayString(
            dayEndTime = "23:00",
            dayEndMode = DayEndMode.MIDNIGHT
        )
        return listOf(
            WaterIntakeEntry(
                id = 1,
                amount = 300.0,
                timestamp = now - 3_600_000 * 4,
                date = date,
                containerType = "Medium Glass",
                containerVolume = 200.0,
                beverageType = BeverageType.WATER.name,
                iconType = "DRAWABLE",
                iconName = "water_medium"
            ),
            WaterIntakeEntry(
                id = 2,
                amount = 500.0,
                timestamp = now - 3_600_000 * 2,
                date = date,
                containerType = "Water Bottle",
                containerVolume = 500.0,
                beverageType = BeverageType.WATER.name,
                iconType = "DRAWABLE",
                iconName = "water_bottle"
            ),
            WaterIntakeEntry(
                id = 3,
                amount = 550.0,
                timestamp = now - 3_600_000,
                date = date,
                containerType = "Coffee Cup",
                containerVolume = 100.0,
                beverageType = BeverageType.COFFEE.name,
                beverageMultiplier = BeverageType.COFFEE.hydrationMultiplier,
                iconType = "DRAWABLE",
                iconName = "local_cafe"
            )
        )
    }

/** Preview-time DAO that returns static water intake data. */
private class PreviewWaterIntakeDao : WaterIntakeDao {
    override fun getEntriesForDate(date: String): Flow<List<WaterIntakeEntry>> = flowOf(previewEntries)
    override suspend fun getEntriesForDateSync(date: String): List<WaterIntakeEntry> = previewEntries
    override suspend fun getAllEntriesForDateSync(date: String): List<WaterIntakeEntry> = previewEntries
    override fun getEntriesForDateRange(startDate: String, endDate: String): Flow<List<WaterIntakeEntry>> =
        flowOf(previewEntries)
    override suspend fun getAllEntriesForDateRangeSync(startDate: String, endDate: String): List<WaterIntakeEntry> =
        previewEntries
    override suspend fun getAllEntriesForExportSync(): List<WaterIntakeEntry> = previewEntries
    override suspend fun getAllEntriesSync(): List<WaterIntakeEntry> = previewEntries
    override suspend fun getAllEntriesInTimeRange(startTimestamp: Long, endTimestamp: Long): List<WaterIntakeEntry> =
        previewEntries.filter { it.timestamp in startTimestamp..endTimestamp }
    override suspend fun hasHealthConnectRecordId(recordId: String): Boolean =
        previewEntries.any { it.healthConnectRecordId == recordId }
    override suspend fun deleteEntriesBefore(timestampMillis: Long) {}
    override suspend fun countEntriesBefore(timestampMillis: Long): Int = previewEntries.size
    override fun getTotalIntakeForDate(date: String): Flow<Double> = flowOf(1350.0)
    override suspend fun getEntryCountForDate(date: String): Int = previewEntries.size
    override suspend fun getEntryCount(): Int = previewEntries.size
    override fun getAllEntries(): Flow<List<WaterIntakeEntry>> = flowOf(previewEntries)
    override fun getTrackedDaysCount(): Flow<Int> = flowOf(previewEntries.distinctBy { it.date }.size)
    override suspend fun updateEntry(entry: WaterIntakeEntry) {}
    override suspend fun updateEntries(entries: List<WaterIntakeEntry>) {}
    override suspend fun deleteEntry(entry: WaterIntakeEntry) {}
    override suspend fun deleteEntryById(entryId: Long) {}
    override suspend fun deleteAllEntries() {}
    override suspend fun hideEntry(entryId: Long) {}
    override suspend fun unhideEntry(entryId: Long) {}
    override fun getHiddenEntries(): Flow<List<WaterIntakeEntry>> = flowOf(emptyList())
    override suspend fun getDailyTotals(startDate: String, endDate: String): List<DailyTotal> = emptyList()
    override suspend fun getMostUsedContainer(): MostUsedContainer? = null
    override suspend fun getMostUsedContainers(limit: Int): List<MostUsedContainer> = emptyList()
    override suspend fun getMostUsedQuickAddCombos(limit: Int): List<MostUsedQuickAddCombo> = emptyList()
    override suspend fun getMostRecentEntry(): WaterIntakeEntry? = null
    override suspend fun insertEntry(entry: WaterIntakeEntry): Long = 1L
    override suspend fun insertEntries(entries: List<WaterIntakeEntry>) {}
}

/** Preview-time DAO that returns empty summaries. */
private class PreviewDailySummaryDao : DailySummaryDao {
    override suspend fun insertSummary(summary: DailySummary) {}
    override suspend fun insertSummaries(summaries: List<DailySummary>) {}
    override fun getSummaryForDate(date: String): Flow<DailySummary?> = flowOf(null)
    override fun getSummariesForRange(startDate: String, endDate: String): Flow<List<DailySummary>> =
        flowOf(emptyList())
    override fun getLast30DaysSummaries(): Flow<List<DailySummary>> = flowOf(emptyList())
    override fun getAllSummaries(): Flow<List<DailySummary>> = flowOf(emptyList())
    override suspend fun updateSummary(summary: DailySummary) {}
    override suspend fun deleteSummaryForDate(date: String) {}
    override suspend fun deleteAllSummaries() {}
}

/** Preview-time DAO that seeds the default container presets. */
private class PreviewContainerPresetDao : ContainerPresetDao {
    private val defaultEntities = ContainerPresetRepository.getDefaultPresetEntities()

    override fun getAllPresets(): Flow<List<ContainerPresetEntity>> = flowOf(defaultEntities)
    override suspend fun getAllPresetsSync(): List<ContainerPresetEntity> = defaultEntities
    override suspend fun getPresetById(id: Long): ContainerPresetEntity? = defaultEntities.find { it.id == id }
    override suspend fun insertPreset(preset: ContainerPresetEntity): Long = 1L
    override suspend fun insertPresets(presets: List<ContainerPresetEntity>) {}
    override suspend fun updatePreset(preset: ContainerPresetEntity) {}
    override suspend fun deletePresetById(id: Long) {}
    override suspend fun deleteAllPresets() {}
    override suspend fun getPresetCount(): Int = defaultEntities.size
    override suspend fun getMaxDisplayOrder(): Int = defaultEntities.size
    override suspend fun updateDisplayOrder(id: Long, displayOrder: Int) {}
    override suspend fun reorderPresets(orderedIds: List<Long>) {}
}

@Composable
private fun SuspendedReminderIndicator(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = MaterialTheme.extendedColorScheme.warningContainer,
        contentColor = MaterialTheme.extendedColorScheme.onWarningContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.notifications_paused_filled),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.home_reminders_paused_hint),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Preview(showBackground = true, name = "Suspended Reminder Indicator")
@Composable
private fun SuspendedReminderIndicatorPreview() {
    HydroTrackerTheme {
        Surface(
            modifier = Modifier.padding(12.dp)
        ) {
            SuspendedReminderIndicator()
        }
    }
}

@PreviewScreenSizes
@Preview(showBackground = true, name = "Home Screen")
@Composable
private fun HomeScreenPreview() {
    val context = LocalContext.current
    val waterRepository = WaterIntakeRepository(
        waterIntakeDao = PreviewWaterIntakeDao(),
        dailySummaryDao = PreviewDailySummaryDao(),
        userRepository = UserRepository(context),
        context = context
    )
    val containerRepository = ContainerPresetRepository(PreviewContainerPresetDao())

    HydroTrackerTheme {
        HomeScreen(
            userProfile = previewUserProfile,
            themePreferences = ThemePreferences(),
            waterIntakeRepository = waterRepository,
            containerPresetRepository = containerRepository,
            paddingValues = PaddingValues(0.dp)
        )
    }
}

//endregion
