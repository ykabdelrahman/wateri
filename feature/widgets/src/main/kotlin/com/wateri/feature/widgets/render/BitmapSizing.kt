package com.wateri.feature.widgets.render

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** A bitmap size in pixels; always at least 1×1. */
data class PixelSize(val width: Int, val height: Int)

/** A box in dp. */
data class DpBox(val width: Float, val height: Float)

/**
 * Sizing for widget bitmaps. RemoteViews caps the total bitmap memory of one widget update (about
 * 1.5 × screen area × 4 bytes), and a launcher may report big sizes on tablets, so every bitmap is
 * scaled down to at most [MAX_SIDE_PX] on its longer side while keeping its aspect ratio.
 */
object BitmapSizing {
    const val MAX_SIDE_PX = 720

    fun pixels(box: DpBox, density: Float, maxSide: Int = MAX_SIDE_PX): PixelSize {
        val w = max(box.width, 0f) * density
        val h = max(box.height, 0f) * density
        val longest = max(w, h)
        val scale = if (longest > maxSide) maxSide / longest else 1f
        return PixelSize(max(1, (w * scale).roundToInt()), max(1, (h * scale).roundToInt()))
    }

    /** The largest box with [aspect] (width / height) that fits inside [box]. */
    fun fit(box: DpBox, aspect: Float): DpBox {
        if (aspect <= 0f || box.width <= 0f || box.height <= 0f) return DpBox(0f, 0f)
        val width = min(box.width, box.height * aspect)
        return DpBox(width, width / aspect)
    }
}
