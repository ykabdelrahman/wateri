package com.wateri.feature.settings.update

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.feature.settings.R
import com.wateri.feature.settings.about.appVersionLabel

/** Settings › About › App updates: binds [UpdateViewModel] and hands a verified APK to the system installer. */
@Composable
internal fun UpdateScreen(onBack: () -> Unit, viewModel: UpdateViewModel = activityUpdateViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.showPrompt) { viewModel.dismissPrompt() }
    val context = LocalContext.current
    val installedVersion = remember { appVersionLabel(context) }
    UpdateScreenContent(
        state = state,
        installedVersion = installedVersion,
        actions = UpdateActions(
            onAutomaticChange = viewModel::setAutomaticChecks,
            onCheck = viewModel::check,
            onDownload = viewModel::download,
            onInstall = {
                val apk = (state.phase as? UpdatePhase.ReadyToInstall)?.apk ?: return@UpdateActions
                try {
                    context.startActivity(ApkInstaller.installIntent(context, apk))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, R.string.settings_updates_no_installer, Toast.LENGTH_LONG).show()
                }
            },
            onReset = viewModel::reset,
        ),
        onBack = onBack,
    )
}
