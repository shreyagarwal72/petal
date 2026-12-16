package com.petal.browser.navigation

import androidx.activity.BackEventCompat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import com.petal.browser.predictive.PetalBackStyle
import com.petal.browser.predictive.PredictiveBackState
import com.petal.browser.ui.components.PetalSpring
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Drives one predictive back gesture: follows the finger, then settles to 1 (commit) or back to 0
 * (cancel). Every surface uses this so the motion is identical everywhere.
 *
 * @return true when the system committed the back, false when the user cancelled.
 */
suspend fun trackPetalBack(
    events: Flow<BackEventCompat>,
    style: PetalBackStyle,
    liveUnderlay: () -> Boolean = { false },
    onStart: (BackEventCompat) -> Unit = {},
    publish: (PredictiveBackState) -> Unit,
): Boolean {
    var state = PredictiveBackState.Idle
    fun emit(next: PredictiveBackState) {
        state = next
        publish(next)
    }

    var started = false
    var initialTouchY = 0f
    var lastProgress = 0f
    var lastNanos = 0L
    var velocity = 0f
    var underlay = false

    try {
        events.collect { event ->
            val now = System.nanoTime()
            if (!started) {
                started = true
                initialTouchY = event.touchY
                lastProgress = event.progress
                lastNanos = now
                onStart(event)
                underlay = liveUnderlay()
            } else {
                val dt = (now - lastNanos) / 1_000_000_000f
                if (dt > 0.001f) {
                    velocity = velocity * 0.5f + ((event.progress - lastProgress) / dt) * 0.5f
                    lastProgress = event.progress
                    lastNanos = now
                }
            }
            emit(
                PredictiveBackState(
                    isActive = true,
                    progress = event.progress,
                    swipeEdge = event.swipeEdge,
                    liveUnderlay = underlay,
                    touchY = event.touchY,
                    initialTouchY = initialTouchY,
                    releaseVelocity = velocity,
                )
            )
        }
    } catch (_: CancellationException) {
        // The gesture's job is already cancelled here, so the return animation must opt out of it.
        withContext(NonCancellable) {
            val from = state.progress
            val back = Animatable(from)
            back.animateTo(0f, if (style.usesSpringCommit) PetalSpring.bouncy() else PetalSpring.quick()) {
                emit(state.copy(committing = false, progress = value.coerceIn(0f, 1f)))
            }
            emit(PredictiveBackState.Idle)
        }
        return false
    }

    // A button or 3-button back arrives with no progress events: nothing to settle.
    if (!started) return true

    val release = state.progress
    emit(state.copy(committing = true, releaseProgress = release, settleTime = 0f))
    if (style.usesSpringCommit) {
        val settle = Animatable(release).apply { updateBounds(0f, 1f) }
        settle.animateTo(1f, PetalSpring.quick(), initialVelocity = velocity.coerceIn(0f, 6f)) {
            val time = ((value - release) / (1f - release).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            emit(state.copy(progress = value, settleTime = time))
        }
    } else {
        Animatable(0f).animateTo(1f, tween(style.commitDurationMs, easing = LinearEasing)) {
            val eased = style.commitEasing.transform(value)
            emit(state.copy(progress = release + (1f - release) * eased, settleTime = value))
        }
    }
    emit(state.copy(progress = 1f, settleTime = 1f))
    return true
}
