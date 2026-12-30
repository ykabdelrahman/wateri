package com.wateri.core.data.repository

import com.wateri.core.data.datastore.WateriPreferences
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.profile.Profile
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Profile JSON in DataStore; `ProfileDefaults.PROFILE` until onboarding writes one. */
class DataStoreProfileRepository @Inject constructor(private val preferences: WateriPreferences) : ProfileRepository {
    override fun observe(): Flow<Profile> = preferences.profile.flow

    override suspend fun get(): Profile = preferences.profile.get()

    override suspend fun update(transform: (Profile) -> Profile) = preferences.profile.update(transform)
}
