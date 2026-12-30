package com.wateri.feature.settings.update

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R

/** Activity scope keeps the release and download progress when the user moves between tabs. */
@Composable
internal fun activityUpdateViewModel(): UpdateViewModel =
    hiltViewModel(LocalActivity.current as ComponentActivity)

@Composable
fun LaunchUpdatePrompt(showOnHome: Boolean, onView: () -> Unit) {
    val activity = LocalActivity.current
    val viewModel = activityUpdateViewModel()
    LifecycleStartEffect(viewModel) {
        viewModel.onOpen()
        onStopOrDispose {
            if (activity?.isChangingConfigurations != true) viewModel.onClose()
        }
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val release = (state.phase as? UpdatePhase.Available)?.release ?: return
    if (!showOnHome || !state.showPrompt) return
    AlertDialog(
        onDismissRequest = viewModel::dismissPrompt,
        containerColor = WateriTheme.colors.background,
        titleContentColor = WateriTheme.colors.text,
        textContentColor = WateriTheme.colors.textMuted,
        title = { Text(stringResource(R.string.settings_updates_available, release.versionName)) },
        text = {
            Text(release.notes.take(3).joinToString("\n") { "• $it" }, maxLines = 6)
        },
        confirmButton = {
            TextButton(onClick = {
                viewModel.dismissPrompt()
                onView()
            }) {
                Text(stringResource(R.string.settings_updates_view), color = WateriTheme.colors.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = viewModel::dismissPrompt) {
                Text(stringResource(R.string.settings_updates_later), color = WateriTheme.colors.textMuted)
            }
        },
    )
}
