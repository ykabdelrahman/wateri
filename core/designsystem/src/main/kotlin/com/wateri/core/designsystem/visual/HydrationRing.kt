package com.wateri.core.designsystem.visual

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme

/** One drink's arc. [fraction] is its share of the *goal* (the full circle = 100 %). */
@Immutable
data class RingSegment(val color: Color, val fraction: Float)

/**
 * The ring home layout: per-drink arcs laid end to end from 12 o'clock over a soft track. The whole
 * ring sweeps in on the fill spring whenever the total changes; [centerContent] hosts the figures.
 * Totals above 100 % stay capped at one full turn.
 */
@Composable
fun HydrationRing(
    segments: List<RingSegment>,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 18.dp,
    trackColor: Color = WateriTheme.colors.track,
    centerContent: @Composable BoxScope.() -> Unit = {},
) {
    val motion = WateriTheme.motion
    val total = segments.sumOf { it.fraction.toDouble() }.toFloat().coerceIn(0f, 1f)
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(total) {
        if (motion.reduced) sweep.snapTo(total) else sweep.animateTo(total, motion.fillSpring)
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .drawBehind {
                val stroke = strokeWidth.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(inset, inset)
                drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                val shown = sweep.value
                if (shown <= 0f || total <= 0f) return@drawBehind
                // Scale every segment so the visible sweep grows uniformly during the animation.
                val scale = shown / total
                var start = -90f
                val arcs = segments.filter { it.fraction > 0f }.map { segment ->
                    val degrees = segment.fraction.coerceAtMost(1f) * 360f * scale
                    Triple(segment.color, start, degrees).also { start += degrees }
                }.filter { it.second < 270f }
                // Draw last→first so each round cap tucks under its predecessor like beads on a string.
                arcs.asReversed().forEach { (color, from, degrees) ->
                    val clamped = degrees.coerceAtMost(270f - from)
                    drawArc(
                        color,
                        from,
                        clamped,
                        false,
                        topLeft,
                        arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            },
        contentAlignment = Alignment.Center,
        content = centerContent,
    )
}

@ThemePreviews
@Composable
private fun HydrationRingPreview() = PreviewSurface {
    val colors = WateriTheme.colors
    HydrationRing(
        segments = listOf(
            RingSegment(colors.water, 0.28f),
            RingSegment(Color(0xFF4CAF50), 0.16f),
            RingSegment(Color(0xFFF5A623), 0.07f),
        ),
        modifier = Modifier.size(240.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("51%", style = WateriTheme.typography.labelSmall, color = colors.textMuted)
            Text("1,370 ml", style = WateriTheme.typography.numberLarge, color = colors.text)
            Text("−1,330 ml", style = WateriTheme.typography.caption, color = colors.textMuted)
        }
    }
}
