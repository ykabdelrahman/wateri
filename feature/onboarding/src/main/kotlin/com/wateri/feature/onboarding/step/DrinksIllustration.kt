package com.wateri.feature.onboarding.step

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.Lagoon

/** A small spread of the same cups that appear in the quick add tray. */
@Composable
internal fun DrinksIllustration(modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    Lagoon(modifier.clip(WateriTheme.shapes.large)) {
        Row(
            Modifier.align(Alignment.Center).widthIn(max = 400.dp).fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("tea" to Color(0xFFF3A04F), "bottle" to colors.water, "smoothie" to Color(0xFFFC758A))
                .forEachIndexed { index, (key, color) ->
                    Box(
                        Modifier.weight(if (index == 1) 1.18f else 1f)
                            .padding(bottom = if (index == 1) 50.dp else 0.dp)
                            .rotate((index - 1) * 10f)
                            .aspectRatio(0.75f)
                            .background(colors.card, WateriTheme.shapes.large),
                        contentAlignment = Alignment.Center,
                    ) {
                        DrinkIllustration(key, color, Modifier.fillMaxWidth(0.92f).aspectRatio(1f))
                    }
                }
        }
    }
}
