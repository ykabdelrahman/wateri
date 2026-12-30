package com.wateri.core.designsystem.achievement

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.achievement.AchievementId

/** Enamel pins. A tinted blank and a progress arc become a gold-edged medal when earned. */
@Composable
fun AchievementBadge(
    id: AchievementId,
    unlocked: Boolean,
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
) {
    val colors = WateriTheme.colors
    val art = remember(id) { AchievementBadges.forId(id) }
    val accent = when (art.tone) {
        BadgeTone.WATER -> Color(0xFF1871DA)
        BadgeTone.TEAL -> Color(0xFF02857E)
        BadgeTone.VIOLET -> Color(0xFF7153CE)
        BadgeTone.GOLD -> Color(0xFFCA6D28)
        BadgeTone.CORAL -> Color(0xFFD9475A)
    }
    val ink = if (unlocked) Color.White else lerp(colors.textMuted, accent, 0.22f)
    val metal = if (unlocked) Color(0xFFFFCE62) else lerp(colors.surfaceVariant, accent, 0.13f)
    val rim = if (unlocked) Color(0xFF143652) else lerp(colors.divider, accent, 0.32f)
    val centerFill = if (unlocked) accent else lerp(colors.card, accent, 0.08f)
    val side = size * 0.79f
    // One texture per pin, so that scrolling the collection does not rasterise the shapes again.
    val still = Modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    Box(modifier.size(size).then(still), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val length = this.size.minDimension
            val diameter = length * 0.8f
            val path = art.shape.path(diameter)
            val edge = Stroke(length * 0.025f, join = StrokeJoin.Round)
            if (!unlocked && progress > 0f) {
                val width = length * 0.048f
                val corner = Offset(width / 2f, width / 2f)
                val arc = Size(length - width, length - width)
                drawArc(colors.track, 0f, 360f, false, corner, arc, style = Stroke(width))
                drawArc(
                    colors.primary,
                    -90f,
                    progress.coerceIn(0f, 1f) * 360f,
                    false,
                    corner,
                    arc,
                    style = Stroke(width, cap = StrokeCap.Round),
                )
            }
            val start = (length - diameter) / 2f
            translate(start, start) {
                translate(0f, length * 0.038f) {
                    drawPath(path, if (unlocked) Color(0xFFEA8E3C) else rim)
                    drawPath(path, rim, style = edge)
                }
                drawPath(path, metal)
                drawPath(path, rim, style = edge)
                scale(0.81f, Offset(diameter / 2f, diameter / 2f)) {
                    drawPath(path, centerFill)
                    if (unlocked) {
                        drawPath(
                            path,
                            Brush.verticalGradient(
                                listOf(Color(0x45FFFFFF), Color.Transparent),
                                endY = diameter * 0.65f,
                            ),
                        )
                    }
                    drawPath(path, rim, style = Stroke(length * 0.022f, join = StrokeJoin.Round))
                }
            }
            if (unlocked) {
                glint(Offset(length * 0.83f, length * 0.2f), length * 0.085f)
                glint(Offset(length * 0.13f, length * 0.72f), length * 0.06f)
            }
        }
        BadgeFace(art, ink, side)
    }
}

private fun DrawScope.glint(center: Offset, r: Float) {
    translate(center.x, center.y) {
        val star = Path().apply {
            moveTo(0f, -r * 1.3f)
            quadraticTo(r * 0.1f, -r * 0.2f, r, 0f)
            quadraticTo(r * 0.1f, r * 0.2f, 0f, r * 1.3f)
            quadraticTo(-r * 0.1f, r * 0.2f, -r, 0f)
            quadraticTo(-r * 0.1f, -r * 0.2f, 0f, -r * 1.3f)
        }
        drawPath(star, Color(0xFFFFDB71))
        drawPath(star, Color(0xFF143652), style = Stroke(r * 0.22f, join = StrokeJoin.Round))
    }
}

@Composable
private fun BadgeFace(art: BadgeArt, ink: Color, side: Dp) {
    val numeralSize = with(LocalDensity.current) { (side * if (art.wreath) 0.3f else 0.28f).toSp() }
    val numeralStyle = WateriTheme.typography.numberMedium.copy(
        fontSize = numeralSize,
        lineHeight = numeralSize,
        fontWeight = FontWeight.ExtraBold,
        color = ink,
    )
    when {
        art.numeral == null ->
            Icon(painterResource(art.glyph), null, Modifier.size(side * 0.44f), tint = ink)

        art.wreath -> Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(art.glyph), null, Modifier.size(side * 0.7f), tint = ink)
            Text(art.numeral, style = numeralStyle, modifier = Modifier)
        }

        else -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(painterResource(art.glyph), null, Modifier.size(side * 0.24f), tint = ink)
            Text(art.numeral, style = numeralStyle)
        }
    }
}

/** Family colourways; [BadgeTone.WATER] follows the theme accent so badges match the chosen theme. */
@ThemePreviews
@Composable
private fun AchievementBadgeCatalogPreview() = PreviewSurface {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AchievementId.entries.forEach { AchievementBadge(it, unlocked = true, progress = 1f, size = 56.dp) }
        AchievementId.entries.forEach { AchievementBadge(it, unlocked = false, progress = 0.4f, size = 56.dp) }
    }
}
