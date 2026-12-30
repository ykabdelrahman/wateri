package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.appearance.CharacterId

/**
 * Empty screen that points to the next step ("No drinks yet" → "Log a drink"). The mascot carries
 * the mood; [actionLabel] adds a [SecondaryButton] for the one thing the user should do here.
 */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    companion: CharacterId = CharacterId("animal0"),
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        WaterFillCharacter(
            0f,
            emptyList(),
            Modifier.widthIn(max = 154.dp).fillMaxWidth().clearAndSetSemantics {},
            character = companion,
        )
        Spacer(Modifier.height(20.dp))
        Text(
            title,
            style = WateriTheme.typography.title,
            color = WateriTheme.colors.text,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = WateriTheme.typography.body,
            color = WateriTheme.colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
        if (actionLabel != null) {
            Spacer(Modifier.height(20.dp))
            SecondaryButton(actionLabel, onClick = onAction)
        }
    }
}

@ThemePreviews
@Composable
private fun EmptyStatePreview() = PreviewSurface {
    EmptyState(
        title = "No drinks yet today",
        message = "Your first glass sets the tone. Log it and watch the level rise.",
        actionLabel = "Log a drink",
    )
}
