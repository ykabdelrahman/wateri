package com.wateri.feature.onboarding

/** Onboarding pages in order. Steps from [NAME] to [GOAL] show the six-pill progress bar. */
enum class OnboardingStep {
    WELCOME,
    VALUES,
    NAME,
    GENDER,
    WEIGHT,
    ACTIVITY,
    CLIMATE,
    CALCULATING,
    GOAL,
    PERMISSIONS,
    ;

    /** Index into the progress bar, or null when the bar is hidden. Calculating and goal share the last pill. */
    val progressIndex: Int?
        get() = when (this) {
            in NAME..CLIMATE -> ordinal - NAME.ordinal
            CALCULATING, GOAL -> PROGRESS_STEPS - 1
            else -> null
        }

    val showsBack: Boolean get() = this >= VALUES && this != CALCULATING

    companion object {
        const val PROGRESS_STEPS = 6
    }
}
