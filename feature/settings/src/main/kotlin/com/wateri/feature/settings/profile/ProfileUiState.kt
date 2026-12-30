package com.wateri.feature.settings.profile

import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.profile.GoalBreakdown
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters

/**
 * The profile being edited; [suggestedGoal] is what the formula gives for the current body inputs, and
 * [goalBreakdown] how it is put together (the "How your goal is calculated" sheet).
 */
data class ProfileUiState(val loading: Boolean = true, val profile: Profile = ProfileDefaults.PROFILE) {
    val suggestedGoal: Milliliters get() = GoalCalculator(profile)
    val goalBreakdown: GoalBreakdown get() = GoalCalculator.breakdown(profile)
}
