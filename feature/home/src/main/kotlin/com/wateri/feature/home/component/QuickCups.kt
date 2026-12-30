package com.wateri.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.text.CountsAs
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.home.R

/** Keep the first four cups visible. Use two balanced rows on narrow screens and at large font sizes. */
@Composable
internal fun QuickCups(cups: List<Cup>, unit: VolumeUnit, onLog: (Cup) -> Unit, onEdit: () -> Unit) {
    val t = WateriTheme.typography
    val colors = WateriTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.home_quick),
            style = t.titleSmall,
            color = colors.text,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Text(
            stringResource(if (cups.isEmpty()) R.string.home_added else R.string.home_edit),
            style = t.labelSmall,
            color = colors.primary,
            modifier = Modifier.wateriClickable(onClick = onEdit).heightIn(min = 48.dp).padding(vertical = 15.dp),
        )
    }
    if (cups.isEmpty()) return
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val spacing = 8.dp
        val minWidth = 73.dp * LocalDensity.current.fontScale.coerceAtLeast(0.85f)
        val perRow = when {
            minWidth * cups.size + spacing * (cups.size - 1) <= maxWidth -> cups.size
            maxWidth >= minWidth * 1.8f + spacing -> 2
            else -> 1
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            cups.chunked(perRow).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    row.forEach { cup -> QuickCup(cup, unit, onLog, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun QuickCup(cup: Cup, unit: VolumeUnit, onLog: (Cup) -> Unit, modifier: Modifier) {
    val colors = WateriTheme.colors
    val t = WateriTheme.typography
    val color = DrinkPalette.parseHex(cup.colorHex, colors.water)
    val name = drinkName(cup.name)
    val locale = LocalConfiguration.current.locales[0]
    val volume = VolumeFormatter.format(cup.volume, unit, locale)
    val counted = cup.volume * cup.hydrationFactor.value
    val label = if (CountsAs.differs(cup.volume, counted)) {
        stringResource(R.string.home_log_cup_counts_a11y, name, volume, VolumeFormatter.format(counted, unit, locale))
    } else {
        stringResource(R.string.home_log_cup_a11y, name, volume)
    }
    Column(
        modifier.wateriClickable { onLog(cup) }.semantics { contentDescription = label }
            .clip(WateriTheme.shapes.medium)
            .background(lerp(colors.card, color, if (colors.isDark) 0.2f else 0.13f))
            .padding(vertical = 9.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        DrinkIllustration(cup.icon, color, Modifier.size(38.dp), tallWater = cup.volume.value >= 450)
        Text(volume, style = t.labelSmall, color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(name, style = t.caption, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
