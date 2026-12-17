package com.petal.browser.ui.components

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PetalNavCoreTest {
    @Test
    fun orderFollowsOptionalItems() {
        assertEquals(PetalNavTab.entries.size, navOrder(includeAi = true, includeSearch = true).size)
        assertEquals(
            listOf(PetalNavTab.HOME, PetalNavTab.NEW_TAB, PetalNavTab.TABS, PetalNavTab.MENU),
            navOrder(includeAi = false, includeSearch = false)
        )
    }

    @Test
    fun swipeNeedsToPassThreshold() {
        assertEquals(0, navSwipeDirection(90f, 90f))
        assertEquals(1, navSwipeDirection(91f, 90f))
        assertEquals(-1, navSwipeDirection(-91f, 90f))
    }

    @Test
    fun indicatorBlendsByWeight() {
        val bounds = mapOf(PetalNavTab.HOME to Rect(0f, 0f, 10f, 10f), PetalNavTab.MENU to Rect(20f, 0f, 30f, 10f))
        val order = listOf(PetalNavTab.HOME, PetalNavTab.MENU)
        assertEquals(Rect(10f, 0f, 20f, 10f), blendNavBounds(order, bounds) { 0.5f })
        assertNull(blendNavBounds(order, bounds) { 0f })
    }

    @Test
    fun clippingIsZeroShownAndNegativeHidden() {
        assertEquals(0, BarCollapseMath.verticalClippingPx(1f, 200))
        assertEquals(0, BarCollapseMath.verticalClippingPx(0.5f, 200))
        assertEquals(-200, BarCollapseMath.verticalClippingPx(0f, 200))
    }
}
