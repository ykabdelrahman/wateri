package com.wateri.feature.settings.cups

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Edit Cup wiring; closes itself once the cup is saved or deleted. */
@Composable
internal fun EditCupScreen(onBack: () -> Unit, viewModel: EditCupViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onBack() }
    EditCupContent(state, remember(viewModel) { EditCupActions.from(viewModel) }, onBack)
}
