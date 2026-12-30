package com.wateri.core.designsystem.visual

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.createBitmap

/** Transparent, with no intake information in the reminder image. */
fun CompanionPainter.sticker(side: Int): Bitmap = squareBitmap(side) { draw(this, 0f, emptyList()) }

internal fun squareBitmap(side: Int, paint: DrawScope.() -> Unit): Bitmap {
    val result = createBitmap(side, side)
    CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(android.graphics.Canvas(result)),
        Size(side.toFloat(), side.toFloat()),
    ) { paint() }
    return result
}
