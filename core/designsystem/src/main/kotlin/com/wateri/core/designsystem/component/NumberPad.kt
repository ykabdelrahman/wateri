package com.wateri.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/** A key press from [NumberPad]. */
sealed interface NumberPadKey {
    data class Digit(val value: Int) : NumberPadKey {
        init {
            require(value in 0..9) { "Digit must be 0..9" }
        }
    }

    data object DoubleZero : NumberPadKey

    data object Backspace : NumberPadKey
}

/** Applies [key] to an amount typed as digits, capped at [maxDigits]. Pure helper for view models. */
fun NumberPadKey.applyTo(current: String, maxDigits: Int = 5): String {
    val next = when (this) {
        is NumberPadKey.Digit -> current + value
        NumberPadKey.DoubleZero -> current + "00"
        NumberPadKey.Backspace -> current.dropLast(1)
    }.trimStart('0')
    return next.take(maxDigits)
}

private val rows: List<List<NumberPadKey>> = listOf(
    listOf(NumberPadKey.Digit(1), NumberPadKey.Digit(2), NumberPadKey.Digit(3)),
    listOf(NumberPadKey.Digit(4), NumberPadKey.Digit(5), NumberPadKey.Digit(6)),
    listOf(NumberPadKey.Digit(7), NumberPadKey.Digit(8), NumberPadKey.Digit(9)),
    listOf(NumberPadKey.DoubleZero, NumberPadKey.Digit(0), NumberPadKey.Backspace),
)

/**
 * 3×4 amount keypad (1–9, 00, 0, ⌫) used by the log sheet. Stateless: emits keys; combine with
 * [applyTo] to edit the amount. Keys grow from a 52 dp minimum and can be taller for a tablet keypad.
 */
@Composable
fun NumberPad(onKey: (NumberPadKey) -> Unit, modifier: Modifier = Modifier, keyHeight: Dp = 52.dp) {
    // A keypad reads 1 2 3 left to right in every language, like the phone dialler; RTL must not mirror it.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        PadKey(key, { onKey(key) }, Modifier.weight(1f).heightIn(min = keyHeight.coerceAtLeast(52.dp)))
                    }
                }
            }
        }
    }
}

@Composable
private fun PadKey(key: NumberPadKey, onClick: () -> Unit, modifier: Modifier) {
    val colors = WateriTheme.colors
    val description = when (key) {
        is NumberPadKey.Digit -> key.value.toString()
        NumberPadKey.DoubleZero -> stringResource(R.string.ds_key_double_zero)
        NumberPadKey.Backspace -> stringResource(R.string.ds_key_delete)
    }
    Box(
        modifier = modifier
            .wateriClickable(pressedScale = 0.94f, onClick = onClick)
            .clip(WateriTheme.shapes.medium)
            .background(if (key == NumberPadKey.Backspace) colors.surfaceVariant else colors.card)
            .border(1.dp, colors.outline.copy(alpha = 0.68f), WateriTheme.shapes.medium)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when (key) {
            is NumberPadKey.Digit -> KeyLabel(key.value.toString())

            NumberPadKey.DoubleZero -> KeyLabel("00")

            NumberPadKey.Backspace -> Icon(
                painterResource(R.drawable.ui_backspace),
                null,
                Modifier.size(24.dp),
                tint = colors.primary,
            )
        }
    }
}

@Composable
private fun KeyLabel(text: String) {
    Text(text, style = WateriTheme.typography.numberMedium, color = WateriTheme.colors.text)
}

@ThemePreviews
@Composable
private fun NumberPadPreview() = PreviewSurface { NumberPad(onKey = {}) }
