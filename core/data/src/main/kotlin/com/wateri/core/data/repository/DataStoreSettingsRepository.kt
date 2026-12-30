package com.wateri.core.data.repository

import com.wateri.core.data.datastore.WateriPreferences
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class DataStoreSettingsRepository @Inject constructor(private val preferences: WateriPreferences) : SettingsRepository {
    override fun observe(): Flow<AppSettings> = preferences.appSettings.flow

    override suspend fun get(): AppSettings = preferences.appSettings.get()

    override suspend fun update(transform: (AppSettings) -> AppSettings) = preferences.appSettings.update(transform)
}
