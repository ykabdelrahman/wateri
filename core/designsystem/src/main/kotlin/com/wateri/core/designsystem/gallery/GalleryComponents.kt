package com.wateri.core.designsystem.gallery

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.component.ChoiceChip
import com.wateri.core.designsystem.component.ColorGrid
import com.wateri.core.designsystem.component.DateChip
import com.wateri.core.designsystem.component.IconGrid
import com.wateri.core.designsystem.component.NumberPad
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ProgressDots
import com.wateri.core.designsystem.component.RulerPicker
import com.wateri.core.designsystem.component.SearchField
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.component.SelectableOptionCard
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.StepProgressBar
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.component.TimeChip
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.applyTo
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme

@Composable
internal fun ComponentSections() {
    val t = WateriTheme.typography
    val c = WateriTheme.colors
    var sheetOpen by remember { mutableStateOf(false) }
    GallerySection("Buttons") {
        PillButton("Continue", onClick = { sheetOpen = true }, modifier = Modifier.fillMaxWidth())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("Saving", onClick = {}, loading = true)
            PillButton("Add", onClick = {}, enabled = false)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Change unit", onClick = {})
            SecondaryButton("Skip", onClick = {}, quiet = true)
            SecondaryButton("Delete", onClick = {}, quiet = true, destructive = true)
        }
    }
    GallerySection("Rows") {
        var fill by remember { mutableStateOf(true) }
        WateriCard {
            SettingsRow("My cups", value = "4", leadingIcon = R.drawable.drink_glass, onClick = {})
            SettingsDivider(inset = true)
            SettingsRow("Profile", subtitle = "Daily goal 2,700 ml", leadingIcon = R.drawable.drink_water, onClick = {})
            SettingsDivider(inset = true)
            ToggleRow("Color fill", checked = fill, onCheckedChange = {
                fill = it
            }, leadingIcon = R.drawable.drink_juice)
        }
    }
    GallerySection("Choices") {
        var chip by remember { mutableIntStateOf(0) }
        var option by remember { mutableIntStateOf(1) }
        var tab by remember { mutableIntStateOf(0) }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("water" to "Water", "coffee" to "Coffee", "tea" to "Tea", "smoothie" to "Smoothie").forEachIndexed {
                    i,
                    (k, l),
                ->
                ChoiceChip(l, selected = chip == i, onClick = { chip = i }, icon = WateriIcons.forKey(k))
            }
        }
        listOf("Hot" to "Sweating increases water loss", "Temperate" to null, "Cold" to null).forEachIndexed {
                i,
                (title, sub),
            ->
            SelectableOptionCard(title, selected = option == i, onClick = { option = i }, subtitle = sub)
        }
        SegmentedTabs(listOf("D", "W", "M", "Y"), tab, { tab = it })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            ProgressDots(count = 5, current = tab)
            StepProgressBar(steps = 7, current = tab + 2, modifier = Modifier.weight(1f))
        }
    }
    GallerySection("Inputs") {
        var amount by remember { mutableStateOf("250") }
        var kg by remember { mutableFloatStateOf(70.2f) }
        var query by remember { mutableStateOf("") }
        SearchField(query, { query = it }, placeholder = "Search settings")
        // Stock M3 field with a floating label: its label animation lerps typography styles (crash D3 guard).
        var note by remember { mutableStateOf("") }
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Drink name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DateChip("Oct 20, 2026", onClick = {})
            TimeChip("06:45 PM", onClick = {})
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${amount.ifEmpty { "0" }} ml", style = t.numberLarge, color = c.text)
        }
        NumberPad(onKey = { amount = it.applyTo(amount) })
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("%.1f kg".format(kg), style = t.numberLarge, color = c.text)
        }
        RulerPicker(value = kg, onValueChange = { kg = it }, range = 30f..200f)
    }
    GallerySection("Pickers") {
        var icon by remember { mutableStateOf(WateriIcons.DEFAULT_KEY) }
        var color by remember { mutableStateOf<Color>(DrinkPalette.colors.first()) }
        IconGrid(WateriIcons.drinkKeys, selectedKey = icon, onSelect = { icon = it }, tint = color)
        ColorGrid(DrinkPalette.colors, selected = color, onSelect = { color = it })
    }
    if (sheetOpen) {
        WateriBottomSheet(onDismissRequest = { sheetOpen = false }) {
            SheetHeader("Your name", onClose = { sheetOpen = false }, onConfirm = { sheetOpen = false })
            Text(
                "Sheets use the background tint, 28 dp corners and a slim handle.",
                style = t.body,
                color = c.textMuted,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Material text fields with floating labels, empty and filled, on Wateri typography (crash D3 guard). */
@ThemePreviews
@Composable
private fun LabelledTextFieldPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(value = "", onValueChange = {
        }, label = { Text("Drink name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = "Oat latte", onValueChange = {
        }, label = { Text("Drink name") }, modifier = Modifier.fillMaxWidth())
    }
}
