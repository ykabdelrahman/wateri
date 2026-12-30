package com.wateri.feature.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * One settings group: [SectionHeader] (optional), a card of rows and an optional muted [footer] that
 * explains the group, like the original's notes under "Stop when 100%".
 */
@Composable
internal fun SettingsGroup(
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            SectionHeader(title, subtitle = subtitle)
        } else {
            Spacer(Modifier.height(16.dp))
        }
        WateriCard(Modifier.fillMaxWidth(), content = content)
        if (footer != null) {
            Text(
                footer,
                style = WateriTheme.typography.caption,
                color = WateriTheme.colors.textMuted,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            )
        }
    }
}

/** Rows separated by hairlines; [inset] aligns the hairline with text after a leading icon. */
@Composable
internal fun <T> DividedRows(items: List<T>, inset: Boolean = false, row: @Composable (T) -> Unit) {
    items.forEachIndexed { index, item ->
        if (index > 0) SettingsDivider(inset = inset)
        row(item)
    }
}
