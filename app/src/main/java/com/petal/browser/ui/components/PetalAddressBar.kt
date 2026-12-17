package com.petal.browser.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.flow.filter
import androidx.compose.ui.res.stringResource
import com.petal.browser.R
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.preference.PreferenceManager
import com.petal.browser.ui.glass.LocalPetalGlassRevision
import com.petal.browser.ui.glass.liquidGlass
import com.petal.browser.ui.glass.rememberGlassBar

/**
 * Material 3 Expressive Collapsed/Scrolled Address Bar.
 *
 * Single pill squircle container row matching modern Android browser design:
 * - Far left: Back/Navigation arrow icon button or Stop button when loading
 * - Center: [AddressPill] (Favicon / Security / URL text / gestures / quick actions)
 * - Far right: Share icon button
 * - Supports Chrome-style scroll morphing into [PetalMinimizedPill]
 */
@OptIn(ExperimentalMaterial3Api::class, com.petal.browser.ui.theme.ExperimentalMaterial3ExpressiveApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PetalAddressBar(
    url: String,
    title: String,
    favicon: Bitmap? = null,
    progress: Float = 0f,
    isIncognito: Boolean = false,
    isLoading: Boolean = false,
    canGoBack: Boolean = true,
    onBackClick: () -> Unit,
    onReloadClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    onShareClick: () -> Unit,
    onAddressClick: () -> Unit,
    onNewTabClick: () -> Unit = {},
    onBookmarksClick: () -> Unit = {},
    onFindInPageClick: () -> Unit = {},
    onDownloadsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onCustomizeClick: () -> Unit = {},
    onAiResearchClick: () -> Unit = {},
    onMediaClick: () -> Unit = {},
    onSwipeNextTab: () -> Unit = {},
    onSwipePrevTab: () -> Unit = {},
    onSwipeUp: () -> Unit = {},
    onPasteAndGo: (String) -> Unit = {},
    onHardRefresh: () -> Unit = {},
    isReaderEligible: Boolean = false,
    onReaderClick: () -> Unit = {},
    isBottom: Boolean = false,
    hasBottomNav: Boolean = false,
    extraBottomSlidePx: Int = 0,
    isPreview: Boolean = false,
    suppressStatusBarTopInset: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = rememberBarSettings()
    val floatingTabBar = settings.floatingNav

    val addressBarGlassEnabled = com.petal.browser.ui.containment.isLiquidGlassEnabled("sp_liquid_glass_address_bar")
    val chrome = rememberBarChrome(
        isBottomParam = isBottom,
        isPreview = isPreview,
        isIncognito = isIncognito,
        suppressStatusBarTopInset = suppressStatusBarTopInset,
        floatingForShape = { bottom -> bottom && floatingTabBar },
        floatingForWallpaper = { floatingTabBar },
        glassPref = { addressBarGlassEnabled }
    )
    val resolvedIsBottom = chrome.isBottom
    val isFloatingBar = chrome.isFloating
    val addressBarHeight = chrome.height
    val containerShape = chrome.containerShape
    val isLiquidGlass = chrome.isLiquidGlass
    val glassBar = chrome.glassBar
    val baseGlassColor = chrome.baseGlassColor
    val statusBarTopInset = chrome.statusBarTopInset
    val navBarBottomInset = chrome.navBarBottomInset
    var fullBarHeightPx by remember { mutableIntStateOf(0) }
    val barVisible by remember(chrome) {
        derivedStateOf { chrome.currentVisuals().barVisible }
    }

    // BarMetrics ignores size reports while the bars are minimized, so a bar whose height changed
    // meanwhile (rotation, font scale, height setting) would leave stale page padding. When the bar
    // settles back open, push its own measured full height once. A top bar under the desktop tab
    // strip is left to the strip's container, which reports the combined height.
    LaunchedEffect(resolvedIsBottom, isPreview, suppressStatusBarTopInset) {
        if (isPreview || (!resolvedIsBottom && suppressStatusBarTopInset)) return@LaunchedEffect
        snapshotFlow { BarCollapseState.collapsedFraction <= 0f }
            .filter { it }
            .collect {
                val h = fullBarHeightPx
                if (h > 0) {
                    if (resolvedIsBottom) BarMetrics.reportBottomAddress(h) else BarMetrics.reportTop(h)
                }
            }
    }


    val handlers = ClassicBarHandlers(
        onBack = onBackClick, onReload = onReloadClick, onStop = onStopClick, onHardRefresh = onHardRefresh,
        onShare = onShareClick, onNewTab = onNewTabClick, onBookmarks = onBookmarksClick,
        onFindInPage = onFindInPageClick, onDownloads = onDownloadsClick, onHistory = onHistoryClick,
        onCustomize = onCustomizeClick
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                // HIDE (Full Slide): the whole bar slides off its own edge using the settled full bar height.
                val v = chrome.currentVisuals()
                val slideDist = fullBarHeightPx + if (resolvedIsBottom) extraBottomSlidePx else 0
                translationY = (if (resolvedIsBottom) 1f else -1f) * slideDist * v.slideFraction
            },
        contentAlignment = Alignment.Center
    ) {
        // The bar stays composed while minimized so its state survives and a scroll flip never
        // pays a full remount. When it is not visible it is laid out at zero size instead, so it
        // cannot swallow touches meant for the page, and fullBarHeightPx keeps its last real value.
        run {
            Surface(
                shape = containerShape,
                color = chrome.containerColor,
                tonalElevation = chrome.staticElevation,
                shadowElevation = chrome.staticElevation,
                modifier = Modifier
                    .then(if (barVisible) Modifier else Modifier.size(0.dp))
                    .fillMaxWidth()
                    .onSizeChanged { if (it.height > 0) fullBarHeightPx = it.height }
                    .then(
                        if (resolvedIsBottom) {
                            if (isFloatingBar) {
                                Modifier.padding(
                                    start = BarDimens.FloatingSideMargin,
                                    end = BarDimens.FloatingSideMargin,
                                    bottom = if (hasBottomNav) BarDimens.FloatingBottomGapWithNav else BarDimens.FloatingBottomGap
                                )
                            } else {
                                Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
                            }
                        } else {
                            Modifier.padding(
                                start = BarDimens.FloatingSideMargin,
                                end = BarDimens.FloatingSideMargin,
                                // The status bar gap sits OUTSIDE the glass, so the glass is just the bar.
                                top = statusBarTopInset + addressBarHeight.verticalMarginDp.dp,
                                bottom = addressBarHeight.verticalMarginDp.dp
                            )
                        }
                    )
                    .then(
                        if (isLiquidGlass) {
                            Modifier.liquidGlass(
                                shape = containerShape,
                                tint = baseGlassColor,
                                bar = glassBar,
                                progressiveEdge = if (resolvedIsBottom && !isFloatingBar) 1 else 0,
                                scrollSolidFallback = true,
                                alphaProvider = { chrome.currentVisuals().fullBarAlpha }
                            )
                        } else Modifier
                    )
                    .graphicsLayer {
                        val v = chrome.currentVisuals()
                        alpha = v.fullBarAlpha
                        scaleX = v.fullBarScaleX
                        scaleY = v.fullBarScaleY
                        translationY = v.fullBarTranslationDp.dp.toPx()
                    }
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            com.petal.browser.haptics.PetalHapticEngine.getInstance(context).thresholdCrossed(context)
                            onCustomizeClick()
                        }
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = BarDimens.ContentTopPadding,
                            bottom = if (resolvedIsBottom && !hasBottomNav && !isPreview) navBarBottomInset + BarDimens.DockedBottomExtra else BarDimens.ContentBottomPadding
                        )
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isTightBar = maxWidth < BarDimens.TightBarWidth
                        val btnWidth = if (isTightBar) BarDimens.ButtonWidthTight else BarDimens.ButtonWidth
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(addressBarHeight.barDp.dp)
                                .padding(horizontal = BarDimens.RowHorizontalPadding),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Far left: Back. Long-press opens this tab's back/forward history popup (or History when at root).
                            ClassicBarLayout.leading().forEach { button ->
                                ClassicBarButtonView(button, btnWidth, chrome, trailing = false, canGoBack = canGoBack, isLoading = isLoading, handlers = handlers)
                            }

                            Spacer(modifier = Modifier.width(BarDimens.ItemGap))

                            // Center: AddressPill
                            AddressPill(
                                url = url,
                                title = title,
                                favicon = favicon,
                                progress = progress,
                                isIncognito = isIncognito,
                                isLoading = isLoading,
                                onAddressClick = onAddressClick,
                                onAiResearchClick = onAiResearchClick,
                                onMediaClick = onMediaClick,
                                onSwipeNextTab = onSwipeNextTab,
                                onSwipePrevTab = onSwipePrevTab,
                                onSwipeUp = onSwipeUp,
                                onPasteAndGo = onPasteAndGo,
                                onHardRefresh = onHardRefresh,
                                isReaderEligible = isReaderEligible,
                                onReaderClick = onReaderClick,
                                isBottom = resolvedIsBottom,
                                inMergedBar = false,
                                isLiquidGlass = isLiquidGlass,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(BarDimens.ItemGap))

                            // Reload/Stop (toggleable in Address Bar settings) and the customizable outer action.
                            ClassicBarLayout.trailing(settings.classicShowReload, settings.classicOuterAction, isLoading).forEach { button ->
                                ClassicBarButtonView(button, btnWidth, chrome, trailing = true, canGoBack = canGoBack, isLoading = isLoading, handlers = handlers)
                            }
                        }
                    }
                }
            }
        }

        BarMinimizedPillHost(
            chrome = chrome,
            isIncognito = isIncognito,
            progress = progress,
            isLoading = isLoading,
            onExpand = { BarCollapseState.requestExpand() },
            onPillClick = {
                BarCollapseState.requestExpand()
                onAddressClick()
            }
        )
    }
}

/** The click targets the classic bar's buttons can fire, bundled so the button view stays small. */
@Stable
private class ClassicBarHandlers(
    val onBack: () -> Unit,
    val onReload: () -> Unit,
    val onStop: () -> Unit,
    val onHardRefresh: () -> Unit,
    val onShare: () -> Unit,
    val onNewTab: () -> Unit,
    val onBookmarks: () -> Unit,
    val onFindInPage: () -> Unit,
    val onDownloads: () -> Unit,
    val onHistory: () -> Unit,
    val onCustomize: () -> Unit
)

/** Renders one [ClassicBarButton], wiring the click behaviour that belongs to its [BarAction]. */
@Composable
private fun ClassicBarButtonView(
    button: ClassicBarButton,
    btnWidth: androidx.compose.ui.unit.Dp,
    chrome: BarChrome,
    trailing: Boolean,
    canGoBack: Boolean,
    isLoading: Boolean,
    handlers: ClassicBarHandlers
) {
    val context = LocalContext.current
    val haptic = { com.petal.browser.haptics.PetalHapticEngine.getInstance(context).thresholdCrossed(context) }
    val label = stringResource(button.labelRes)
    val sideModifier = Modifier.graphicsLayer {
        val v = chrome.currentVisuals()
        alpha = v.sideButtonAlpha
        scaleX = v.sideButtonScale
        scaleY = v.sideButtonScale
        translationX = (if (trailing) v.rightButtonOffsetDp else v.leftButtonOffsetDp).dp.toPx()
    }
    when (button.action) {
        BarAction.BACK -> BarIconButton(
            icon = button.icon,
            contentDescription = label,
            enabled = canGoBack,
            visualWidth = btnWidth,
            allowLongClickWhenDisabled = true,
            onClick = handlers.onBack,
            onLongClick = {
                haptic()
                if (canGoBack) com.petal.browser.browser.PetalTabHistoryState.requestOpen() else handlers.onHistory()
            },
            modifier = sideModifier
        )
        BarAction.RELOAD -> BarIconButton(
            icon = button.icon,
            contentDescription = label,
            visualWidth = btnWidth,
            onClick = if (isLoading) handlers.onStop else handlers.onReload,
            onLongClick = if (isLoading) null else handlers.onHardRefresh,
            modifier = sideModifier
        )
        else -> BarIconButton(
            icon = button.icon,
            contentDescription = label,
            visualWidth = btnWidth,
            onClick = when (button.action) {
                BarAction.SHARE -> handlers.onShare
                BarAction.NEW_TAB -> handlers.onNewTab
                BarAction.BOOKMARK -> handlers.onBookmarks
                BarAction.FIND_IN_PAGE -> handlers.onFindInPage
                BarAction.DOWNLOADS -> handlers.onDownloads
                else -> ({})
            },
            onLongClick = {
                haptic()
                handlers.onCustomize()
            },
            modifier = sideModifier
        )
    }
}
