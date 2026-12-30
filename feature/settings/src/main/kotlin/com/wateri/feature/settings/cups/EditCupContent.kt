package com.wateri.feature.settings.cups

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.ConfirmDialog
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.component.factorText

/** Which Edit Cup sheet is open. */
internal enum class CupEditor { NAME, TYPE, FACTOR, AMOUNT, ICON, COLOR }

/** Edit Cup: live badge preview, the cup's fields as rows, Delete, and Save pinned at the bottom. */
@Composable
internal fun EditCupContent(state: EditCupUiState, actions: EditCupActions, onBack: () -> Unit) {
    var editor by remember { mutableStateOf<CupEditor?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val form = state.form
    val colors = WateriTheme.colors
    SettingsScaffold(
        stringResource(if (state.isNew) R.string.settings_add_cup else R.string.settings_edit_cup),
        onBack,
        footer = {
            PillButton(
                stringResource(R.string.settings_save),
                onClick = actions.onSave,
                enabled = form != null,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        if (form == null) return@SettingsScaffold
        val amount = "${form.digits.ifEmpty { "0" }} ${unitSymbol(state.padUnit)}"
        val tallWater = (form.volume(state.padUnit)?.value ?: 0.0) >= 450
        CupPreview(
            form.icon,
            form.colorHex,
            drinkName(form.name.ifBlank { state.drinkType?.name.orEmpty() }),
            amount,
            onSelectIcon = { editor = CupEditor.ICON },
            tallWater = tallWater,
        )
        val errors = if (state.showErrors) state.errors else emptySet()
        SettingsGroup(title = null, footer = errors.firstOrNull()?.let { stringResource(errorText(it)) }) {
            SettingsRow(
                stringResource(R.string.settings_name),
                value = form.name.ifBlank { stringResource(R.string.settings_required) }.let { drinkName(it) },
                titleColor = if (CupFormError.NAME_REQUIRED in errors) colors.danger else null,
                onClick = { editor = CupEditor.NAME },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_drink_type),
                value = state.drinkType?.name?.let { drinkName(it) },
                onClick = { editor = CupEditor.TYPE },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_hydration_impact),
                subtitle = stringResource(
                    if (state.factorEditable) R.string.settings_factor_custom else R.string.settings_factor_fixed,
                ),
                value = factorText(form.factor),
                onClick = if (state.factorEditable) ({ editor = CupEditor.FACTOR }) else null,
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_drink_amount),
                value = amount,
                titleColor = if (errors.any { it != CupFormError.NAME_REQUIRED }) colors.danger else null,
                onClick = { editor = CupEditor.AMOUNT },
            )
        }
        SettingsGroup(title = null) {
            SettingsRow(
                stringResource(R.string.settings_icon),
                trailing = { CupBadge(form.icon, form.colorHex, size = 36.dp, tallWater = tallWater) },
                onClick = { editor = CupEditor.ICON },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_color),
                trailing = { CupBadge(null, form.colorHex, size = 28.dp) },
                onClick = { editor = CupEditor.COLOR },
            )
        }
        if (state.canDelete) {
            SettingsGroup(title = null) {
                SettingsRow(
                    stringResource(R.string.settings_delete_cup),
                    titleColor = colors.danger,
                    onClick = { confirmDelete = true },
                )
            }
        }
    }
    editor?.let { open -> EditCupSheet(open, state, actions, onDismiss = { editor = null }) }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.settings_delete_cup_title, drinkName(form?.name.orEmpty())),
            message = stringResource(R.string.settings_delete_cup_body),
            confirmLabel = stringResource(R.string.settings_delete),
            onConfirm = {
                confirmDelete = false
                actions.onDelete()
            },
            onDismiss = { confirmDelete = false },
            destructive = true,
        )
    }
}

private fun errorText(error: CupFormError): Int = when (error) {
    CupFormError.NAME_REQUIRED -> R.string.settings_cup_error_name
    CupFormError.AMOUNT_REQUIRED -> R.string.settings_cup_error_amount
    CupFormError.AMOUNT_TOO_LARGE -> R.string.settings_cup_error_large
}
