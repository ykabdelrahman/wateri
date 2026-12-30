package com.wateri.core.designsystem.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme

@Composable
internal fun TokenSections() {
    val c = WateriTheme.colors
    val t = WateriTheme.typography
    GallerySection("Colour roles") {
        val roles = listOf(
            "background" to c.background, "surfaceVariant" to c.surfaceVariant, "card" to c.card,
            "outline" to c.outline, "primary" to c.primary, "primaryContainer" to c.primaryContainer,
            "text" to c.text, "textMuted" to c.textMuted, "textSubtle" to c.textSubtle, "water" to c.water,
            "success" to c.success, "warning" to c.warning, "danger" to c.danger, "track" to c.track,
        )
        roles.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { (name, color) -> Swatch(name, color, Modifier.weight(1f)) }
            }
        }
        Box(
            Modifier
                .size(width = 320.dp, height = 44.dp)
                .background(c.primaryBrush, WateriTheme.shapes.pill),
        )
    }
    GallerySection("Drink palette (30)") {
        DrinkPalette.colors.chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { Box(Modifier.weight(1f).height(32.dp).background(it, WateriTheme.shapes.pill)) }
            }
        }
    }
    GallerySection("Typography — Figtree") {
        WateriCard(contentPadding = 16.dp) {
            Sample("2,700 ml", t.numberHero)
            Sample("75.4 kg", t.numberLarge)
            Sample("920 ml · 34%", t.numberMedium)
            Sample("Settings", t.headline)
            Sample("What is your weight?", t.title)
            Sample("Today's logs", t.titleSmall)
            Sample("Weight has a big impact on your daily goal.", t.body)
            Sample("Less than 30 minutes of exercise a day", t.bodySmall)
            Sample("Continue", t.label)
            Sample("View all", t.labelSmall)
            Sample("12 AM · 6 AM · 12 PM", t.caption)
        }
    }
}

@Composable
private fun Swatch(name: String, color: Color, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .size(28.dp)
                .background(color, WateriTheme.shapes.small)
                .border(1.dp, WateriTheme.colors.outline, WateriTheme.shapes.small),
        )
        Column {
            Text(name, style = WateriTheme.typography.labelSmall, color = WateriTheme.colors.text)
            Text(
                DrinkPalette.toHex(color),
                style = WateriTheme.typography.caption,
                color = WateriTheme.colors.textMuted,
            )
        }
    }
}

@Composable
private fun Sample(text: String, style: TextStyle) {
    Text(text, style = style, color = WateriTheme.colors.text)
}
