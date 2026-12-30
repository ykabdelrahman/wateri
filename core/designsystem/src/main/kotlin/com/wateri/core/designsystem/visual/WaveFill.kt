package com.wateri.core.designsystem.visual

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlinx.coroutines.flow.collectLatest

/**
 * Animated water inside any [shape] (cup tiles, widget previews, the ring layout's mini glass).
 * [progress] rises on the fill spring; [layers] stack bottom-up; the surface idles only while on
 * screen and unless reduced motion is on. For the character silhouette use [WaterFillCharacter].
 */
@Composable
fun WaveFill(
    progress: Float,
    layers: List<FillLayer>,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    tiltDegrees: Float = 0f,
    amplitude: Dp = 5.dp,
    idleWave: Boolean = true,
) {
    val onScreen = rememberOnScreen()
    val state = rememberWaterMotion(progress, { tiltDegrees }, idleWave && onScreen.value)
    val painter = remember { WavePainter() }
    Canvas(modifier.trackOnScreen(onScreen).clip(shape)) {
        painter.draw(this, layers, state.level, state.phase, state.amplitude(amplitude.toPx()), state.tilt)
    }
}

/** Animated inputs of a water drawing: level on a spring, idle phase, slosh, smoothed tilt. */
internal class WaterMotionState(
    private val levelState: Animatable<Float, *>,
    private val loop: FloatState,
    private val tiltState: State<Float>,
) {
    val level: Float get() = levelState.value
    val phase: Float get() = loop.floatValue * 2f * PI.toFloat()
    val tilt: Float get() = tiltState.value

    /** Base amplitude plus a velocity-driven slosh that calms as the level settles. */
    fun amplitude(base: Float): Float = base * (1f + (abs(levelState.velocity) * 3f).coerceAtMost(1.6f))
}

/** [idle] = run the surface loop now (callers pass idleWave && on-screen). [tiltDegrees] is read off composition. */
@Composable
internal fun rememberWaterMotion(progress: Float, tiltDegrees: () -> Float, idle: Boolean): WaterMotionState {
    val motion = WateriTheme.motion
    val level = remember { Animatable(progress.coerceIn(0f, 1f)) }
    LaunchedEffect(progress) {
        val target = progress.coerceIn(0f, 1f)
        if (motion.reduced) level.snapTo(target) else level.animateTo(target, motion.fillSpring)
    }
    val loop = rememberIdleLoop(periodMillis = 3200, running = idle && !motion.reduced)
    // The sensor reports many times a second: follow it here instead of recomposing the caller for each reading.
    val latestTilt by rememberUpdatedState(tiltDegrees)
    val tilt = remember { Animatable(if (motion.reduced) 0f else tiltDegrees().coerceIn(-35f, 35f)) }
    LaunchedEffect(motion.reduced) {
        snapshotFlow { if (motion.reduced) 0f else latestTilt().coerceIn(-35f, 35f) }.collectLatest { target ->
            tilt.animateTo(target, spring(dampingRatio = 0.6f, stiffness = 80f))
        }
    }
    return remember(level, loop, tilt) { WaterMotionState(level, loop, tilt.asState()) }
}
