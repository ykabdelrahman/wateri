package com.wateri.feature.history.chart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/** One donut segment: its colour and share of the whole (shares should sum to 1). */
@Immutable
data class DonutSegment(val color: Color, val fraction: Float)

/**
 * Part-to-whole ring for ≤ 6 segments, clockwise from 12 o'clock, separated by a 2 dp surface gap (no
 * strokes around marks). Sweeps in when [animationKey] changes. [center] hosts the total.
 */
@Composable
fun DonutChart(
    segments: List<DonutSegment>,
    animationKey: Any,
    modifier: Modifier = Modifier,
    size: Dp = 136.dp,
    thickness: Dp = 16.dp,
    center: @Composable BoxScope.() -> Unit = {},
) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val sweep = remember(animationKey) { Animatable(if (motion.reduced) 1f else 0f) }
    LaunchedEffect(animationKey) { sweep.animateTo(1f, tween(SWEEP_MS, easing = motion.easeOut)) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = thickness.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            if (segments.isEmpty()) {
                drawArc(colors.track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                return@Canvas
            }
            // A 2 dp gap measured on the ring's centre line, expressed in degrees.
            val radius = arcSize.width / 2f
            val gapDegrees = if (segments.size > 1) Math.toDegrees((2.dp.toPx() / radius).toDouble()).toFloat() else 0f
            var start = -90f
            segments.forEach { segment ->
                val full = segment.fraction * 360f * sweep.value
                val drawn = (full - gapDegrees).coerceAtLeast(0f)
                if (drawn > 0f) drawArc(segment.color, start, drawn, false, topLeft, arcSize, style = Stroke(stroke))
                start += full
            }
        }
        center()
    }
}

private const val SWEEP_MS = 700
