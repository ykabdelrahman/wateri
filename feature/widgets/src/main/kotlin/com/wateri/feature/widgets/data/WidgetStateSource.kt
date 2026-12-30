package com.wateri.feature.widgets.data

import android.content.Context
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.usecase.ObserveTodayProgressUseCase
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.state.WidgetStateMapper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** Today's widget state, live from the repositories (logs, goal, theme, unit, character, cups). */
@Singleton
class WidgetStateSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val observeToday: ObserveTodayProgressUseCase,
    private val settings: SettingsRepository,
    private val profiles: ProfileRepository,
    private val cups: CupRepository,
) {
    fun observe(): Flow<WidgetState> = combine(
        observeToday(),
        settings.observe(),
        profiles.observe(),
        cups.observeActive(),
    ) { progress, appSettings, profile, activeCups ->
        WidgetStateMapper.map(progress, appSettings, profile, activeCups, AppLocales.locale(context))
    }.distinctUntilChanged()
}
