package com.wateri.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.app.shortcuts.ShortcutLogHandler
import com.wateri.app.shortcuts.ShortcutRequest
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.unit.Milliliters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** App-level state: loading until settings are read, then theme / dark mode / onboarding flag. */
sealed interface MainUiState {
    data object Loading : MainUiState

    data class Ready(val settings: AppSettings) : MainUiState
}

/**
 * What the UI must do after a launcher shortcut: show "Logged …" on Home (and celebrate [Logged.unlocked], the
 * `AchievementId` names it unlocked: the app is open, so no notification), or open Other Drinks.
 * [Logged.hydrated] is what counted toward the goal, so the message can say "counts as 225 ml".
 */
sealed interface ShortcutEvent {
    data class Logged(
        val name: String,
        val volume: Milliliters,
        val unlocked: List<String> = emptyList(),
        val hydrated: Milliliters = volume,
    ) : ShortcutEvent

    data object OpenOtherDrinks : ShortcutEvent
}

@HiltViewModel
class MainViewModel @Inject constructor(
    settings: SettingsRepository,
    private val shortcutLog: ShortcutLogHandler,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = settings.observe()
        .map<AppSettings, MainUiState> { MainUiState.Ready(it) }
        .flowOn(dispatchers.default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState.Loading)

    private val _shortcutEvent = MutableStateFlow<ShortcutEvent?>(null)
    val shortcutEvent: StateFlow<ShortcutEvent?> = _shortcutEvent.asStateFlow()

    fun onShortcut(request: ShortcutRequest?) {
        when (request) {
            null -> Unit

            ShortcutRequest.OpenOtherDrinks -> _shortcutEvent.value = ShortcutEvent.OpenOtherDrinks

            is ShortcutRequest.LogCup -> viewModelScope.launch(dispatchers.default) {
                val log = runCatching { shortcutLog.logCup(request.cupId) }.getOrNull() ?: return@launch
                val unlocked = log.unlocked.sortedBy { it.ordinal }.map { it.name }
                val counted = log.cup.volume * log.cup.hydrationFactor.capped().value
                _shortcutEvent.value = ShortcutEvent.Logged(log.cup.name, log.cup.volume, unlocked, counted)
            }
        }
    }

    fun onShortcutHandled() {
        _shortcutEvent.value = null
    }
}
