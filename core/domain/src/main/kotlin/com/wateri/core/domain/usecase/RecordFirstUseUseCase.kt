package com.wateri.core.domain.usecase

import com.wateri.core.domain.repository.SettingsRepository
import java.time.Clock
import java.time.Instant
import javax.inject.Inject

/**
 * Records `AppSettings.firstUseAt` if it is still unset and returns the stored value. Call on app start so users
 * who skip onboarding still get anniversaries; `CompleteOnboardingUseCase` does the same.
 */
class RecordFirstUseUseCase @Inject constructor(private val settings: SettingsRepository, private val clock: Clock) {
    suspend operator fun invoke(): Instant {
        settings.update { if (it.firstUseAt == null) it.copy(firstUseAt = clock.instant()) else it }
        return requireNotNull(settings.get().firstUseAt)
    }
}
