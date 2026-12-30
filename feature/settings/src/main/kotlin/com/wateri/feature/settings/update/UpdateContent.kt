package com.wateri.feature.settings.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import kotlin.math.roundToInt

/** Everything the update screen can ask for; wired in [UpdateScreen]. */
internal data class UpdateActions(
    val onAutomaticChange: (Boolean) -> Unit = {},
    val onCheck: () -> Unit = {},
    val onDownload: () -> Unit = {},
    val onInstall: () -> Unit = {},
    val onReset: () -> Unit = {},
)

/** Automatic check preference, manual actions and the current release. */
@Composable
internal fun UpdateScreenContent(
    state: UpdateUiState,
    installedVersion: String,
    actions: UpdateActions,
    onBack: () -> Unit,
) {
    val colors = WateriTheme.colors
    SettingsScaffold(stringResource(R.string.settings_updates), onBack) {
        SettingsGroup(title = null) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    stringResource(R.string.settings_updates_installed, installedVersion),
                    style = WateriTheme.typography.body,
                    color = colors.text,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        when (val phase = state.phase) {
            UpdatePhase.Idle -> CheckAction(actions.onCheck)

            UpdatePhase.Checking ->
                PillButton(stringResource(R.string.settings_updates_check), {}, Modifier.fillMaxWidth(), loading = true)

            UpdatePhase.UpToDate -> {
                StatusLine(R.drawable.settings_ic_shield, colors.success, R.string.settings_updates_up_to_date)
                Spacer(Modifier.height(16.dp))
                CheckAction(actions.onCheck)
            }

            is UpdatePhase.Available -> ReleaseSection(phase.release) {
                PillButton(
                    stringResource(R.string.settings_updates_download),
                    actions.onDownload,
                    Modifier.fillMaxWidth(),
                    leadingIcon = R.drawable.settings_ic_update,
                )
            }

            is UpdatePhase.Downloading -> ReleaseSection(phase.release) {
                DownloadProgress(phase.progress)
            }

            is UpdatePhase.ReadyToInstall -> ReleaseSection(phase.release) {
                StatusLine(R.drawable.settings_ic_shield, colors.success, R.string.settings_updates_verified)
                Spacer(Modifier.height(12.dp))
                PillButton(
                    stringResource(R.string.settings_updates_install),
                    actions.onInstall,
                    Modifier.fillMaxWidth(),
                    leadingIcon = R.drawable.settings_ic_update,
                )
            }

            is UpdatePhase.Failed -> {
                StatusLine(
                    R.drawable.settings_ic_info,
                    colors.danger,
                    failureMessage(phase.failure),
                )
                Spacer(Modifier.height(16.dp))
                PillButton(
                    stringResource(R.string.settings_updates_retry),
                    if (phase.release != null) actions.onDownload else actions.onCheck,
                    Modifier.fillMaxWidth(),
                )
            }
        }
        if (state.phase is UpdatePhase.Available) {
            SecondaryButton(stringResource(R.string.settings_updates_check), actions.onCheck, Modifier.fillMaxWidth())
        }
        val terminal = state.phase is UpdatePhase.UpToDate ||
            state.phase is UpdatePhase.ReadyToInstall ||
            state.phase is UpdatePhase.Failed
        if (terminal) {
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                stringResource(R.string.settings_updates_done),
                actions.onReset,
                Modifier.fillMaxWidth(),
                quiet = true,
            )
        }
        SettingsGroup(title = null) {
            ToggleRow(
                stringResource(R.string.settings_updates_automatic),
                state.automaticChecks,
                actions.onAutomaticChange,
                subtitle = stringResource(R.string.settings_updates_explanation),
            )
        }
    }
}

@Composable
private fun CheckAction(onCheck: () -> Unit) {
    PillButton(
        stringResource(R.string.settings_updates_check),
        onCheck,
        Modifier.fillMaxWidth(),
        leadingIcon = R.drawable.settings_ic_restore,
    )
}

@Composable
private fun ReleaseSection(release: UpdateRelease, action: @Composable () -> Unit) {
    val colors = WateriTheme.colors
    SettingsGroup(stringResource(R.string.settings_updates_new_version, release.versionName)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            if (release.sizeBytes > 0) {
                Text(
                    stringResource(R.string.settings_updates_size, formatSize(release.sizeBytes)),
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
                Spacer(Modifier.height(10.dp))
            }
            release.notes.forEach { note ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("•  ", style = WateriTheme.typography.body, color = colors.primary)
                    Text(note, style = WateriTheme.typography.body, color = colors.text)
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    action()
}

@Composable
private fun DownloadProgress(progress: Float) {
    val colors = WateriTheme.colors
    Column(Modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
            color = colors.primary,
            trackColor = colors.primaryContainer,
        )
        Text(
            stringResource(R.string.settings_updates_downloading, (progress * 100).roundToInt()),
            style = WateriTheme.typography.bodySmall,
            color = colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        )
    }
}

@Composable
private fun StatusLine(icon: Int, tint: androidx.compose.ui.graphics.Color, message: Int) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), tint = tint)
        Spacer(Modifier.width(10.dp))
        Text(stringResource(message), style = WateriTheme.typography.body, color = WateriTheme.colors.text)
    }
}

private fun failureMessage(failure: UpdateFailure): Int = when (failure) {
    UpdateFailure.Network -> R.string.settings_updates_failed_network
    UpdateFailure.Corrupt -> R.string.settings_updates_failed_corrupt
}

/** Rounded MB/KB for the download size; Latin digits, matching the app's number policy. */
internal fun formatSize(bytes: Long): String = when {
    bytes >= 1_000_000 -> "${(bytes / 100_000L) / 10.0} MB"
    bytes >= 1_000 -> "${bytes / 1_000L} KB"
    else -> "$bytes B"
}
