package com.wateri.core.designsystem.visual

import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import com.wateri.core.model.appearance.CharacterId
import kotlin.math.min

/**
 * One illustration pipeline for the live Compose surface and Glance bitmaps. Level is relative
 * to each animal's torso, so the spout, antennae or tentacles never count towards its capacity.
 * Keep one painter per surface, since the wave caches its paths.
 */
class CompanionPainter(id: CharacterId) {
    private val art = CharacterSilhouettes.forId(id)
    private val waves = WavePainter(inCompanion = true)
    private val glaze = Brush.verticalGradient(
        listOf(Color(0x1AFFFFFF), Color.Transparent, Color(0x16133063)),
        startY = 30f,
        endY = HEIGHT,
    )
    private val slices = slices(art.back + coat() + water() + gloss() + art.front)
    private val live = Pose()

    fun draw(
        scope: DrawScope,
        progress: Float,
        layers: List<FillLayer>,
        phase: Float = 0.6f,
        tilt: Float = 0f,
        amplitude: Float = 5f,
        blink: Float = 0f,
        swing: Float = 0f,
    ) = draw(scope, emptyList(), progress, layers, phase, tilt, amplitude, blink, swing)

    /** As above, with the parts that never move taken from [stills] of the same size. */
    internal fun draw(
        scope: DrawScope,
        stills: List<GraphicsLayer?>,
        progress: Float,
        layers: List<FillLayer>,
        phase: Float,
        tilt: Float,
        amplitude: Float,
        blink: Float,
        swing: Float,
    ) {
        if (scope.size.minDimension <= 0f) return
        live.progress = progress
        live.layers = layers
        live.phase = phase
        live.tilt = tilt
        live.amplitude = amplitude
        live.blink = blink
        live.swing = swing
        for (i in slices.indices) {
            val still = stills.getOrNull(i)
            if (still != null) scope.drawLayer(still) else slices[i].draw(scope, live)
        }
    }

    /**
     * Textures for the large still runs, in drawing order; null marks a run to draw each frame. [filled] says
     * whether there is any liquid for the coat to show through.
     */
    internal fun stills(cache: CacheDrawScope, filled: Boolean): List<GraphicsLayer?> {
        if (cache.size.minDimension <= 0f) return emptyList()
        // Its own pose, because a layer may be recorded again long after this call.
        val rest = Pose().apply {
            progress = if (filled) 1f else 0f
            layers = if (filled) listOf(FillLayer(Color.White, 1f)) else emptyList()
        }
        return slices.map { slice -> if (slice.still) cache.stillLayer { slice.draw(this, rest) } else null }
    }

    private fun Slice.draw(scope: DrawScope, pose: Pose) = with(scope) {
        val scale = min(size.width / WIDTH, size.height / HEIGHT)
        // Inset changes DrawScope.size. This also works when the parent imposes a square or
        // a wider / taller box than our preferred aspect ratio.
        inset((size.width - WIDTH) / 2, (size.height - HEIGHT) / 2) {
            withTransform({ scale(scale, scale, center) }) {
                for (i in steps.indices) steps[i].draw(this, pose)
            }
        }
    }

    private fun coat() = BodyStep(still = true) {
        clipPath(art.mask) { art.coat.forEach { it.paint(this) } }
    }

    private fun water() = BodyStep(still = false) { pose ->
        if (!pose.filled) return@BodyStep
        val body = art.bounds
        // Keep tiny pours and nearly full bodies legible, even at maximum tilt.
        val room = (min(pose.progress, 1f - pose.progress) * 5f).coerceIn(0f, 1f)
        clipPath(art.mask) {
            inset(body.left, body.top, WIDTH - body.right, HEIGHT - body.bottom) {
                waves.draw(this, pose.layers, pose.progress, pose.phase, pose.amplitude * room, pose.tilt * room)
            }
        }
    }

    private fun gloss() = BodyStep(still = true) { pose ->
        clipPath(art.mask) {
            // Let the coat pattern show through the liquid, even at the full mark.
            if (pose.filled) art.coat.forEach { it.paint(this, alpha = 0.14f) }
            drawPath(art.mask, glaze)
        }
    }

    companion object {
        private const val WIDTH = 300f
        private const val HEIGHT = 240f
        const val ASPECT = WIDTH / HEIGHT
    }
}
