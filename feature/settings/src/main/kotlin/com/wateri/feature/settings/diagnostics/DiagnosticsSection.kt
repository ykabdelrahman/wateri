package com.wateri.feature.settings.diagnostics

import android.content.Intent
import android.text.format.Formatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.data.startChooser
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** The Diagnostics group: log size and last crash, "Share diagnostics" (text/plain) and "Clear". */
@Composable
internal fun DiagnosticsSection(viewModel: DiagnosticsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val shareTitle = stringResource(R.string.settings_diagnostics_share)
    LaunchedEffect(state.shareUri) {
        val uri = state.shareUri ?: return@LaunchedEffect
        context.startChooser(
            Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_STREAM, uri.toUri())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            shareTitle,
        )
        viewModel.onShareHandled()
    }
    val crash = state.lastCrashAt?.let {
        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        stringResource(R.string.settings_diagnostics_last_crash, it.atZone(ZoneId.systemDefault()).format(formatter))
    } ?: stringResource(R.string.settings_diagnostics_no_crash)
    SettingsGroup(
        stringResource(R.string.settings_diagnostics),
        footer = stringResource(R.string.settings_diagnostics_note),
    ) {
        SettingsRow(
            stringResource(R.string.settings_diagnostics_log),
            leadingIcon = R.drawable.settings_ic_info,
            leadingTint = if (state.lastCrashAt == null) WateriTheme.colors.success else WateriTheme.colors.warning,
            subtitle = crash,
            value = Formatter.formatShortFileSize(context, state.sizeBytes),
        )
        SettingsDivider(inset = true)
        SettingsRow(shareTitle, leadingIcon = R.drawable.settings_ic_share, onClick = viewModel::share)
        SettingsDivider(inset = true)
        SettingsRow(
            stringResource(R.string.settings_diagnostics_clear),
            leadingIcon = WateriIcons.Ui.trash,
            leadingTint = WateriTheme.colors.danger,
            titleColor = WateriTheme.colors.danger,
            onClick = viewModel::clear,
        )
    }
}
