package com.wateri.feature.settings.reminders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.notifications.permission.NotificationPermission
import com.wateri.feature.settings.navigation.SettingsDestination

/** Wiring of the reminder editor and its sub-screens; each gets its own [RemindersViewModel] instance. */
@Composable
internal fun RemindersScreen(
    onNavigate: (SettingsDestination) -> Unit,
    onBack: () -> Unit,
    viewModel: RemindersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RemindersContent(
        state,
        remember(viewModel) { ReminderActions.from(viewModel) },
        onNavigate,
        onBack,
        notificationsAllowed = rememberNotificationsAllowed(),
    )
}

@Composable
internal fun rememberNotificationsAllowed(): Boolean {
    val context = LocalContext.current
    var notificationsAllowed by remember { mutableStateOf(NotificationPermission.isGranted(context)) }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = NotificationPermission.isGranted(context)
        onPauseOrDispose {}
    }
    return notificationsAllowed
}

@Composable
internal fun ReminderMessagesScreen(onBack: () -> Unit, viewModel: RemindersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReminderMessagesContent(state, remember(viewModel) { ReminderActions.from(viewModel) }, onBack)
}

@Composable
internal fun ReminderWeekDaysScreen(onBack: () -> Unit, viewModel: RemindersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReminderWeekDaysContent(state, remember(viewModel) { ReminderActions.from(viewModel) }, onBack)
}

@Composable
internal fun ReminderAdvancedScreen(onBack: () -> Unit, viewModel: RemindersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReminderAdvancedContent(state, remember(viewModel) { ReminderActions.from(viewModel) }, onBack)
}

@Composable
internal fun NotificationSoundsScreen(onBack: () -> Unit, viewModel: RemindersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val actions = remember(viewModel) { ReminderActions.from(viewModel) }
    NotificationSoundsContent(state.settings.sound, state.settings.vibrate, actions.onSound, actions.onVibrate, onBack)
}
