package com.wateri.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.times

/**
 * This style with its sp metrics shrunk so the text grows at most [maxScale]× under the system font size.
 * For hero figures that are already huge and sit inside fixed artwork (the Home ring, the Log amount):
 * body text must scale freely, but a 52 sp number at 200 % would burst its ring. Stays in sp.
 */
@Composable
@ReadOnlyComposable
fun TextStyle.capFontScale(maxScale: Float = 1.3f): TextStyle {
    val scale = LocalDensity.current.fontScale
    if (scale <= maxScale) return this
    val factor = maxScale / scale
    return copy(
        fontSize = fontSize.shrunk(factor),
        lineHeight = lineHeight.shrunk(factor),
        letterSpacing = letterSpacing.shrunk(factor),
    )
}

private fun TextUnit.shrunk(factor: Float): TextUnit = if (isSpecified) factor * this else this
