package com.wateri.core.designsystem.visual

import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer

/**
 * Keeps [paint] as a texture the size of the node. Without it the GPU rasterises every path again on each
 * frame of the window, even when only something above the picture moves. Released with the draw cache.
 */
internal fun CacheDrawScope.stillLayer(paint: DrawScope.() -> Unit): GraphicsLayer = obtainGraphicsLayer().apply {
    compositingStrategy = CompositingStrategy.Offscreen
    record { paint() }
}
