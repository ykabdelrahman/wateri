package com.wateri.core.domain.repository

import com.wateri.core.model.profile.Profile
import kotlinx.coroutines.flow.Flow

/** The single user profile. Always present (defaults until onboarding completes). */
interface ProfileRepository {
    fun observe(): Flow<Profile>

    suspend fun get(): Profile

    suspend fun update(transform: (Profile) -> Profile)
}
