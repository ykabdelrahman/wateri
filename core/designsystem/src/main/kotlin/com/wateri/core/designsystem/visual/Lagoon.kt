package com.wateri.core.designsystem.visual

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import com.wateri.core.designsystem.theme.WateriColors
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId

/** The header can extend up to the status bar without a seam at the top of the illustration. */
val WateriColors.sky: Color get() = skyTint(isDark)

private fun skyTint(night: Boolean) = if (night) Color(0xFF102845) else Color(0xFFCEEEFF)

private const val WIDTH = 400f
private const val HEIGHT = 290f

/** An illustrated habitat at noon or at night. Decorative scenery stays out of the semantics tree. */
@Composable
fun Lagoon(
    modifier: Modifier = Modifier,
    ripples: Boolean = true,
    character: CharacterId = CharacterId.DEFAULT,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val night = WateriTheme.colors.isDark
    val painter = remember(night, character) { LagoonPainter(night, character) }
    Box(
        modifier.clipToBounds().drawWithCache {
            val scenery = stillLayer { painter.draw(this, ripples) }
            onDrawBehind { drawLayer(scenery) }
        },
        content = content,
    )
}

/** Also used for the illustrated header of the launcher widget. */
class LagoonPainter(private val night: Boolean, character: CharacterId = CharacterId.DEFAULT) {
    private val habitat = CharacterSilhouettes.forId(character).habitat
    private val scene = habitat.scene
    private val palette = if (night) scene.night else scene.day
    private val sky = Brush.verticalGradient(listOf(skyTint(night), palette.horizon), endY = 150f)
    private val ocean = Brush.verticalGradient(palette.water, startY = 163f, endY = HEIGHT)
    private val waterLight = if (night) Color(0x886BD6E5) else Color(0xA8F3FFFF)
    private val light = if (night) Color(0xFFFEF6C9) else Color(0xFFFFC253)

    fun draw(scope: DrawScope, ripples: Boolean = true) = with(scope) {
        if (size.minDimension <= 0f) return@with
        withTransform({ scale(size.width / WIDTH, size.height / HEIGHT, Offset.Zero) }) {
            drawRect(sky, size = Size(WIDTH, HEIGHT))
            val aspect = (size.width / WIDTH) / (size.height / HEIGHT)
            when (habitat) {
                Habitat.REEF -> Unit
                Habitat.ORBIT -> drawPlanet(night, aspect)
                else -> drawSky(night, light, aspect)
            }
            scene.shore.forEach { it.draw(this, night) }
            drawPath(Land.water, ocean)
            drawPath(Land.swells, waterLight.copy(alpha = if (night) 0.09f else 0.23f))
            drawPath(Land.glints, waterLight, style = Stroke(3f, cap = StrokeCap.Round))
            if (ripples) {
                drawOval(Color(0x35064979), Offset(98f, 218f), Size(204f, 23f))
                drawPath(Land.wake, waterLight, style = Stroke(3.5f, cap = StrokeCap.Round))
                drawPath(Land.wakeLight, Color.White.copy(alpha = 0.88f))
            }
            scene.foreground.forEach { it.draw(this, night) }
            if (habitat == Habitat.COVE) drawPath(Land.pearls, waterLight)
        }
    }
}

private fun DrawScope.drawPlanet(night: Boolean, aspect: Float) {
    val light = if (night) Color(0xFFFFEDCC) else Color.White
    drawPath(Land.stars, light)
    val center = Offset(69f, 62f)
    scale(minOf(1f, 1f / aspect), minOf(1f, aspect), center) {
        drawCircle(light.copy(alpha = 0.22f), 36f, center)
        drawCircle(if (night) Color(0xFFAE95FF) else Color(0xFF956BE2), 24f, center)
        drawPath(Land.saturn, if (night) Color(0xFFFF94C8) else Color(0xFFFFB286))
        drawPath(Land.orbit, light)
    }
}

private fun DrawScope.drawSky(night: Boolean, light: Color, aspect: Float) {
    // Keep the sun and moon round even in a portrait splash or a very shallow preview.
    val center = Offset(332f, 51f)
    val x = minOf(1f, 1f / aspect)
    val y = minOf(1f, aspect)
    scale(x, y, center) {
        drawCircle(light.copy(alpha = 0.13f), radius = 41f, center = center)
        drawCircle(light.copy(alpha = 0.24f), radius = 32f, center = center)
        if (night) drawPath(Land.moon, light) else drawCircle(light, radius = 23f, center = center)
    }
    if (night) {
        drawPath(Land.stars, light)
    } else {
        scale(x, y, Offset(92f, 32f)) {
            drawPath(Land.birds, Color(0xFF4E92AC), style = Stroke(3f, cap = StrokeCap.Round))
        }
    }
    drawPath(Land.clouds, if (night) Color(0x1FF1F9FF) else Color(0xF2FFFFFF))
}

/** Hand-drawn scenery in one coordinate space. Shapes are decoded when a scene first needs them. */
private object Land {
    private fun shape(data: String) = lazy { vectorPath(data) }

    val saturn by shape("M48 51Q56 35 77 40Q88 43 92 57Q62 51 54 81Q38 68 48 51Z")
    val orbit by shape(
        "M46 56C-10 106 146 42 90 50L88 46C161 31 -20 121 48 52Z",
    )
    val moon by shape("M339 28C300 25 298 77 335 76Q352 74 355 59C334 69 320 42 339 28Z")
    val stars by shape(
        "M52 18Q54 27 61 28Q54 29 52 37Q50 29 43 28Q50 27 52 18Z " +
            "M107 43L109 48L115 50L109 52L107 58L105 52L99 50L105 48Z " +
            "M260 17L262 22L268 24L262 26L260 32L258 26L252 24L258 22Z " +
            "M375 27L377 32L381 33L377 34L375 39L373 34L369 33L373 32Z " +
            "M302 69L304 76L311 78L304 80L302 87L300 80L293 78L300 76Z",
    )
    val birds by shape("M68 37Q77 36 81 44Q83 35 92 33M101 22Q108 21 111 27Q114 20 120 20")
    val clouds by shape(
        "M0 52Q21 48 30 68Q51 57 65 82Q92 80 102 93H0Z " +
            "M400 72Q382 63 366 87Q343 79 333 103Q314 98 302 112H400Z " +
            "M24 110Q33 98 49 105Q59 98 77 110Z",
    )
    val water by shape("M0 167Q63 154 143 167T303 166Q356 159 400 167V292H0Z")
    val swells by shape(
        "M0 182Q42 166 105 185T239 183Q301 205 400 172V204Q353 197 323 206Q161 242 0 207Z " +
            "M0 221Q39 201 114 244Q180 268 266 242Q354 220 400 233V270Q305 251 273 268Q90 304 0 251Z",
    )
    val glints by shape(
        "M22 176H68M80 180H88M10 201Q40 194 63 200M340 179H384M325 188H337M360 205H394 " +
            "M85 242H98M93 251H127M295 246H316M266 254H281M324 215H346",
    )
    val wake by shape(
        "M92 224Q63 244 188 245M104 215Q81 215 76 220M214 244Q296 244 310 229M295 218Q310 218 319 224",
    )
    val wakeLight by shape(
        "M87 201Q94 186 99 203L111 216Q96 208 87 201ZM66 212Q58 197 74 203L85 211Z " +
            "M291 210L300 189Q309 178 311 192Q313 199 291 210ZM316 205Q322 191 332 196Q334 203 316 205Z",
    )
    val pearls by shape(
        "M62 264a5 5 0 1 1 10 0a5 5 0 1 1 -10 0M69 251a3 3 0 1 1 6 0a3 3 0 1 1 -6 0 " +
            "M341 251a5 5 0 1 1 10 0a5 5 0 1 1 -10 0M333 232a3 3 0 1 1 6 0a3 3 0 1 1 -6 0",
    )
}
