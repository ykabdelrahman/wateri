package com.wateri.feature.settings.cups

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.ColorGrid
import com.wateri.core.designsystem.component.DrinkOption
import com.wateri.core.designsystem.component.IconGrid
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.AmountSheet
import com.wateri.feature.settings.component.TextEntrySheet
import com.wateri.feature.settings.component.VolumeEntry
import com.wateri.feature.settings.drinks.FactorSheet

/** Edit Cup events; [from] binds them to an [EditCupViewModel]. */
internal data class EditCupActions(
    val onName: (String) -> Unit = {},
    val onType: (Long) -> Unit = {},
    val onFactor: (Double) -> Unit = {},
    val onAmount: (Int) -> Unit = {},
    val onIcon: (String) -> Unit = {},
    val onColor: (String) -> Unit = {},
    val onSave: () -> Unit = {},
    val onDelete: () -> Unit = {},
) {
    companion object {
        fun from(vm: EditCupViewModel) = EditCupActions(
            vm::setName,
            vm::setDrinkType,
            vm::setFactor,
            vm::setAmount,
            vm::setIcon,
            vm::setColor,
            vm::save,
            vm::delete,
        )
    }
}

/** The sheet for one [CupEditor]. Pickers apply on tap and close; the name and amount confirm with ✓. */
@Composable
internal fun EditCupSheet(editor: CupEditor, state: EditCupUiState, actions: EditCupActions, onDismiss: () -> Unit) {
    val form = state.form ?: return
    val tint = DrinkPalette.parseHex(form.colorHex, WateriTheme.colors.water)
    fun done(apply: () -> Unit) {
        apply()
        onDismiss()
    }
    when (editor) {
        CupEditor.NAME -> TextEntrySheet(
            title = stringResource(R.string.settings_name),
            initial = drinkName(form.name),
            maxLength = CupForm.MAX_NAME,
            onConfirm = { done { actions.onName(it) } },
            onDismiss = onDismiss,
        )

        CupEditor.TYPE -> WateriBottomSheet(onDismissRequest = onDismiss) {
            SheetHeader(stringResource(R.string.settings_drink_type), onClose = onDismiss)
            val columns = if (LocalDensity.current.fontScale > 1.2f) 2 else 3
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.drinkTypes.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { type ->
                            DrinkOption(
                                type,
                                selected = type.id == form.drinkTypeId,
                                onClick = { done { actions.onType(type.id) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        CupEditor.FACTOR -> FactorSheet(form.factor, state.padUnit, onConfirm = {
            done { actions.onFactor(it) }
        }, onDismiss = onDismiss)

        CupEditor.AMOUNT -> AmountSheet(
            title = stringResource(R.string.settings_drink_amount),
            unitLabel = unitSymbol(state.padUnit),
            initialDigits = form.digits,
            maxDigits = VolumeEntry.maxDigits(state.padUnit),
            onConfirm = { done { actions.onAmount(it) } },
            onDismiss = onDismiss,
        )

        CupEditor.ICON -> WateriBottomSheet(onDismissRequest = onDismiss) {
            SheetHeader(stringResource(R.string.settings_icon), onClose = onDismiss)
            IconGrid(
                iconKeys = WateriIcons.drinkKeys,
                selectedKey = WateriIcons.canonicalKey(form.icon),
                onSelect = { done { actions.onIcon(it) } },
                tint = tint,
                modifier = Modifier.padding(20.dp),
            )
        }

        CupEditor.COLOR -> WateriBottomSheet(onDismissRequest = onDismiss) {
            SheetHeader(stringResource(R.string.settings_color), onClose = onDismiss)
            ColorGrid(
                colors = DrinkPalette.colors,
                selected = tint,
                onSelect = { done { actions.onColor(DrinkPalette.toHex(it)) } },
                modifier = Modifier.padding(20.dp),
            )
        }
    }
}
