package com.cemcakmak.hydrotracker.data.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavBarStyleTest {

    @Test
    fun `floating remains the default navigation style`() {
        assertEquals(NavBarStyle.FLOATING, ThemePreferences().navBarStyle)
    }

    @Test
    fun `colour mode is available only for floating navigation`() {
        assertTrue(NavBarStyle.FLOATING.supportsColourMode)
        assertFalse(NavBarStyle.CLASSIC.supportsColourMode)
    }
}
