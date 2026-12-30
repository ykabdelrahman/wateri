package com.wateri.core.designsystem.visual

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

/**
 * Whether a visual currently has any on-screen area. Idle loops (wave, blink, bob) run only while it
 * is true, so a screen full of visuals — or a scrolled-away one — costs no frames.
 */
@Composable
internal fun rememberOnScreen(): MutableState<Boolean> = remember { mutableStateOf(false) }

/** Updates [state] from the node's window bounds; scroll containers clip off-screen nodes to zero. */
internal fun Modifier.trackOnScreen(state: MutableState<Boolean>): Modifier = onGloballyPositioned { coordinates ->
    val bounds = coordinates.boundsInWindow()
    val visible = bounds.width > 0f && bounds.height > 0f
    if (state.value != visible) state.value = visible
}

/**
 * A 0..1 sawtooth repeating every [periodMillis] while [running]; frozen (not ticking) otherwise, and
 * resumed from where it stopped. One frame callback per loop, no allocation per frame.
 *
 * The value moves about 30 times a second: these loops are slow, run for as long as the screen is open, and every
 * change draws a frame. All loops change on the same frames, so two of them never add up to more.
 */
@Composable
internal fun rememberIdleLoop(periodMillis: Int, running: Boolean): FloatState {
    val state = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running, periodMillis) {
        if (!running) return@LaunchedEffect
        var origin = -1L
        var beat = -1L
        val resumeAt = (state.floatValue * periodMillis).toLong()
        while (true) {
            withInfiniteAnimationFrameMillis { now ->
                if (origin < 0) origin = now - resumeAt
                if (now / IDLE_FRAME_MS != beat) {
                    beat = now / IDLE_FRAME_MS
                    state.floatValue = ((now - origin) % periodMillis) / periodMillis.toFloat()
                }
            }
        }
    }
    return state
}

private const val IDLE_FRAME_MS = 33L
