package com.petal.browser.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Thresholds and decisions for the address pill's gestures, pure so they can be unit tested. */
object AddressPillGestureSpec {
    const val SWIPE_UP_DP = 48f
    const val TAB_SWIPE_DP = 90f

    /** Total vertical drag that counts as the "open tab switcher" swipe (upwards is negative). */
    @JvmStatic
    fun isSwipeUp(verticalAccumPx: Float, thresholdPx: Float): Boolean = verticalAccumPx < -thresholdPx

    /** -1 = previous tab (swiped right), 1 = next tab (swiped left), 0 = not far enough. */
    @JvmStatic
    fun tabSwipe(horizontalAccumPx: Float, thresholdPx: Float): Int = when {
        horizontalAccumPx > thresholdPx -> -1
        horizontalAccumPx < -thresholdPx -> 1
        else -> 0
    }
}

/**
 * The address pill's input: tap, long-press, swipe up (tab switcher) and horizontal swipe
 * (previous / next tab). Every lambda is read through updated state so the pointer handlers never
 * hold a stale one.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.addressPillGestures(
    swipeTabsEnabled: Boolean,
    onSwipeUp: () -> Unit,
    onSwipePrevTab: () -> Unit,
    onSwipeNextTab: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier {
    val context = LocalContext.current
    val currentSwipeUp by rememberUpdatedState(onSwipeUp)
    val currentPrev by rememberUpdatedState(onSwipePrevTab)
    val currentNext by rememberUpdatedState(onSwipeNextTab)
    val currentClick by rememberUpdatedState(onClick)
    val currentLongClick by rememberUpdatedState(onLongClick)
    var verticalAccumulator by remember { mutableFloatStateOf(0f) }
    var horizontalAccumulator by remember { mutableFloatStateOf(0f) }
    val haptic = { com.petal.browser.haptics.PetalHapticEngine.getInstance(context).thresholdCrossed(context) }

    return this
        .pointerInput(Unit) {
            detectVerticalDragGestures(
                onDragStart = { verticalAccumulator = 0f },
                onDragEnd = {
                    if (AddressPillGestureSpec.isSwipeUp(verticalAccumulator, AddressPillGestureSpec.SWIPE_UP_DP.dp.toPx())) {
                        haptic()
                        currentSwipeUp()
                    }
                    verticalAccumulator = 0f
                },
                onDragCancel = { verticalAccumulator = 0f },
                onVerticalDrag = { _, dragAmount -> verticalAccumulator += dragAmount }
            )
        }
        .pointerInput(swipeTabsEnabled) {
            if (!swipeTabsEnabled) return@pointerInput
            detectHorizontalDragGestures(
                onDragStart = { horizontalAccumulator = 0f },
                onDragEnd = {
                    when (AddressPillGestureSpec.tabSwipe(horizontalAccumulator, AddressPillGestureSpec.TAB_SWIPE_DP.dp.toPx())) {
                        -1 -> { haptic(); currentPrev() }
                        1 -> { haptic(); currentNext() }
                        else -> Unit
                    }
                    horizontalAccumulator = 0f
                },
                onDragCancel = { horizontalAccumulator = 0f },
                onHorizontalDrag = { _, dragAmount -> horizontalAccumulator += dragAmount }
            )
        }
        .combinedClickable(
            onClick = { currentClick() },
            onLongClick = { currentLongClick() }
        )
}
