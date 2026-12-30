package com.wateri.feature.widgets.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.annotation.ColorInt
import androidx.core.graphics.createBitmap
import com.wateri.feature.widgets.state.WidgetBand

/**
 * The hydration ring as a bitmap, drawn like the in-app `HydrationRing`: a soft track and per-drink
 * arcs laid end to end from 12 o'clock, capped at one full turn. [segments] are shares of the goal.
 */
object RingRenderer {
    fun render(size: PixelSize, strokePx: Float, segments: List<WidgetBand>, @ColorInt track: Int): Bitmap {
        val bitmap = createBitmap(size.width, size.height)
        val canvas = Canvas(bitmap)
        val side = minOf(size.width, size.height).toFloat()
        val stroke = strokePx.coerceAtMost(side / 4f)
        val inset = stroke / 2f
        val left = (size.width - side) / 2f + inset
        val top = (size.height - side) / 2f + inset
        val oval = RectF(left, top, left + side - stroke, top + side - stroke)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = track
        }
        canvas.drawArc(oval, 0f, 360f, false, paint)
        paint.strokeCap = Paint.Cap.ROUND
        // Draw last→first so each round cap tucks under its predecessor, like the in-app ring.
        arcs(segments).asReversed().forEach { arc ->
            paint.color = arc.color
            canvas.drawArc(oval, arc.start, arc.sweep, false, paint)
        }
        return bitmap
    }

    /** Arc geometry in degrees (start at −90 = 12 o'clock); the last arc stops at one full turn. */
    internal fun arcs(segments: List<WidgetBand>): List<Arc> {
        var start = START
        return segments.filter { it.fraction > 0f }.mapNotNull { segment ->
            if (start >= END) return@mapNotNull null
            val sweep = (segment.fraction.coerceAtMost(1f) * FULL).coerceAtMost(END - start)
            Arc(segment.color, start, sweep).also { start += sweep }
        }
    }

    internal data class Arc(val color: Int, val start: Float, val sweep: Float)

    private const val START = -90f
    private const val FULL = 360f
    private const val END = START + FULL
}
