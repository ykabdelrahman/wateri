package com.wateri.feature.widgets.render

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.createBitmap
import com.wateri.core.designsystem.visual.CompanionPainter
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.LagoonPainter
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.widgets.state.WidgetBand

/** Use the exact same art, waterline and liquid colours as Home, frozen at rest. */
object CharacterRenderer {
    fun render(
        size: PixelSize,
        character: CharacterId,
        progress: Float,
        bands: List<WidgetBand>,
        night: Boolean = false,
    ): Bitmap {
        val bitmap = createBitmap(size.width, size.height)
        val dimensions = Size(size.width.toFloat(), size.height.toFloat())
        val layers = bands.map { FillLayer(Color(it.color), it.fraction) }
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(android.graphics.Canvas(bitmap)), dimensions) {
            LagoonPainter(night, character).draw(this)
            inset(dimensions.width * 0.09f, dimensions.height * 0.10f) {
                CompanionPainter(character).draw(this, progress, layers)
            }
        }
        return bitmap
    }
}
