package com.petal.browser.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import com.petal.browser.ui.theme.GhostishSearchShape
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petal.browser.ui.theme.PetalText
import androidx.compose.ui.layout.positionInParent
import com.petal.browser.R
import com.petal.browser.ui.glass.TabWeights
import com.petal.browser.ui.glass.bouncyClickable
import com.petal.browser.ui.glass.navIconMotion
import kotlin.math.roundToInt
import androidx.compose.material3.Icon


/**
 * Material 3 Expressive floating nav pill in PixelMusic's style (used when liquid glass is off).
 *
 * One filled capsule slides between the tabs and the selected tab's label opens, both driven by the
 * same PetalSpring.quick() as the glass bar, so the capsule, the label and the icon colours move as one.
 * Every colour comes from [MaterialTheme.colorScheme], so light, dark and dynamic themes all work.
 * Holds no one-shot intro animation, so it can be swapped in and out of the glass bar without replaying.
 */
@Composable
internal fun PetalPixelNavPill(
    items: List<NavItem>,
    selectedTab: PetalNavTab,
    tabCount: Int,
    badgeScale: () -> Float,
    itemCoords: MutableMap<PetalNavTab, androidx.compose.ui.layout.LayoutCoordinates>,
    onSwipeTabLeft: () -> Unit,
    onSwipeTabRight: () -> Unit,
    modifier: Modifier = Modifier,
    swipeEnabled: Boolean = true,
    midSlot: NavMidSlot = NavMidSlot.NEW_TAB,
    enabled: Boolean = true,
    showLabels: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val order = items.map { it.tab }

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        tonalElevation = 3.dp,
        shadowElevation = 1.dp,
        modifier = modifier
            .height(64.dp)
            .navSwipe(swipeEnabled, true, onSwipeTabLeft, onSwipeTabRight)
    ) {
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            // Adaptive layout calculations: unselected tabs take a compact icon slot (38-42dp),
            // leaving generous space for the selected tab's label so short titles like "Home" or "Menu"
            // are never truncated with an ellipsis.
            val isCompact = maxWidth < 285.dp
            val unselectedSlotWidth = if (isCompact) 38.dp else 42.dp
            val selectedFixedParts = 24.dp /*icon*/ + 6.dp /*gap*/ + (if (isCompact) 20.dp else 24.dp) /*pad*/ + 12.dp /*rowPad*/
            val minUnselectedWidth = unselectedSlotWidth * (order.size - 1)
            val labelMaxPx = with(LocalDensity.current) {
                (maxWidth - minUnselectedWidth - selectedFixedParts).coerceIn(54.dp, 120.dp).roundToPx()
            }
            val weights = rememberNavSelection(order, selectedTab)
            // Item rectangles in the row's own coordinates, so moving the whole bar never stales them.
            val itemBounds = remember { mutableStateMapOf<PetalNavTab, Rect>() }
            val capsuleColor = scheme.primary

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        blendNavBounds(order, itemBounds) { weights[it] }?.let { rc ->
                            drawRoundRect(
                                color = capsuleColor,
                                topLeft = rc.topLeft,
                                size = rc.size,
                                cornerRadius = CornerRadius(rc.height / 2f)
                            )
                        }
                    }
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                items.forEach { item ->
                    val tab = item.tab
                    val selected = selectedTab == tab
                    val weight = { weights[tab].coerceIn(0f, 1f) }
                    val padH = if (isCompact) {
                        if (selected) 12.dp else 8.dp
                    } else {
                        if (selected) 14.dp else 10.dp
                    }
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
                                .padding(horizontal = padH, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(24.dp).navIconMotion(selected),
                                contentAlignment = Alignment.Center
                            ) {
                                NavGlyph(
                                    tab, selected, midSlot, tabCount,
                                    tint = { lerp(scheme.onSurfaceVariant, scheme.onPrimary, weight()) },
                                    badgeScale = badgeScale
                                )
                            }
                            if (showLabels) {
                                NavOpeningLabel(
                                    label = item.label,
                                    style = PetalText.tabLabel.copy(color = scheme.onPrimary, letterSpacing = 0.sp),
                                    maxWidthPx = labelMaxPx,
                                    weight = weight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Separate fixed ghost-shaped search button for the floating nav bar when liquid glass is off.
 *
 * Sits to the right of [PetalPixelNavPill] and always uses [GhostishSearchShape] regardless of
 * the user's button shape preset or expressive-shapes-off setting.
 */
@Composable
internal fun PetalGhostSearchButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val searchLabel = stringResource(R.string.bar_search)
    Surface(
        shape = GhostishSearchShape,
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .size(size)
            .clip(GhostishSearchShape)
            .bouncyClickable(
                scaleDown = 0.86f,
                enabled = enabled,
                role = androidx.compose.ui.semantics.Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = searchLabel }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_petal_search),
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

