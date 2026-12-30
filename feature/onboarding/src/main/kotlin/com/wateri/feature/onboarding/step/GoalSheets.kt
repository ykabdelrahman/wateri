package com.wateri.feature.onboarding.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.NumberPad
import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.SelectableOptionCard
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.applyTo
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.onboarding.R
import kotlin.math.roundToInt

private val unitNames = mapOf(
    VolumeUnit.ML to R.string.unit_ml,
    VolumeUnit.L to R.string.unit_l,
    VolumeUnit.US_OZ to R.string.unit_us_oz,
    VolumeUnit.UK_OZ to R.string.unit_uk_oz,
)

@Composable
internal fun UnitSheet(selected: VolumeUnit, onSelect: (VolumeUnit) -> Unit, onDismiss: () -> Unit) {
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(stringResource(R.string.onboarding_unit_sheet_title), onClose = onDismiss)
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            VolumeUnit.entries.forEach { unit ->
                SelectableOptionCard(
                    title = stringResource(unitNames.getValue(unit)),
                    subtitle = unitSymbol(unit),
                    selected = unit == selected,
                    onClick = {
                        onSelect(unit)
                        onDismiss()
                    },
                )
            }
        }
    }
}

/** Typing unit of the goal pad: whole millilitres for ml / L, whole ounces for the oz units. */
internal fun VolumeUnit.padUnit(): VolumeUnit = if (this == VolumeUnit.L) VolumeUnit.ML else this

@Composable
internal fun GoalSheet(
    unit: VolumeUnit,
    current: Milliliters,
    onConfirm: (Milliliters?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WateriTheme.colors
    val padUnit = unit.padUnit()
    var digits by rememberSaveable { mutableStateOf(current.toUnit(padUnit).roundToInt().toString()) }
    var replace by rememberSaveable { mutableStateOf(true) }
    val amount = digits.toIntOrNull() ?: 0
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(
            stringResource(R.string.onboarding_goal_sheet_title),
            onClose = onDismiss,
            onConfirm = {
                onConfirm(Milliliters.of(amount.toDouble(), padUnit))
                onDismiss()
            },
            confirmEnabled = amount > 0,
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("$amount ${unitSymbol(padUnit)}", style = WateriTheme.typography.numberLarge, color = colors.text)
            NumberPad(onKey = { key ->
                digits = key.applyTo(if (replace && key != NumberPadKey.Backspace) "" else digits, maxDigits = 5)
                replace = false
            })
            SecondaryButton(
                stringResource(R.string.onboarding_goal_use_calculated),
                onClick = {
                    onConfirm(null)
                    onDismiss()
                },
                quiet = true,
            )
        }
    }
}
