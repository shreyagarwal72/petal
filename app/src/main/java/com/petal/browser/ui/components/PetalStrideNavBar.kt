package com.petal.browser.ui.components

import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.res.stringResource
import com.petal.browser.R
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petal.browser.ui.glass.SLAB_MAGNIFY
import com.petal.browser.ui.glass.TabWeights
import com.petal.browser.ui.glass.bouncyClickable
import com.petal.browser.ui.glass.glassTile
import com.petal.browser.ui.glass.liquidGlass
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import com.petal.browser.ui.glass.glassPressOverlay
import com.petal.browser.ui.glass.glassPressScale
import com.petal.browser.ui.glass.navIconMotion
import com.petal.browser.ui.glass.rememberGlassBar
import kotlin.math.roundToInt
import androidx.compose.material3.Icon
import com.petal.browser.ui.theme.PetalText

// Off the home page: no AI tab.
// With search in the centre.

/**
 * What the bar needs besides the selected label: four icon slots (24 dp icon + 14 dp
 * padding each side), the gaps between them, the row's own padding and the label gap.
 */
private val NAV_FIXED_WIDTH = (4 * 52 + 3 * 4 + 20 + 8).dp

// Same, when the bar shares the row with the separate search button: tighter item padding.
private val NAV_FIXED_WIDTH_COMPACT = (3 * 38 + 24 + 16 + 3 * 2 + 12 + 6).dp
private val NAV_FIXED_WIDTH_COMPACT5 = (4 * 38 + 24 + 16 + 4 * 2 + 12 + 6).dp

/**
 * Stride's floating nav bar, in Petal: a glass pill whose selected item opens its label
 * while a clear glass slab slides under it and magnifies it. The labels, the bar's width
 * and the slab are all driven by one PetalSpring.calm(), so they move as one.
 *
 * [glassSource] is the View the bar floats over; its picture is what the glass bends.
 */
@Composable
internal fun PetalStrideNavBar(
    items: List<NavItem>,
    selectedTab: PetalNavTab,
    tabCount: Int,
    badgeScale: () -> Float,
    itemCoords: MutableMap<PetalNavTab, androidx.compose.ui.layout.LayoutCoordinates>,
    glassSource: View?,
    onSwipeTabLeft: () -> Unit,
    onSwipeTabRight: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    swipeEnabled: Boolean = true,
    midSlot: NavMidSlot = NavMidSlot.NEW_TAB,
    enabled: Boolean = true,
    showLabels: Boolean = true,
    collapseAlphaProvider: () -> Float = { 1f }
) {
    val order = items.map { it.tab }
    val includeSearch = PetalNavTab.SEARCH in order
    val scheme = MaterialTheme.colorScheme
    val pill = CircleShape
    val compactAll = compact || includeSearch
    val itemPadH = if (compactAll) 11.dp else 14.dp
    val rowPadH = if (compactAll) 8.dp else 10.dp
    val itemGap = if (compactAll) 2.dp else 4.dp
    val fixedWidth = if (includeSearch) NAV_FIXED_WIDTH_COMPACT5 else if (compact) NAV_FIXED_WIDTH_COMPACT else NAV_FIXED_WIDTH
    val context = androidx.compose.ui.platform.LocalContext.current
    com.petal.browser.ui.glass.LocalPetalGlassRevision.current
    val glassSupported = remember(context) {
        android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
            !com.petal.browser.motion.MotionGate.isLowEndDevice(context)
    }
    val themeGlass = com.petal.browser.ui.containment.isLiquidGlassEnabled("sp_liquid_glass_bottom_nav") && glassSupported
    val glassOn = themeGlass
    val glassBar = rememberGlassBar(if (glassOn) glassSource else null)

    val isLiquidGlassActive = glassSupported && (glassBar != null || themeGlass)
    // Kyant's interaction effects: the bar swells under the finger, a light follows it, and
    // the selection slab deepens its lens and stretches with its motion.
    val glassPress = com.petal.browser.ui.glass.rememberGlassPress()
    BoxWithConstraints(
        modifier = modifier
            .navSwipe(swipeEnabled, true, onSwipeTabLeft, onSwipeTabRight)
            .then(if (!isLiquidGlassActive) Modifier.shadow(1.dp, pill, clip = false) else Modifier)
            .then(if (isLiquidGlassActive) Modifier.glassPressScale(glassPress, 16f) else Modifier)
            .liquidGlass(
                shape = pill,
                tint = scheme.surfaceContainerHigh,
                bar = glassBar,
                pressFx = false,
                scrollSolidFallback = true,
                alphaProvider = collapseAlphaProvider
            )
            .then(if (isLiquidGlassActive) Modifier.glassPressOverlay(glassPress, pill) else Modifier)
    ) {
        // Whatever width the other icons don't need is the most the selected label may
        // take. Past that it shrinks its type rather than wrapping or pushing the bar
        // off a narrow screen.
        val labelMax = with(LocalDensity.current) {
            (constraints.maxWidth - fixedWidth.roundToPx()).coerceIn(52.dp.roundToPx(), 120.dp.roundToPx())
        }
        // Item rectangles in the row's own coordinates, so moving the whole bar never stales them.
        val itemBounds = remember { mutableStateMapOf<PetalNavTab, Rect>() }
        val rowCoords = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }
        val weights = rememberNavSelection(order, selectedTab)
        val slab: () -> Rect? = {
            val row = rowCoords[0]?.takeIf { it.isAttached }
            if (row == null) null else blendNavBounds(order, itemBounds) { weights[it] }?.translate(row.positionInRoot())
        }
        Row(
            modifier = Modifier
                .glassTile(
                    target = slab,
                    shape = pill,
                    tint = scheme.primary,
                    bar = glassBar,
                    press = if (isLiquidGlassActive) glassPress else null,
                    alphaProvider = collapseAlphaProvider
                )
                .onGloballyPositioned { rowCoords[0] = it }
                .padding(horizontal = rowPadH, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(itemGap)
        ) {
            items.forEach { item ->
                val tab = item.tab
                val selected = selectedTab == tab
                val weight = { weights[tab].coerceIn(0f, 1f) }
                Box(
                    modifier = Modifier
                        .onGloballyPositioned {
                            val p = it.positionInParent()
                            itemBounds[tab] = Rect(p.x, p.y, p.x + it.size.width, p.y + it.size.height)
                        }
                        .navItem(item, selected, enabled, itemCoords)
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .padding(horizontal = itemPadH, vertical = 12.dp)
                            // Magnified under the glass slab as it arrives.
                            .graphicsLayer {
                                val s = 1f + (SLAB_MAGNIFY - 1f) * weight()
                                scaleX = s
                                scaleY = s
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(24.dp).navIconMotion(selected),
                            contentAlignment = Alignment.Center
                        ) {
                            NavGlyph(
                                tab, selected, midSlot, tabCount,
                                tint = { if (selected) scheme.primary else scheme.onSurfaceVariant },
                                badgeScale = badgeScale
                            )
                        }
                        if (showLabels) {
                            NavOpeningLabel(item.label, PetalText.tabLabel.copy(color = scheme.primary), labelMax, weight)
                        }
                    }
                }
            }
        }
    }
}
