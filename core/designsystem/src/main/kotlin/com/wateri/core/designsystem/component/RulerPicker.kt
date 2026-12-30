package com.wateri.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Horizontal tick ruler (weight picker). Drag or fling; it decays and snaps to the nearest [step].
 * [onValueChange] fires once per step crossed, so the caller's readout ("75.4 kg") ticks live.
 * No haptics: the visual snap is the feedback. Major ticks every [majorEvery] steps carry labels.
 */
@Composable
fun RulerPicker(
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    step: Float = 0.1f,
    majorEvery: Int = 10,
    tickSpacing: Dp = 10.dp,
    labelFormatter: (Float) -> String = { it.roundToInt().toString() },
) {
    val colors = WateriTheme.colors
    val typography = WateriTheme.typography
    val spacingPx = with(LocalDensity.current) { tickSpacing.toPx() }
    val maxIndex = ((range.endInclusive - range.start) / step).roundToInt()
    fun indexOf(v: Float) = ((v.coerceIn(range) - range.start) / step).roundToInt()
    fun valueAt(index: Int) = range.start + index * step

    val offset = remember { Animatable(indexOf(value) * spacingPx) }
    val scope = rememberCoroutineScope()
    val latestOnChange = rememberUpdatedState(onValueChange)
    val latestValue = rememberUpdatedState(value)
    val measurer = rememberTextMeasurer()

    // Follow external changes (e.g. kg ↔ lbs) when the user isn't touching the ruler.
    LaunchedEffect(value, spacingPx) {
        val target = indexOf(value) * spacingPx
        if (!offset.isRunning && (offset.value / spacingPx).roundToInt() != indexOf(value)) offset.snapTo(target)
    }
    LaunchedEffect(spacingPx, maxIndex) {
        offset.updateBounds(0f, maxIndex * spacingPx)
        snapshotFlow { (offset.value / spacingPx).roundToInt().coerceIn(0, maxIndex) }
            .collect { index -> if (index != indexOf(latestValue.value)) latestOnChange.value(valueAt(index)) }
    }

    fun snapToNearest(velocity: Float) = scope.launch {
        val decayed = exponentialDecay<Float>(frictionMultiplier = 1.6f).calculateTargetValue(offset.value, velocity)
        val target = ((decayed / spacingPx).roundToInt().coerceIn(0, maxIndex)) * spacingPx
        offset.animateTo(target, spring(dampingRatio = 1f, stiffness = 140f), initialVelocity = velocity)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .draggable(
                state = rememberDraggableState { delta -> scope.launch { offset.snapTo(offset.value - delta) } },
                orientation = Orientation.Horizontal,
                onDragStopped = { velocity -> snapToNearest(-velocity) },
            )
            .semantics {
                stateDescription = labelFormatter(value)
                progressBarRangeInfo = ProgressBarRangeInfo(value, range, maxIndex - 1)
                setProgress { target ->
                    scope.launch { offset.snapTo(indexOf(target) * spacingPx) }
                    true
                }
            },
    ) {
        val center = size.width / 2f
        val first = ((offset.value - center) / spacingPx).toInt().coerceAtLeast(0)
        val last = ((offset.value + center) / spacingPx).toInt().plus(1).coerceAtMost(maxIndex)
        for (i in first..last) {
            val x = center + i * spacingPx - offset.value
            val major = i % majorEvery == 0
            val half = majorEvery % 2 == 0 && i % (majorEvery / 2) == 0
            val tickHeight = when {
                major -> 64.dp.toPx()
                half -> 44.dp.toPx()
                else -> 30.dp.toPx()
            }
            drawLine(
                color = if (major) colors.textMuted else colors.outline,
                start = Offset(x, 8.dp.toPx()),
                end = Offset(x, 8.dp.toPx() + tickHeight),
                strokeWidth = if (major) 2.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            if (major) {
                val layout = measurer.measure(
                    labelFormatter(valueAt(i)),
                    typography.caption.copy(color = colors.textMuted),
                )
                drawText(layout, topLeft = Offset(x - layout.size.width / 2f, 82.dp.toPx()))
            }
        }
        drawLine(
            color = colors.primary,
            start = Offset(center, 0f),
            end = Offset(center, 80.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawEdgeFade()
    }
}
