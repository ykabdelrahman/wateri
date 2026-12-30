package com.wateri.feature.settings.appearance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.feature.settings.general.UnitsContent
import com.wateri.feature.settings.general.WeekStartContent

@Composable
internal fun ThemeScreen(onBack: () -> Unit, viewModel: PreferencesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ThemeContent(state, viewModel::setTheme, viewModel::setDarkMode, onBack)
}

@Composable
internal fun HomeScreenSettingsScreen(onBack: () -> Unit, viewModel: PreferencesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(state, remember(viewModel) { HomeScreenActions.from(viewModel) }, onBack)
}

@Composable
internal fun UnitsScreen(onBack: () -> Unit, viewModel: PreferencesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UnitsContent(state, viewModel::setVolumeUnit, viewModel::setWeightUnit, onBack)
}

@Composable
internal fun WeekStartScreen(onBack: () -> Unit, viewModel: PreferencesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    WeekStartContent(state.settings.weekStart, viewModel::setWeekStart, onBack)
}
