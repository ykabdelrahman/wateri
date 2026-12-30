package com.wateri.feature.settings.cups

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme

/** Pass no icon to show the colour itself. */
@Composable
internal fun CupBadge(
    icon: String?,
    colorHex: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    tallWater: Boolean = false,
) {
    val fill = DrinkPalette.parseHex(colorHex, WateriTheme.colors.water)
    val shape = WateriTheme.shapes.circle
    if (icon == null) {
        Box(modifier.size(size).background(fill, shape).border(1.dp, Color.Black.copy(alpha = 0.08f), shape))
    } else {
        Box(
            modifier.size(size).background(fill.copy(alpha = 0.13f), shape),
            contentAlignment = Alignment.Center,
        ) { DrinkIllustration(icon, fill, Modifier.size(size * 0.76f), tallWater) }
    }
}

/** The whole preview opens the icon picker. The name and number update as the form changes. */
@Composable
internal fun CupPreview(
    icon: String,
    colorHex: String,
    title: String,
    detail: String,
    onSelectIcon: () -> Unit,
    tallWater: Boolean = false,
) {
    val colors = WateriTheme.colors
    val color = DrinkPalette.parseHex(colorHex, colors.water)
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp)
            .wateriClickable(onClick = onSelectIcon)
            .background(color.copy(alpha = 0.12f), WateriTheme.shapes.large)
            .padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(82.dp).background(colors.card, WateriTheme.shapes.circle),
            contentAlignment = Alignment.Center,
        ) {
            DrinkIllustration(icon, color, Modifier.size(56.dp), tallWater = tallWater)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                title,
                style = WateriTheme.typography.title,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(detail, style = WateriTheme.typography.label, color = colors.textMuted)
        }
    }
}
