package com.wateri.feature.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.NumberPad
import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.designsystem.component.SelectableOptionCard
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.applyTo
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.ClimateScene
import com.wateri.core.model.profile.Climate

/** Single-line text entry ("Your name", cup name, custom message when [singleLine] is false). */
@Composable
internal fun TextEntrySheet(
    title: String,
    initial: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    placeholder: String = "",
    maxLength: Int = 40,
    singleLine: Boolean = true,
    insert: (text: String, token: String) -> String = { text, token -> text + token },
    belowField: @Composable ((insert: (String) -> Unit) -> Unit)? = null,
) {
    var field by rememberSaveable(initial, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))
    }
    val text = field.text
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val colors = WateriTheme.colors
    val valid = text.isNotBlank()
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(title, onClose = onDismiss, onConfirm = { onConfirm(text.trim()) }, confirmEnabled = valid)
        Box(
            Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .fillMaxWidth()
                .clip(WateriTheme.shapes.medium)
                .background(colors.card)
                .border(1.5.dp, colors.primary, WateriTheme.shapes.medium)
                .heightIn(min = if (singleLine) 56.dp else 120.dp)
                .padding(16.dp),
        ) {
            if (text.isEmpty()) Text(placeholder, style = WateriTheme.typography.body, color = colors.textSubtle)
            BasicTextField(
                value = field,
                onValueChange = { field = if (it.text.length <= maxLength) it else field },
                singleLine = singleLine,
                textStyle = WateriTheme.typography.body.copy(color = colors.text),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = if (singleLine) ImeAction.Done else ImeAction.Default,
                ),
                keyboardActions = KeyboardActions(onDone = { if (valid) onConfirm(text.trim()) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
        }
        Text(
            "${text.length} / $maxLength",
            style = WateriTheme.typography.caption,
            color = colors.textMuted,
            modifier = Modifier.align(Alignment.End).padding(horizontal = 24.dp),
        )
        belowField?.invoke { token ->
            val next = insert(text, token).take(maxLength)
            field = TextFieldValue(next, TextRange(next.length))
        }
    }
}

/**
 * Whole-number entry with the house [NumberPad] ("Drink amount", "Daily goal"). Confirm is enabled while
 * [isValid] accepts the typed amount (default: above zero, or any amount with [allowZero]). While it does not, the
 * [note] turns the danger colour and is read out with the amount.
 */
@Composable
internal fun AmountSheet(
    title: String,
    unitLabel: String,
    initialDigits: String,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
    maxDigits: Int = 4,
    note: String? = null,
    allowZero: Boolean = false,
    isValid: (Int) -> Boolean = { allowZero || it > 0 },
) {
    var digits by rememberSaveable { mutableStateOf(initialDigits) }
    var replace by rememberSaveable { mutableStateOf(true) }
    val colors = WateriTheme.colors
    val amount = digits.toIntOrNull() ?: 0
    val valid = isValid(amount)
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(
            title,
            onClose = onDismiss,
            onConfirm = { if (valid) onConfirm(amount) },
            confirmEnabled = valid,
        )
        val typed = "${digits.ifEmpty { "0" }} $unitLabel"
        val spoken = if (!valid && note != null) "$typed. $note" else typed
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .clearAndSetSemantics {
                    contentDescription = spoken
                    liveRegion = LiveRegionMode.Polite
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                digits.ifEmpty { "0" },
                style = WateriTheme.typography.numberHero,
                color = if (digits.isEmpty()) colors.textSubtle else colors.text,
            )
            Text(
                " $unitLabel",
                style = WateriTheme.typography.title,
                color = colors.textMuted,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
        if (note != null) {
            Text(
                note,
                style = WateriTheme.typography.caption,
                color = if (valid) colors.textMuted else colors.danger,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 4.dp),
            )
        }
        NumberPad(
            onKey = { key: NumberPadKey ->
                digits = key.applyTo(if (replace && key != NumberPadKey.Backspace) "" else digits, maxDigits)
                replace = false
            },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
}

/** One option of an [OptionSheet]. */
internal data class SheetOption<T>(
    val value: T,
    val title: String,
    val subtitle: String? = null,
    val icon: Int? = null,
    val iconColor: Color? = null,
)

/** Single choice from large option cards (gender, activity, climate, reminder type); picks close the sheet. */
@Composable
internal fun <T> OptionSheet(
    title: String,
    options: List<SheetOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(title, onClose = onDismiss)
        Column(
            Modifier.selectableGroup().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (selected is Climate) ClimateScene(selected, Modifier.fillMaxWidth())
            options.forEach { option ->
                SelectableOptionCard(
                    title = option.title,
                    subtitle = option.subtitle,
                    icon = option.icon,
                    iconColor = option.iconColor,
                    selected = option.value == selected,
                    onClick = {
                        onSelect(option.value)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
