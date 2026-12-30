package com.wateri.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/** Tappable date of a log ("Oct 20, 2026"); the caller formats the text and opens its picker. */
@Composable
fun DateChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconChip(text, R.drawable.ui_calendar, stringResource(R.string.ds_change_date), onClick, modifier)
}

/** Tappable time of a log ("06:45 PM"); the caller formats the text and opens its picker. */
@Composable
fun TimeChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconChip(text, R.drawable.ui_clock, stringResource(R.string.ds_change_time), onClick, modifier)
}

@Composable
private fun IconChip(text: String, icon: Int, actionLabel: String, onClick: () -> Unit, modifier: Modifier) {
    val colors = WateriTheme.colors
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .wateriClickable(onClickLabel = actionLabel, onClick = onClick)
            .clip(WateriTheme.shapes.pill)
            .background(colors.card)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colors.primary)
        Text(text, style = WateriTheme.typography.labelSmall, color = colors.text)
    }
}

@ThemePreviews
@Composable
private fun DateTimeChipsPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DateChip("Oct 20, 2026", onClick = {})
        TimeChip("06:45 PM", onClick = {})
    }
}
