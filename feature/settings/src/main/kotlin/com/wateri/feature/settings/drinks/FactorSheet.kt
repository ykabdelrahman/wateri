package com.wateri.feature.settings.drinks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.HydrationRing
import com.wateri.core.designsystem.visual.RingSegment
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.factorText
import kotlin.math.roundToInt

/**
 * Hydration factor 0.5–1.0 in steps of 0.1 (no drink counts for more than its volume), with what it means for a typical glass in the user's [unit]
 * (250 ml, or 8 oz / 8 fl oz).
 */
@Composable
internal fun FactorSheet(factor: Double, unit: VolumeUnit, onConfirm: (Double) -> Unit, onDismiss: () -> Unit) {
    var value by remember { mutableFloatStateOf(factor.toFloat().coerceIn(MIN, MAX)) }
    val colors = WateriTheme.colors
    val rounded = (value * 10).roundToInt() / 10.0
    val label = factorText(rounded)
    val locale = LocalConfiguration.current.locales[0]
    val glass = FactorExample.glass(unit)
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(stringResource(R.string.settings_hydration_impact), onClose = onDismiss, onConfirm = {
            onConfirm(rounded)
        })
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            HydrationRing(
                segments = listOf(RingSegment(colors.primary, rounded.toFloat())),
                modifier = Modifier.size(146.dp),
                strokeWidth = 11.dp,
            ) {
                Text(
                    label,
                    style = WateriTheme.typography.numberMedium,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
        Text(
            stringResource(
                R.string.settings_factor_example,
                VolumeFormatter.format(glass, unit, locale),
                VolumeFormatter.format(FactorExample.counted(glass, rounded), unit, locale),
            ),
            style = WateriTheme.typography.bodySmall,
            color = colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        )
        Slider(
            value = value,
            onValueChange = { value = it },
            valueRange = MIN..MAX,
            steps = STEPS,
            colors = SliderDefaults.colors(
                thumbColor = colors.primary,
                activeTrackColor = colors.primary,
                inactiveTrackColor = colors.track,
                activeTickColor = colors.onPrimary,
                inactiveTickColor = colors.outline,
            ),
            // TalkBack reads "×0.9" rather than the slider's raw 70 %.
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .semantics { stateDescription = label },
        )
    }
}

private val MIN = HydrationFactor.CUSTOM_RANGE.start.toFloat()
private val MAX = HydrationFactor.CUSTOM_RANGE.endInclusive.toFloat()

/** 0.5, 0.6 … 1.0 → 4 stops between the ends. */
private const val STEPS = 4

/** The glass the factor example talks about: 250 ml, or 8 oz in either ounce. */
internal object FactorExample {
    private const val GLASS_ML = 250.0
    private const val GLASS_OZ = 8.0

    fun glass(unit: VolumeUnit): Milliliters = when (unit) {
        VolumeUnit.ML, VolumeUnit.L -> Milliliters(GLASS_ML)
        VolumeUnit.US_OZ, VolumeUnit.UK_OZ -> Milliliters(GLASS_OZ * unit.millilitersPerUnit)
    }

    fun counted(glass: Milliliters, factor: Double): Milliliters = Milliliters(glass.value * factor)
}
