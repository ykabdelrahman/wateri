package com.wateri.app.shortcuts

import android.content.Context
import androidx.core.graphics.drawable.IconCompat
import com.wateri.core.designsystem.icon.DrinkPainter
import com.wateri.core.designsystem.icon.bitmap
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.model.drink.Cup

/** Same illustrated shortcut as the app, inside the launcher's adaptive safe zone. */
internal object ShortcutIcons {
    fun forCup(context: Context, cup: Cup): IconCompat {
        val size = (108 * context.resources.displayMetrics.density).toInt()
        val color = DrinkPalette.parseHex(cup.colorHex)
        val painter = DrinkPainter(cup.icon, tallWater = cup.volume.value >= 450)
        return IconCompat.createWithAdaptiveBitmap(painter.bitmap(size, color, adaptive = true))
    }
}
