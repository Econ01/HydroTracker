package com.cemcakmak.hydrotracker.utils

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.MainActivity
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.utils.LauncherIconManager.DARK_ALIAS
import com.cemcakmak.hydrotracker.utils.LauncherIconManager.FIXED_DARK_ALIAS
import com.cemcakmak.hydrotracker.utils.LauncherIconManager.FIXED_LIGHT_ALIAS
import com.cemcakmak.hydrotracker.utils.LauncherIconManager.LIGHT_ALIAS
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], application = Application::class)
class LauncherIconManagerTest {
    private val aliasNames = listOf(LIGHT_ALIAS, DARK_ALIAS, FIXED_LIGHT_ALIAS, FIXED_DARK_ALIAS)
    private lateinit var context: Context
    private lateinit var aliases: Map<String, ComponentName>

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        aliases = aliasNames.associateWith(::component)
        resetAliases()
    }

    @After
    fun tearDown() {
        resetAliases()
    }

    @Test
    fun `only explicit night mode selects the dark icon`() {
        assertFalse(LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_NIGHT_UNDEFINED))
        assertFalse(LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_NIGHT_NO))
        assertTrue(LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_NIGHT_YES))
        assertTrue(
            LauncherIconManager.usesDarkIcon(
                Configuration.UI_MODE_TYPE_NORMAL or Configuration.UI_MODE_NIGHT_YES
            )
        )
    }

    @Test
    fun `default dynamic light theme leaves manifest defaults untouched`() {
        LauncherIconManager.sync(context, useDarkIcon = false, useDynamicColor = true)

        aliases.values.forEach { component ->
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, state(component))
        }
    }

    @Test
    fun `dynamic dark theme preserves MainActivity`() {
        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)

        assertOnlyEnabled(DARK_ALIAS)
        val mainActivity = ComponentName(context, MainActivity::class.java)
        assertNotEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(mainActivity))
    }

    @Test
    fun `fixed light theme selects only its opt-out alias`() {
        LauncherIconManager.sync(context, useDarkIcon = false, useDynamicColor = false)

        assertOnlyEnabled(FIXED_LIGHT_ALIAS)
    }

    @Test
    fun `fixed dark theme selects only its opt-out alias`() {
        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = false)

        assertOnlyEnabled(FIXED_DARK_ALIAS)
    }

    @Test
    fun `colour toggle does not change the selected background theme`() {
        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)
        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = false)
        assertOnlyEnabled(FIXED_DARK_ALIAS)

        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)
        assertOnlyEnabled(DARK_ALIAS)
    }

    @Test
    fun `repeated synchronisation is idempotent`() {
        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)
        val originalStates = aliases.mapValues { [_, component] -> state(component) }

        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)

        aliases.forEach { [name, component] ->
            assertEquals(originalStates.getValue(name), state(component))
        }
    }

    @Test
    fun `sync repairs four enabled launcher entries`() {
        aliases.values.forEach { setState(it, PackageManager.COMPONENT_ENABLED_STATE_ENABLED) }

        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)

        assertOnlyEnabled(DARK_ALIAS)
    }

    @Test
    fun `sync repairs four disabled launcher entries`() {
        aliases.values.forEach { setState(it, PackageManager.COMPONENT_ENABLED_STATE_DISABLED) }

        LauncherIconManager.sync(context, useDarkIcon = false, useDynamicColor = false)

        assertOnlyEnabled(FIXED_LIGHT_ALIAS)
    }

    @Test
    @Config(sdk = [32], application = Application::class)
    fun `legacy component API selects exactly one alias across all variants`() {
        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = false)
        assertOnlyEnabled(FIXED_DARK_ALIAS)

        LauncherIconManager.sync(context, useDarkIcon = false, useDynamicColor = true)
        assertOnlyEnabled(LIGHT_ALIAS)

        LauncherIconManager.sync(context, useDarkIcon = true, useDynamicColor = true)
        assertOnlyEnabled(DARK_ALIAS)

        LauncherIconManager.sync(context, useDarkIcon = false, useDynamicColor = false)
        assertOnlyEnabled(FIXED_LIGHT_ALIAS)
    }

    @Test
    fun `all adaptive icon variants retain foreground and monochrome layers`() {
        listOf(
            R.mipmap.ic_launcher_dynamic,
            R.mipmap.ic_launcher_round_dynamic,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round,
        ).forEach { resource ->
            assertAdaptiveIconLayers(resource, Color.WHITE)
        }
        listOf(
            R.mipmap.ic_launcher_dynamic_dark,
            R.mipmap.ic_launcher_round_dynamic_dark,
            R.mipmap.ic_launcher_dark,
            R.mipmap.ic_launcher_round_dark,
        ).forEach { resource ->
            assertAdaptiveIconLayers(resource, Color.rgb(0x12, 0x12, 0x12))
        }
    }

    @Test
    fun `Android 12 and 13 dynamic droplets use Compose accent equivalents`() {
        assertEquals(
            colour(android.R.color.system_accent1_600),
            colour(R.color.ic_launcher_droplet_dynamic_light),
        )
        assertEquals(
            colour(android.R.color.system_accent1_200),
            colour(R.color.ic_launcher_droplet_dynamic_dark),
        )
    }

    @Test
    @Config(sdk = [34], application = Application::class)
    fun `Android 14 dynamic droplets use exact system primary roles`() {
        assertEquals(
            colour(android.R.color.system_primary_light),
            colour(R.color.ic_launcher_droplet_dynamic_light),
        )
        assertEquals(
            colour(android.R.color.system_primary_dark),
            colour(R.color.ic_launcher_droplet_dynamic_dark),
        )
    }

    @Test
    @Config(sdk = [30], application = Application::class)
    fun `pre-Android 12 dynamic resources fall back to fixed blue`() {
        assertEquals(Color.rgb(0x00, 0x77, 0xBE), colour(R.color.ic_launcher_droplet_dynamic_light))
        assertEquals(Color.rgb(0x00, 0x77, 0xBE), colour(R.color.ic_launcher_droplet_dynamic_dark))
    }

    @Test
    fun `launcher aliases target MainActivity with their expected icons`() {
        val expectedIcons = mapOf(
            LIGHT_ALIAS to R.mipmap.ic_launcher_dynamic,
            DARK_ALIAS to R.mipmap.ic_launcher_dynamic_dark,
            FIXED_LIGHT_ALIAS to R.mipmap.ic_launcher,
            FIXED_DARK_ALIAS to R.mipmap.ic_launcher_dark,
        )

        aliases.forEach { [name, component] ->
            val info = context.packageManager.getActivityInfo(
                component,
                PackageManager.MATCH_DISABLED_COMPONENTS,
            )
            assertEquals(MainActivity::class.java.name, info.targetActivity)
            assertEquals(expectedIcons.getValue(name), info.icon)
            assertEquals(R.string.app_name, info.labelRes)
        }
    }

    private fun assertAdaptiveIconLayers(resource: Int, expectedBackground: Int) {
        val icon = ResourcesCompat.getDrawable(context.resources, resource, null) as AdaptiveIconDrawable

        assertEquals(expectedBackground, (icon.background as ColorDrawable).color)
        assertNotNull(icon.foreground)
        assertNotNull(icon.monochrome)
    }

    private fun assertOnlyEnabled(targetName: String) {
        aliases.forEach { [name, component] ->
            assertEquals("$name enabled state", name == targetName, isEnabled(component))
        }
    }

    private fun isEnabled(component: ComponentName): Boolean = when (state(component)) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
        else -> component == aliases.getValue(LIGHT_ALIAS)
    }

    private fun component(name: String) = ComponentName(
        context,
        "${MainActivity::class.java.name.substringBeforeLast('.')}.$name",
    )

    private fun colour(resource: Int): Int = ResourcesCompat.getColor(context.resources, resource, null)

    private fun state(component: ComponentName): Int =
        context.packageManager.getComponentEnabledSetting(component)

    private fun setState(component: ComponentName, state: Int) {
        context.packageManager.setComponentEnabledSetting(
            component,
            state,
            PackageManager.DONT_KILL_APP,
        )
    }

    private fun resetAliases() {
        aliases.values.forEach { setState(it, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) }
    }
}
