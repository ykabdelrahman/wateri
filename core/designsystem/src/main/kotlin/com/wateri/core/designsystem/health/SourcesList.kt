package com.wateri.core.designsystem.health

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.theme.WateriTheme

/** [sources] as tappable rows (title, then "Publisher · year"); a tap opens the page in the browser. */
@Composable
fun SourcesList(sources: List<HydrationSource>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        sources.forEachIndexed { index, source ->
            if (index > 0) SettingsDivider()
            SourceRow(source)
        }
    }
}

@Composable
private fun SourceRow(source: HydrationSource) {
    val colors = WateriTheme.colors
    val context = LocalContext.current
    val publisher = stringResource(source.publisher)
    val byline = source.year?.let { stringResource(R.string.ds_source_byline, publisher, it.toString()) } ?: publisher
    Row(
        Modifier
            .fillMaxWidth()
            .wateriClickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.ds_source_open),
                pressedScale = 0.985f,
            ) { context.openLink(source.url) }
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(source.title, style = WateriTheme.typography.body, color = colors.text)
            Text(byline, style = WateriTheme.typography.bodySmall, color = colors.textMuted)
        }
        Spacer(Modifier.width(4.dp))
        Icon(painterResource(R.drawable.ui_chevron_right), null, Modifier.size(18.dp), tint = colors.textSubtle)
    }
}
