package com.wateri.core.designsystem.visual

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.wateri.core.model.appearance.CharacterCategory

/** Vector plates from tools/designsystem/characters. Only the body holds liquid. */
internal class CharacterArt(
    val id: String,
    val category: CharacterCategory,
    val habitat: Habitat,
    val outline: String,
    waterTop: Float,
    waterBottom: Float,
    val back: List<InkPath> = emptyList(),
    val coat: List<InkPath>,
    val front: List<InkPath>,
) {
    val mask by lazy { vectorPath(outline) }

    // Use the illustrated waterline range, excluding foreground props and hidden curves.
    val bounds by lazy { mask.getBounds().copy(top = waterTop, bottom = waterBottom) }
}

/** A local attachment point and the maximum angle of a moving detail, in degrees. */
internal class Sway(x: Float, y: Float, val degrees: Float) {
    val pivot = Offset(x, y)
}

/** Geometry is decoded on first display. Only eye paths have a blink pivot. */
internal class InkPath(
    argb: Long,
    width: Float,
    private val pivotY: Float,
    val data: String,
    private val sway: Sway? = null,
) : DrawStep {
    private val color = Color(argb)
    private val style = if (width == 0f) Fill else Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    private val path: Path by lazy { vectorPath(data) }
    override val still = sway == null && pivotY == 0f
    override val paths get() = 1

    override fun draw(scope: DrawScope, pose: Pose) = paint(scope, pose.blink, swing = pose.swing)

    fun paint(scope: DrawScope, blink: Float = 0f, alpha: Float = 1f, swing: Float = 0f) = with(scope) {
        if (sway == null || swing == 0f) {
            drawInk(blink, alpha)
        } else {
            rotate(sway.degrees * swing, sway.pivot) { drawInk(blink, alpha) }
        }
    }

    private fun DrawScope.drawInk(blink: Float, alpha: Float) {
        if (pivotY == 0f || blink == 0f) {
            drawPath(path, color, alpha = alpha, style = style)
        } else {
            scale(1f, 1f - blink * 0.88f, Offset(0f, pivotY)) {
                drawPath(path, color, alpha = alpha, style = style)
            }
        }
    }
}
