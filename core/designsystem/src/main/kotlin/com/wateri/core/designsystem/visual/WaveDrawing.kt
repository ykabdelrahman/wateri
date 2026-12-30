package com.wateri.core.designsystem.visual

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** One coloured band of the water, bottom-up. [fraction] is its share of the filled height. */
@Immutable
data class FillLayer(val color: Color, val fraction: Float)

/** Normalises fractions so the layers exactly fill the water column; drops empty layers. */
internal fun List<FillLayer>.normalized(): List<FillLayer> {
    val positive = filter { it.fraction > 0f }
    val total = positive.sumOf { it.fraction.toDouble() }.toFloat()
    return if (total <= 0f) emptyList() else positive.map { it.copy(fraction = it.fraction / total) }
}

private const val TWO_PI = (2 * PI).toFloat()

/** Artboard units; covers the soft edge of a clip on the smallest thumbnails. */
private const val CLIP_MARGIN = 4f

/**
 * Draws the Wateri water: stacked colour bands up to a level, a sine surface, a translucent back
 * wave and a meniscus highlight — the same drawing as [WaterFillCharacter] and [WaveFill].
 *
 * Allocation-free after warm-up: it owns and rewinds its paths and caches the normalised layers of
 * the last list it was given (pass the same list instance to keep it that way). Keep one instance
 * per visual or widget renderer; not thread-safe. Clip to your shape first: the painter covers the
 * whole draw area horizontally. For a still wave on a bitmap (app widgets) use [drawOnto].
 */
class WavePainter(private val inCompanion: Boolean = false) {
    private val back = Path()
    private val highlight = Path()
    private val bands = ArrayList<Path>()
    private var tops = FloatArray(4)
    private var stroke = Stroke(1f)
    private var lastInput: List<FillLayer>? = null
    private var stack: List<FillLayer> = emptyList()
    private val bitmapScope by lazy { CanvasDrawScope() }

    /**
     * @param layers colour bands bottom-up; fractions are relative and normalised here.
     * @param level filled share of the height, 0..1.
     * @param phase surface phase in radians (fixed for a still wave).
     * @param amplitude wave height in px.
     * @param tiltDegrees rotation of the water plane around the centre.
     */
    fun draw(
        scope: DrawScope,
        layers: List<FillLayer>,
        level: Float,
        phase: Float = 0f,
        amplitude: Float = 4f * scope.density,
        tiltDegrees: Float = 0f,
    ) {
        if (layers !== lastInput) {
            lastInput = layers
            val normalized = layers.normalized()
            // A coffee or custom near-black band must not swallow the facial features.
            stack = if (inCompanion) {
                normalized.map { layer ->
                    val light = (0.36f - layer.color.luminance()).coerceIn(0f, 0.36f)
                    layer.copy(color = lerp(layer.color, Color.White, light))
                }
            } else {
                normalized
            }
        }
        drawStack(scope, stack, level, phase, amplitude, tiltDegrees)
    }

    /** Same drawing onto a plain Android [canvas] of [size] px, e.g. a widget bitmap (clip it first). */
    fun drawOnto(
        canvas: android.graphics.Canvas,
        size: Size,
        density: Density,
        layers: List<FillLayer>,
        level: Float,
        phase: Float = 0f,
        amplitude: Float = 4f * density.density,
    ) {
        bitmapScope.draw(density, LayoutDirection.Ltr, Canvas(canvas), size) {
            draw(this, layers, level, phase, amplitude)
        }
    }

    private fun drawStack(
        scope: DrawScope,
        stack: List<FillLayer>,
        level: Float,
        phase: Float,
        amplitude: Float,
        tiltDegrees: Float,
    ) = with(scope) {
        if (level <= 0f || stack.isEmpty()) return@with
        val h = size.height
        val w = size.width
        val waterTop = if (level >= 1f) -amplitude * 2 else h * (1f - level)
        val wavelength = w * 0.9f
        // Horizontal reach needed so the rotated band still covers the box (no wasted samples untilted).
        val rad = Math.toRadians(tiltDegrees.toDouble())
        val reach = (w / 2f) * abs(cos(rad)).toFloat() + (h / 2f) * abs(sin(rad)).toFloat() + amplitude + 8f
        val from = w / 2f - reach
        val to = w / 2f + reach
        // Artwork is already in a fixed 300 x 240 coordinate space, including widget renders.
        val unit = if (inCompanion) 1f else density
        val step = 5f * unit
        if (stroke.width != 2.5f * unit) stroke = Stroke(width = 2.5f * unit)
        while (bands.size < stack.size) bands += Path()
        if (tops.size < stack.size) tops = FloatArray(stack.size)
        var boundary = h
        stack.forEachIndexed { i, layer ->
            boundary -= (h - waterTop) * layer.fraction
            tops[i] = boundary
        }
        rotate(tiltDegrees, pivot = Offset(w / 2f, h / 2f)) {
            val topColor = stack.last().color
            back.wave(
                waterTop - amplitude * 0.6f,
                amplitude * 0.8f,
                wavelength,
                phase + 2.1f,
                from,
                to,
                step,
                2f * h,
            )
            drawPath(back, topColor.copy(alpha = 0.35f))
            for (i in stack.indices.reversed()) {
                val isTop = i == stack.lastIndex
                val amp = if (isTop) amplitude else amplitude * 0.35f
                val length = if (isTop) wavelength else wavelength * 1.6f
                val p = if (isTop) phase else phase * 0.6f + i
                bands[i].wave(tops[i], amp, length, p, from, to, step, 2f * h)
                drawPath(bands[i], stack[i].color)
            }
            if (inCompanion) {
                val float = sin(phase) * h * 0.018f
                pearl(w * 0.021f, Offset(w * 0.17f, h * 0.62f + float), amplitude)
                pearl(w * 0.012f, Offset(w * 0.22f, h * 0.69f + float), amplitude)
                pearl(w * 0.016f, Offset(w * 0.74f, h * 0.8f - float), amplitude)
                pearl(w * 0.023f, Offset(w * 0.83f, h * 0.35f + float), amplitude)
            }
            highlight.wave(waterTop, amplitude, wavelength, phase, from, to, step, bottom = null)
            drawPath(highlight, Color.White.copy(alpha = 0.66f), style = stroke)
        }
    }

    /** A bubble under the top band's surface. Only one that breaks the surface pays for a clip to the wave. */
    private fun DrawScope.pearl(radius: Float, center: Offset, amplitude: Float) {
        val top = stack.lastIndex
        val reach = radius + amplitude + CLIP_MARGIN
        val color = Color.White.copy(alpha = 0.54f)
        when {
            center.y - reach > tops[top] -> drawCircle(color, radius, center)
            center.y + reach < tops[top] -> Unit
            else -> clipPath(bands[top]) { drawCircle(color, radius, center) }
        }
    }
}

/** Rewinds this path into a sine-topped band from [top] down to [bottom] (open line if null). */
private fun Path.wave(
    top: Float,
    amplitude: Float,
    wavelength: Float,
    phase: Float,
    from: Float,
    to: Float,
    step: Float,
    bottom: Float?,
) {
    rewind()
    val k = TWO_PI / wavelength
    moveTo(from, top + amplitude * sin(phase + from * k))
    var x = from + step
    while (x < to) {
        lineTo(x, top + amplitude * sin(phase + x * k))
        x += step
    }
    lineTo(to, top + amplitude * sin(phase + to * k))
    if (bottom != null) {
        lineTo(to, bottom)
        lineTo(from, bottom)
        close()
    }
}
