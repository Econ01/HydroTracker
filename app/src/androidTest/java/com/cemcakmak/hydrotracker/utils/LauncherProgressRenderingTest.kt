package com.cemcakmak.hydrotracker.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cemcakmak.hydrotracker.R
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Verifies the generated vectors on Android's real renderer rather than only parsing their XML. */
@RunWith(AndroidJUnit4::class)
class LauncherProgressRenderingTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val levels = (0..90 step 10).toList()

    @Test
    fun colourForegroundCoverageIncreasesAtEveryLevel() {
        for (colour in listOf("dynamic", "fixed")) {
            for (theme in listOf("light", "dark")) {
                var previousCoverage = -1
                levels.forEach { level ->
                    val resource = mipmap("ic_launcher_progress_${colour}_${theme}_${suffix(level)}")
                    val coverage = opaqueCoverage(resource, useMonochrome = false)
                    assertTrue(
                        "$colour $theme level $level must exceed the previous level",
                        coverage > previousCoverage,
                    )
                    previousCoverage = coverage
                }
            }
        }
    }

    @Test
    fun monochromeCoverageIncreasesAtEveryLevel() {
        var previousCoverage = -1
        levels.forEach { level ->
            val resource = mipmap("ic_launcher_progress_dynamic_light_${suffix(level)}")
            val coverage = opaqueCoverage(resource, useMonochrome = true)
            assertTrue("Monochrome level $level must exceed the previous level", coverage > previousCoverage)
            previousCoverage = coverage
        }
    }

    private fun opaqueCoverage(resource: Int, useMonochrome: Boolean): Int {
        val icon = ResourcesCompat.getDrawable(context.resources, resource, null) as AdaptiveIconDrawable
        val drawable = requireNotNull(if (useMonochrome) icon.monochrome else icon.foreground)
        val bitmap = Bitmap.createBitmap(BITMAP_SIZE, BITMAP_SIZE, Bitmap.Config.ARGB_8888)
        drawable.setBounds(0, 0, BITMAP_SIZE, BITMAP_SIZE)
        drawable.draw(Canvas(bitmap))
        val pixels = IntArray(BITMAP_SIZE * BITMAP_SIZE)
        bitmap.getPixels(pixels, 0, BITMAP_SIZE, 0, 0, BITMAP_SIZE, BITMAP_SIZE)
        return pixels.count { Color.alpha(it) >= 240 }
    }

    private fun mipmap(name: String): Int = R.mipmap::class.java.getField(name).getInt(null)

    private fun suffix(level: Int): String = level.toString().padStart(2, '0')

    private companion object {
        const val BITMAP_SIZE = 216
    }
}
