package com.wateri.core.designsystem.achievement

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/** Silhouette of each [MedallionShape], fitted into [size] and centred. */
internal object MedallionPaths {
    fun of(shape: MedallionShape, size: Size): Path {
        val center = Offset(size.width / 2f, size.height / 2f)
        val r = min(size.width, size.height) / 2f
        return when (shape) {
            MedallionShape.COIN -> Path().apply { addOval(Rect(center, r)) }

            MedallionShape.HEXAGON -> rounded(polygon(center, r, sides = 6, start = -90f), r * 0.18f)

            MedallionShape.ROSETTE -> rounded(star(center, r, r * 0.88f, points = 12), r * 0.12f)

            MedallionShape.SEAL -> rounded(star(center, r, r * 0.84f, points = 16), r * 0.05f)

            MedallionShape.SQUIRCLE -> Path().apply {
                val side = r * 1.76f
                addRoundRect(
                    RoundRect(
                        center.x - side / 2,
                        center.y - side / 2,
                        center.x + side / 2,
                        center.y + side / 2,
                        CornerRadius(side * 0.3f),
                    ),
                )
            }

            MedallionShape.SHIELD -> shield(center, r)
        }
    }

    private fun polygon(center: Offset, radius: Float, sides: Int, start: Float): List<Offset> = (0 until sides).map {
        val angle = (start + it * 360f / sides) * PI.toFloat() / 180f
        Offset(center.x + radius * cos(angle), center.y + radius * sin(angle))
    }

    private fun star(center: Offset, outer: Float, inner: Float, points: Int): List<Offset> = (0 until points * 2).map {
        val radius = if (it % 2 == 0) outer else inner
        val angle = (-90f + it * 180f / points) * PI.toFloat() / 180f
        Offset(center.x + radius * cos(angle), center.y + radius * sin(angle))
    }

    /** Closed polygon through [points] with each corner rounded by a quadratic curve of [radius]. */
    private fun rounded(points: List<Offset>, radius: Float): Path = Path().apply {
        points.indices.forEach { i ->
            val previous = points[(i - 1 + points.size) % points.size]
            val corner = points[i]
            val next = points[(i + 1) % points.size]
            val entry = toward(corner, previous, radius)
            val exit = toward(corner, next, radius)
            if (i == 0) moveTo(entry.x, entry.y) else lineTo(entry.x, entry.y)
            quadraticTo(corner.x, corner.y, exit.x, exit.y)
        }
        close()
    }

    /** The point [distance] away from [from] toward [to], capped at half the edge. */
    private fun toward(from: Offset, to: Offset, distance: Float): Offset {
        val length = hypot(to.x - from.x, to.y - from.y)
        val t = min(distance, length / 2f) / length
        return Offset(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t)
    }

    /** Heraldic shield: flat-ish top with soft shoulders, curving to a point at the bottom. */
    private fun shield(center: Offset, r: Float): Path = Path().apply {
        val top = center.y - r * 0.92f
        val left = center.x - r * 0.84f
        val right = center.x + r * 0.84f
        moveTo(center.x, top)
        cubicTo(center.x + r * 0.32f, top + r * 0.16f, right - r * 0.12f, top + r * 0.12f, right, top + r * 0.2f)
        cubicTo(
            right + r * 0.04f,
            center.y + r * 0.42f,
            center.x + r * 0.46f,
            center.y + r * 0.78f,
            center.x,
            center.y + r,
        )
        cubicTo(
            center.x - r * 0.46f,
            center.y + r * 0.78f,
            left - r * 0.04f,
            center.y + r * 0.42f,
            left,
            top + r * 0.2f,
        )
        cubicTo(left + r * 0.12f, top + r * 0.12f, center.x - r * 0.32f, top + r * 0.16f, center.x, top)
        close()
    }
}

/** Sizes are given in px; convenience for callers holding a square side. */
internal fun MedallionShape.path(side: Float): Path = MedallionPaths.of(this, Size(side, side))
