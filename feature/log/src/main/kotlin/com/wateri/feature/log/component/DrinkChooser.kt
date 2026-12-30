package com.wateri.feature.log.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.DrinkOption
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.log.LogUiState
import com.wateri.feature.log.R

@Composable
internal fun DrinkCarousel(state: LogUiState, onSelect: (DrinkType) -> Unit, modifier: Modifier = Modifier) {
    val selected = state.drinks.indexOfFirst { it.id == state.selected?.id }
    val motion = WateriTheme.motion
    val target = 84.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.6f)
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        // Fit a whole number of drinks so neither end of a label is clipped at rest.
        val gap = 4.dp
        val count = ((maxWidth + gap) / (target + gap)).toInt().coerceIn(1, 6)
        val width = (maxWidth - gap * (count - 1)) / count
        val scroll = rememberLazyListState()
        LaunchedEffect(selected, count) {
            if (selected < 0) return@LaunchedEffect
            val visible = scroll.layoutInfo.visibleItemsInfo
            val inView = visible.any {
                it.index == selected && it.offset >= 0 &&
                    it.offset + it.size <= scroll.layoutInfo.viewportEndOffset
            }
            if (!inView) {
                val first = if (selected < count) 0 else selected - count / 2
                if (motion.reduced || visible.isEmpty()) {
                    scroll.scrollToItem(first)
                } else {
                    scroll.animateScrollToItem(first)
                }
            }
        }
        LazyRow(
            Modifier.fillMaxWidth().selectableGroup(),
            state = scroll,
            flingBehavior = rememberSnapFlingBehavior(scroll, SnapPosition.Start),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            items(state.drinks, key = { it.id }) { type ->
                // A single wide tile can put its name beside the cup, leaving room for the amount.
                DrinkOption(
                    type,
                    type.id == state.selected?.id,
                    { onSelect(type) },
                    Modifier.width(width),
                    horizontal = count == 1 && width >= 168.dp,
                )
            }
        }
    }
}

@Composable
internal fun DrinkResults(state: LogUiState, onSelect: (DrinkType) -> Unit, modifier: Modifier = Modifier) {
    if (state.drinks.isEmpty()) {
        Text(
            stringResource(R.string.log_no_match, state.query.trim()),
            style = WateriTheme.typography.body,
            color = WateriTheme.colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        )
        return
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // In landscape the keyboard may leave only one row of results visible.
        val short = maxHeight < 180.dp
        val width = if (short) 168.dp else 96.dp
        // Deep links and edits may open the catalogue on a drink far below its first row.
        val first = if (state.searchOpen) {
            0
        } else {
            state.drinks.indexOfFirst {
                it.id == state.selected?.id
            }.coerceAtLeast(0)
        }
        LazyVerticalGrid(
            state = rememberLazyGridState(initialFirstVisibleItemIndex = first),
            columns = GridCells.Adaptive(width * LocalDensity.current.fontScale.coerceIn(1f, 1.6f)),
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = if (short) 2.dp else 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(state.drinks, key = { it.id }) { type ->
                DrinkOption(type, type.id == state.selected?.id, { onSelect(type) }, horizontal = short)
            }
        }
    }
}

@Composable
internal fun CommonAmounts(state: LogUiState, onPreset: (Int) -> Unit) {
    val colors = WateriTheme.colors
    val amounts = if (state.padUnit == VolumeUnit.ML) listOf(150, 250, 330, 500) else listOf(4, 8, 12, 16)
    val label = stringResource(R.string.log_presets)
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .selectableGroup().semantics { contentDescription = label },
    ) {
        val perRow = if (maxWidth >= 270.dp * scale) 4 else 2
        Column {
            amounts.chunked(perRow).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { amount ->
                        val selected = state.digits == amount.toString()
                        Box(
                            Modifier.weight(1f).heightIn(min = 48.dp)
                                .wateriSelectable(selected, role = Role.RadioButton, onClick = { onPreset(amount) })
                                .padding(vertical = 4.dp)
                                .background(
                                    if (selected) colors.primary else colors.surfaceVariant,
                                    WateriTheme.shapes.pill,
                                )
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "$amount ${unitSymbol(state.padUnit)}",
                                style = WateriTheme.typography.labelSmall,
                                color = if (selected) colors.onPrimary else colors.text,
                            )
                        }
                    }
                }
            }
        }
    }
}
