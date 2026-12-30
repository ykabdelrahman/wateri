package com.wateri.core.designsystem.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import com.wateri.core.designsystem.theme.WateriTheme

/** The icon picker, editor, journal and quick buttons use exactly the same glassware. */
@Composable
fun DrinkIllustration(key: String, color: Color, modifier: Modifier = Modifier, tallWater: Boolean = false) {
    val canonical = WateriIcons.canonicalKey(key)
    if (canonical in WateriIcons.retiredKeys) {
        Box(modifier.background(color, WateriTheme.shapes.circle), contentAlignment = Alignment.Center) {
            val tint = if (color.luminance() > 0.25f) Color(0xFF102E41) else Color.White
            Icon(painterResource(WateriIcons.forKey(key)), null, Modifier.fillMaxSize(0.7f), tint = tint)
        }
        return
    }
    val painter = remember(canonical, tallWater) { DrinkPainter(canonical, tallWater) }
    val dark = WateriTheme.colors.isDark
    Canvas(modifier) { painter.draw(this, color, dark) }
}

/** A vector illustration, also suitable for rasterising in a widget or launcher shortcut. */
class DrinkPainter(key: String, tallWater: Boolean = false) {
    private val variant = WateriIcons.canonicalKey(key)
    private val glass = when (variant) {
        "small_water" -> if (tallWater) Vessel.Bottle else Vessel.Glass
        "glass", "iced" -> Vessel.Tumbler
        "shot" -> Vessel.Shot
        "bottle" -> Vessel.Bottle
        "sports" -> Vessel.Sports
        "thermos" -> Vessel.Thermos
        "pitcher" -> Vessel.Pitcher
        "tea", "coffee", "hot_chocolate" -> Vessel.Mug
        "mug" -> Vessel.Latte
        "espresso" -> Vessel.Espresso
        "juice", "large_cup", "boba" -> Vessel.Straw
        "smoothie" -> Vessel.Slush
        "protein_shake" -> Vessel.Shaker
        "coconut" -> Vessel.Coconut
        "milk", "carton" -> Vessel.Milk
        "soda", "can", "energy" -> Vessel.Can
        "green_tea", "soup" -> Vessel.Bowl
        else -> Vessel.Glass
    }

    fun draw(scope: DrawScope, color: Color, dark: Boolean = false) = with(scope) {
        val ink = if (dark) Color(0xFFDDF3FF) else outline
        val factor = size.minDimension / 48f
        withTransform({
            translate((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(glass.body, Color(0xFFE3F6FF))
            clipPath(glass.body) {
                drawPath(glass.drink, color)
                drawPath(shade, Color(0x2B0B405D))
                drawPath(glass.reflection, Color.White.copy(alpha = 0.82f), style = stroke)
            }
            drawPath(glass.body, ink, style = stroke)
            drawPath(glass.trim, ink, style = stroke)
            when (glass) {
                Vessel.Straw -> detail(lid, lerp(color, Color.White, 0.55f), ink, stroke)
                Vessel.Mug, Vessel.Espresso, Vessel.Bowl -> drawPath(steam, ink, style = line)
                Vessel.Bottle -> detail(cap, lerp(color, Color.White, 0.25f), ink, stroke)
                Vessel.Sports -> detail(spout, lerp(color, Color.White, 0.45f), ink, stroke)
                else -> Unit
            }
            garnish(color, ink)
        }
    }

    private fun DrawScope.garnish(color: Color, ink: Color) {
        when (variant) {
            "small_water", "sparkling" -> if (glass == Vessel.Glass) {
                drawCircle(Color.White, 2.2f, Offset(28f, 30f))
                drawCircle(Color.White, 1.5f, Offset(25f, 35f))
                if (variant == "sparkling") {
                    drawCircle(ink, 2f, Offset(24f, 4f))
                    drawCircle(ink, 1.6f, Offset(32f, 2f))
                    drawCircle(Color.White, 3f, Offset(20f, 24f))
                }
            }

            "water", "milk" -> {
                drawCircle(Color(0xFFFFFDF6), 7.1f, Offset(23f, 28f))
                drawPath(drop, color)
            }

            "tea" -> detail(bag, Color(0xFFFFDA6E))

            "green_tea" -> detail(leaf, Color(0xFFACE476))

            "soup" -> {
                drawPath(spoon, ink, style = stroke)
                drawCircle(Color(0xFFFCC868), 3.5f, Offset(24f, 34f))
            }

            "hot_chocolate" -> detail(cream, Color(0xFFFFF2D2))

            "boba" -> for (i in 0..2) drawCircle(Color(0xFF473229), 2.5f, Offset(18f + i * 6, 36f - (i % 2) * 5))

            "smoothie" -> drawPath(berry, Color(0xFFFFE6E0))

            "iced" -> detail(ice, Color(0xC0E6F7FF))

            "soda" -> {
                drawCircle(Color.White, 3f, Offset(28f, 20f))
                drawCircle(Color.White, 4f, Offset(22f, 29f))
            }

            "energy" -> detail(bolt, Color(0xFFFFDB58))

            "lemonade", "juice" -> {
                drawCircle(if (variant == "juice") Color(0xFFFFAB43) else Color(0xFFFFE65A), 8f, Offset(34f, 13f))
                drawCircle(outline, 8f, Offset(34f, 13f), style = line)
                drawPath(slice, Color.White, style = line)
            }
        }
    }

    private fun DrawScope.detail(path: Path, fill: Color, edge: Color = outline, pen: Stroke = line) {
        drawPath(path, fill)
        drawPath(path, edge, style = pen)
    }

    private companion object {
        val outline = Color(0xFF123D58)
        val stroke = Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val line = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val shade = vesselPath("M3 32Q29 46 35 17H46V46H3Z")
        val lid = vesselPath("M9 11H39Q44 11 42 17H6Q4 11 9 11Z")
        val steam = vesselPath("M15 11Q18 9 15 7Q13 5 16 3M24 11Q27 9 24 7Q22 5 25 3")
        val spoon = vesselPath("M30 19L40 6")
        val bag = vesselPath("M26 16V24L22 27V33H30V27L26 24")
        val leaf = vesselPath("M17 36Q16 24 31 24Q31 38 17 36L24 30")
        val cap = vesselPath("M16 4H32V10H16Z")
        val spout = vesselPath("M11 8H37V14H11Z")
        val drop = vesselPath("M23 22Q14 32 23 33Q32 32 23 22Z")
        val bolt = vesselPath("M26 14L16 27H23L21 36L32 22H25Z")
        val ice = vesselPath("M14 18L23 16L25 24L16 26ZM26 24L34 26L32 34L24 32Z")
        val berry = vesselPath("M21 27Q22 22 27 26Q32 22 33 27Q33 31 27 35Q21 31 21 27Z")
        val slice = vesselPath("M34 8V18M30 11L38 15M30 15L38 11")
        val cream = vesselPath("M6 18Q3 11 11 10Q14 6 21 4Q21 9 29 10Q36 11 34 18Q30 23 24 18Q19 23 14 18Q9 22 6 18Z")
    }
}
