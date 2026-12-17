package com.petal.browser.ui.components

import com.petal.browser.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test

class ClassicBarLayoutTest {
    @Test fun leading_isJustBack() {
        assertEquals(listOf(BarAction.BACK), ClassicBarLayout.leading().map { it.action })
    }

    @Test fun trailing_reloadThenOuter_whenReloadShown() {
        val t = ClassicBarLayout.trailing(true, ClassicOuterAction.SHARE, isLoading = false)
        assertEquals(listOf(BarAction.RELOAD, BarAction.SHARE), t.map { it.action })
    }

    @Test fun trailing_onlyOuter_whenReloadHidden() {
        val t = ClassicBarLayout.trailing(false, ClassicOuterAction.DOWNLOADS, isLoading = true)
        assertEquals(listOf(BarAction.DOWNLOADS), t.map { it.action })
    }

    @Test fun reload_turnsIntoStopWhileLoading() {
        val idle = ClassicBarLayout.reload(false)
        val loading = ClassicBarLayout.reload(true)
        assertEquals(R.string.bar_reload, idle.labelRes)
        assertEquals(R.string.bar_stop_loading, loading.labelRes)
        assertEquals(BarAction.RELOAD, loading.action)
    }

    @Test fun everyOuterActionMapsToARegistryAction() {
        val expected = mapOf(
            ClassicOuterAction.SHARE to BarAction.SHARE,
            ClassicOuterAction.NEW_TAB to BarAction.NEW_TAB,
            ClassicOuterAction.BOOKMARKS to BarAction.BOOKMARK,
            ClassicOuterAction.FIND_IN_PAGE to BarAction.FIND_IN_PAGE,
            ClassicOuterAction.DOWNLOADS to BarAction.DOWNLOADS
        )
        for (o in ClassicOuterAction.entries) {
            assertEquals(expected.getValue(o), ClassicBarLayout.outer(o).action)
        }
    }

    // The classic bar shows the bookmarks list icon, not the registry's bookmark-toggle icon.
    @Test fun bookmarksKeepsItsOwnIcon() {
        val b = ClassicBarLayout.outer(ClassicOuterAction.BOOKMARKS)
        assertEquals(R.string.bar_bookmark, b.labelRes)
        assertNotSame(BarAction.BOOKMARK.icon, b.icon)
    }
}
