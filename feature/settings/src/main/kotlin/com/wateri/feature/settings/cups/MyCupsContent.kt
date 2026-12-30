package com.wateri.feature.settings.cups

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.ReorderableColumn
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.navigation.EditCupRoute

@Composable
internal fun MyCupsScreen(
    onOpen: (EditCupRoute) -> Unit,
    onBack: () -> Unit,
    viewModel: CupsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MyCupsContent(state, onOpen, viewModel::reorder, onBack)
}

/** My Cups: drag the handles to reorder, tap a cup to edit it, "Add" for a new one. */
@Composable
internal fun MyCupsContent(
    state: CupsUiState,
    onOpen: (EditCupRoute) -> Unit,
    onReorder: (List<Long>) -> Unit,
    onBack: () -> Unit,
) {
    val addNew = { onOpen(EditCupRoute()) }
    SettingsScaffold(
        stringResource(R.string.settings_my_cups),
        onBack,
        action = stringResource(R.string.settings_add),
        onAction = addNew,
    ) {
        if (state.cups.isNotEmpty()) {
            ReminderPreview(state)
            SectionHeader(
                stringResource(R.string.settings_cups_order),
                subtitle = stringResource(R.string.settings_cups_reorder),
            )
        }
        WateriCard(Modifier.fillMaxWidth()) {
            ReorderableColumn(
                items = state.cups,
                key = { it.id },
                label = { "${drinkName(it.name)} ${VolumeFormatter.format(it.volume, state.unit)}" },
                onReorder = { keys -> onReorder(keys.map { it as Long }) },
            ) { cup, handle ->
                CupRow(cup, state.unit, onClick = { onOpen(EditCupRoute(cup.id)) }, handle = handle)
            }
            if (state.cups.isEmpty()) {
                SettingsRow(
                    stringResource(R.string.settings_add_cup),
                    titleColor = WateriTheme.colors.primary,
                    onClick = addNew,
                )
            }
        }
        Text(
            stringResource(R.string.settings_cups_footer),
            style = WateriTheme.typography.bodySmall,
            color = WateriTheme.colors.textMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun CupRow(cup: Cup, unit: VolumeUnit, onClick: () -> Unit, handle: @Composable () -> Unit) {
    val colors = WateriTheme.colors
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f)
                .heightIn(min = 64.dp)
                .wateriClickable(role = Role.Button, pressedScale = 0.985f, onClick = onClick)
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CupBadge(cup.icon, cup.colorHex, tallWater = cup.volume.value >= 450)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                Text(drinkName(cup.name), style = WateriTheme.typography.label, color = colors.text)
                Text(
                    VolumeFormatter.format(cup.volume, unit),
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
            Icon(
                painterResource(WateriIcons.Ui.chevronRight),
                null,
                Modifier.padding(start = 4.dp).size(18.dp),
                tint = colors.textSubtle,
            )
        }
        handle()
    }
}

@Composable
private fun ReminderPreview(state: CupsUiState) {
    val colors = WateriTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp)
            .background(colors.primaryContainer, WateriTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            stringResource(R.string.settings_cups_shortcuts),
            color = colors.text,
            style = WateriTheme.typography.titleSmall,
        )
        Text(
            stringResource(R.string.settings_cups_shortcuts_hint),
            color = colors.textMuted,
            style = WateriTheme.typography.bodySmall,
        )
        Row(
            Modifier.padding(top = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.cups.take(3).forEach { cup ->
                Column(
                    Modifier.weight(1f).background(colors.card, WateriTheme.shapes.medium).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DrinkIllustration(
                        cup.icon,
                        DrinkPalette.parseHex(cup.colorHex, colors.water),
                        Modifier.size(34.dp),
                        tallWater = cup.volume.value >= 450,
                    )
                    Text(
                        VolumeFormatter.format(cup.volume, state.unit),
                        color = colors.text,
                        style = WateriTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
