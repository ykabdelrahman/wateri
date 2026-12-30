package com.wateri.core.designsystem.icon

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.lerp
import com.wateri.core.designsystem.visual.squareBitmap

/** Launcher shortcuts and Glance can't host a Compose Canvas, so draw the vector once at target size. */
fun DrinkPainter.bitmap(side: Int, color: Color, dark: Boolean = false, adaptive: Boolean = false): Bitmap =
    squareBitmap(side) {
        if (adaptive) drawRect(lerp(Color.White, color, 0.16f))
        // The launcher's 108-unit adaptive canvas leaves a 50-unit box for the cup itself.
        inset(if (adaptive) side * 29f / 108f else 0f) { draw(this, color, dark) }
    }
