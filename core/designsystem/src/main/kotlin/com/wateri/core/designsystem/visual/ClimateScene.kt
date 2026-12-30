package com.wateri.core.designsystem.visual

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.profile.Climate

/** Three small landscape prints with a common horizon. */
@Composable
fun ClimateScene(climate: Climate, modifier: Modifier = Modifier) {
    val dark = WateriTheme.colors.isDark
    Crossfade(
        climate,
        modifier.aspectRatio(3f).clip(WateriTheme.shapes.large),
        WateriTheme.motion.standard(),
        label = "season",
    ) { weather ->
        val scape = when (weather) {
            Climate.TEMPERATE -> Landscapes.cove
            Climate.HOT -> Landscapes.dunes
            Climate.COLD -> Landscapes.peaks
        }
        val sky = Brush.verticalGradient(listOf(scape.sky, scape.light), endY = 94f)
        Canvas(Modifier.fillMaxSize()) {
            withTransform({ scale(size.width / 360f, size.height / 120f, Offset.Zero) }) {
                drawRect(sky, size = Size(360f, 120f))
                val sun = Offset(if (weather == Climate.HOT) 190f else 255f, 40f)
                val radius = if (weather == Climate.HOT) 31f else 20f
                drawCircle(scape.sun.copy(alpha = 0.25f), radius + 9f, sun)
                drawCircle(scape.sun, radius, sun)
                drawPath(Landscapes.cloud, Color(0xD6FFFFFF))
                drawPath(Landscapes.swifts, Color(0xFF276289), style = Stroke(2.5f, cap = StrokeCap.Round))
                scape.planes.forEach { (color, path) -> drawPath(path, color) }
                if (dark) drawRect(Color(0x32052C4D), size = Size(360f, 120f))
            }
        }
    }
}

private object Landscapes {
    private fun path(data: String) = PathParser().parsePathString(data).toPath()

    private fun plane(color: Long, data: String) = Color(color) to path(data)

    val cloud = path(
        "M0 19Q20 18 24 37Q41 29 52 44Q66 39 74 51H0Z " +
            "M360 13Q339 8 334 27Q314 18 306 37Q289 33 277 48H360Z",
    )
    val swifts = path("M82 23Q90 23 92 31Q95 24 102 23 M107 14Q112 14 114 19Q116 13 122 13")
    data class Scene(
        val sky: Color,
        val light: Color,
        val sun: Color,
        val planes: List<Pair<Color, androidx.compose.ui.graphics.Path>>,
    )

    val cove = Scene(
        Color(0xFF8ED9F6),
        Color(0xFFF6FFFF),
        Color(0xFFFFBD4C),
        listOf(
            plane(0xFF89D3C7, "M0 67Q67 5 140 62Q180 36 223 63Q273 84 302 55T360 43V120H0Z"),
            plane(0xFF44AB98, "M0 40Q54 39 120 78Q192 48 250 69T360 59V120H0Z"),
            plane(0xFF32AFCA, "M0 72Q94 61 180 81Q264 59 360 73V120H0Z"),
            plane(0xFF6BD7E1, "M0 89Q98 75 172 92Q235 108 360 78V120H0Z"),
            plane(0xFFF4FDF9, "M97 87H152L144 90H100Z M168 95H206L210 98H172Z M208 78H237L231 81H205Z"),
            plane(0xFF137C75, "M0 64Q78 64 135 120H0Z M241 120Q321 71 360 76V120Z"),
            plane(0xFF0C5A5D, "M18 104Q-3 61 19 67Q33 71 34 106Q47 56 59 83Q62 90 44 112L94 120H0V99Z"),
            plane(0xFFFFAC79, "M317 120Q305 80 325 93L328 109Q330 58 343 77Q349 83 342 105Q364 88 356 109L345 120Z"),
        ),
    )

    val dunes = Scene(
        Color(0xFFFFB681),
        Color(0xFFFFF3B8),
        Color(0xFFFFF2AC),
        listOf(
            plane(0xFFFFC261, "M0 79Q56 39 117 65T222 71Q304 37 360 59V120H0Z"),
            plane(0xFFF59A44, "M0 52Q65 46 145 89T289 100L360 73V120H0Z"),
            plane(0xFFDC6D44, "M0 118Q78 92 180 100T360 62V120H0Z"),
            plane(0xFFFFCB73, "M0 74Q46 64 128 115Q199 111 251 86Q314 60 360 67Q301 75 206 120H0Z"),
            plane(
                0xFF2E7A70,
                "M41 108V90Q26 89 26 77V62Q30 52 35 62V74Q36 80 41 79V42Q48 33 54 42V70Q60 71 61 64V52Q66 46 71 52V66Q71 80 54 81V108Z",
            ),
            plane(0xFFA44D45, "M0 99Q56 86 141 120H0Z M281 120Q324 92 360 96V120Z"),
        ),
    )

    val peaks = Scene(
        Color(0xFF9EBCFA),
        Color(0xFFECFAFF),
        Color(0xFFFFEDAC),
        listOf(
            plane(0xFFA6CDE9, "M0 82L81 33L119 72L157 61L212 75L276 47L360 76V120H0Z"),
            plane(0xFF5591C4, "M28 97L138 16L220 100L278 77L319 55L360 61V120H0Z"),
            plane(0xFFF9FEFF, "M87 54L138 16L180 59L144 42L127 59L121 42Z M55 49L81 33L97 50L79 44L71 52L69 43Z"),
            plane(0xFFDBF5FF, "M0 79Q78 71 158 90T360 68V120H0Z"),
            plane(0xFF82BCD8, "M0 101Q95 115 195 92T360 95V120H0Z"),
            plane(
                0xFF265C88,
                "M10 114L20 84H14L24 64L34 84H28L39 114Z M269 112L283 83H276L292 53L307 83H300L315 112Z M324 113L335 89H331L343 62L359 89H353L360 113Z",
            ),
            plane(0xFFFFFFFF, "M0 101Q63 99 124 115Q257 83 360 110V120H0Z"),
        ),
    )
}
