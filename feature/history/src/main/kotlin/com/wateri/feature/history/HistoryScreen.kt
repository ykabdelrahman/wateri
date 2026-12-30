package com.wateri.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** History tab wiring. Logging and editing live in `:feature:log`; `:app` passes the navigation lambdas. */
@Composable
fun HistoryScreen(
    onLogDrink: () -> Unit,
    onEditLog: (Long) -> Unit,
    onViewAllLogs: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryContent(
        state = state,
        actions = HistoryActions(
            onPeriod = viewModel::onPeriodSelected,
            onPrevious = viewModel::onPrevious,
            onNext = viewModel::onNext,
            onShowCurrent = viewModel::onShowCurrent,
            onFilter = viewModel::onFilterSelected,
            onLogDrink = onLogDrink,
            onEditLog = onEditLog,
            onViewAllLogs = onViewAllLogs,
        ),
        modifier = modifier,
    )
}
