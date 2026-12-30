package com.wateri.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.text.CountsAs
import com.wateri.core.designsystem.text.countsAs
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.home.GridLog
import com.wateri.feature.home.R
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** A large one-tap cup: colour badge top-left, name and volume below. */
@Composable
internal fun GridCupTile(cup: Cup, unit: VolumeUnit, onLogCup: (Cup) -> Unit) {
    val colors = WateriTheme.colors
    val tint = DrinkPalette.parseHex(cup.colorHex, colors.water)
    val volume = VolumeFormatter.format(cup.volume, unit, LocalConfiguration.current.locales[0])
    val counted = cup.volume * cup.hydrationFactor.value
    val countsDifferently = CountsAs.differs(cup.volume, counted)
    val countedText = VolumeFormatter.format(counted, unit, LocalConfiguration.current.locales[0])
    val label = if (countsDifferently) {
        stringResource(R.string.home_log_cup_counts_a11y, drinkName(cup.name), volume, countedText)
    } else {
        stringResource(R.string.home_log_cup_a11y, drinkName(cup.name), volume)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 144.dp)
            .wateriClickable(onClickLabel = label) { onLogCup(cup) }
            .clip(WateriTheme.shapes.large)
            .background(lerp(colors.card, tint, if (colors.isDark) 0.21f else 0.13f))
            .padding(14.dp)
            .clearAndSetSemantics {
                contentDescription = label
                onClick {
                    onLogCup(cup)
                    true
                }
            },
        // SpaceBetween, not a weighted spacer: the tile only has a minimum height so large fonts can grow it.
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DrinkIllustration(cup.icon, tint, Modifier.size(46.dp), tallWater = cup.volume.value >= 450)
            Icon(
                painterResource(WateriIcons.Ui.add),
                null,
                Modifier.size(30.dp).background(colors.card, WateriTheme.shapes.circle).padding(6.dp),
                tint = colors.primary,
            )
        }
        Column(Modifier.padding(top = 7.dp)) {
            Text(
                drinkName(cup.name),
                style = WateriTheme.typography.label,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                volume,
                style = WateriTheme.typography.numberMedium,
                color = colors.text,
                autoSize = TextAutoSize.StepBased(minFontSize = 13.sp, maxFontSize = 22.sp),
                maxLines = 1,
            )
            if (countsDifferently) {
                Text(
                    stringResource(R.string.home_cup_counts_as, countedText),
                    style = WateriTheme.typography.caption,
                    color = colors.textMuted,
                )
            }
        }
    }
}

/** Fills a spare grid cell, or turns into a full-width action when a row ended on a cup. */
@Composable
internal fun OtherDrinksTile(onClick: () -> Unit) {
    val colors = WateriTheme.colors
    val label = stringResource(R.string.home_other_drinks)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 216.dp) {
            PillButton(label, onClick, Modifier.fillMaxWidth(), leadingIcon = WateriIcons.Ui.add)
        } else {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 144.dp)
                    .wateriClickable(onClick = onClick)
                    .clip(WateriTheme.shapes.large)
                    .background(colors.primary)
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    painterResource(R.drawable.ic_home_list),
                    null,
                    Modifier.size(42.dp).background(colors.onPrimary.copy(alpha = 0.18f), WateriTheme.shapes.circle)
                        .padding(9.dp),
                    tint = colors.onPrimary,
                )
                Text(label, style = WateriTheme.typography.titleSmall, color = colors.onPrimary)
            }
        }
    }
}

/** "Coffee · 250 ml · counts as 225 ml / 6:45 PM … 9 %"; tapping opens the log for editing. */
@Composable
internal fun GridLogRow(log: GridLog, unit: VolumeUnit, onEditLog: (Long) -> Unit) {
    val colors = WateriTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val volume = countsAs(log.volume, log.hydrated, unit)
    val time = log.time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
    val label = stringResource(R.string.home_grid_log_a11y, drinkName(log.name), volume, time)
    val detail = WateriTheme.typography.bodySmall.toSpanStyle().copy(color = colors.textMuted)
    Row(
        Modifier
            .fillMaxWidth()
            .wateriClickable(onClickLabel = label) { onEditLog(log.id) }
            .clip(WateriTheme.shapes.medium)
            .background(colors.card)
            .border(1.dp, colors.divider, WateriTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DrinkBadge(log.icon, log.colorHex, 36)
        Column(Modifier.weight(1f)) {
            Text(
                buildAnnotatedString {
                    append(drinkName(log.name))
                    withStyle(detail) {
                        append(" · $volume")
                    }
                },
                style = WateriTheme.typography.label,
                color = colors.text,
            )
            Text(time, style = WateriTheme.typography.caption, color = colors.textMuted)
        }
        Text(
            stringResource(R.string.home_grid_percent_of_goal, log.goalPercent),
            style = WateriTheme.typography.labelSmall,
            color = colors.primary,
        )
    }
}

@Composable
private fun DrinkBadge(icon: String, colorHex: String, sizeDp: Int) {
    val tint = DrinkPalette.parseHex(colorHex, WateriTheme.colors.water)
    DrinkIllustration(icon, tint, Modifier.size(sizeDp.dp))
}
