package com.wateri.feature.onboarding.step

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.onboarding.R

/** Big centred name field like the original ("Enter your name"); optional, keyboard opens on arrival. */
@Composable
internal fun NameStep(
    name: String,
    onNameChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    companion: CharacterId = CharacterId.DEFAULT,
) {
    val colors = WateriTheme.colors
    val focus = remember { FocusRequester() }
    val placeholder = stringResource(R.string.onboarding_name_placeholder)
    val style = WateriTheme.typography.title.copy(textAlign = TextAlign.Start, color = colors.text)
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    Column(modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        StepHeader(stringResource(R.string.onboarding_name_title), stringResource(R.string.onboarding_name_body))
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            BasicTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = style,
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(onNext = { onDone() }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus)
                    .background(colors.card, WateriTheme.shapes.medium)
                    .border(2.dp, colors.primary, WateriTheme.shapes.medium)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .semantics { contentDescription = placeholder },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (name.isEmpty()) Text(placeholder, style = style.copy(color = colors.textSubtle))
                        inner()
                    }
                },
            )
        }
        Friend(companion, Modifier.padding(top = 28.dp).width(154.dp))
    }
}

@ThemePreviews
@Composable
private fun NameStepPreview() = PreviewSurface { NameStep("Omar", {}, {}) }
