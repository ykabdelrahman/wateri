package com.wateri.feature.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.health.DrinkFactorSheet
import com.wateri.core.designsystem.text.CountsAs
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.HistoryFormats
import com.wateri.feature.history.LogItem
import com.wateri.feature.history.R

/**
 * A card of [LogRow]s separated by inset hairlines. With [explainFactors], a
 * quiet "Why drinks count differently" button follows when a row counts for something other than its volume.
 */
@Composable
internal fun LogsCard(
    logs: List<LogItem>,
    formats: HistoryFormats,
    onEditLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
    explainFactors: Boolean = false,
) {
    var factorInfo by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Rows(logs, formats, onEditLog)
        if (explainFactors && logs.any { CountsAs.differs(it.volume, it.hydrated) }) {
            SecondaryButton(
                stringResource(R.string.history_why_counts),
                onClick = { factorInfo = true },
                quiet = true,
            )
        }
    }
    if (factorInfo) DrinkFactorSheet(formats.unit, onDismiss = { factorInfo = false })
}

@Composable
private fun Rows(logs: List<LogItem>, formats: HistoryFormats, onEditLog: (Long) -> Unit) {
    WateriCard(Modifier.fillMaxWidth()) {
        logs.forEachIndexed { index, log ->
            if (index > 0) InsetDivider()
            LogRow(log, formats, onClick = { onEditLog(log.id) })
        }
    }
}

@Composable
internal fun InsetDivider() {
    Box(
        Modifier
            .padding(start = 74.dp, end = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(WateriTheme.colors.divider),
    )
}
