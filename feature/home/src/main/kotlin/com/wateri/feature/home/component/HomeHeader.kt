package com.wateri.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R as DsR
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.feature.home.HomeActions
import com.wateri.feature.home.HomeUiState
import com.wateri.feature.home.R
import com.wateri.feature.home.banner.ReminderBannerCard
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.delay

@Composable
internal fun HomeHeader(state: HomeUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.home_today),
                    style = WateriTheme.typography.headline,
                    color = colors.text,
                    modifier = Modifier.semantics { heading() },
                )
                if (state.showCalendar) CalendarLine()
            }
            if (state.layout == HomeLayout.CHARACTER) {
                Shortcut(DsR.drawable.ui_face, R.string.home_change, actions.onOpenCharacters)
            }
            Shortcut(DsR.drawable.ui_bell, R.string.home_reminders, actions.onOpenReminders)
        }
        val banner = state.reminderBanner ?: return@Column
        var open by rememberSaveable(banner.problemKey) { mutableStateOf(false) }
        Row(
            Modifier.fillMaxWidth().wateriClickable { open = true }
                .background(colors.card.copy(alpha = 0.85f), WateriTheme.shapes.medium)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(painterResource(DsR.drawable.ui_clock), null, Modifier.size(20.dp), tint = colors.warning)
            Text(
                stringResource(R.string.home_banner_title),
                style = WateriTheme.typography.labelSmall,
                color = colors.text,
                modifier = Modifier.weight(1f),
            )
            Icon(painterResource(DsR.drawable.ui_chevron_right), null, Modifier.size(17.dp), tint = colors.textMuted)
        }
        if (open) {
            WateriBottomSheet(onDismissRequest = { open = false }) {
                ReminderBannerCard(
                    banner,
                    actions.onFixExactAlarms,
                    actions.onFixBattery,
                    onDismiss = {
                        open = false
                        actions.onDismissReminderBanner()
                    },
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun Shortcut(icon: Int, name: Int, action: () -> Unit) {
    val colors = WateriTheme.colors
    Box(
        Modifier.size(48.dp).wateriClickable(onClick = action)
            .background(colors.card.copy(alpha = 0.82f), WateriTheme.shapes.circle),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), stringResource(name), Modifier.size(24.dp), colors.text)
    }
}

@Composable
private fun CalendarLine() {
    val locale = LocalConfiguration.current.locales[0]
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay((60 - now.second) * 1_000L)
            now = LocalDateTime.now()
        }
    }
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEMMMd")
    val date = now.format(DateTimeFormatter.ofPattern(pattern, locale))
    val time = now.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
    Text(
        stringResource(R.string.home_time, date, time),
        style = WateriTheme.typography.bodySmall,
        color = WateriTheme.colors.text,
    )
}
