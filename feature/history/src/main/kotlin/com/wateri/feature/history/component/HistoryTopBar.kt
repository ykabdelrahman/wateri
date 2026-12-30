package com.wateri.feature.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.component.SearchField
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.FilterOption
import com.wateri.feature.history.R

@Composable
internal fun HistoryTopBar(
    options: List<FilterOption>,
    selected: FilterOption?,
    onFilter: (Long?) -> Unit,
    onLogDrink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    var filterOpen by rememberSaveable { mutableStateOf(false) }
    val label = selected?.name?.let { drinkName(it) } ?: stringResource(R.string.history_all_drinks)
    val description = stringResource(R.string.history_filter_label, label)
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FlowRow(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.history_title),
                style = WateriTheme.typography.headline,
                color = colors.text,
                modifier = Modifier.padding(end = 8.dp).semantics { heading() },
            )
            Row(
                Modifier.heightIn(min = 48.dp)
                    .wateriClickable(onClickLabel = description) { filterOpen = true }
                    .semantics { contentDescription = description }
                    .padding(vertical = 4.dp)
                    .background(if (selected == null) colors.card else colors.primaryContainer, WateriTheme.shapes.pill)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(painterResource(R.drawable.ic_filter), null, Modifier.size(18.dp), tint = colors.primary)
                Text(
                    label,
                    style = WateriTheme.typography.labelSmall,
                    color = if (selected != null) colors.primary else colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 125.dp),
                )
            }
        }
        CircleAction(
            WateriIcons.Ui.add,
            stringResource(R.string.history_log_drink),
            onLogDrink,
            background = colors.primary,
            tint = colors.onPrimary,
        )
    }
    if (filterOpen) {
        WateriBottomSheet(onDismissRequest = { filterOpen = false }) {
            SheetHeader(stringResource(R.string.history_filter_title), onClose = { filterOpen = false })
            var query by rememberSaveable { mutableStateOf("") }
            val matches = options.filter {
                drinkName(it.name).contains(query.trim(), ignoreCase = true) ||
                    it.name.contains(query.trim(), ignoreCase = true)
            }
            SearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.history_find_drink),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Column(
                Modifier.selectableGroup().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (matches.isEmpty() && query.isNotBlank()) {
                    Text(
                        stringResource(R.string.history_no_match, query.trim()),
                        style = WateriTheme.typography.bodySmall,
                        color = colors.textMuted,
                        modifier = Modifier.padding(16.dp),
                    )
                }
                (listOf(null) + matches).forEach { option ->
                    FilterRow(option, option?.typeId == selected?.typeId) {
                        filterOpen = false
                        onFilter(option?.typeId)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(option: FilterOption?, selected: Boolean, onClick: () -> Unit) {
    val colors = WateriTheme.colors
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .wateriSelectable(selected, role = Role.RadioButton, onClick = onClick)
            .background(if (selected) colors.primaryContainer else colors.card, WateriTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (option != null) {
            DrinkGlyph(option.icon, option.colorHex, size = 36.dp)
        } else {
            Icon(painterResource(R.drawable.ic_filter), null, Modifier.size(36.dp).padding(7.dp), tint = colors.primary)
        }
        Text(
            option?.let { drinkName(it.name) } ?: stringResource(R.string.history_all_drinks),
            modifier = Modifier.weight(1f),
            style = WateriTheme.typography.label,
            color = if (selected) colors.primary else colors.text,
        )
        if (selected) Icon(painterResource(WateriIcons.Ui.check), null, Modifier.size(22.dp), tint = colors.primary)
    }
}
