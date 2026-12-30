package com.wateri.core.designsystem.visual

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.wateri.core.designsystem.theme.WateriTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Piece(
    val x: Float,
    val vx: Float,
    val vy: Float,
    val spin: Float,
    val wobble: Float,
    val color: Color,
    val round: Boolean,
    val delay: Float,
)

private val defaultConfetti = listOf(
    Color(0xFF3498DB),
    Color(0xFF5BB8F5),
    Color(0xFF2ECC71),
    Color(0xFFFFC94D),
    Color(0xFFFF7A9A),
    Color(0xFF9C86FF),
)

/**
 * One-shot confetti burst over its bounds (goal reached, first drink, achievement). Each new [trigger]
 * value replays it; `null` shows nothing. Pure Canvas physics — no asset — and it never intercepts
 * touches. Skipped entirely under reduced motion.
 */
@Composable
fun ConfettiOverlay(
    trigger: Any?,
    modifier: Modifier = Modifier,
    colors: List<Color> = defaultConfetti,
    pieces: Int = 90,
    durationMillis: Int = 2400,
    onFinished: () -> Unit = {},
) {
    if (trigger == null || WateriTheme.motion.reduced) return
    val progress = remember(trigger) { Animatable(0f) }
    val finished = rememberUpdatedState(onFinished)
    val confetti = remember(trigger, pieces) {
        val random = Random(trigger.hashCode())
        List(pieces) {
            val angle = random.nextFloat() * 1.4f - 0.7f
            val speed = 0.9f + random.nextFloat() * 0.8f
            Piece(
                x = 0.5f + (random.nextFloat() - 0.5f) * 0.3f,
                vx = sin(angle) * speed * 0.55f,
                vy = -cos(angle) * speed * 1.25f,
                spin = (random.nextFloat() - 0.5f) * 1440f,
                wobble = random.nextFloat() * 6.28f,
                color = colors[random.nextInt(colors.size)],
                round = random.nextFloat() < 0.3f,
                delay = random.nextFloat() * 0.12f,
            )
        }
    }
    LaunchedEffect(trigger) {
        progress.animateTo(1f, tween(durationMillis, easing = LinearEasing))
        finished.value()
    }
    Canvas(modifier.fillMaxSize()) {
        val t = progress.value
        val pieceSize = Size(7f * density, 11f * density)
        confetti.forEach { p ->
            val local = ((t - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (local <= 0f || local >= 1f) return@forEach
            // Launched from just above the bottom third, arcing up then falling with air drag.
            val x = size.width * (p.x + p.vx * local + 0.02f * sin(p.wobble + local * 12f))
            val y = size.height * (0.72f + p.vy * local + 1.6f * local * local)
            val alpha = if (local > 0.75f) (1f - local) / 0.25f else 1f
            translate(x, y) {
                rotate(p.spin * local, pivot = Offset.Zero) {
                    if (p.round) {
                        drawCircle(p.color.copy(alpha = alpha), radius = pieceSize.width / 2f, center = Offset.Zero)
                    } else {
                        val flip = cos(p.wobble + local * 18f)
                        drawRect(
                            p.color.copy(alpha = alpha),
                            topLeft = Offset(-pieceSize.width / 2f, -pieceSize.height * flip / 2f),
                            size = Size(pieceSize.width, pieceSize.height * flip),
                        )
                    }
                }
            }
        }
    }
}
