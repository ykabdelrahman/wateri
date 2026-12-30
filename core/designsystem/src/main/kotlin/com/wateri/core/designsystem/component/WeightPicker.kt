package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.WeightUnit
import kotlin.math.roundToInt

/** Only the scale and readout change units. Both screens keep the value and limits in kilograms. */
@Composable
fun WeightPicker(
    weightKg: Double,
    unit: WeightUnit,
    rangeKg: ClosedFloatingPointRange<Double>,
    onWeightChange: (Double) -> Unit,
    onUnitChange: (WeightUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    val shown = (unit.fromKilograms(weightKg) * 10).roundToInt() / 10f
    val min = unit.fromKilograms(rangeKg.start).toFloat()
    val max = unit.fromKilograms(rangeKg.endInclusive).toFloat()
    val units = WeightUnit.entries
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        SegmentedTabs(
            options = units.map { unitSymbol(it) },
            selectedIndex = units.indexOf(unit),
            onSelect = { onUnitChange(units[it]) },
            modifier = Modifier.widthIn(max = 232.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(
            Modifier.padding(start = 12.dp, top = 20.dp, end = 12.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            Text(
                String.format(LocalConfiguration.current.locales[0], "%.1f", shown),
                style = WateriTheme.typography.numberHero,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = 52.sp),
                modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
                color = colors.text,
            )
            Text(
                unitSymbol(unit),
                style = WateriTheme.typography.title,
                color = colors.textMuted,
                modifier = Modifier.alignByBaseline(),
            )
        }
        RulerPicker(
            value = shown,
            onValueChange = { onWeightChange(unit.toKilograms(it.toDouble())) },
            range = min..max,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        )
    }
}
