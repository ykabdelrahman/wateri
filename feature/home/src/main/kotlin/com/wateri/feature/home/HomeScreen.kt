package com.wateri.feature.home

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.common.text.DrinkNames
import com.wateri.core.designsystem.component.WateriSnackbarHost
import com.wateri.core.designsystem.haptics.LocalWateriHaptics
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound
import com.wateri.core.designsystem.text.CountsAs
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.notifications.permission.BatteryOptimisation
import com.wateri.core.notifications.permission.ExactAlarmPermission
import com.wateri.feature.home.component.CelebrationSheet
import com.wateri.feature.home.navigation.HomeRoute
import com.wateri.feature.home.sensor.rememberMotionSensors
import java.util.Locale
import kotlinx.coroutines.launch

/** Home wiring: view model, sensors (tilt + shake-to-undo), sounds, haptics, snackbars and celebrations. */
@Composable
fun HomeScreen(
    onReady: () -> Unit,
    onOpenOtherDrinks: () -> Unit,
    onEditLog: (Long) -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenCups: () -> Unit,
    modifier: Modifier = Modifier,
    results: SavedStateHandle? = null,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (!state.loading) SideEffect(onReady)
    LifecycleResumeEffect(viewModel) {
        viewModel.onRefreshReminderHealth()
        onPauseOrDispose {}
    }
    val fixes = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        viewModel.onRefreshReminderHealth()
    }
    if (results != null) ConsumeNavResults(results, viewModel)
    val sounds = LocalSoundPlayer.current
    val haptics = LocalWateriHaptics.current
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val snackbar = remember { SnackbarHostState() }
    val reducedMotion = WateriTheme.motion.reduced
    val tilt = rememberMotionSensors(tilt = state.tiltEnabled && !reducedMotion, shake = state.shakeToUndo) {
        viewModel.onUndo()
    }
    val messages = HomeMessages(context, locale)

    val scope = rememberCoroutineScope()
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        if (message is HomeMessage.Undone) {
            sounds.play(WateriSound.UNDO)
            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        }
        // Show in a scope that outlives this effect: clearing the message re-keys (and cancels) the effect.
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                messages.text(message, state.unit),
                actionLabel = messages.action(message),
                // Material defaults to an indefinite notice when it contains an action.
                duration = if (message is HomeMessage.Logged) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed && message is HomeMessage.Logged) viewModel.onUndo()
        }
        viewModel.onMessageShown()
    }

    HomeContent(
        state = state,
        // Read where the water is drawn, so a sensor reading does not recompose the screen.
        tiltDegrees = { tilt.value },
        modifier = modifier,
        notice = { WateriSnackbarHost(snackbar, contentPadding = PaddingValues(16.dp, 8.dp)) },
        actions = HomeActions(
            onOpenCharacters = onOpenCharacters,
            onOpenReminders = onOpenReminders,
            onOpenCups = onOpenCups,
            onLogCup = { cup ->
                sounds.play(WateriSound.POUR)
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                viewModel.onLogCup(cup)
            },
            onOpenOtherDrinks = onOpenOtherDrinks,
            onEditLog = onEditLog,
            onFixExactAlarms = { fixes.launchFirst(ExactAlarmPermission.settingsIntent(context)) },
            onFixBattery = {
                // The system dialog is the fix that works; OEM pages proved useless on XOS (phone report D5).
                fixes.launchFirst(
                    BatteryOptimisation.requestIgnoreIntent(context),
                    BatteryOptimisation.settingsListIntent(),
                )
            },
            onDismissReminderBanner = viewModel::onDismissReminderBanner,
        ),
    )

    state.celebration.firstOrNull()?.let { id ->
        CelebrationSheet(
            id = id,
            onShare = { text ->
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                context.startActivity(Intent.createChooser(send, null))
                viewModel.onCelebrationDismissed()
                viewModel.onShared()
            },
            onDismiss = viewModel::onCelebrationDismissed,
        )
    }
}

/** Snackbar copy for [HomeMessage]s. */
private class HomeMessages(private val context: Context, private val locale: Locale) {
    fun text(message: HomeMessage, unit: VolumeUnit): String = when (message) {
        is HomeMessage.Logged -> if (CountsAs.differs(message.volume, message.hydrated)) {
            context.getString(
                R.string.home_logged_counts_as,
                volume(message.volume, unit),
                name(message.name),
                volume(message.hydrated, unit),
            )
        } else {
            context.getString(R.string.home_logged, volume(message.volume, unit), name(message.name))
        }

        is HomeMessage.Undone -> context.getString(
            R.string.home_undone,
            volume(message.volume, unit),
            name(message.name),
        )

        HomeMessage.NothingToUndo -> context.getString(R.string.home_nothing_to_undo)
    }

    private fun name(stored: String) = DrinkNames.localized(context.resources, stored)

    fun action(message: HomeMessage): String? =
        if (message is HomeMessage.Logged) context.getString(R.string.home_undo) else null

    private fun volume(volume: Milliliters, unit: VolumeUnit) = VolumeFormatter.format(volume, unit, locale)
}

/** Forwards (and clears) results other screens left on Home's back-stack entry. */
@Composable
private fun ConsumeNavResults(results: SavedStateHandle, viewModel: HomeViewModel) {
    LaunchedEffect(results) {
        launch {
            results.getStateFlow(HomeRoute.UNLOCKED_ACHIEVEMENTS, emptyList<String>()).collect { names ->
                if (names.isEmpty()) return@collect
                viewModel.onUnlockedElsewhere(names)
                results[HomeRoute.UNLOCKED_ACHIEVEMENTS] = emptyList<String>()
            }
        }
        results.getStateFlow(HomeRoute.LOGGED_ELSEWHERE, emptyList<String>()).collect { note ->
            if (note.isEmpty()) return@collect
            viewModel.onLoggedElsewhere(note)
            results[HomeRoute.LOGGED_ELSEWHERE] = emptyList<String>()
        }
    }
}

/** Launches the first intent the phone can handle (OEM settings screens come and go between ROM versions). */
private fun ActivityResultLauncher<Intent>.launchFirst(vararg intents: Intent?) {
    for (intent in intents.filterNotNull()) {
        if (runCatching { launch(intent) }.isSuccess) return
    }
}
