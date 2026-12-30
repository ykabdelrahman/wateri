package com.wateri.feature.settings.drinks

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.designsystem.component.ColorGrid
import com.wateri.core.designsystem.component.IconGrid
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.ConfirmDialog
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.component.TextEntrySheet
import com.wateri.feature.settings.component.factorText
import com.wateri.feature.settings.cups.CupBadge
import com.wateri.feature.settings.cups.CupPreview

private enum class DrinkEditor { NAME, ICON, COLOR, FACTOR }

/** Custom drink events; [from] binds them to a [CustomDrinkViewModel]. */
internal data class CustomDrinkActions(
    val onName: (String) -> Unit = {},
    val onIcon: (String) -> Unit = {},
    val onColor: (String) -> Unit = {},
    val onFactor: (Double) -> Unit = {},
    val onSave: () -> Unit = {},
    val onDelete: () -> Unit = {},
) {
    companion object {
        fun from(vm: CustomDrinkViewModel) =
            CustomDrinkActions(vm::setName, vm::setIcon, vm::setColor, vm::setFactor, vm::save, vm::delete)
    }
}

@Composable
internal fun CustomDrinkScreen(onBack: () -> Unit, viewModel: CustomDrinkViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onBack() }
    val actions = remember(viewModel) { CustomDrinkActions.from(viewModel) }
    CustomDrinkContent(state, actions, onBack)
}

/** Name, icon, colour and hydration factor of a custom drink; an existing one also has "Delete drink". */
@Composable
internal fun CustomDrinkContent(state: CustomDrinkUiState, actions: CustomDrinkActions, onBack: () -> Unit) {
    var editor by remember { mutableStateOf<DrinkEditor?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val title = if (state.isNew) R.string.settings_add_custom_drink else R.string.settings_edit_drink
    SettingsScaffold(
        stringResource(title),
        onBack,
        footer = {
            PillButton(
                stringResource(R.string.settings_save),
                onClick = actions.onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        CupPreview(
            state.icon,
            state.colorHex,
            state.name.ifBlank { stringResource(R.string.settings_custom_untitled) },
            stringResource(R.string.settings_factor_short, state.factor),
            onSelectIcon = { editor = DrinkEditor.ICON },
        )
        DrinkRows(state) { editor = it }
        if (state.canDelete) {
            SettingsGroup(title = null) {
                SettingsRow(
                    stringResource(R.string.settings_delete_drink),
                    titleColor = WateriTheme.colors.danger,
                    onClick = { confirmDelete = true },
                )
            }
        }
    }
    editor?.let { open -> DrinkEditorSheet(open, state, actions, onDismiss = { editor = null }) }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.settings_delete_drink_title, state.name.trim()),
            message = stringResource(R.string.settings_delete_drink_body),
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

@Composable
private fun DrinkRows(state: CustomDrinkUiState, onOpen: (DrinkEditor) -> Unit) {
    SettingsGroup(
        title = null,
        footer = if (state.nameTaken) stringResource(R.string.settings_drink_name_taken) else null,
    ) {
        SettingsRow(
            stringResource(R.string.settings_name),
            value = state.name.ifBlank { stringResource(R.string.settings_required) },
            titleColor = if (state.nameTaken) WateriTheme.colors.danger else null,
            onClick = { onOpen(DrinkEditor.NAME) },
        )
        SettingsDivider()
        SettingsRow(
            stringResource(R.string.settings_icon),
            trailing = { CupBadge(state.icon, state.colorHex, size = 36.dp) },
            onClick = { onOpen(DrinkEditor.ICON) },
        )
        SettingsDivider()
        SettingsRow(
            stringResource(R.string.settings_color),
            trailing = { CupBadge(null, state.colorHex, size = 28.dp) },
            onClick = { onOpen(DrinkEditor.COLOR) },
        )
        SettingsDivider()
        SettingsRow(
            stringResource(R.string.settings_hydration_impact),
            value = factorText(state.factor),
            onClick = { onOpen(DrinkEditor.FACTOR) },
        )
    }
}

@Composable
private fun DrinkEditorSheet(
    editor: DrinkEditor,
    state: CustomDrinkUiState,
    actions: CustomDrinkActions,
    onDismiss: () -> Unit,
) {
    val tint = DrinkPalette.parseHex(state.colorHex, WateriTheme.colors.water)
    val done = { apply: () -> Unit ->
        apply()
        onDismiss()
    }
    when (editor) {
        DrinkEditor.NAME -> TextEntrySheet(stringResource(R.string.settings_name), state.name, {
            done { actions.onName(it) }
        }, onDismiss, maxLength = CustomDrinkViewModel.MAX_NAME)

        DrinkEditor.ICON -> WateriBottomSheet(onDismissRequest = onDismiss) {
            SheetHeader(stringResource(R.string.settings_icon), onClose = onDismiss)
            IconGrid(WateriIcons.drinkKeys, WateriIcons.canonicalKey(state.icon), {
                done { actions.onIcon(it) }
            }, Modifier.padding(20.dp), tint = tint)
        }

        DrinkEditor.COLOR -> WateriBottomSheet(onDismissRequest = onDismiss) {
            SheetHeader(stringResource(R.string.settings_color), onClose = onDismiss)
            ColorGrid(DrinkPalette.colors, tint, {
                done { actions.onColor(DrinkPalette.toHex(it)) }
            }, Modifier.padding(20.dp))
        }

        DrinkEditor.FACTOR -> FactorSheet(state.factor, state.unit, { done { actions.onFactor(it) } }, onDismiss)
    }
}
