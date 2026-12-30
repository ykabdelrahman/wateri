package com.wateri.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme

/** Illustrations show the exact [tint] and shape the chosen cup will use. */
@Composable
fun IconGrid(
    iconKeys: List<String>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = WateriTheme.colors.water,
    columns: Int = 5,
) {
    GridCells(iconKeys.size, columns, modifier.selectableGroup()) { index, cellModifier ->
        val key = iconKeys[index]
        val selected = key == selectedKey
        val colors = WateriTheme.colors
        val fill = if (selected) colors.primaryContainer else colors.background
        val description = iconLabels[key]?.let { stringResource(it) } ?: key.replace('_', ' ')
        SelectableCircle(selected, fill, { onSelect(key) }, description, cellModifier) {
            DrinkIllustration(key, tint, Modifier.fillMaxSize(0.73f))
        }
    }
}

/** Swatch picker for cup / drink colours; defaults to the 30-colour [DrinkPalette]. */
@Composable
fun ColorGrid(
    colors: List<Color>,
    selected: Color?,
    onSelect: (Color) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 5,
) {
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // A saved cup can have a shade outside the preset palette. Keep its exact colour visible.
        if (selected != null && selected !in colors) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Swatch(selected, true, {
                    onSelect(selected)
                }, stringResource(R.string.ds_colour_current), Modifier.size(56.dp))
                Text(
                    stringResource(R.string.ds_colour_current),
                    style = WateriTheme.typography.label,
                    color = WateriTheme.colors.text,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
        GridCells(colors.size, columns, Modifier) { index, cellModifier ->
            val color = colors[index]
            val label = DrinkPalette.labels[color]?.let { stringResource(it) }
                ?: stringResource(R.string.ds_colour_n, index + 1)
            Swatch(color, color == selected, { onSelect(color) }, label, cellModifier)
        }
    }
}

@Composable
private fun Swatch(color: Color, selected: Boolean, onSelect: () -> Unit, label: String, modifier: Modifier) {
    SelectableCircle(selected, color, onSelect, label, modifier) {
        if (selected) {
            Icon(
                painterResource(WateriIcons.Ui.check),
                null,
                Modifier.size(26.dp),
                tint = if (color.luminance() > 0.21f) Color(0xFF0C243B) else Color.White,
            )
        }
    }
}

/**
 * Fixed-column grid sized in whole pixels: every cell gets `floor((width - gaps) / columns)` px and the
 * leftover pixels are spread over the gaps, so exactly [columns] cells fit on every row at any
 * density. Not lazy (it lives inside scrolling sheets, where a lazy grid cannot be nested).
 */
@Composable
private fun GridCells(
    count: Int,
    columns: Int,
    modifier: Modifier,
    cell: @Composable (index: Int, cellModifier: Modifier) -> Unit,
) {
    require(columns > 0) { "columns must be positive" }
    val gap = 8.dp
    Layout(
        content = { repeat(count) { index -> cell(index, Modifier) } },
        modifier = modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val minimum = 48.dp.roundToPx()
        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            columns * minimum + gap.roundToPx() * (columns - 1)
        }
        val room = (width - columns * minimum).coerceAtLeast(0)
        val gapPx = minOf(gap.roundToPx(), room / (columns - 1).coerceAtLeast(1))
        val cellPx = ((width - gapPx * (columns - 1)) / columns).coerceAtLeast(0)
        val spare = width - cellPx * columns - gapPx * (columns - 1)
        val cellConstraints = Constraints.fixed(cellPx, cellPx)
        val placeables = measurables.map { it.measure(cellConstraints) }
        val rows = (count + columns - 1) / columns
        val height = (rows * cellPx + (rows - 1).coerceAtLeast(0) * gapPx).coerceAtLeast(0)
        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val column = index % columns
                val x = column * (cellPx + gapPx) + spare * column / (columns - 1).coerceAtLeast(1)
                placeable.placeRelative(x, (index / columns) * (cellPx + gapPx))
            }
        }
    }
}

@Composable
private fun SelectableCircle(
    selected: Boolean,
    fill: Color,
    onClick: () -> Unit,
    description: String,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val inner by animateFloatAsState(if (selected) 0.91f else 1f, motion.bounceSpring, label = "swatch")
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(WateriTheme.shapes.circle)
            .wateriSelectable(selected = selected, role = Role.RadioButton, pressedScale = 0.94f, onClick = onClick)
            .border(2.dp, if (selected) colors.primary else Color.Transparent, WateriTheme.shapes.circle)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(2.dp)
                .scale(inner)
                .clip(WateriTheme.shapes.circle)
                .background(fill),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

@Preview(name = "360 dp, 5 columns", widthDp = 360, showBackground = true, backgroundColor = 0xFFF3F7FB)
@Composable
private fun IconGrid360Preview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        IconGrid(WateriIcons.drinkKeys.take(15), selectedKey = "glass", onSelect = {})
        ColorGrid(DrinkPalette.colors.take(15), selected = DrinkPalette.colors[1], onSelect = {})
    }
}

@ThemePreviews
@Composable
private fun IconGridPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        IconGrid(WateriIcons.drinkKeys.take(10), selectedKey = "glass", onSelect = {})
        ColorGrid(
            DrinkPalette.colors.take(10),
            selected = DrinkPalette.colors[1],
            onSelect = {},
        )
    }
}

private val iconLabels = mapOf(
    "small_water" to R.string.ds_icon_small_water,
    "large_cup" to R.string.ds_icon_large_cup,
    "glass" to R.string.ds_icon_glass,
    "bottle" to R.string.ds_icon_bottle,
    "mug" to R.string.ds_icon_mug,
    "sports" to R.string.ds_icon_sports,
    "thermos" to R.string.ds_icon_thermos,
    "shot" to R.string.ds_icon_shot,
    "pitcher" to R.string.ds_icon_pitcher,
    "can" to R.string.ds_icon_can,
    "carton" to R.string.ds_icon_carton,
    "water" to R.string.ds_icon_water,
    "sparkling" to R.string.ds_icon_sparkling,
    "coffee" to R.string.ds_icon_coffee,
    "espresso" to R.string.ds_icon_espresso,
    "tea" to R.string.ds_icon_tea,
    "green_tea" to R.string.ds_icon_green_tea,
    "juice" to R.string.ds_icon_juice,
    "lemonade" to R.string.ds_icon_lemonade,
    "smoothie" to R.string.ds_icon_smoothie,
    "protein_shake" to R.string.ds_icon_protein_shake,
    "milk" to R.string.ds_icon_milk,
    "hot_chocolate" to R.string.ds_icon_hot_chocolate,
    "coconut" to R.string.ds_icon_coconut,
    "iced" to R.string.ds_icon_iced,
    "boba" to R.string.ds_icon_boba,
    "soda" to R.string.ds_icon_soda,
    "energy" to R.string.ds_icon_energy,
    "soup" to R.string.ds_icon_soup,
)
