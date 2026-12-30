package com.wateri.core.domain.repository

import com.wateri.core.model.appearance.AppSettings
import kotlinx.coroutines.flow.Flow

/** App-wide preferences (appearance, sounds, onboarding flag). */
interface SettingsRepository {
    fun observe(): Flow<AppSettings>

    suspend fun get(): AppSettings

    suspend fun update(transform: (AppSettings) -> AppSettings)
}
