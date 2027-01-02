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
    private val baseAliases = listOf(LIGHT_ALIAS, DARK_ALIAS, FIXED_LIGHT_ALIAS, FIXED_DARK_ALIAS)
    private val levels = (0..90 step 10).toList()
    private val aliasNames = baseAliases + levels.flatMap { level ->
        baseAliases.map { base -> progressAlias(base, level) }
    }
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
    fun `progress rounds down and full requires goal completion`() {
        assertEquals(100, LauncherIconManager.progressBucket(1f, isGoalAchieved = true))
        assertEquals(100, LauncherIconManager.progressBucket(2.5f, isGoalAchieved = true))
        assertEquals(0, LauncherIconManager.progressBucket(0f, isGoalAchieved = false))
        assertEquals(0, LauncherIconManager.progressBucket(0.099f, isGoalAchieved = false))
        assertEquals(10, LauncherIconManager.progressBucket(0.1f, isGoalAchieved = false))
        assertEquals(10, LauncherIconManager.progressBucket(0.199f, isGoalAchieved = false))
        assertEquals(20, LauncherIconManager.progressBucket(0.2f, isGoalAchieved = false))
        assertEquals(90, LauncherIconManager.progressBucket(0.999f, isGoalAchieved = false))
        assertEquals(90, LauncherIconManager.progressBucket(1f, isGoalAchieved = false))
        assertEquals(0, LauncherIconManager.progressBucket(Float.NaN, isGoalAchieved = false))
        assertEquals(0, LauncherIconManager.progressBucket(Float.POSITIVE_INFINITY, isGoalAchieved = false))
    }

    @Test
    fun `all colour theme and progress combinations select the expected alias`() {
        for (useDark in listOf(false, true)) {
            for (useDynamic in listOf(false, true)) {
                val fullAlias = when {
                    useDynamic && useDark -> DARK_ALIAS
                    useDynamic -> LIGHT_ALIAS
                    useDark -> FIXED_DARK_ALIAS
                    else -> FIXED_LIGHT_ALIAS
                }
                assertEquals(
                    fullAlias,
                    LauncherIconManager.targetAliasName(
                        useDarkIcon = useDark,
                        useDynamicColor = useDynamic,
                        showProgress = false,
                        progressBucket = 50,
                    ),
                )
                assertEquals(
                    fullAlias,
                    LauncherIconManager.targetAliasName(
                        useDarkIcon = useDark,
                        useDynamicColor = useDynamic,
                        showProgress = true,
                        progressBucket = 100,
                    ),
                )
                levels.forEach { level ->
                    assertEquals(
                        progressAlias(fullAlias, level),
                        LauncherIconManager.targetAliasName(
                            useDarkIcon = useDark,
                            useDynamicColor = useDynamic,
                            showProgress = true,
                            progressBucket = level,
                        ),
                    )
                }
            }
        }
    }

    @Test
    fun `target selection normalises unexpected bucket values`() {
        val expectedEmptyIcon = progressAlias(LIGHT_ALIAS, 0)
        val expectedTenPercentIcon = progressAlias(LIGHT_ALIAS, 10)

        assertTargetAlias(
            expected = expectedEmptyIcon,
            actual = LauncherIconManager.targetAliasName(
                useDarkIcon = false,
                useDynamicColor = true,
                showProgress = true,
                progressBucket = -10,
            ),
        )
        assertTargetAlias(
            expected = expectedTenPercentIcon,
            actual = LauncherIconManager.targetAliasName(
                useDarkIcon = false,
                useDynamicColor = true,
                showProgress = true,
                progressBucket = 19,
            ),
        )
        assertTargetAlias(
            expected = LIGHT_ALIAS,
            actual = LauncherIconManager.targetAliasName(
                useDarkIcon = false,
                useDynamicColor = true,
                showProgress = true,
                progressBucket = 110,
            ),
        )
    }

    @Test
    fun `default dynamic light theme leaves manifest defaults untouched`() {
        sync()

        aliases.values.forEach { component ->
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, state(component))
        }
    }

    @Test
    fun `dynamic dark theme preserves MainActivity`() {
        sync(useDark = true)

        assertOnlyEnabled(DARK_ALIAS)
        val mainActivity = ComponentName(context, MainActivity::class.java)
        assertNotEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state(mainActivity))
    }

    @Test
    fun `fixed light and dark themes select only their opt-out aliases`() {
        sync(useDark = false, useDynamic = false)
        assertOnlyEnabled(FIXED_LIGHT_ALIAS)

        sync(useDark = true, useDynamic = false)
        assertOnlyEnabled(FIXED_DARK_ALIAS)
    }

    @Test
    fun `colour toggle does not change the selected background theme`() {
        sync(useDark = true, useDynamic = true)
        sync(useDark = true, useDynamic = false)
        assertOnlyEnabled(FIXED_DARK_ALIAS)

        sync(useDark = true, useDynamic = true)
        assertOnlyEnabled(DARK_ALIAS)
    }

    @Test
    fun `partial progress switches aliases and full progress reuses the established icon`() {
        sync(useDark = false, useDynamic = true, showProgress = true, bucket = 0)
        assertOnlyEnabled(progressAlias(LIGHT_ALIAS, 0))

        sync(useDark = false, useDynamic = true, showProgress = true, bucket = 50)
        assertOnlyEnabled(progressAlias(LIGHT_ALIAS, 50))

        sync(useDark = false, useDynamic = true, showProgress = true, bucket = 100)
        assertOnlyEnabled(LIGHT_ALIAS)
    }

    @Test
    fun `repeated synchronisation is idempotent`() {
        sync(useDark = true, useDynamic = true, showProgress = true, bucket = 50)
        val originalStates = aliases.mapValues { [_, component] -> state(component) }

        sync(useDark = true, useDynamic = true, showProgress = true, bucket = 50)

        aliases.forEach { [name, component] ->
            assertEquals(originalStates.getValue(name), state(component))
        }
    }

    @Test
    fun `sync repairs all launcher entries enabled simultaneously`() {
        aliases.values.forEach { setState(it, PackageManager.COMPONENT_ENABLED_STATE_ENABLED) }

        sync(useDark = true, useDynamic = true, showProgress = true, bucket = 50)

        assertOnlyEnabled(progressAlias(DARK_ALIAS, 50))
    }

    @Test
    fun `sync repairs all launcher entries disabled simultaneously`() {
        aliases.values.forEach { setState(it, PackageManager.COMPONENT_ENABLED_STATE_DISABLED) }

        sync(useDark = false, useDynamic = false)

        assertOnlyEnabled(FIXED_LIGHT_ALIAS)
    }

    @Test
    @Config(sdk = [32], application = Application::class)
    fun `legacy component API selects exactly one alias across all variants`() {
        sync(useDark = true, useDynamic = false)
        assertOnlyEnabled(FIXED_DARK_ALIAS)

        sync(useDark = false, useDynamic = true)
        assertOnlyEnabled(LIGHT_ALIAS)

        sync(useDark = true, useDynamic = true, showProgress = true, bucket = 50)
        assertOnlyEnabled(progressAlias(DARK_ALIAS, 50))

        sync(useDark = false, useDynamic = false)
        assertOnlyEnabled(FIXED_LIGHT_ALIAS)
    }

    @Test
    fun `all full and partial adaptive icons retain their required layers`() {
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

        for (level in levels) {
            for (colour in listOf("dynamic", "fixed")) {
                for (theme in listOf("light", "dark")) {
                    val resource = mipmap("ic_launcher_progress_${colour}_${theme}_${suffix(level)}")
                    val background = if (theme == "dark") Color.rgb(0x12, 0x12, 0x12) else Color.WHITE
                    assertAdaptiveIconLayers(resource, background)
                }
            }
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
        assertEquals(Color.rgb(0x00, 0x77, 0xBE), colour(R.color.ic_launcher_droplet_fixed))
    }

    @Test
    fun `all 44 launcher aliases target MainActivity with their expected icons`() {
        assertEquals(44, aliases.size)
        val fullIcons = mapOf(
            LIGHT_ALIAS to R.mipmap.ic_launcher_dynamic,
            DARK_ALIAS to R.mipmap.ic_launcher_dynamic_dark,
            FIXED_LIGHT_ALIAS to R.mipmap.ic_launcher,
            FIXED_DARK_ALIAS to R.mipmap.ic_launcher_dark,
        )
        baseAliases.forEach { name -> assertAlias(name, fullIcons.getValue(name)) }
        levels.forEach { level ->
            baseAliases.forEach { base ->
                val variant = when (base) {
                    LIGHT_ALIAS -> "dynamic_light"
                    DARK_ALIAS -> "dynamic_dark"
                    FIXED_LIGHT_ALIAS -> "fixed_light"
                    FIXED_DARK_ALIAS -> "fixed_dark"
                    else -> error("Unknown alias $base")
                }
                val icon = mipmap("ic_launcher_progress_${variant}_${suffix(level)}")
                assertAlias(progressAlias(base, level), icon)
            }
        }
    }

    private fun assertAlias(name: String, expectedIcon: Int) {
        val info = context.packageManager.getActivityInfo(
            aliases.getValue(name),
            PackageManager.MATCH_DISABLED_COMPONENTS,
        )
        assertEquals(MainActivity::class.java.name, info.targetActivity)
        assertEquals(expectedIcon, info.icon)
        assertEquals(R.string.app_name, info.labelRes)
    }

    private fun assertTargetAlias(expected: String, actual: String) {
        assertEquals(expected, actual)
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

    private fun sync(
        useDark: Boolean = false,
        useDynamic: Boolean = true,
        showProgress: Boolean = false,
        bucket: Int = 100,
    ) {
        LauncherIconManager.sync(context, useDark, useDynamic, showProgress, bucket)
    }

    private fun component(name: String) = ComponentName(
        context,
        "${MainActivity::class.java.name.substringBeforeLast('.')}.$name",
    )

    private fun colour(resource: Int): Int = ResourcesCompat.getColor(context.resources, resource, null)

    private fun mipmap(name: String): Int = R.mipmap::class.java.getField(name).getInt(null)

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

    private companion object {
        fun suffix(level: Int): String = level.toString().padStart(2, '0')

        fun progressAlias(base: String, level: Int): String = "${base}Progress${suffix(level)}"
    }
}
