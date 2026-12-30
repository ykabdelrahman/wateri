package com.wateri.feature.log.component

import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R as DesignR
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.theme.WateriTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Material date picker (themed by `WateriTheme`); future days are not selectable. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LogDatePicker(date: LocalDate, today: LocalDate, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val todayMillis = remember(today) { today.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() }
    val selectable = remember(todayMillis) { UpToToday(todayMillis, today.year) }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = minOf(date, today).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        yearRange = (today.year - YEARS_BACK)..today.year,
        selectableDates = selectable,
    )
    val colors = WateriTheme.colors
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(
            stringResource(DesignR.string.ds_change_date),
            onClose = onDismiss,
            onConfirm = {
                state.selectedDateMillis?.let {
                    onPick(minOf(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate(), today))
                }
                onDismiss()
            },
            confirmEnabled = state.selectedDateMillis != null,
        )
        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            DatePicker(
                state,
                modifier = Modifier.widthIn(max = 410.dp).align(Alignment.CenterHorizontally),
                colors = DatePickerDefaults.colors(
                    containerColor = colors.background,
                    selectedDayContainerColor = colors.primary,
                    selectedDayContentColor = colors.onPrimary,
                    todayContentColor = colors.primary,
                    todayDateBorderColor = colors.primary,
                    dayContentColor = colors.text,
                    weekdayContentColor = colors.textMuted,
                ),
                title = null,
            )
        }
    }
}

/** Days up to and including today (UTC-midnight millis, as the Material picker reports them). */
@OptIn(ExperimentalMaterial3Api::class)
private class UpToToday(private val todayMillis: Long, private val year: Int) : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayMillis

    override fun isSelectableYear(year: Int) = year <= this.year
}

private const val YEARS_BACK = 10
