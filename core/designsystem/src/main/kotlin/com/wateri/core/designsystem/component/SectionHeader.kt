package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Title above a group ("Notifications", "Today's Logs") with an optional muted [subtitle] and a
 * trailing text [action] ("View all"). Marked as a heading for screen readers.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 22.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = WateriTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = WateriTheme.colors.text,
                modifier = Modifier.semantics { heading() },
            )
            if (subtitle != null) {
                Text(subtitle, style = WateriTheme.typography.bodySmall, color = WateriTheme.colors.textMuted)
            }
        }
        if (action != null) {
            Text(
                action,
                style = WateriTheme.typography.labelSmall,
                color = WateriTheme.colors.primary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .wateriClickable(onClick = onAction)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SectionHeaderPreview() = PreviewSurface {
    Column {
        SectionHeader("Today's logs", action = "View all")
        SectionHeader("Notifications", subtitle = "Configure how you get reminded")
    }
}
