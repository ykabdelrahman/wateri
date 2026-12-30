package com.wateri.feature.log

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.component.DateChip
import com.wateri.core.designsystem.component.EmptyState
import com.wateri.core.designsystem.component.NumberPad
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SearchField
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.TimeChip
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.WateriTimePicker
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.log.component.AmountDisplay
import com.wateri.feature.log.component.CommonAmounts
import com.wateri.feature.log.component.DrinkCarousel
import com.wateri.feature.log.component.DrinkResults
import com.wateri.feature.log.component.LogDatePicker
import com.wateri.feature.log.component.LogHeader
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private enum class Picker { NONE, DATE, TIME, DELETE }

@Composable
fun LogContent(state: LogUiState, actions: LogActions, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    var picker by rememberSaveable { mutableStateOf(Picker.NONE) }
    val title = when {
        state.searchOpen -> R.string.log_search
        state.mode == LogMode.NEW -> R.string.log_title_other
        else -> R.string.log_title_edit
    }
    val shown by animateFloatAsState(if (state.loading) 0f else 1f, WateriTheme.motion.fast(), label = "loaded")
    BackHandler(enabled = state.searchOpen) { actions.onToggleSearch() }
    BoxWithConstraints(
        modifier.fillMaxSize().background(colors.background).systemBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val catalogue = maxWidth >= 760.dp && maxHeight >= 580.dp
        val wide = catalogue || maxWidth >= 880.dp || (maxWidth >= 600.dp && maxWidth > maxHeight)
        val scroll = rememberScrollState()
        var pinAmount by remember { mutableStateOf(false) }
        val headerTitle = if (pinAmount && !catalogue && !state.searchOpen && !state.notFound) {
            "${state.digits.ifEmpty { "0" }} ${unitSymbol(state.padUnit)}"
        } else {
            stringResource(title)
        }
        val header: @Composable () -> Unit = {
            LogHeader(headerTitle, state.searchOpen, actions.onToggleSearch, actions.onClose)
        }
        Column(Modifier.widthIn(max = if (wide) 1000.dp else 600.dp).fillMaxSize().imePadding()) {
            when {
                state.notFound -> {
                    header()
                    EmptyState(title = stringResource(title), message = stringResource(R.string.log_not_found))
                }

                state.searchOpen -> {
                    DrinkSearchHeader(state, actions, wide)
                    DrinkResults(state, actions.onSelect, Modifier.weight(1f))
                }

                state.loading -> header()

                catalogue -> {
                    Row(Modifier.fillMaxSize().graphicsLayer { alpha = shown }) {
                        Column(Modifier.weight(1.16f)) {
                            header()
                            DrinkResults(state, actions.onSelect, Modifier.weight(1f))
                        }
                        TabletEditor(state, actions, Modifier.weight(1f)) { picker = it }
                    }
                }

                else -> {
                    val details: @Composable () -> Unit = {
                        header()
                        LogDetails(
                            state,
                            actions,
                            scroll,
                            wide,
                            onAmountClipped = { pinAmount = it },
                            onPick = { picker = it },
                        )
                    }
                    if (wide) {
                        Row(Modifier.fillMaxSize().graphicsLayer { alpha = shown }) {
                            Column(Modifier.weight(1f)) { details() }
                            Column(
                                Modifier.weight(1f).fillMaxHeight(),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                                        .padding(horizontal = 20.dp),
                                ) {
                                    NumberPad(onKey = actions.onKey)
                                }
                                LogSubmit(state, actions) { picker = it }
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxSize().graphicsLayer { alpha = shown }) {
                            Column(Modifier.weight(1f)) { details() }
                            LogSubmit(state, actions) { picker = it }
                        }
                    }
                }
            }
        }
    }
    when (picker) {
        Picker.DATE -> LogDatePicker(state.date, state.today, actions.onDateChange) { picker = Picker.NONE }
        Picker.TIME -> WateriTimePicker(state.time, actions.onTimeChange) { picker = Picker.NONE }
        Picker.DELETE -> DeleteConfirmation(actions.onDelete) { picker = Picker.NONE }
        Picker.NONE -> Unit
    }
}

@Composable
private fun DrinkSearchHeader(state: LogUiState, actions: LogActions, wide: Boolean) {
    val search: @Composable (Modifier) -> Unit = { modifier ->
        SearchField(
            state.query,
            actions.onQueryChange,
            modifier.padding(vertical = 4.dp),
            placeholder = stringResource(R.string.log_search),
            autoFocus = true,
        )
    }
    if (wide) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleAction(WateriIcons.Ui.back, stringResource(R.string.log_search_close), actions.onToggleSearch)
            search(Modifier.weight(1f).padding(start = 12.dp))
        }
    } else {
        LogHeader(stringResource(R.string.log_search), true, actions.onToggleSearch, actions.onClose)
        search(Modifier.padding(horizontal = 20.dp))
    }
}

@Composable
private fun LogDetails(
    state: LogUiState,
    actions: LogActions,
    scroll: ScrollState,
    wide: Boolean,
    onAmountClipped: (Boolean) -> Unit,
    onPick: (Picker) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight)) {
            DrinkCarousel(
                state,
                actions.onSelect,
                Modifier.padding(vertical = if (wide) 2.dp else 10.dp),
            )
            // The amount can scroll above the viewport or start below it at large font sizes.
            CurrentAmount(
                state,
                compact = wide,
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    onAmountClipped(coordinates.boundsInWindow().height < coordinates.size.height - 1)
                },
            )
            CommonAmounts(state, actions.onPreset)
            Spacer(Modifier.weight(1f))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LogTime(state, onPick)
                if (!wide) NumberPad(onKey = actions.onKey)
            }
        }
    }
}

@Composable
private fun CurrentAmount(state: LogUiState, compact: Boolean, modifier: Modifier = Modifier) {
    AmountDisplay(
        state.digits,
        state.padUnit,
        state.selected,
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
        counted = state.countedAmount,
        compact = compact,
    )
}

/** Keep the amount and actions visible while the catalogue and the keypad scroll independently. */
@Composable
private fun TabletEditor(state: LogUiState, actions: LogActions, modifier: Modifier, onPick: (Picker) -> Unit) {
    BoxWithConstraints(modifier.fillMaxHeight().padding(top = 10.dp)) {
        val keyHeight = (maxHeight / 10).coerceIn(52.dp, 78.dp)
        val compact = maxHeight < 620.dp
        Column {
            CurrentAmount(state, compact)
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CommonAmounts(state, actions.onPreset)
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LogTime(state, onPick)
                    NumberPad(onKey = actions.onKey, keyHeight = keyHeight)
                }
            }
            LogSubmit(state, actions, onPick)
        }
    }
}

@Composable
private fun LogSubmit(state: LogUiState, actions: LogActions, onPick: (Picker) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 12.dp)) {
        // A text button would split “Delete” mid-word and crowd the save label in a narrow pane.
        val compact = maxWidth < 280.dp * LocalDensity.current.fontScale
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.mode == LogMode.EDIT) {
                if (compact) {
                    CircleAction(
                        icon = WateriIcons.Ui.trash,
                        label = stringResource(R.string.log_delete_title),
                        onClick = { onPick(Picker.DELETE) },
                        tint = WateriTheme.colors.danger,
                    )
                } else {
                    SecondaryButton(
                        stringResource(R.string.log_delete),
                        onClick = { onPick(Picker.DELETE) },
                        destructive = true,
                        quiet = true,
                        modifier = Modifier.weight(0.36f),
                    )
                }
            }
            PillButton(
                stringResource(if (state.mode == LogMode.NEW) R.string.log_add else R.string.log_save),
                onClick = actions.onSubmit,
                enabled = state.canSubmit,
                loading = state.saving,
                modifier = Modifier.weight(0.64f),
            )
        }
    }
}

@Composable
private fun LogTime(state: LogUiState, onPick: (Picker) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val date = when (state.date) {
            LocalDate.MIN -> ""
            state.today -> stringResource(R.string.log_today)
            else -> state.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
        }
        val clock = if (DateFormat.is24HourFormat(LocalContext.current)) "Hm" else "hm"
        val time = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, clock), locale)
        DateChip(date, onClick = { onPick(Picker.DATE) })
        TimeChip(state.time.format(time), onClick = { onPick(Picker.TIME) })
    }
}

@Composable
private fun DeleteConfirmation(onDelete: () -> Unit, onDismiss: () -> Unit) {
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(stringResource(R.string.log_delete_title), onClose = onDismiss)
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                stringResource(R.string.log_delete_body),
                style = WateriTheme.typography.body,
                color = WateriTheme.colors.textMuted,
            )
            DeleteActions(onDelete, onDismiss)
        }
    }
}

@Composable
internal fun DeleteActions(onDelete: () -> Unit, onDismiss: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fitsBoth = maxWidth >= 220.dp * LocalDensity.current.fontScale
        FlowRow(
            Modifier.fillMaxWidth(),
            maxItemsInEachRow = if (fitsBoth) 2 else 1,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SecondaryButton(stringResource(R.string.log_cancel), onDismiss, Modifier.weight(1f))
            SecondaryButton(
                stringResource(R.string.log_delete),
                onClick = {
                    onDismiss()
                    onDelete()
                },
                modifier = Modifier.weight(1f),
                destructive = true,
            )
        }
    }
}
