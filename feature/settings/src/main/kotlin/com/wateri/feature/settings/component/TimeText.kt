package com.wateri.feature.settings.component

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Formats times the way the system clock does (12 h "8:30 AM" or 24 h "08:30"). */
@Composable
internal fun rememberTimeFormatter(): (LocalTime) -> String {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val is24 = DateFormat.is24HourFormat(context)
    return remember(locale, is24) {
        val formatter = DateTimeFormatter.ofPattern(if (is24) "HH:mm" else "h:mm a", locale)
        return@remember { time: LocalTime -> formatter.format(time) }
    }
}
