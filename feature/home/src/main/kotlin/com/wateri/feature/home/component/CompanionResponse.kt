package com.wateri.feature.home.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.CompanionNames
import com.wateri.core.designsystem.visual.Reaction
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.unit.Milliliters
import kotlin.math.PI
import kotlin.math.sin

/** Only a rising total triggers the response. Opening the page, changing goal or undoing a log stays quiet. */
@Composable
internal fun CompanionResponse(id: CharacterId, total: Milliliters, content: @Composable () -> Unit) {
    val reduced = WateriTheme.motion.reduced
    val reaction = CompanionNames[id].reaction
    val time = remember(id) { Animatable(1f) }
    var previous by rememberSaveable(id.value) { mutableDoubleStateOf(total.value) }
    LaunchedEffect(total, reduced, id) {
        val increase = total.value > previous
        previous = total.value
        if (increase && !reduced) {
            time.snapTo(0f)
            time.animateTo(1f, tween(760, easing = LinearEasing))
        } else {
            time.snapTo(1f)
        }
    }
    Box(
        Modifier.drawBehind {
            if (time.value < 1f) drawResponse(reaction, time.value)
        }.graphicsLayer {
            val t = time.value
            val lift = 4f * t * (1f - t)
            val bounce = sin(2 * PI * t).toFloat() * (1f - t)
            translationY = -size.height * bounce * if (reaction == Reaction.SPLASH) 0.10f else 0.06f
            rotationZ = bounce * if (reaction == Reaction.HEARTS) -7f else 4f
            scaleX = 1f + lift * 0.026f
            scaleY = scaleX
        },
    ) { content() }
}

private val heart by lazy { PathParser().parsePathString("M0 7C-15 -2 -6 -12 0 -5C6 -12 15 -2 0 7Z").toPath() }
private val star by lazy { PathParser().parsePathString("M0 -9Q1 -1 8 0Q1 1 0 9Q-1 1 -8 0Q-1 -1 0 -9Z").toPath() }

/** Three offset arcs on each side. Use the art bounds so the wake stays attached on narrow phones. */
private fun DrawScope.drawResponse(kind: Reaction, time: Float) {
    for (i in 0..5) {
        val t = (time * 1.3f - i * 0.06f).coerceIn(0f, 1f)
        if (t == 0f || t == 1f) continue
        val side = if (i % 2 == 0) 1f else -1f
        val arc = 4f * t * (1f - t)
        val x = center.x + side * size.width * (0.36f + (0.31f - i * 0.027f) * t)
        val y = size.height * if (kind == Reaction.SPLASH) {
            0.79f - arc * (0.23f + i * 0.043f)
        } else {
            0.64f - (0.53f + i * 0.024f) * t - arc * 0.10f
        }
        val radius = size.height * (if (i % 3 == 0) 0.05f else 0.034f) * arc
        translate(x, y) {
            when (kind) {
                Reaction.HEARTS, Reaction.STARS -> scale(radius / 8f, Offset.Zero) {
                    val hearts = kind == Reaction.HEARTS
                    val path = if (hearts) heart else star
                    drawPath(path, Color.White)
                    scale(0.72f, Offset.Zero) {
                        drawPath(path, if (hearts) Color(0xFFF66377) else Color(0xFFFFB020))
                    }
                }

                Reaction.SPLASH, Reaction.BUBBLES -> {
                    drawCircle(Color.White, radius, Offset.Zero)
                    drawCircle(Color(0xFF27BAEE), radius * 0.73f, Offset.Zero)
                    drawCircle(Color.White, radius * 0.27f, Offset(-0.21f, -0.23f) * radius)
                }
            }
        }
    }
}
