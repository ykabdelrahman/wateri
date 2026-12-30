package com.wateri.feature.settings.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun ProfileScreen(
    onOpenCharacters: () -> Unit,
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(state, remember(viewModel) { ProfileActions.from(viewModel) }, onOpenCharacters, onBack)
}

@Composable
internal fun CharacterSelectionScreen(onBack: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CharacterSelectionContent(state.profile.characterId, viewModel::setCharacter, onBack)
}
