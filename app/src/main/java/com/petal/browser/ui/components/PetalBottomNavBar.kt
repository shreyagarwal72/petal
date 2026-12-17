/*
 * MIT License
 * Copyright (c) 2026 Petal Browser
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT/TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.petal.browser.ui.components

import com.petal.browser.ui.theme.ExpressiveButtonShape
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.petal.browser.ui.glass.navIconMotion
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import com.petal.browser.ui.kit.IconButton
import com.petal.browser.ui.theme.PetalText
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import com.petal.browser.haptics.PetalHapticEngine
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.mutableIntStateOf
import com.petal.browser.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petal.browser.ui.glass.liquidGlass
import com.petal.browser.ui.theme.ExperimentalMaterial3ExpressiveApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material3.Icon

enum class PetalNavTab {
    HOME, AI, NEW_TAB, TABS, MENU, SEARCH
}

@Stable
internal class PetalNavCallbacks(
    val onHomeClick: () -> Unit,
    val onAiClick: () -> Unit,
    val onNewTabClick: () -> Unit,
    val onTabsClick: () -> Unit,
    val onMenuClick: () -> Unit,
    val onSwipeTabLeft: () -> Unit,
    val onSwipeTabRight: () -> Unit,
    val onSearchClick: () -> Unit,
    val onHistoryClick: () -> Unit,
    val onBookmarksClick: () -> Unit,
    val onDownloadsClick: () -> Unit,
)

internal data class NavMidSlotSpec(
    val icon: ImageVector,
    val labelRes: Int,
    val isAddSlot: Boolean,
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)? = null
)

internal fun resolveNavMidSlot(
    slot: NavMidSlot,
    onNewTabClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onDownloadsClick: () -> Unit
): NavMidSlotSpec = when (slot) {
    NavMidSlot.NEW_TAB -> NavMidSlotSpec(Icons.Rounded.Add, R.string.bar_new, true, onNewTabClick, onNewTabClick)
    NavMidSlot.BOOKMARKS -> NavMidSlotSpec(Icons.Rounded.Bookmarks, R.string.bar_bookmark, false, onBookmarksClick, onNewTabClick)
    NavMidSlot.HISTORY -> NavMidSlotSpec(Icons.Rounded.History, R.string.bar_history, false, onHistoryClick, onNewTabClick)
    NavMidSlot.DOWNLOADS -> NavMidSlotSpec(Icons.Rounded.Download, R.string.bar_downloads, false, onDownloadsClick, onNewTabClick)
}

// -------------------------------------------------------------------------------------------------
// Modern Floating Bottom Navigation Bar (Unified Normal & Incognito Architecture with Rich Motion)
// -------------------------------------------------------------------------------------------------

/**
 * Modern Floating Navigation Bar with Material 3 Expressive HorizontalFloatingToolbar.
 *
 * Architecture & Animations:
 * - Unified vibrant styling across normal & incognito modes
 * - Active pill spring expansion with tactile low-bouncy overshoot
 * - Interactive touch press micro-scale reaction (bouncy touch feedback)
 * - Icon rotation and spring pop when selected
 * - Animated Tab Count badge with spring bounce
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PetalBottomNavBar(
    selectedTab: PetalNavTab,
    tabCount: Int,
    isIncognito: Boolean = false,
    isFloatingStyle: Boolean = true,
    isBottomAddressBar: Boolean = false,
    glassSource: android.view.View? = null,
    onHomeClick: () -> Unit,
    onAiClick: () -> Unit = {},
    onNewTabClick: () -> Unit,
    onTabsClick: () -> Unit,
    onMenuClick: () -> Unit,
    onSwipeTabLeft: () -> Unit = {},
    onSwipeTabRight: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onBookmarksClick: () -> Unit = {},
    onDownloadsClick: () -> Unit = {},
    showSearch: Boolean = true,
    isOmniboxOpen: Boolean = false,
    isPreview: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val barSettings = rememberBarSettings()
    val currentHome by rememberUpdatedState(onHomeClick)
    val currentAi by rememberUpdatedState(onAiClick)
    val currentNewTab by rememberUpdatedState(onNewTabClick)
    val currentTabs by rememberUpdatedState(onTabsClick)
    val currentMenu by rememberUpdatedState(onMenuClick)
    val currentSwipeLeft by rememberUpdatedState(onSwipeTabLeft)
    val currentSwipeRight by rememberUpdatedState(onSwipeTabRight)
    val currentSearch by rememberUpdatedState(onSearchClick)
    val currentHistory by rememberUpdatedState(onHistoryClick)
    val currentBookmarks by rememberUpdatedState(onBookmarksClick)
    val currentDownloads by rememberUpdatedState(onDownloadsClick)
    val callbacks = remember {
        PetalNavCallbacks(
            onHomeClick = { currentHome() },
            onAiClick = { currentAi() },
            onNewTabClick = { currentNewTab() },
            onTabsClick = { currentTabs() },
            onMenuClick = { currentMenu() },
            onSwipeTabLeft = { currentSwipeLeft() },
            onSwipeTabRight = { currentSwipeRight() },
            onSearchClick = { currentSearch() },
            onHistoryClick = { currentHistory() },
            onBookmarksClick = { currentBookmarks() },
            onDownloadsClick = { currentDownloads() },
        )
    }

    // State-driven search launch animation (replaces timed 700ms reset that could flash a hidden nav).
    val searchLaunch = remember { Animatable(0f) }
    LaunchedEffect(isOmniboxOpen) {
        if (isOmniboxOpen) {
            searchLaunch.animateTo(1f, PetalSpring.calm())
        } else if (searchLaunch.value > 0f) {
            searchLaunch.animateTo(0f, PetalSpring.calm())
        }
    }

    // Bounds of the tapped search control (separate glass button, else the whole nav bar), so the
    // omnibox page grows out of it.
    val searchButtonBounds = remember { arrayOfNulls<androidx.compose.ui.geometry.Rect>(1) }
    val navBarCoords = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }
    val launchSearch = remember(callbacks) {
        {
            PetalOmniboxOrigin.mark(searchButtonBounds[0] ?: navBarCoords[0]?.takeIf { it.isAttached }?.boundsInWindow(), -1f)
            callbacks.onSearchClick()
        }
    }

    // The badge pops when the count CHANGES, never on first draw.
    val badgeScale = remember { Animatable(1f) }
    var lastTabCount by remember { mutableIntStateOf(tabCount) }
    LaunchedEffect(tabCount) {
        if (tabCount != lastTabCount) {
            lastTabCount = tabCount
            badgeScale.snapTo(1.35f)
            badgeScale.animateTo(1f, PetalSpring.quick())
        }
    }

    val midSlot = barSettings.navMidSlot
    val midSlotSpec = resolveNavMidSlot(
        slot = midSlot,
        onNewTabClick = callbacks.onNewTabClick,
        onBookmarksClick = callbacks.onBookmarksClick,
        onHistoryClick = callbacks.onHistoryClick,
        onDownloadsClick = callbacks.onDownloadsClick
    )
    val newTabLabel = stringResource(midSlotSpec.labelRes)
    val navSearchStyle = barSettings.navSearchStyle
    val navSwipeEnabled = barSettings.navSwipeTabs && !isPreview

    val isHomeTab = selectedTab == PetalNavTab.HOME
    // AI lives on the home page only; the Search button is for every other page (unless hidden).
    val onHomePage = selectedTab == PetalNavTab.HOME || selectedTab == PetalNavTab.AI
    val searchAllowed = showSearch && !onHomePage && navSearchStyle != NavSearchButtonStyle.HIDDEN
    val aiShift = if (onHomePage) 1 else 0
    val ambientGlassSource = com.petal.browser.ui.glass.LocalPetalGlassSource.current
    val resolvedGlassSource = if (isHomeTab || isPreview) null else (glassSource ?: ambientGlassSource ?: (context as? android.app.Activity)?.findViewById<android.view.View>(com.petal.browser.R.id.gecko_engine_content))

    val effectiveFloating = isFloatingStyle && !isBottomAddressBar
    com.petal.browser.ui.glass.LocalPetalGlassRevision.current
    val glassSupported = remember(context) {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !com.petal.browser.motion.MotionGate.isLowEndDevice(context)
    }
    val themeGlassNav = !isPreview && com.petal.browser.ui.containment.isLiquidGlassEnabled("sp_liquid_glass_bottom_nav") && glassSupported
    val glassNavOn = themeGlassNav
    // Liquid glass + floating + SEPARATE: search is its own glass button on the right.
    val separateSearch = searchAllowed && effectiveFloating && glassNavOn && navSearchStyle == NavSearchButtonStyle.SEPARATE
    // Material 3 Expressive floating (glass off): PixelMusic-style pill + optional separate ghost-shaped search.
    val pixelStyle = effectiveFloating && !glassNavOn
    val pixelSearch = searchAllowed && pixelStyle && navSearchStyle == NavSearchButtonStyle.SEPARATE
    val centerSearch = searchAllowed && !separateSearch && !pixelSearch
    // The docked bar (glass or solid) runs through the gesture-bar area like Brave's, so no
    // gap shows between the bar and the screen edge and no page shows unblurred under it.
    val flatNavInset = if (!effectiveFloating && !isPreview) {
        with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    } else 0.dp

    // Derived booleans flip only when visibility crosses threshold — scrolling never recomposes the nav.
    val collapseFractionProvider: () -> Float = remember(isPreview) {
        if (isPreview) ({ 0f }) else ({ BarCollapseState.collapsedFraction })
    }
    val collapseAlphaProvider: () -> Float = remember(barSettings.collapseStyle, isBottomAddressBar, isPreview) {
        if (isPreview) ({ 1f }) else ({
            BarCollapseMath.compute(
                barSettings.collapseStyle,
                collapseFractionProvider(),
                isBottomAddressBar
            ).navAlpha
        })
    }
    val navInteractive by remember(barSettings.collapseStyle, isBottomAddressBar, isPreview) {
        derivedStateOf {
            isPreview || BarCollapseMath.compute(
                barSettings.collapseStyle,
                collapseFractionProvider(),
                isBottomAddressBar
            ).navVisible
        }
    }
    val navMounted by remember(barSettings.collapseStyle, isBottomAddressBar, isPreview) {
        derivedStateOf {
            if (isPreview) true else {
                val v = BarCollapseMath.compute(
                    barSettings.collapseStyle,
                    collapseFractionProvider(),
                    isBottomAddressBar
                )
                v.navVisible && v.navAlpha >= 0.05f
            }
        }
    }
    // The bar stays composed while hidden: it is moved off screen in the layer block instead.
    val navHidden = !navMounted
    val badge: () -> Float = remember { { badgeScale.value } }
    val itemCoords = remember { HashMap<PetalNavTab, androidx.compose.ui.layout.LayoutCoordinates>() }
    fun markOrigin(tab: PetalNavTab) {
        val coords = itemCoords[tab] ?: navBarCoords[0]
        val bounds = coords?.takeIf { it.isAttached }?.boundsInWindow()
        PetalNewTabOrigin.mark(bounds, if (bounds != null) bounds.height / 2f else 24f)
    }
    val tabsDescription = stringResource(R.string.bar_tabs_count, tabCount)
    val items = navOrder(onHomePage, centerSearch).map { tab ->
        val label = when (tab) {
            PetalNavTab.HOME -> stringResource(R.string.bar_home)
            PetalNavTab.AI -> stringResource(R.string.bar_ai)
            PetalNavTab.NEW_TAB -> newTabLabel
            PetalNavTab.SEARCH -> stringResource(R.string.bar_search)
            PetalNavTab.TABS -> stringResource(R.string.bar_tabs)
            PetalNavTab.MENU -> stringResource(R.string.bar_menu)
        }
        val onClick: () -> Unit = when (tab) {
            PetalNavTab.HOME -> callbacks.onHomeClick
            PetalNavTab.AI -> callbacks.onAiClick
            PetalNavTab.NEW_TAB -> ({
                if (midSlotSpec.isAddSlot) markOrigin(tab)
                midSlotSpec.onClick()
            })
            PetalNavTab.SEARCH -> launchSearch
            PetalNavTab.TABS -> ({
                markOrigin(tab)
                callbacks.onTabsClick()
            })
            PetalNavTab.MENU -> callbacks.onMenuClick
        }
        val onLongClick: (() -> Unit)? = when (tab) {
            PetalNavTab.HOME -> callbacks.onHistoryClick
            PetalNavTab.NEW_TAB -> ({
                markOrigin(tab)
                (midSlotSpec.onLongClick ?: callbacks.onNewTabClick).invoke()
            })
            PetalNavTab.TABS -> ({
                markOrigin(tab)
                callbacks.onNewTabClick()
            })
            PetalNavTab.MENU -> callbacks.onBookmarksClick
            else -> null
        }
        NavItem(tab, label, if (tab == PetalNavTab.TABS) tabsDescription else label, onClick, onLongClick)
    }
    val hiddenSemantics = if (navHidden) Modifier.clearAndSetSemantics {} else Modifier
    val showLabels = barSettings.showNavLabels
    val activeGlassSource = if (isPreview) null else resolvedGlassSource

    if (effectiveFloating) {
        // Stride's floating glass nav bar (see PetalStrideNavBar): the tab pill sits in the
        // middle, and search is its own glass button on the right.
        Row(
            modifier = modifier
                .then(hiddenSemantics)
                .graphicsLayer {
                    val v = BarCollapseMath.compute(
                        barSettings.collapseStyle,
                        collapseFractionProvider(),
                        isBottomAddressBar
                    )
                    translationY = size.height * v.slideFraction + v.navTranslationDp.dp.toPx()
                    scaleX = v.navScale
                    scaleY = v.navScale
                    alpha = v.navAlpha
                    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                    if (!v.navVisible || v.navAlpha < 0.05f) {
                        translationY = size.height * 2f
                        alpha = 0f
                    }
                }
                .fillMaxWidth()
                .then(if (!isPreview) Modifier.navigationBarsPadding() else Modifier)
                .padding(bottom = if (isPreview) 6.dp else 10.dp, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { navBarCoords[0] = it }
                    .graphicsLayer {
                        val p = searchLaunch.value
                        translationY = p * 22.dp.toPx()
                        val sc = 1f - 0.05f * p
                        scaleX = sc
                        scaleY = sc
                        alpha = 1f - p
                    },
                contentAlignment = Alignment.Center
            ) {
                if (pixelStyle) {
                    PetalPixelNavPill(
                        items = items,
                        selectedTab = selectedTab,
                        tabCount = tabCount,
                        badgeScale = badge,
                        itemCoords = itemCoords,
                        onSwipeTabLeft = callbacks.onSwipeTabLeft,
                        onSwipeTabRight = callbacks.onSwipeTabRight,
                        swipeEnabled = navSwipeEnabled && navInteractive,
                        midSlot = midSlot,
                        enabled = navInteractive,
                        showLabels = showLabels,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PetalStrideNavBar(
                        items = items,
                        selectedTab = selectedTab,
                        tabCount = tabCount,
                        badgeScale = badge,
                        itemCoords = itemCoords,
                        glassSource = activeGlassSource,
                        onSwipeTabLeft = callbacks.onSwipeTabLeft,
                        onSwipeTabRight = callbacks.onSwipeTabRight,
                        compact = separateSearch,
                        swipeEnabled = navSwipeEnabled && navInteractive,
                        midSlot = midSlot,
                        enabled = navInteractive,
                        showLabels = showLabels,
                        collapseAlphaProvider = collapseAlphaProvider
                    )
                }
            }
            if (pixelSearch) {
                PetalGhostSearchButton(
                    onClick = launchSearch,
                    enabled = navInteractive,
                    modifier = Modifier.onGloballyPositioned { searchButtonBounds[0] = it.boundsInWindow() }.graphicsLayer {
                        val p = searchLaunch.value
                        val sc = 1f + 0.22f * p
                        scaleX = sc
                        scaleY = sc
                        alpha = 1f - 0.7f * p
                    }
                )
            }
            if (separateSearch) {
                PetalSearchGlassButton(
                    glassSource = activeGlassSource,
                    onClick = launchSearch,
                    enabled = navInteractive,
                    collapseAlphaProvider = collapseAlphaProvider,
                    modifier = Modifier.onGloballyPositioned { searchButtonBounds[0] = it.boundsInWindow() }.graphicsLayer {
                        val p = searchLaunch.value
                        val sc = 1f + 0.22f * p
                        scaleX = sc
                        scaleY = sc
                        alpha = 1f - 0.7f * p
                    }
                )
            }
        }
    } else {
        // Material 3 Expressive Non-Floating Bottom Navigation Bar (now supports horizontal tab swipe too)
        Box(
            modifier = modifier
                .then(hiddenSemantics)
                .onGloballyPositioned { navBarCoords[0] = it }
                .navSwipe(navSwipeEnabled && navInteractive, false, callbacks.onSwipeTabLeft, callbacks.onSwipeTabRight)
                .graphicsLayer {
                    val v = BarCollapseMath.compute(
                        barSettings.collapseStyle,
                        collapseFractionProvider(),
                        isBottomAddressBar
                    )
                    val combinedAlpha = (1f - searchLaunch.value) * v.navAlpha
                    translationY = searchLaunch.value * 22.dp.toPx() + size.height * v.slideFraction + v.navTranslationDp.dp.toPx()
                    scaleX = v.navScale
                    scaleY = v.navScale
                    alpha = combinedAlpha
                    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                    if (!v.navVisible || v.navAlpha < 0.05f) {
                        translationY = size.height * 2f
                        alpha = 0f
                    }
                }
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Non-floating (docked) bar is always square-edged across the screen width so
            // no window background or black overlay is exposed at the corners.
            val navBarShape = RoundedCornerShape(0.dp)
            com.petal.browser.ui.glass.LocalPetalGlassRevision.current
            val isLiquidGlass = !isPreview && com.petal.browser.ui.containment.isLiquidGlassEnabled("sp_liquid_glass_bottom_nav") && glassSupported
            val glassBar = com.petal.browser.ui.glass.rememberGlassBar(if (isLiquidGlass) activeGlassSource else null)
            val baseContainer = if (isIncognito) com.petal.browser.ui.theme.IncognitoSurfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh

            Surface(
                shape = navBarShape,
                color = when {
                    isLiquidGlass -> Color.Transparent
                    isIncognito -> com.petal.browser.ui.theme.IncognitoSurfaceContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                // No tonal lift or drop shadow: the shadow was the dark blur smeared outside the
                // rounded corners. The bar is a clean flat fill (or glass), rounded or rectangular.
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp + flatNavInset)
                    .then(
                        if (isLiquidGlass) {
                            Modifier.liquidGlass(
                                shape = navBarShape,
                                tint = baseContainer,
                                bar = glassBar,
                                progressiveEdge = 1,
                                scrollSolidFallback = true,
                                alphaProvider = { (1f - searchLaunch.value) * collapseAlphaProvider() }
                            )
                        } else Modifier
                    )
            ) {
                DockedNavRow(
                    items = items,
                    selectedTab = selectedTab,
                    tabCount = tabCount,
                    badgeScale = badge,
                    itemCoords = itemCoords,
                    midSlot = midSlot,
                    enabled = navInteractive,
                    showLabels = showLabels,
                    isLiquidGlass = isLiquidGlass,
                    bottomInset = flatNavInset,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/** Docked style: M3 Expressive navigation bar with one sliding 56x32 indicator. */
@Composable
private fun DockedNavRow(
    items: List<NavItem>,
    selectedTab: PetalNavTab,
    tabCount: Int,
    badgeScale: () -> Float,
    itemCoords: MutableMap<PetalNavTab, androidx.compose.ui.layout.LayoutCoordinates>,
    midSlot: NavMidSlot,
    enabled: Boolean,
    showLabels: Boolean,
    isLiquidGlass: Boolean,
    bottomInset: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val order = items.map { it.tab }
    val weights = rememberNavSelection(order, selectedTab)
    // Item rectangles and the icon slot's top, in the row's own coordinates.
    val itemBounds = remember { mutableStateMapOf<PetalNavTab, androidx.compose.ui.geometry.Rect>() }
    var slotTop by remember { mutableFloatStateOf(0f) }
    val indicatorColor = if (isLiquidGlass) scheme.primary.copy(alpha = 0.22f) else scheme.primaryContainer
    Row(
        modifier = modifier.drawBehind {
            blendNavBounds(order, itemBounds) { weights[it] }?.let { rc ->
                val width = 56.dp.toPx()
                val height = 32.dp.toPx()
                drawRoundRect(
                    color = indicatorColor,
                    topLeft = androidx.compose.ui.geometry.Offset(rc.center.x - width / 2f, rc.top + slotTop),
                    size = androidx.compose.ui.geometry.Size(width, height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(height / 2f)
                )
            }
        }
            // After drawBehind, so item positions and the drawing share one origin.
            .padding(horizontal = 8.dp)
            .padding(bottom = bottomInset),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val tab = item.tab
            val selected = selectedTab == tab
            val tint: () -> Color = {
                if (tab == PetalNavTab.SEARCH) scheme.primary
                else lerp(scheme.onSurfaceVariant, scheme.primary, weights[tab].coerceIn(0f, 1f))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onGloballyPositioned {
                        val p = it.positionInParent()
                        itemBounds[tab] = androidx.compose.ui.geometry.Rect(p.x, p.y, p.x + it.size.width, p.y + it.size.height)
                    }
                    .navItem(item, selected, enabled, itemCoords)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 56.dp, height = 32.dp)
                        .onGloballyPositioned { slotTop = it.positionInParent().y }
                ) {
                    Box(Modifier.navIconMotion(selected)) {
                        NavGlyph(tab, selected, midSlot, tabCount, tint, badgeScale)
                    }
                }
                if (showLabels) {
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        text = item.label,
                        style = PetalText.tabLabel.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        color = { tint() }
                    )
                }
            }
        }
    }
}
