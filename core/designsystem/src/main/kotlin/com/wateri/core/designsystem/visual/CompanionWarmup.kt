package com.wateri.core.designsystem.visual

import androidx.compose.ui.graphics.Color
import com.wateri.core.model.appearance.CharacterId

private const val SIDE = 16

/**
 * Decodes one companion and its habitat and runs their drawing code once, so that the first frame showing them
 * does not have to. Blocks while it works, so call it from a background thread. It may race with that frame or
 * run more than once, and it leaves the rest of the cast unloaded.
 */
fun prewarmCompanion(id: CharacterId) {
    // Both, because the moon and stars are only decoded at night.
    listOf(false, true).forEach { night -> LagoonPainter(night, id).let { squareBitmap(SIDE) { it.draw(this) } } }
    val water = listOf(FillLayer(Color.Blue, 1f))
    CompanionPainter(id).let { squareBitmap(SIDE) { it.draw(this, 0.5f, water) } }
}
