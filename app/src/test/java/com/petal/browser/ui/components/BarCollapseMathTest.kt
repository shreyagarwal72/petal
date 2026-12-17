package com.petal.browser.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarCollapseMathTest {
    @Test fun hide_slidesByFraction_andNeverShowsPill() {
        val v = BarCollapseMath.compute(BarCollapseStyle.HIDE, 0.5f, isBottom = false)
        assertEquals(0.5f, v.slideFraction, 0f); assertFalse(v.showPill); assertTrue(v.barVisible)
        assertFalse(BarCollapseMath.compute(BarCollapseStyle.HIDE, 1f, true).barVisible)
    }

    @Test fun pageFraction_finishesWhenPillBarIsGone_andIsLinearForHide() {
        assertEquals(0f, BarCollapseMath.pageFraction(BarCollapseStyle.PILL, 0f), 0f)
        assertEquals(1f, BarCollapseMath.pageFraction(BarCollapseStyle.PILL, BarCollapseMath.PILL_HANDOFF), 0f)
        assertEquals(1f, BarCollapseMath.pageFraction(BarCollapseStyle.PILL, 1f), 0f)
        assertEquals(0.5f, BarCollapseMath.pageFraction(BarCollapseStyle.HIDE, 0.5f), 0f)
    }

    @Test fun pill_fadesBarAndShowsPill() {
        val open = BarCollapseMath.compute(BarCollapseStyle.PILL, 0f, true)
        assertEquals(1f, open.fullBarAlpha, 0f); assertFalse(open.showPill)
        val closed = BarCollapseMath.compute(BarCollapseStyle.PILL, 1f, true)
        assertFalse(closed.barVisible); assertTrue(closed.showPill); assertEquals(0f, closed.slideFraction, 0f)
    }

    @Test fun pill_disjointHandoff_andSyncedNav() {
        val atHandoff = BarCollapseMath.compute(BarCollapseStyle.PILL, BarCollapseMath.PILL_HANDOFF, false)
        assertFalse(atHandoff.barVisible)
        assertFalse(atHandoff.showPill)
        assertFalse(atHandoff.navVisible)

        val midBar = BarCollapseMath.compute(BarCollapseStyle.PILL, 0.21f, true)
        assertTrue(midBar.barVisible)
        assertFalse(midBar.showPill)
        assertEquals(midBar.fullBarAlpha, midBar.navAlpha, 0.0001f)
        assertEquals(midBar.fullBarAlpha, midBar.sideButtonAlpha, 0.0001f)

        val midPill = BarCollapseMath.compute(BarCollapseStyle.PILL, 0.70f, true)
        assertFalse(midPill.barVisible)
        assertTrue(midPill.showPill)
    }

    @Test fun pill_skipsVisibilityBelow005Alpha() {
        // Near PILL_HANDOFF where fullAlpha drops below 0.05f, both barVisible and navVisible are false.
        val justBelow = BarCollapseMath.compute(BarCollapseStyle.PILL, 0.405f, isBottom = false)
        assertTrue(justBelow.fullBarAlpha < 0.05f)
        assertFalse(justBelow.barVisible)
        assertFalse(justBelow.navVisible)
    }

    @Test fun viewportSettle_startsOnResizeRequest_andEndsOnLayoutPlusScrollEnd() {
        try {
            BarCollapseState.settleTracker.reset()
            assertFalse(BarCollapseState.isViewportSettling())

            BarCollapseState.onViewportResizeRequested()
            assertTrue(BarCollapseState.isViewportSettling())

            BarCollapseState.onViewportLayoutApplied()
            BarCollapseState.onGeckoScrollEnd()
            assertFalse(BarCollapseState.isViewportSettling())
        } finally {
            BarCollapseState.settleTracker.reset()
        }
    }

    @Test fun scrollDeciderDetectsFlingCandidateAfterTouchRelease() {
        var now = 1000L
        val decider = BarScrollDecider(isBarMoving = { false }, nowMs = { now })
        decider.touchTrackingAvailable = true
        decider.onTouch(true)
        assertFalse(decider.isFlingCandidate())
        decider.onTouch(false)
        assertTrue(decider.isFlingCandidate())
        now += BarScrollDecider.FLING_WINDOW_MS + 10L
        assertFalse(decider.isFlingCandidate())
    }

    @Test fun pill_barAndPillNeverOverlap_acrossWholeRange() {
        var f = 0f
        while (f <= 1f) {
            val v = BarCollapseMath.compute(BarCollapseStyle.PILL, f, isBottom = false)
            assertFalse("bar and pill both visible at $f", v.barVisible && v.showPill)
            assertTrue("alpha out of range at $f", v.fullBarAlpha in 0f..1f && v.pillAlpha in 0f..1f)
            f += 0.01f
        }
    }

    @Test fun pill_alphasAreMonotonic() {
        var prevBar = 1f
        var prevPill = 0f
        var f = 0f
        while (f <= 1f) {
            val v = BarCollapseMath.compute(BarCollapseStyle.PILL, f, isBottom = true)
            assertTrue(v.fullBarAlpha <= prevBar + 1e-6f)
            assertTrue(v.pillAlpha >= prevPill - 1e-6f)
            prevBar = v.fullBarAlpha
            prevPill = v.pillAlpha
            f += 0.01f
        }
    }

    @Test fun pill_translationDirectionFollowsBarEdge() {
        val top = BarCollapseMath.compute(BarCollapseStyle.PILL, 0.3f, isBottom = false)
        val bottom = BarCollapseMath.compute(BarCollapseStyle.PILL, 0.3f, isBottom = true)
        assertTrue(top.fullBarTranslationDp < 0f)
        assertTrue(bottom.fullBarTranslationDp > 0f)
    }
}
