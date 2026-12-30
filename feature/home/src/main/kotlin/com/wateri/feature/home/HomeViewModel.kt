package com.wateri.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.usecase.LogDrinkRequest
import com.wateri.core.domain.usecase.LogDrinkUseCase
import com.wateri.core.domain.usecase.MarkProgressSharedUseCase
import com.wateri.core.domain.usecase.ObserveTodayProgressUseCase
import com.wateri.core.domain.usecase.UndoLastDrinkUseCase
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.home.banner.BannerDismissal
import com.wateri.feature.home.banner.BannerDismissals
import com.wateri.feature.home.banner.ReminderBannerMapper
import com.wateri.feature.home.banner.ReminderHealthSource
import com.wateri.feature.home.navigation.HomeRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Today's progress, the user's cups and home-screen settings, plus quick logging from the quick-add tray,
 * undo, and the celebration queue. Other screens hand over unlocked achievements through
 * [HomeRoute.UNLOCKED_ACHIEVEMENTS] on Home's back-stack entry, and drinks logged elsewhere (shortcuts) through
 * [HomeRoute.LOGGED_ELSEWHERE]; `homeScreen` reads that entry's handle (a different object from this view
 * model's own `SavedStateHandle`) and forwards the values here.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    observeTodayProgress: ObserveTodayProgressUseCase,
    settings: SettingsRepository,
    profiles: ProfileRepository,
    cups: CupRepository,
    private val logDrink: LogDrinkUseCase,
    private val undoLastDrink: UndoLastDrinkUseCase,
    private val markProgressShared: MarkProgressSharedUseCase,
    private val clock: Clock,
    private val reminderHealth: ReminderHealthSource,
    private val bannerDismissals: BannerDismissals,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {
    private val transient = MutableStateFlow(Transient())

    private val reminderBanner =
        combine(
            reminderHealth.health,
            reminderHealth.remindersEnabled,
            // Read from disk on first use, so not while the view model is being created.
            flow { emitAll(bannerDismissals.reminderBannerDismissal) },
        ) { health, enabled, dismissal ->
            // A delay warning is only useful when reminders can actually post.
            if (!enabled || !health.notificationsEnabled) return@combine null
            ReminderBannerMapper.map(
                health.exactAlarmsAllowed,
                health.batteryOptimisationIgnored,
                dismissal = dismissal,
                now = clock.instant(),
            )
        }

    val uiState: StateFlow<HomeUiState> = combine(
        observeTodayProgress(),
        settings.observe(),
        profiles.observe(),
        cups.observeActive(),
        combine(transient, reminderBanner, ::Pair),
    ) { progress, appSettings, profile, activeCups, (extra, banner) ->
        HomeProgressMapper.map(progress, appSettings, profile, activeCups)
            .copy(
                grid = HomeGridMapper.map(progress, activeCups, clock.zone),
                celebration = extra.celebration,
                message = extra.message,
                reminderBanner = banner,
            )
    }
        .flowOn(dispatchers.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState())

    /** Achievements unlocked on another screen ([HomeRoute.UNLOCKED_ACHIEVEMENTS]): `AchievementId` names. */
    fun onUnlockedElsewhere(names: List<String>) =
        celebrate(names.mapNotNull { name -> AchievementId.entries.firstOrNull { it.name == name } })

    /**
     * A drink logged outside Home ([HomeRoute.LOGGED_ELSEWHERE]): `[name, millilitres, counted millilitres]`; the
     * third entry is optional (counted = drunk when absent).
     */
    fun onLoggedElsewhere(note: List<String>) {
        val name = note.getOrNull(0) ?: return
        val ml = note.getOrNull(1)?.toDoubleOrNull() ?: return
        val counted = note.getOrNull(2)?.toDoubleOrNull() ?: ml
        transient.update { it.copy(message = HomeMessage.Logged(name, Milliliters(ml), Milliliters(counted))) }
    }

    fun onLogCup(cup: Cup) {
        viewModelScope.launch(dispatchers.default) {
            runCatching { logDrink(LogDrinkRequest.fromCup(cup)) }.onSuccess { result ->
                transient.update {
                    it.copy(message = HomeMessage.Logged(cup.name, cup.volume, result.log.hydrated))
                }
                celebrate(result.newAchievements.toList())
            }
        }
    }

    fun onUndo() {
        viewModelScope.launch(dispatchers.default) {
            val undone = runCatching { undoLastDrink() }.getOrNull()
            val message = if (undone ==
                null
            ) {
                HomeMessage.NothingToUndo
            } else {
                HomeMessage.Undone(undone.cupName, undone.volume)
            }
            transient.update { it.copy(message = message) }
        }
    }

    /**
     * Home resumed, or a fix screen returned: re-check reminder health. The battery dialog is translucent, so the
     * process-level foreground refresh never fires for it (phone report D4).
     */
    fun onRefreshReminderHealth() = reminderHealth.refresh()

    /** Snoozes the problems on screen now; a different problem shows the banner again. */
    fun onDismissReminderBanner() {
        val banner = uiState.value.reminderBanner ?: return
        bannerDismissals.dismissReminderBanner(BannerDismissal(clock.instant(), banner.problemKey))
    }

    fun onMessageShown() = transient.update { it.copy(message = null) }

    /** Drops the celebration on screen; the next queued one (if any) follows. */
    fun onCelebrationDismissed() = transient.update { it.copy(celebration = it.celebration.drop(1)) }

    fun onShared() {
        viewModelScope.launch(dispatchers.default) {
            runCatching { markProgressShared() }.onSuccess { celebrate(it.toList()) }
        }
    }

    private fun celebrate(ids: List<AchievementId>) {
        if (ids.isEmpty()) return
        transient.update { state -> state.copy(celebration = (state.celebration + ids).distinct()) }
    }

    private data class Transient(val celebration: List<AchievementId> = emptyList(), val message: HomeMessage? = null)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
