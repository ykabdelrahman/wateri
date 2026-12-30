package com.wateri.core.designsystem.component

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme
import java.time.LocalTime

/** Shared by reminder schedules, daily reset and drink logging. Both input modes edit one time. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WateriTimePicker(time: LocalTime, onPick: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val use24h = DateFormat.is24HourFormat(LocalContext.current)
    val state = rememberTimePickerState(time.hour, time.minute, use24h)
    val window = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val compact = with(density) { window.height.toDp() < 540.dp }
    val split = compact && with(density) { window.width.toDp() >= 580.dp }
    var mode by rememberSaveable { mutableIntStateOf(if (compact) 1 else 0) }
    val keyboard = LocalSoftwareKeyboardController.current
    val header: @Composable (Modifier) -> Unit = { modifier ->
        SheetHeader(
            stringResource(R.string.ds_change_time),
            modifier = modifier,
            onClose = onDismiss,
            onConfirm = {
                onPick(LocalTime.of(state.hour, state.minute))
                onDismiss()
            },
        )
    }
    val tabs: @Composable (Modifier) -> Unit = { modifier ->
        SegmentedTabs(
            listOf(stringResource(R.string.ds_clock), stringResource(R.string.ds_keyboard)),
            selectedIndex = mode,
            onSelect = {
                if (it == 0) keyboard?.hide()
                mode = it
            },
            modifier = modifier,
        )
    }
    val editor: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier, contentAlignment = Alignment.TopCenter) {
            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                if (mode == 0) {
                    TimePicker(
                        state,
                        colors = wateriTimePickerColors(),
                        layoutType = if (split) TimePickerLayoutType.Horizontal else TimePickerLayoutType.Vertical,
                    )
                } else {
                    TimeInput(state, colors = wateriTimePickerColors())
                }
            }
        }
    }
    WateriBottomSheet(onDismissRequest = onDismiss) {
        when {
            // The keyboard can leave little more than the height of the fields. Keep Done beside them.
            split && mode == 1 -> Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
                Column(Modifier.weight(1f)) {
                    header(Modifier)
                    tabs(Modifier.padding(horizontal = 12.dp))
                }
                editor(Modifier.width(306.dp).padding(top = 4.dp))
            }

            split -> {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    header(Modifier.weight(1f))
                    tabs(Modifier.weight(1f).padding(horizontal = 12.dp))
                }
                editor(Modifier.fillMaxWidth().padding(top = 6.dp))
            }

            else -> {
                header(Modifier)
                tabs(
                    Modifier.align(Alignment.CenterHorizontally).widthIn(max = 390.dp)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
                editor(Modifier.fillMaxWidth().padding(top = 14.dp))
            }
        }
    }
}

/** Material's defaults pull in an off-palette tertiary for AM/PM; map every slot to Wateri roles. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun wateriTimePickerColors() = WateriTheme.colors.let { c ->
    TimePickerDefaults.colors(
        clockDialColor = c.surfaceVariant,
        clockDialSelectedContentColor = c.onPrimary,
        clockDialUnselectedContentColor = c.text,
        selectorColor = c.primary,
        containerColor = c.card,
        periodSelectorBorderColor = c.outline,
        periodSelectorSelectedContainerColor = c.primaryContainer,
        periodSelectorUnselectedContainerColor = c.card,
        periodSelectorSelectedContentColor = c.primary,
        periodSelectorUnselectedContentColor = c.textMuted,
        timeSelectorSelectedContainerColor = c.primaryContainer,
        timeSelectorUnselectedContainerColor = c.surfaceVariant,
        timeSelectorSelectedContentColor = c.primary,
        timeSelectorUnselectedContentColor = c.text,
    )
}
