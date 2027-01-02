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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33], application = Application::class)
class LauncherIconManagerTest {
    private lateinit var context: Context
    private lateinit var lightAlias: ComponentName
    private lateinit var darkAlias: ComponentName

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        lightAlias = alias(LauncherIconManager.LIGHT_ALIAS)
        darkAlias = alias(LauncherIconManager.DARK_ALIAS)
        resetAliases()
    }

    @After
    fun tearDown() {
        resetAliases()
    }

    @Test
    fun `only explicit night mode selects the dark icon`() {
        assertEquals(false, LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_NIGHT_UNDEFINED))
        assertEquals(false, LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_NIGHT_NO))
        assertEquals(true, LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_NIGHT_YES))
        assertEquals(
            true,
            LauncherIconManager.usesDarkIcon(Configuration.UI_MODE_TYPE_NORMAL or Configuration.UI_MODE_NIGHT_YES),
        )
    }

    @Test
    fun `light theme leaves the manifest defaults untouched`() {
        LauncherIconManager.sync(context, useDarkIcon = false)

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, state(lightAlias))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, state(darkAlias))
    }

    @Test
    fun `dark theme enables only the dark alias and preserves MainActivity`() {
        LauncherIconManager.sync(context, useDarkIcon = true)

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(lightAlias))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(darkAlias))
        val mainActivity = ComponentName(context, MainActivity::class.java)
        assertNotEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(mainActivity))
    }

    @Test
    fun `switching back to light reverses the alias states`() {
        LauncherIconManager.sync(context, useDarkIcon = true)
        LauncherIconManager.sync(context, useDarkIcon = false)

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(lightAlias))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(darkAlias))
    }

    @Test
    fun `repeated synchronisation is idempotent`() {
        LauncherIconManager.sync(context, useDarkIcon = true)
        val lightState = state(lightAlias)
        val darkState = state(darkAlias)

        LauncherIconManager.sync(context, useDarkIcon = true)

        assertEquals(lightState, state(lightAlias))
        assertEquals(darkState, state(darkAlias))
    }

    @Test
    fun `sync repairs two enabled launcher entries`() {
        setState(lightAlias, PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
        setState(darkAlias, PackageManager.COMPONENT_ENABLED_STATE_ENABLED)

        LauncherIconManager.sync(context, useDarkIcon = true)

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(lightAlias))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(darkAlias))
    }

    @Test
    fun `sync repairs two disabled launcher entries`() {
        setState(lightAlias, PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
        setState(darkAlias, PackageManager.COMPONENT_ENABLED_STATE_DISABLED)

        LauncherIconManager.sync(context, useDarkIcon = false)

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(lightAlias))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(darkAlias))
    }

    @Test
    @Config(sdk = [32], application = Application::class)
    fun `legacy component API also selects exactly one alias`() {
        LauncherIconManager.sync(context, useDarkIcon = true)
        LauncherIconManager.sync(context, useDarkIcon = false)

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state(lightAlias))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(darkAlias))
    }

    @Test
    fun `dark adaptive icons retain foreground and monochrome layers`() {
        listOf(R.mipmap.ic_launcher_dark, R.mipmap.ic_launcher_round_dark).forEach { resource ->
            val icon = ResourcesCompat.getDrawable(context.resources, resource, null) as AdaptiveIconDrawable

            assertEquals(Color.rgb(0x12, 0x12, 0x12), (icon.background as ColorDrawable).color)
            assertNotNull(icon.foreground)
            assertNotNull(icon.monochrome)
        }
    }

    @Test
    fun `launcher aliases target MainActivity with their expected icons`() {
        val darkInfo = context.packageManager.getActivityInfo(
            darkAlias,
            PackageManager.MATCH_DISABLED_COMPONENTS,
        )
        val lightInfo = context.packageManager.getActivityInfo(lightAlias, 0)

        assertEquals(MainActivity::class.java.name, darkInfo.targetActivity)
        assertEquals(MainActivity::class.java.name, lightInfo.targetActivity)
        assertEquals(R.mipmap.ic_launcher_dark, darkInfo.icon)
        assertEquals(R.mipmap.ic_launcher, lightInfo.icon)
        assertEquals(R.string.app_name, darkInfo.labelRes)
        assertEquals(R.string.app_name, lightInfo.labelRes)
    }

    private fun alias(name: String) = ComponentName(
        context,
        "${MainActivity::class.java.name.substringBeforeLast('.')}.$name",
    )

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
        setState(lightAlias, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        setState(darkAlias, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
    }
}
