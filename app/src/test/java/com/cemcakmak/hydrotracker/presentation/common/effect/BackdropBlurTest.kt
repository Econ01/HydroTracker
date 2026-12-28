package com.cemcakmak.hydrotracker.presentation.common.effect

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class BackdropBlurTest {

    @Test
    fun `top edge keeps full-to-transparent mask order`() {
        val stops = BackdropProgressive(
            startFraction = 0f,
            endFraction = 1f
        ).orderedMaskStops()

        assertEquals(0f, stops[0].first, 0f)
        assertEquals(Color.Black, stops[0].second)
        assertEquals(1f, stops[1].first, 0f)
        assertEquals(Color.Transparent, stops[1].second)
    }

    @Test
    fun `bottom edge produces an ordered transparent-to-full mask`() {
        val stops = BackdropProgressive(
            startFraction = 1f,
            endFraction = 0f
        ).orderedMaskStops()

        assertEquals(0f, stops[0].first, 0f)
        assertEquals(Color.Transparent, stops[0].second)
        assertEquals(1f, stops[1].first, 0f)
        assertEquals(Color.Black, stops[1].second)
    }
}
