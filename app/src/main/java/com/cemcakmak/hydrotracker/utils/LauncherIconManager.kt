package com.cemcakmak.hydrotracker.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.util.Log
import com.cemcakmak.hydrotracker.MainActivity
import kotlin.math.floor

/** Selects the regular launcher icon for the system theme, colour preference and hydration bucket. */
object LauncherIconManager {
    internal const val LIGHT_ALIAS = "LauncherLight"
    internal const val DARK_ALIAS = "LauncherDark"
    internal const val FIXED_LIGHT_ALIAS = "LauncherFixedLight"
    internal const val FIXED_DARK_ALIAS = "LauncherFixedDark"
    internal const val PROGRESS_LEVELS = 10

    private const val TAG = "LauncherIconManager"

    private data class Alias(val name: String, val enabledByDefault: Boolean = false)

    private data class AliasState(
        val alias: Alias,
        val component: ComponentName,
        val enabled: Boolean,
    )

    // LauncherLight is the sole manifest-enabled entry. Its resources use a fixed-blue fallback
    // below Android 12, so default-on dynamic colour remains safe on every supported API level.
    private val aliases = buildList {
        add(Alias(LIGHT_ALIAS, enabledByDefault = true))
        add(Alias(DARK_ALIAS))
        add(Alias(FIXED_LIGHT_ALIAS))
        add(Alias(FIXED_DARK_ALIAS))
        for (level in 0 until 100 step PROGRESS_LEVELS) {
            add(Alias(progressAliasName(LIGHT_ALIAS, level)))
            add(Alias(progressAliasName(DARK_ALIAS, level)))
            add(Alias(progressAliasName(FIXED_LIGHT_ALIAS, level)))
            add(Alias(progressAliasName(FIXED_DARK_ALIAS, level)))
        }
    }

    /** Applies the current system theme and independent launcher preferences. */
    fun syncWithSystemTheme(
        context: Context,
        useDynamicColor: Boolean,
        showProgress: Boolean,
        progressBucket: Int,
    ) {
        val applicationContext = context.applicationContext
        val uiMode = applicationContext.resources.configuration.uiMode
        sync(
            context = applicationContext,
            useDarkIcon = usesDarkIcon(uiMode),
            useDynamicColor = useDynamicColor,
            showProgress = showProgress,
            progressBucket = progressBucket,
        )
    }

    /** Returns whether [uiMode] explicitly represents night mode. Undefined modes use the light icon. */
    internal fun usesDarkIcon(uiMode: Int): Boolean =
        uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    /** Rounds progress down to ten-per cent buckets and reserves the full icon for goal completion. */
    internal fun progressBucket(progress: Float, isGoalAchieved: Boolean): Int {
        if (isGoalAchieved) return 100
        if (!progress.isFinite() || progress <= 0f) return 0
        return (floor(progress.toDouble() * PROGRESS_LEVELS).toInt() * PROGRESS_LEVELS)
            .coerceIn(0, 90)
    }

    /** Resolves the stable alias identifier for a particular icon state. */
    internal fun targetAliasName(
        useDarkIcon: Boolean,
        useDynamicColor: Boolean,
        showProgress: Boolean,
        progressBucket: Int,
    ): String {
        val base = when {
            useDynamicColor && useDarkIcon -> DARK_ALIAS
            useDynamicColor -> LIGHT_ALIAS
            useDarkIcon -> FIXED_DARK_ALIAS
            else -> FIXED_LIGHT_ALIAS
        }
        val bucket = (progressBucket.coerceIn(0, 100) / PROGRESS_LEVELS) * PROGRESS_LEVELS
        if (!showProgress || bucket == 100) return base
        return progressAliasName(base, bucket)
    }

    /** Ensures that exactly the requested launcher alias is enabled. */
    internal fun sync(
        context: Context,
        useDarkIcon: Boolean,
        useDynamicColor: Boolean,
        showProgress: Boolean,
        progressBucket: Int,
    ) {
        val packageManager = context.packageManager
        val targetName = targetAliasName(
            useDarkIcon = useDarkIcon,
            useDynamicColor = useDynamicColor,
            showProgress = showProgress,
            progressBucket = progressBucket,
        )
        val states = aliases.map { alias ->
            val component = launcherComponent(context, alias.name)
            AliasState(
                alias = alias,
                component = component,
                enabled = isEffectivelyEnabled(
                    packageManager,
                    component,
                    alias.enabledByDefault,
                ),
            )
        }
        val target = states.first { it.alias.name == targetName }
        val others = states.filterNot { it.alias.name == targetName }

        if (target.enabled && others.none { it.enabled }) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.setComponentEnabledSettings(
                    states.map { state ->
                        PackageManager.ComponentEnabledSetting(
                            state.component,
                            if (state.alias.name == targetName) {
                                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                            } else {
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                            },
                            PackageManager.DONT_KILL_APP,
                        )
                    }
                )
            } else {
                syncBeforeApi33(packageManager, target, others)
            }
            val theme = if (useDarkIcon) "dark" else "light"
            val colour = if (useDynamicColor) "dynamic" else "fixed"
            val progress = if (showProgress && progressBucket < 100) " $progressBucket%" else ""
            Log.i(TAG, "🎨 ${colour.replaceFirstChar(Char::titlecase)} $theme$progress launcher icon enabled")
        } catch (error: RuntimeException) {
            Log.e(TAG, "❌ Unable to switch launcher icon", error)
        }
    }

    private fun progressAliasName(base: String, level: Int): String =
        "${base}Progress${level.toString().padStart(2, '0')}"

    /** Enables the target before disabling other aliases so a launcher entry always remains available. */
    private fun syncBeforeApi33(
        packageManager: PackageManager,
        target: AliasState,
        others: List<AliasState>,
    ) {
        if (!target.enabled) {
            packageManager.setComponentEnabledSetting(
                target.component,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
        others.filter { it.enabled }.forEach { state ->
            packageManager.setComponentEnabledSetting(
                state.component,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
        // If disabling an old alias throws, the target deliberately remains enabled. Rolling it
        // back could leave no launcher entry when another old alias was already disabled. A later
        // sync will repair any duplicate entries without making the app inaccessible.
    }

    private fun isEffectivelyEnabled(
        packageManager: PackageManager,
        component: ComponentName,
        enabledByDefault: Boolean,
    ): Boolean = when (packageManager.getComponentEnabledSetting(component)) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> false
        else -> enabledByDefault
    }

    private fun launcherComponent(context: Context, alias: String): ComponentName {
        // The package is the effective application ID (including a debug suffix), while manifest
        // component names are expanded against the namespace used by MainActivity.
        val namespace = MainActivity::class.java.name.substringBeforeLast('.')
        return ComponentName(context, "$namespace.$alias")
    }
}
