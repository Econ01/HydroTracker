package com.cemcakmak.hydrotracker.presentation.common

import androidx.compose.ui.unit.dp
import com.cemcakmak.hydrotracker.data.models.NavBarLabelMode
import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingNavigationBarTest {

    @Test
    fun `always retains every label when all destinations fit`() {
        assertEquals(
            NavBarLabelMode.ALWAYS,
            resolveFloatingNavLabelMode(
                requestedMode = NavBarLabelMode.ALWAYS,
                allLabelsFit = true
            )
        )
    }

    @Test
    fun `always falls directly back to icons only when labels cannot fit`() {
        assertEquals(
            NavBarLabelMode.NONE,
            resolveFloatingNavLabelMode(
                requestedMode = NavBarLabelMode.ALWAYS,
                allLabelsFit = false
            )
        )
    }

    @Test
    fun `legacy selected mode resolves as always`() {
        assertEquals(
            NavBarLabelMode.ALWAYS,
            resolveFloatingNavLabelMode(
                requestedMode = NavBarLabelMode.SELECTED,
                allLabelsFit = true
            )
        )
        assertEquals(
            NavBarLabelMode.NONE,
            resolveFloatingNavLabelMode(
                requestedMode = NavBarLabelMode.SELECTED,
                allLabelsFit = false
            )
        )
    }

    @Test
    fun `none never enables labels regardless of available space`() {
        assertEquals(
            NavBarLabelMode.NONE,
            resolveFloatingNavLabelMode(
                requestedMode = NavBarLabelMode.NONE,
                allLabelsFit = true
            )
        )
    }

    @Test
    fun `pill width reserves adjacent fab space`() {
        assertEquals(240.dp, calculateFloatingNavigationPillWidth(328.dp))
    }

    @Test
    fun `pill width honours the proportional cap and never becomes negative`() {
        assertEquals(900.dp, calculateFloatingNavigationPillWidth(1_000.dp))
        assertEquals(0.dp, calculateFloatingNavigationPillWidth(80.dp))
    }
}
