package com.wateri.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/** A fine rim separates a group from the seafoam surface in both colour modes. */
@Composable
fun WateriCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = WateriTheme.colors
    val shape = WateriTheme.shapes.large
    Column(
        modifier = modifier
            .border(1.dp, colors.divider, shape)
            .clip(shape)
            .background(colors.card)
            .then(if (onClick != null) Modifier.wateriClickable(pressedScale = 0.985f, onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

@ThemePreviews
@Composable
private fun WateriCardPreview() = PreviewSurface {
    WateriCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Text("Current hydration", style = WateriTheme.typography.titleSmall, color = WateriTheme.colors.text)
        Text("920 ml · 34%", style = WateriTheme.typography.numberMedium, color = WateriTheme.colors.primary)
        Text(
            "Remaining 1,780 ml",
            style = WateriTheme.typography.bodySmall,
            color = WateriTheme.colors.textMuted,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
