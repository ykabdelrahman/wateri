package com.wateri.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.DrinkType

@Composable
fun DrinkOption(
    type: DrinkType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false,
) {
    val colors = WateriTheme.colors
    val shape = WateriTheme.shapes.medium
    val tint = DrinkPalette.parseHex(type.colorHex, colors.water)
    val background by animateColorAsState(
        if (selected) colors.primaryContainer else Color.Transparent,
        WateriTheme.motion.fast(),
        label = "cup",
    )
    val tile = modifier.heightIn(min = if (horizontal) 48.dp else 86.dp)
        .wateriSelectable(selected, role = Role.RadioButton, onClick = onClick)
        .background(background, shape)
        .border(2.dp, if (selected) colors.primary else Color.Transparent, shape)
    val name: @Composable () -> Unit = {
        Text(
            drinkName(type.name),
            color = if (selected) colors.primary else colors.text,
            style = WateriTheme.typography.labelSmall,
            textAlign = if (horizontal) TextAlign.Start else TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
    if (horizontal) {
        Row(
            tile.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DrinkIllustration(type.icon, tint, Modifier.size(36.dp))
            name()
        }
    } else {
        Column(
            tile.padding(horizontal = 5.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
        ) {
            DrinkIllustration(type.icon, tint, Modifier.size(42.dp))
            name()
        }
    }
}
