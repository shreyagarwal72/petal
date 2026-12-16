package com.petal.browser.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.petal.browser.predictive.LocalBlockSubPageBack
import com.petal.browser.predictive.PetalBackFrame
import com.petal.browser.predictive.PetalBackLayer
import com.petal.browser.predictive.PetalBackMotion
import com.petal.browser.predictive.PetalPredictiveJunction
import com.petal.browser.predictive.PredictiveBackState
import com.petal.browser.predictive.toInput
import com.petal.browser.ui.components.PetalSpring
import com.petal.browser.ui.components.rememberReduceMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Lets a screen's own back surface hand its dismiss action to the host that owns the gesture. */
class PetalBackOwner {
    var onBack: (() -> Unit)? = null
}

val LocalPetalBackOwner = compositionLocalOf<PetalBackOwner?> { null }

private class StackEntry(val screen: PetalScreen) {
    val owner = PetalBackOwner()
    val presence = Animatable(0f)
    var gesture by mutableStateOf(PredictiveBackState.Idle)
    var dismissedByGesture = false
    var job: Job? = null
}

class PetalStackState internal constructor() {
    /** Gesture of the only screen above the root page, used to pose the page behind it. */
    internal var rootGesture: () -> PredictiveBackState by mutableStateOf({ PredictiveBackState.Idle })
}

@Composable
fun rememberPetalStackState(): PetalStackState = remember { PetalStackState() }

private fun frameFor(state: PredictiveBackState, width: Float, height: Float, density: Float): PetalBackFrame? {
    if (!state.isActive) return null
    val style = PetalPredictiveJunction.backStyle.value
    return PetalBackMotion.frame(
        style,
        state.toInput(
            style,
            PetalPredictiveJunction.backExitDirection.value,
            PetalPredictiveJunction.isDepthBlurEnabled.value,
            width,
            height,
            density,
        ),
    )
}

private fun androidx.compose.ui.graphics.GraphicsLayerScope.pose(layer: PetalBackLayer) {
    scaleX = layer.scale
    scaleY = layer.scale
    translationX = layer.translationX
    translationY = layer.translationY
    alpha = layer.alpha
    transformOrigin = TransformOrigin(layer.originX, layer.originY)
    if (layer.cornerDp > 0.5f) {
        shape = RoundedCornerShape(layer.cornerDp.dp)
        clip = true
        shadowElevation = layer.shadowDp.dp.toPx()
    } else {
        clip = false
        shadowElevation = 0f
    }
}

/** Poses a layer as "the screen being revealed" while [above] is being dragged away. */
private fun Modifier.behindPose(above: () -> PredictiveBackState): Modifier = this
    .graphicsLayer {
        val frame = frameFor(above(), size.width, size.height, density)
        if (frame != null) {
            pose(frame.behind)
            val blur = frame.behindBlurDp.dp.toPx()
            renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Clamp) else null
        } else {
            renderEffect = null
        }
    }
    .drawWithContent {
        drawContent()
        val frame = frameFor(above(), size.width, size.height, density)
        if (frame != null && frame.behindDim > 0f) drawRect(Color.Black, alpha = frame.behindDim.coerceIn(0f, 1f))
    }

/** Apply to the browser page so it stays live behind the first screen. */
fun Modifier.petalRootBehind(state: PetalStackState): Modifier = behindPose { state.rootGesture() }

/**
 * Draws the stack above the browser page and owns the back gesture for it. Compose this before
 * anything that must take priority over screen dismissal: later handlers win.
 *
 * @param backdrop screenshot of the page, only for surfaces that cannot be transformed live.
 */
@Composable
fun PetalStackHost(
    navigator: PetalNavigator,
    state: PetalStackState,
    enabled: Boolean,
    backdrop: ImageBitmap?,
    modifier: Modifier = Modifier,
    content: @Composable (PetalScreen) -> Unit,
) {
    val stack by navigator.stack.collectAsStateWithLifecycle()
    val predictive by PetalPredictiveJunction.isPredictiveBackEnabled.collectAsStateWithLifecycle()
    val reduceMotion = rememberReduceMotion()
    val animate by rememberUpdatedState(predictive && !reduceMotion)
    val instant by rememberUpdatedState(reduceMotion)
    val scope = rememberCoroutineScope()
    val entries = remember { mutableStateListOf<StackEntry>() }

    LaunchedEffect(stack) {
        val byScreen = entries.associateBy { it.screen }
        val open = stack.map { byScreen[it] ?: StackEntry(it) }
        val leaving = entries.filter { it.screen !in stack }
        val next = open + leaving
        entries.clear()
        entries.addAll(next)

        open.forEach { entry ->
            entry.dismissedByGesture = false
            entry.gesture = PredictiveBackState.Idle
            entry.job?.cancel()
            entry.job = scope.launch {
                if (instant) entry.presence.snapTo(1f) else entry.presence.animateTo(1f, PetalSpring.calm())
            }
        }
        leaving.forEach { entry ->
            entry.job?.cancel()
            entry.job = scope.launch {
                // A committed gesture already moved it off screen; animating again would replay it.
                if (!instant && !entry.dismissedByGesture) entry.presence.animateTo(0f, PetalSpring.calm())
                entries.remove(entry)
            }
        }
    }

    val top = entries.lastOrNull { it.screen == stack.lastOrNull() }
    LaunchedEffect(top, stack.size) {
        state.rootGesture = if (top != null && stack.size == 1) ({ top.gesture }) else ({ PredictiveBackState.Idle })
    }

    PredictiveBackHandler(enabled = enabled && stack.isNotEmpty()) { events ->
        val entry = entries.lastOrNull { it.screen == navigator.top }
        if (entry == null) {
            // The flow must always be collected, even for a screen that is not composed yet.
            events.collect { }
            navigator.pop()
            return@PredictiveBackHandler
        }
        val committed = trackPetalBack(events, PetalPredictiveJunction.backStyle.value) { gesture ->
            if (animate) entry.gesture = gesture
        }
        if (committed) {
            entry.dismissedByGesture = entry.gesture.isActive
            entry.owner.onBack?.invoke() ?: navigator.remove(entry.screen)
            // The screen only stepped back inside itself, so bring it back to rest.
            if (entry.screen in navigator) {
                entry.dismissedByGesture = false
                entry.gesture = PredictiveBackState.Idle
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        // A SurfaceView web page cannot be scaled or blurred, so its screenshot stands in mid-gesture.
        if (backdrop != null && stack.size == 1 && top?.gesture?.isActive == true) {
            Image(
                bitmap = backdrop,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().behindPose { top.gesture },
            )
        }
        entries.forEachIndexed { index, entry ->
            key(entry.screen) {
                val above = entries.getOrNull(index + 1)
                val isTop = entry === top
                Box(
                    Modifier
                        .fillMaxSize()
                        .behindPose { above?.gesture ?: PredictiveBackState.Idle }
                        .graphicsLayer {
                            val frame = frameFor(entry.gesture, size.width, size.height, density)
                            if (frame != null) {
                                pose(frame.top)
                            } else {
                                val shown = entry.presence.value.coerceIn(0f, 1f)
                                alpha = shown
                                translationY = (1f - shown) * size.height / 10f
                            }
                        }
                        // Touches must not reach the page or screen underneath.
                        .pointerInput(Unit) { detectTapGestures { } }
                ) {
                    CompositionLocalProvider(
                        LocalPetalBackOwner provides entry.owner,
                        LocalBlockSubPageBack provides !isTop,
                    ) {
                        content(entry.screen)
                    }
                }
            }
        }
    }
}
