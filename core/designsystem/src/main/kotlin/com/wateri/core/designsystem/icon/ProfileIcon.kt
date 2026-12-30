package com.wateri.core.designsystem.icon

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.wateri.core.designsystem.R
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender

/** The same visual choices in the initial tour and profile editor, independent of list order. */
data class ProfileIcon(@param:DrawableRes val drawable: Int, val tint: Color)

fun profileIcon(value: Gender): ProfileIcon = when (value) {
    Gender.MALE -> ProfileIcon(R.drawable.ic_gender_male, Color(0xFF1679CE))
    Gender.FEMALE -> ProfileIcon(R.drawable.ic_gender_female, Color(0xFFAC5293))
    Gender.PREGNANT -> ProfileIcon(R.drawable.ic_gender_pregnant, Color(0xFF008979))
    Gender.BREASTFEEDING -> ProfileIcon(R.drawable.ic_gender_breastfeeding, Color(0xFF865AD3))
    Gender.OTHER -> ProfileIcon(R.drawable.ic_gender_other, Color(0xFF48667D))
}

fun profileIcon(value: ActivityLevel): ProfileIcon = when (value) {
    ActivityLevel.SEDENTARY -> ProfileIcon(R.drawable.ic_activity_1, Color(0xFF1679CE))
    ActivityLevel.LIGHT -> ProfileIcon(R.drawable.ic_activity_2, Color(0xFFAC5293))
    ActivityLevel.MODERATE -> ProfileIcon(R.drawable.ic_activity_3, Color(0xFF008979))
    ActivityLevel.VERY_ACTIVE -> ProfileIcon(R.drawable.ic_activity_4, Color(0xFF865AD3))
}

fun profileIcon(value: Climate): ProfileIcon = when (value) {
    Climate.HOT -> ProfileIcon(R.drawable.ic_climate_hot, Color(0xFFDC5F2C))
    Climate.TEMPERATE -> ProfileIcon(R.drawable.ic_climate_temperate, Color(0xFF008979))
    Climate.COLD -> ProfileIcon(R.drawable.ic_climate_cold, Color(0xFF1679CE))
}
