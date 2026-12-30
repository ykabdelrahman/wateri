package com.wateri.feature.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.history.DrinkSlice
import com.wateri.feature.history.HistoryFormats
import com.wateri.feature.history.R
import com.wateri.feature.history.chart.DonutChart
import com.wateri.feature.history.chart.DonutSegment

/** Donut of hydrated volume by drink type (largest first, tail folded into "Other") with a full legend. */
@Composable
internal fun DrinkTypeCard(
    slices: List<DrinkSlice>,
    formats: HistoryFormats,
    animationKey: Any,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    val other = stringResource(R.string.history_other)
    val named = slices.map { it.copy(name = if (it.typeId == null) other else drinkName(it.name)) }
    val tints = named.map { slice -> if (slice.typeId == null) colors.textSubtle else legibleDrinkTint(slice.colorHex) }
    val total = slices.fold(Milliliters.ZERO) { sum, slice -> sum + slice.amount }
    val parts = named.map { slice ->
        stringResource(
            R.string.history_donut_part,
            slice.name,
            PercentFormatter.format(slice.fraction.toDouble(), formats.locale),
        )
    }.joinToString()
    val description = stringResource(R.string.history_donut, parts)
    WateriCard(modifier.fillMaxWidth(), contentPadding = 20.dp) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        ) {
            val narrow = maxWidth < 295.dp || LocalDensity.current.fontScale > 1.2f
            val segments = named.mapIndexed { i, slice -> DonutSegment(tints[i], slice.fraction) }
            val ring: @Composable () -> Unit = {
                DonutChart(segments, animationKey, size = 128.dp, thickness = 14.dp) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formats.volume(total),
                            style = WateriTheme.typography.numberMedium,
                            color = colors.text,
                            autoSize = TextAutoSize.StepBased(10.sp, 18.sp),
                            maxLines = 1,
                        )
                        Text(
                            stringResource(R.string.history_total),
                            style = WateriTheme.typography.caption,
                            color = colors.textMuted,
                        )
                    }
                }
            }
            val legend: @Composable () -> Unit = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    named.forEachIndexed { i, slice -> LegendRow(slice, tints[i], formats) }
                }
            }
            if (narrow) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    ring()
                    legend()
                }
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    ring()
                    Box(Modifier.weight(1f)) { legend() }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(slice: DrinkSlice, color: Color, formats: HistoryFormats) {
    val colors = WateriTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(WateriTheme.shapes.circle).background(color))
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(
                slice.name,
                style = WateriTheme.typography.labelSmall,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(formats.volume(slice.amount), style = WateriTheme.typography.caption, color = colors.textMuted)
        }
        Text(
            PercentFormatter.format(slice.fraction.toDouble(), formats.locale),
            style = WateriTheme.typography.labelSmall,
            color = colors.text,
        )
    }
}
