package com.cemcakmak.hydrotracker.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.util.Log
import com.cemcakmak.hydrotracker.MainActivity

/**
 * Selects the regular launcher icon that matches the device's current night mode.
 *
 * The real activity always remains enabled. Only the two launcher aliases are switched, so
 * existing explicit intents to [MainActivity] continue to work in either theme.
 */
object LauncherIconManager {
    internal const val LIGHT_ALIAS = "LauncherLight"
    internal const val DARK_ALIAS = "LauncherDark"

    private const val TAG = "LauncherIconManager"

    /** Applies the icon for the current system theme, independently of the in-app theme setting. */
    fun syncWithSystemTheme(context: Context) {
        val applicationContext = context.applicationContext
        val uiMode = applicationContext.resources.configuration.uiMode
        sync(applicationContext, useDarkIcon = usesDarkIcon(uiMode))
    }

    /** Returns whether [uiMode] explicitly represents night mode. Undefined modes use the light icon. */
    internal fun usesDarkIcon(uiMode: Int): Boolean =
        uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    /** Ensures that exactly the requested launcher alias is enabled. */
    internal fun sync(context: Context, useDarkIcon: Boolean) {
        val packageManager = context.packageManager
        val target = launcherComponent(context, if (useDarkIcon) DARK_ALIAS else LIGHT_ALIAS)
        val other = launcherComponent(context, if (useDarkIcon) LIGHT_ALIAS else DARK_ALIAS)
        val targetEnabledByDefault = !useDarkIcon

        val targetEnabled = isEffectivelyEnabled(packageManager, target, targetEnabledByDefault)
        val otherEnabled = isEffectivelyEnabled(packageManager, other, !targetEnabledByDefault)

        if (targetEnabled && !otherEnabled) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.setComponentEnabledSettings(
                    listOf(
                        PackageManager.ComponentEnabledSetting(
                            target,
                            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                            PackageManager.DONT_KILL_APP,
                        ),
                        PackageManager.ComponentEnabledSetting(
                            other,
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP,
                        ),
                    )
                )
            } else {
                syncBeforeApi33(packageManager, target, other, targetEnabled, otherEnabled)
            }
            Log.i(TAG, if (useDarkIcon) "🌙 Dark launcher icon enabled" else "☀️ Light launcher icon enabled")
        } catch (error: RuntimeException) {
            Log.e(TAG, "❌ Unable to switch launcher icon", error)
        }
    }

    /** Enables the target before disabling the other alias so a launcher entry always remains available. */
    private fun syncBeforeApi33(
        packageManager: PackageManager,
        target: ComponentName,
        other: ComponentName,
        targetEnabled: Boolean,
        otherEnabled: Boolean,
    ) {
        val previousTargetState = packageManager.getComponentEnabledSetting(target)
        var targetStateChanged = false
        try {
            if (!targetEnabled) {
                packageManager.setComponentEnabledSetting(
                    target,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
                targetStateChanged = true
            }
            if (otherEnabled) {
                packageManager.setComponentEnabledSetting(
                    other,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        } catch (error: RuntimeException) {
            // A failed disable can otherwise leave two launcher entries. Restore the target's
            // original explicit/default state; the next sync will retry the complete operation.
            if (targetStateChanged) {
                runCatching {
                    packageManager.setComponentEnabledSetting(
                        target,
                        previousTargetState,
                        PackageManager.DONT_KILL_APP,
                    )
                }.onFailure { rollbackError ->
                    Log.e(TAG, "❌ Unable to roll back launcher icon change", rollbackError)
                }
            }
            throw error
        }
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
