package com.wateri.core.model.appearance

import java.time.DayOfWeek
import java.time.Instant

/**
 * App-wide preferences (DataStore-backed). Reminder options live in `ReminderSettings`.
 * [firstUseAt] is recorded once (onboarding or first start) and drives anniversary achievements.
 */
data class AppSettings(
    val themeId: ThemeId = ThemeId.DEFAULT,
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val homeLayout: HomeLayout = HomeLayout.CHARACTER,
    val colorFill: Boolean = true,
    val groupFillByType: Boolean = true,
    val waterFillTilt: Boolean = true,
    val shakeToUndo: Boolean = false,
    val showCalendar: Boolean = true,
    val weekStart: DayOfWeek = DayOfWeek.SUNDAY,
    val soundsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val achievementNotifications: Boolean = true,
    val notificationStickers: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val firstUseAt: Instant? = null,
)
