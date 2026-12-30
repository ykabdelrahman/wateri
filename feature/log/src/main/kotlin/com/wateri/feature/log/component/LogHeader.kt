package com.wateri.feature.log.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.log.R

@Composable
internal fun LogHeader(title: String, searchOpen: Boolean, onToggleSearch: () -> Unit, onClose: () -> Unit) {
    val colors = WateriTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleAction(
            icon = if (searchOpen) WateriIcons.Ui.back else WateriIcons.Ui.close,
            label = stringResource(if (searchOpen) R.string.log_search_close else R.string.log_close),
            onClick = if (searchOpen) onToggleSearch else onClose,
        )
        Text(
            title,
            style = WateriTheme.typography.title,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = WateriTheme.typography.title.fontSize),
            color = colors.text,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp).semantics { heading() },
        )
        if (!searchOpen) {
            CircleAction(
                icon = WateriIcons.Ui.search,
                label = stringResource(R.string.log_search),
                tint = colors.primary,
                onClick = onToggleSearch,
            )
        }
    }
}
