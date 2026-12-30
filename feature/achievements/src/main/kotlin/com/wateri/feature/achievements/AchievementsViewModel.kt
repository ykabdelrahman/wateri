package com.wateri.feature.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.domain.usecase.MarkProgressSharedUseCase
import com.wateri.core.domain.usecase.ObserveTodayProgressUseCase
import com.wateri.core.model.achievement.AchievementId
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Achievements tab: stored unlocks/progress, today's progress for the Daily goal, the All/Achieved tab and the
 * open detail sheet. Opening the tab re-evaluates once so time-based progress (anniversaries, streaks) is fresh.
 */
@HiltViewModel
class AchievementsViewModel @Inject constructor(
    achievements: AchievementRepository,
    observeTodayProgress: ObserveTodayProgressUseCase,
    profiles: ProfileRepository,
    private val evaluateAchievements: EvaluateAchievementsUseCase,
    private val markProgressShared: MarkProgressSharedUseCase,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {
    private val ui = MutableStateFlow(Selection())

    val uiState: StateFlow<AchievementsUiState> = combine(
        achievements.observeAll(),
        observeTodayProgress(),
        profiles.observe().map { it.volumeUnit }.distinctUntilChanged(),
        ui,
    ) { stored, today, unit, selection ->
        AchievementsMapper.map(stored, today, unit, selection.tab, selection.selected, clock.zone)
    }
        .flowOn(dispatchers.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AchievementsUiState())

    init {
        // Walks the whole drink history, just as the tab opens.
        viewModelScope.launch(dispatchers.default) { runCatching { evaluateAchievements() } }
    }

    fun onTabSelected(tab: AchievementsTab) = ui.update { it.copy(tab = tab) }

    fun onBadgeSelected(id: AchievementId) = ui.update { it.copy(selected = id) }

    fun onSheetDismissed() = ui.update { it.copy(selected = null) }

    /** Call once the share sheet has been launched; "Progress Shared" unlocks and its sheet opens. */
    fun onShared() {
        viewModelScope.launch(dispatchers.default) {
            val unlocked = runCatching { markProgressShared() }.getOrDefault(emptySet())
            if (AchievementId.PROGRESS_SHARED in unlocked) onBadgeSelected(AchievementId.PROGRESS_SHARED)
        }
    }

    private data class Selection(val tab: AchievementsTab = AchievementsTab.ALL, val selected: AchievementId? = null)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
