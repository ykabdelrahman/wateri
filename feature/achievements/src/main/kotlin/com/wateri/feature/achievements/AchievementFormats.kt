package com.wateri.feature.achievements

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Locale-aware date formats for badge captions ("Oct 20") and the detail sheet ("Oct 20, 2026"). */
class AchievementFormats(val locale: Locale) {
    val shortDate: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMd"), locale)
    val longDate: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
}

@Composable
internal fun rememberAchievementFormats(): AchievementFormats {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { AchievementFormats(locale) }
}
