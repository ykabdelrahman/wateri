package com.wateri.feature.history.alllogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** All logs wiring. */
@Composable
fun AllLogsScreen(
    onBack: () -> Unit,
    onEditLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AllLogsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AllLogsContent(state = state, onBack = onBack, onEditLog = onEditLog, modifier = modifier)
}
