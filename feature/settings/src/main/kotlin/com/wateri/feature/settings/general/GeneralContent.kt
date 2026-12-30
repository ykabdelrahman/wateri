package com.wateri.feature.settings.general

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.settings.R
import com.wateri.feature.settings.appearance.AppearanceLabels
import com.wateri.feature.settings.appearance.PreferencesUiState
import com.wateri.feature.settings.component.CheckRow
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters

/** Units: volume and weight, each option showing the user's goal or weight converted. */
@Composable
internal fun UnitsContent(
    state: PreferencesUiState,
    onVolume: (VolumeUnit) -> Unit,
    onWeight: (WeightUnit) -> Unit,
    onBack: () -> Unit,
) {
    val profile = state.profile
    SettingsScaffold(stringResource(R.string.settings_units), onBack) {
        val locale = LocalConfiguration.current.locales[0]
        SectionHeader(
            stringResource(R.string.settings_units_volume),
            subtitle = stringResource(R.string.settings_units_volume_sub),
        )
        UnitChoices(UnitPreview.volumes(profile.goal, locale), profile.volumeUnit, ::volumeName, onVolume)
        SectionHeader(stringResource(R.string.settings_units_weight))
        UnitChoices(UnitPreview.weights(profile.weightKg, locale), profile.weightUnit, ::weightName, onWeight)
    }
}

@Composable
private fun <T> UnitChoices(examples: List<Pair<T, String>>, current: T, label: (T) -> Int, onSelect: (T) -> Unit) {
    val colors = WateriTheme.colors
    val shape = WateriTheme.shapes.medium
    val columns = if (LocalDensity.current.fontScale > 1.2f) 1 else 2
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        examples.chunked(columns).forEach { row ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { (unit, example) ->
                    val selected = unit == current
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .wateriSelectable(selected, role = Role.RadioButton, onClick = { onSelect(unit) })
                            .background(if (selected) colors.primaryContainer else colors.card, shape)
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) colors.primary else colors.divider,
                                shape,
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                example,
                                style = WateriTheme.typography.titleSmall,
                                color = if (selected) colors.primary else colors.text,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Icon(
                                    painterResource(WateriIcons.Ui.check),
                                    null,
                                    Modifier.size(
                                        20.dp,
                                    ).background(colors.primary, WateriTheme.shapes.circle).padding(3.dp),
                                    tint = colors.onPrimary,
                                )
                            }
                        }
                        Text(
                            stringResource(label(unit)),
                            style = WateriTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

/** Week start: the first day of History's weeks and of the week-days list. */
@Composable
internal fun WeekStartContent(selected: DayOfWeek, onSelect: (DayOfWeek) -> Unit, onBack: () -> Unit) {
    SettingsScaffold(stringResource(R.string.settings_week_start), onBack) {
        WeekPreview(selected)
        SettingsGroup(title = null, footer = stringResource(R.string.settings_week_start_footer)) {
            DividedRows(WEEK_ORDER) { day ->
                CheckRow(AppearanceLabels.dayName(day), day == selected, { onSelect(day) })
            }
        }
    }
}

/** This week's dates in the same order as History. */
@Composable
private fun WeekPreview(selected: DayOfWeek) {
    val locale = LocalConfiguration.current.locales[0]
    val colors = WateriTheme.colors
    val first = LocalDate.now().with(TemporalAdjusters.previousOrSame(selected))
    val number = DateTimeFormatter.ofPattern("d", locale).withDecimalStyle(DecimalStyle.of(locale))
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp)
            .background(colors.primaryContainer, WateriTheme.shapes.large)
            .padding(10.dp).clearAndSetSemantics {},
    ) {
        repeat(7) { index ->
            val date = first.plusDays(index.toLong())
            val tint = if (index == 0) colors.onPrimary else colors.text
            Column(
                Modifier.weight(1f)
                    .background(if (index == 0) colors.primary else Color.Transparent, WateriTheme.shapes.medium)
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                    color = tint,
                    style = WateriTheme.typography.caption,
                    maxLines = 1,
                )
                Text(date.format(number), color = tint, style = WateriTheme.typography.label, maxLines = 1)
            }
        }
    }
}

@StringRes
private fun volumeName(unit: VolumeUnit): Int = when (unit) {
    VolumeUnit.ML -> R.string.settings_unit_ml
    VolumeUnit.L -> R.string.settings_unit_l
    VolumeUnit.US_OZ -> R.string.settings_unit_us_oz
    VolumeUnit.UK_OZ -> R.string.settings_unit_uk_oz
}

@StringRes
private fun weightName(unit: WeightUnit): Int = when (unit) {
    WeightUnit.KG -> R.string.settings_unit_kg
    WeightUnit.LB -> R.string.settings_unit_lb
}

private val WEEK_ORDER = listOf(DayOfWeek.SUNDAY) + DayOfWeek.entries.dropLast(1)
