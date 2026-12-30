package com.wateri.feature.settings.profile

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.WeightPicker
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.settings.R

/** Keep the draft on rotation. Only Done saves the weight and selected unit. */
@Composable
internal fun WeightSheet(
    weightKg: Double,
    unit: WeightUnit,
    onConfirm: (Double, WeightUnit) -> Unit,
    onDismiss: () -> Unit,
) {
    var kg by rememberSaveable { mutableDoubleStateOf(weightKg) }
    var shownUnit by rememberSaveable { mutableStateOf(unit) }
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(stringResource(R.string.settings_weight), onClose = onDismiss, onConfirm = {
            onConfirm(kg, shownUnit)
        })
        WeightPicker(
            weightKg = kg,
            unit = shownUnit,
            rangeKg = ProfileViewModel.MIN_KG..ProfileViewModel.MAX_KG,
            onWeightChange = { kg = it },
            onUnitChange = { shownUnit = it },
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )
    }
}
