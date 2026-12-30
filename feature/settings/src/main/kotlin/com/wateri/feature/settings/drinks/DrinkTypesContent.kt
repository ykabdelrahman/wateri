package com.wateri.feature.settings.drinks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.designsystem.component.SearchField
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.health.DrinkFactorSheet
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.DrinkType
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.CheckRow
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.ReorderableColumn
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.cups.CupBadge
import com.wateri.feature.settings.navigation.CustomDrinkRoute

@Composable
internal fun DrinkTypesScreen(
    onOpenCustom: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: DrinkTypesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DrinkTypesContent(state, viewModel::setActive, viewModel::reorder, onOpenCustom, onBack)
}

/** Keep the catalogue and the draggable list separate so toggling one drink never moves the others. */
@Composable
internal fun DrinkTypesContent(
    state: DrinkTypesUiState,
    onActive: (Long, Boolean) -> Unit,
    onReorder: (List<Long>) -> Unit,
    onOpenCustom: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var factorInfo by remember { mutableStateOf(false) }
    val catalogueScroll = rememberScrollState()
    val orderScroll = rememberScrollState()
    SettingsScaffold(
        stringResource(R.string.settings_other_drinks),
        onBack,
        action = stringResource(R.string.settings_add),
        onAction = { onOpenCustom(CustomDrinkRoute.NEW) },
        scrollState = if (tab == 0) catalogueScroll else orderScroll,
        pinned = {
            SegmentedTabs(
                listOf(
                    stringResource(R.string.settings_drinks_all),
                    stringResource(R.string.settings_drinks_order, state.active.size),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(bottom = 8.dp),
            )
        },
    ) {
        if (tab == 0) {
            SearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.settings_drinks_search),
                modifier = Modifier.padding(top = 4.dp),
            )
            // Nothing below the search until the drinks are read: "no results" would be a guess.
            if (!state.loading) DrinkCatalogue(state, query.trim(), onActive, onOpenCustom) { factorInfo = true }
        } else if (!state.loading) {
            ActiveDrinks(state.active, onReorder)
        }
    }
    if (factorInfo) DrinkFactorSheet(state.unit, onDismiss = { factorInfo = false })
}

@Composable
private fun ActiveDrinks(active: List<DrinkType>, onReorder: (List<Long>) -> Unit) {
    SectionHeader(
        stringResource(R.string.settings_drinks_active),
        subtitle = stringResource(R.string.settings_drinks_active_sub),
    )
    WateriCard(Modifier.fillMaxWidth()) {
        ReorderableColumn(
            active,
            key = { it.id },
            label = { drinkName(it.name) },
            onReorder = { keys -> onReorder(keys.map { it as Long }) },
        ) { type, handle ->
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    CupBadge(type.icon, type.colorHex, size = 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(drinkName(type.name), style = WateriTheme.typography.label, color = WateriTheme.colors.text)
                }
                handle()
            }
        }
    }
}

@Composable
private fun DrinkCatalogue(
    state: DrinkTypesUiState,
    query: String,
    onActive: (Long, Boolean) -> Unit,
    onOpenCustom: (Long) -> Unit,
    onWhy: () -> Unit,
) {
    val catalogue = state.catalogue.mapNotNull { (group, types) ->
        val filtered = types.filter { type ->
            query.isBlank() || drinkName(type.name).contains(query, ignoreCase = true) ||
                type.name.contains(query, ignoreCase = true)
        }
        if (filtered.isEmpty()) null else group to filtered
    }
    if (catalogue.isEmpty() && query.isNotBlank()) {
        Text(
            stringResource(R.string.settings_drinks_empty, query),
            style = WateriTheme.typography.body,
            color = WateriTheme.colors.textMuted,
            modifier = Modifier.padding(vertical = 24.dp),
        )
    }
    catalogue.forEach { (group, types) ->
        SettingsGroup(stringResource(group.title)) {
            DividedRows(types, inset = true) { type -> CatalogueRow(type, onActive, onOpenCustom) }
        }
    }
    SettingsGroup(title = null) {
        SettingsRow(
            stringResource(R.string.settings_add_custom_drink),
            titleColor = WateriTheme.colors.primary,
            onClick = { onOpenCustom(CustomDrinkRoute.NEW) },
        )
    }
    SettingsGroup(title = null) {
        SettingsRow(stringResource(R.string.settings_drinks_why), onClick = onWhy)
    }
}

@Composable
private fun CatalogueRow(type: DrinkType, onActive: (Long, Boolean) -> Unit, onEdit: (Long) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CheckRow(
            leading = { CupBadge(type.icon, type.colorHex, size = 38.dp) },
            title = drinkName(type.name),
            subtitle = stringResource(R.string.settings_factor_short, type.hydrationFactor.value),
            checked = type.isActive,
            onClick = { onActive(type.id, !type.isActive) },
            multiple = true,
            modifier = Modifier.weight(1f),
        )
        if (type.isCustom) EditDrinkButton(drinkName(type.name)) { onEdit(type.id) }
    }
}

/** The custom drink's own 48 dp button, a separate node from the row's checkbox. */
@Composable
private fun EditDrinkButton(name: String, onClick: () -> Unit) {
    val label = stringResource(R.string.settings_edit_drink_named, name)
    Box(
        Modifier
            .padding(end = 4.dp)
            .size(48.dp)
            .wateriClickable(pressedScale = 0.9f, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.settings_ic_edit),
            null,
            Modifier.size(20.dp),
            tint = WateriTheme.colors.textMuted,
        )
    }
}
