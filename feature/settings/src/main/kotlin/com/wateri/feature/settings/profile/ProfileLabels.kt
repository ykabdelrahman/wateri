package com.wateri.feature.settings.profile

import androidx.annotation.StringRes
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.feature.settings.R

/** Labels for profile values (own copies: features never share resources). */
internal object ProfileLabels {
    @StringRes
    fun gender(gender: Gender): Int = when (gender) {
        Gender.MALE -> R.string.settings_gender_male
        Gender.FEMALE -> R.string.settings_gender_female
        Gender.PREGNANT -> R.string.settings_gender_pregnant
        Gender.BREASTFEEDING -> R.string.settings_gender_breastfeeding
        Gender.OTHER -> R.string.settings_gender_other
    }

    @StringRes
    fun activity(level: ActivityLevel): Int = when (level) {
        ActivityLevel.SEDENTARY -> R.string.settings_activity_sedentary
        ActivityLevel.LIGHT -> R.string.settings_activity_light
        ActivityLevel.MODERATE -> R.string.settings_activity_moderate
        ActivityLevel.VERY_ACTIVE -> R.string.settings_activity_very
    }

    @StringRes
    fun activityDescription(level: ActivityLevel): Int = when (level) {
        ActivityLevel.SEDENTARY -> R.string.settings_activity_sedentary_desc
        ActivityLevel.LIGHT -> R.string.settings_activity_light_desc
        ActivityLevel.MODERATE -> R.string.settings_activity_moderate_desc
        ActivityLevel.VERY_ACTIVE -> R.string.settings_activity_very_desc
    }

    @StringRes
    fun climate(climate: Climate): Int = when (climate) {
        Climate.HOT -> R.string.settings_climate_hot
        Climate.TEMPERATE -> R.string.settings_climate_temperate
        Climate.COLD -> R.string.settings_climate_cold
    }

    @StringRes
    fun climateDescription(climate: Climate): Int = when (climate) {
        Climate.HOT -> R.string.settings_climate_hot_desc
        Climate.TEMPERATE -> R.string.settings_climate_temperate_desc
        Climate.COLD -> R.string.settings_climate_cold_desc
    }
}
