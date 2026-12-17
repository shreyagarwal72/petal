package com.petal.browser.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.graphics.vector.ImageVector
import com.petal.browser.R

/**
 * One button of the classic (split) address bar, described as data on top of the [BarAction]
 * registry instead of being hand-written in the composable. [action] says what the button does;
 * icon and label are only overridden where the classic bar legitimately differs from the Merge bar
 * (a "Bookmarks" list icon rather than the bookmark toggle, a Stop icon while loading).
 */
data class ClassicBarButton(
    val action: BarAction,
    val icon: ImageVector,
    @StringRes val labelRes: Int
)

/**
 * The classic bar's fixed slots: Back on the left, then [AddressPill], then an optional
 * Reload/Stop and the customizable outer action on the right. Pure and unit tested, so the
 * composable only renders what this returns.
 */
object ClassicBarLayout {

    fun leading(): List<ClassicBarButton> =
        listOf(ClassicBarButton(BarAction.BACK, Icons.Rounded.ArrowBack, R.string.bar_back))

    fun reload(isLoading: Boolean): ClassicBarButton =
        if (isLoading) ClassicBarButton(BarAction.RELOAD, Icons.Rounded.Close, R.string.bar_stop_loading)
        else ClassicBarButton(BarAction.RELOAD, Icons.Rounded.Refresh, R.string.bar_reload)

    fun outer(action: ClassicOuterAction): ClassicBarButton = when (action) {
        ClassicOuterAction.SHARE -> ClassicBarButton(BarAction.SHARE, Icons.Rounded.Share, R.string.bar_share)
        ClassicOuterAction.NEW_TAB -> ClassicBarButton(BarAction.NEW_TAB, Icons.Rounded.Add, R.string.bar_new_tab)
        ClassicOuterAction.BOOKMARKS -> ClassicBarButton(BarAction.BOOKMARK, Icons.Rounded.Bookmarks, R.string.bar_bookmark)
        ClassicOuterAction.FIND_IN_PAGE -> ClassicBarButton(BarAction.FIND_IN_PAGE, Icons.Rounded.FindInPage, R.string.bar_find_in_page)
        ClassicOuterAction.DOWNLOADS -> ClassicBarButton(BarAction.DOWNLOADS, Icons.Rounded.Download, R.string.bar_downloads)
    }

    fun trailing(showReload: Boolean, outer: ClassicOuterAction, isLoading: Boolean): List<ClassicBarButton> =
        buildList {
            if (showReload) add(reload(isLoading))
            add(outer(outer))
        }
}
