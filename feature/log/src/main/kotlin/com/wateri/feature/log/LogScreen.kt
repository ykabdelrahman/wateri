package com.wateri.feature.log

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.core.designsystem.haptics.LocalWateriHaptics
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound

/** Wires [LogViewModel] to [LogContent]; reports the outcome once, with a sound and a (gated) haptic tick. */
@Composable
fun LogScreen(
    onClose: () -> Unit,
    onOutcome: (LogOutcome) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LogViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sounds = LocalSoundPlayer.current
    val haptics = LocalWateriHaptics.current
    LaunchedEffect(state.outcome) {
        val outcome = state.outcome ?: return@LaunchedEffect
        val deleted = outcome == LogOutcome.Deleted
        sounds.play(if (deleted) WateriSound.UNDO else WateriSound.POUR)
        haptics.performHapticFeedback(if (deleted) HapticFeedbackType.ContextClick else HapticFeedbackType.Confirm)
        onOutcome(outcome)
    }
    val actions = remember(viewModel) {
        LogActions(
            onClose = onClose,
            onToggleSearch = viewModel::onToggleSearch,
            onQueryChange = viewModel::onQueryChange,
            onSelect = viewModel::onSelect,
            onPreset = viewModel::onPreset,
            onKey = viewModel::onKey,
            onDateChange = viewModel::onDateChange,
            onTimeChange = viewModel::onTimeChange,
            onSubmit = viewModel::onSubmit,
            onDelete = viewModel::onDelete,
        )
    }
    LogContent(state, actions, modifier)
}
