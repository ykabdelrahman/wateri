package com.wateri.feature.settings.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.designsystem.component.WateriSnackbarHost
import com.wateri.feature.settings.about.appVersionLabel
import com.wateri.feature.settings.data.DataViewModel
import com.wateri.feature.settings.data.dataMessageText
import com.wateri.feature.settings.data.rememberDataActions
import com.wateri.feature.settings.navigation.SettingsDestination
import com.wateri.feature.settings.reminders.rememberNotificationsAllowed

/** Settings tab wiring: home state, data actions, permission status (refreshed on resume) and data messages. */
@Composable
internal fun SettingsHomeScreen(
    onNavigate: (SettingsDestination) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsHomeViewModel = hiltViewModel(),
    dataViewModel: DataViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val data by dataViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificationsAllowed = rememberNotificationsAllowed()
    val versionName = remember { appVersionLabel(context) }
    val onData = rememberDataActions(data, dataViewModel)
    val snackbar = remember { SnackbarHostState() }
    val message = data.message?.let { dataMessageText(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            dataViewModel.onMessageShown()
        }
    }
    Box(modifier.fillMaxSize()) {
        SettingsHomeContent(
            state = state,
            env = SettingsEnvironment(notificationsAllowed, versionName, data.busy),
            actions = SettingsHomeActions(
                onQueryChange = viewModel::onQueryChange,
                onNavigate = onNavigate,
                onToggle = { entry, on -> viewModel.toggle(entry, on) },
                onDayStart = viewModel::setDayStart,
                onData = onData,
                onResetConfirmed = dataViewModel::reset,
            ),
        )
        WateriSnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

private fun SettingsHomeViewModel.toggle(entry: SettingsEntry, on: Boolean) = when (entry) {
    SettingsEntry.ACHIEVEMENTS -> setAchievementNotifications(on)
    SettingsEntry.STICKERS -> setStickers(on)
    SettingsEntry.SOUNDS -> setSounds(on)
    SettingsEntry.HAPTICS -> setHaptics(on)
    else -> Unit
}
