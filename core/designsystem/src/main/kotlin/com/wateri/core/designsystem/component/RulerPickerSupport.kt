package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.wateri.core.designsystem.theme.WateriTheme

/** Fades both ruler edges to transparent (needs an offscreen layer, which [RulerPicker] sets). */
internal fun DrawScope.drawEdgeFade() {
    val fade = size.width * 0.18f
    drawRect(
        brush = Brush.horizontalGradient(
            0f to Color.Transparent,
            fade / size.width to Color.Black,
            1f - fade / size.width to Color.Black,
            1f to Color.Transparent,
        ),
        blendMode = BlendMode.DstIn,
    )
}

@ThemePreviews
@Composable
private fun RulerPickerPreview() = PreviewSurface {
    var kg by remember { mutableFloatStateOf(70.2f) }
    Column {
        Text("%.1f kg".format(kg), style = WateriTheme.typography.numberLarge, color = WateriTheme.colors.text)
        RulerPicker(value = kg, onValueChange = { kg = it }, range = 30f..200f)
    }
}
