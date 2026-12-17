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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petal.browser.R
import com.petal.browser.motion.MotionGate
import com.petal.browser.ui.glass.TabWeights
import com.petal.browser.ui.glass.bouncyClickable
import com.petal.browser.ui.theme.PetalText
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** One navbar entry. The docked, M3E floating and liquid glass styles all draw this same model. */
@Immutable
internal data class NavItem(
    val tab: PetalNavTab,
    val label: String,
    val contentLabel: String,
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)?
)

internal fun navOrder(includeAi: Boolean, includeSearch: Boolean): List<PetalNavTab> = buildList {
    add(PetalNavTab.HOME)
    if (includeAi) add(PetalNavTab.AI)
    add(PetalNavTab.NEW_TAB)
    if (includeSearch) add(PetalNavTab.SEARCH)
    add(PetalNavTab.TABS)
    add(PetalNavTab.MENU)
}

/** 1 = swiped right (onSwipeTabLeft), -1 = swiped left (onSwipeTabRight), 0 = not far enough. */
internal fun navSwipeDirection(dragPx: Float, thresholdPx: Float): Int = when {
    dragPx > thresholdPx -> 1
    dragPx < -thresholdPx -> -1
    else -> 0
}

/** Indicator rectangle: the weighted blend of the item rectangles, or null when nothing is selected. */
internal fun blendNavBounds(
    order: List<PetalNavTab>,
    bounds: Map<PetalNavTab, Rect>,
    weight: (PetalNavTab) -> Float
): Rect? {
    var total = 0f
    var l = 0f
    var t = 0f
    var r = 0f
    var b = 0f
    order.forEach { tab ->
        val w = weight(tab).coerceAtLeast(0f)
        val rc = bounds[tab]
        if (rc != null && w > 0f) {
            total += w
            l += rc.left * w
            t += rc.top * w
            r += rc.right * w
            b += rc.bottom * w
        }
    }
    return if (total < 0.001f) null else Rect(l / total, t / total, r / total, b / total)
}

/** The single selection driver for every style. Snaps when the system asks for reduced motion. */
@Composable
internal fun rememberNavSelection(order: List<PetalNavTab>, selected: PetalNavTab): TabWeights<PetalNavTab> {
    val context = LocalContext.current
    val weights = remember(order) { TabWeights(order, selected) }
    LaunchedEffect(weights, selected) {
        if (MotionGate.isReduceMotion(context)) weights.snapTo(selected) else weights.animateTo(selected)
    }
    return weights
}

/** Click, long press, origin bounds and accessibility for one item. */
@Composable
internal fun Modifier.navItem(
    item: NavItem,
    selected: Boolean,
    enabled: Boolean,
    itemCoords: MutableMap<PetalNavTab, LayoutCoordinates>
): Modifier = this
    // Coordinates, not a rectangle: the tap computes bounds then, after any bar movement.
    .onGloballyPositioned { itemCoords[item.tab] = it }
    .bouncyClickable(
        scaleDown = 0.90f,
        enabled = enabled,
        role = Role.Tab,
        onLongClick = item.onLongClick,
        onClick = item.onClick
    )
    .semantics(mergeDescendants = true) {
        contentDescription = item.contentLabel
        this.selected = selected
        if (item.tab == PetalNavTab.TABS) liveRegion = LiveRegionMode.Polite
    }

/** Swipe along a bar to change tab. The follow offset is only read in the layer block. */
@Composable
internal fun Modifier.navSwipe(
    enabled: Boolean,
    follow: Boolean,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
): Modifier {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val isEnabled by rememberUpdatedState(enabled)
    val left by rememberUpdatedState(onSwipeLeft)
    val right by rememberUpdatedState(onSwipeRight)
    return this
        .graphicsLayer { translationX = offset.value }
        .pointerInput(follow) {
            var drag = 0f
            fun release() {
                drag = 0f
                scope.launch { offset.animateTo(0f, PetalSpring.calm()) }
            }
            detectHorizontalDragGestures(
                onDragStart = { drag = 0f },
                onDragEnd = {
                    if (isEnabled) {
                        when (navSwipeDirection(drag, 90.dp.toPx())) {
                            1 -> left()
                            -1 -> right()
                        }
                    }
                    release()
                },
                onDragCancel = { release() },
                onHorizontalDrag = { _, amount ->
                    if (isEnabled) {
                        drag += amount
                        if (follow) {
                            val max = 28.dp.toPx()
                            val target = (drag * 0.35f).coerceIn(-max, max)
                            scope.launch { offset.snapTo(target) }
                        }
                    }
                }
            )
        }
}

/** Item icon. The tint is read while drawing, so colour animation never recomposes. */
@Composable
internal fun NavGlyph(
    tab: PetalNavTab,
    selected: Boolean,
    midSlot: NavMidSlot,
    tabCount: Int,
    tint: () -> Color,
    badgeScale: () -> Float
) {
    if (tab == PetalNavTab.TABS) {
        TabCountBadge(color = tint, count = tabCount, scale = badgeScale)
        return
    }
    val painter = when (tab) {
        PetalNavTab.HOME -> painterResource(if (selected) R.drawable.home_filled else R.drawable.home)
        PetalNavTab.AI -> rememberVectorPainter(Icons.Rounded.AutoAwesome)
        PetalNavTab.NEW_TAB -> rememberVectorPainter(resolveNavMidSlot(midSlot, {}, {}, {}, {}).icon)
        PetalNavTab.SEARCH -> painterResource(R.drawable.ic_petal_search)
        else -> rememberVectorPainter(Icons.Rounded.MoreVert)
    }
    Box(
        Modifier
            .size(24.dp)
            .drawBehind {
                with(painter) { draw(size, colorFilter = ColorFilter.tint(tint())) }
            }
    )
}

/** Label that opens with its item's selection weight. Read in layout and draw only. */
@Composable
internal fun NavOpeningLabel(label: String, style: TextStyle, maxWidthPx: Int, weight: () -> Float) {
    BasicText(
        text = label,
        style = style,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 13.sp, stepSize = 0.5.sp),
        modifier = Modifier
            .graphicsLayer {
                alpha = weight()
                clip = true
            }
            .layout { measurable, _ ->
                val text = measurable.measure(Constraints(maxWidth = maxWidthPx))
                val gap = 6.dp.roundToPx()
                val width = ((text.width + gap) * weight()).roundToInt()
                layout(width, text.height) { text.placeRelative(gap, 0) }
            }
    )
}

@Composable
internal fun TabCountBadge(color: Color, count: Int, scale: Float = 1f) {
    TabCountBadge(color = { color }, count = count, scale = { scale })
}

/** Live tab counter used as the Tabs icon. The outline is the icon itself. */
@Composable
internal fun TabCountBadge(color: () -> Color, count: Int, scale: () -> Float = { 1f }) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val stroke = 2.dp.toPx()
                drawRoundRect(
                    color = color(),
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(7.dp.toPx() - stroke / 2f),
                    style = Stroke(stroke)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = count,
            transitionSpec = {
                val up = targetState > initialState
                (slideInVertically(PetalSpring.calm()) { if (up) it else -it } + fadeIn(PetalSpring.calm()))
                    .togetherWith(
                        slideOutVertically(PetalSpring.calm()) { if (up) -it else it } + fadeOut(PetalSpring.calm())
                    )
                    .using(SizeTransform(clip = true))
            },
            label = "tab_count_roll"
        ) { value ->
            BasicText(
                text = if (value > 99) "99+" else value.toString(),
                style = PetalText.badge.copy(textAlign = TextAlign.Center),
                maxLines = 1,
                color = { color() }
            )
        }
    }
}
