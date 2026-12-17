package com.petal.browser.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarChromeTest {
    @Test fun glassOff_neverActive() {
        assertFalse(isGlassActive(false, hasGlassBar = true, hasGlassSource = true, wallpaperReady = true))
    }

    @Test fun liveGlassBar_isActive() {
        assertTrue(isGlassActive(true, hasGlassBar = true, hasGlassSource = true, wallpaperReady = false))
    }

    // The black strip: glass wanted, no page source, no wallpaper to frost. Must fall back to solid.
    @Test fun noSourceAndNoWallpaper_fallsBackToSolid() {
        assertFalse(isGlassActive(true, hasGlassBar = false, hasGlassSource = false, wallpaperReady = false))
    }

    @Test fun noSourceButWallpaperReady_usesWallpaperGlass() {
        assertTrue(isGlassActive(true, hasGlassBar = false, hasGlassSource = false, wallpaperReady = true))
    }

    // A source exists but its backdrop is not ready yet: solid until the real glass can draw.
    @Test fun sourceWithoutBackdrop_staysSolid() {
        assertFalse(isGlassActive(true, hasGlassBar = false, hasGlassSource = true, wallpaperReady = true))
    }
}
