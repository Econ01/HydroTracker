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

    @Test
    fun `bottom edge visibility follows navigation offset`() {
        assertEquals(1f, calculateBottomEdgeVisibility(0f, -200f), 0f)
        assertEquals(0.75f, calculateBottomEdgeVisibility(-50f, -200f), 0.0001f)
        assertEquals(0f, calculateBottomEdgeVisibility(-200f, -200f), 0f)
        assertEquals(1f, calculateBottomEdgeVisibility(0f, 0f), 0f)
    }

    @Test
    fun `wide pill width includes item gaps`() {
        assertEquals(284.dp, calculateWideNavigationPillWidth(60.dp, 12.dp))
        assertEquals(248.dp, calculateWideNavigationPillWidth(60.dp, 0.dp))
    }

    @Test
    fun `bottom edge height collapses and retains its minimum strip`() {
        assertEquals(240.dp, calculateBottomEdgeHeight(216.dp, 1f))
        assertEquals(120.dp, calculateBottomEdgeHeight(216.dp, 0.5f))
        assertEquals(20.dp, calculateBottomEdgeHeight(216.dp, 0f))
        assertEquals(20.dp, calculateBottomEdgeHeight(216.dp, -0.2f))
        assertEquals(240.dp, calculateBottomEdgeHeight(216.dp, 1.2f))
    }
}
