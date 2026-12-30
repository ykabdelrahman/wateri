package com.wateri.feature.settings.home

import com.wateri.feature.settings.navigation.SettingsDestination
import java.time.LocalTime

/** Everything the settings home can ask for; wired in [SettingsHomeScreen]. */
internal data class SettingsHomeActions(
    val onQueryChange: (String) -> Unit = {},
    val onNavigate: (SettingsDestination) -> Unit = {},
    val onToggle: (SettingsEntry, Boolean) -> Unit = { _, _ -> },
    val onDayStart: (LocalTime) -> Unit = {},
    /** Export, share, import, backup and restore rows. */
    val onData: (SettingsEntry) -> Unit = {},
    /** Runs after the second reset confirmation. */
    val onResetConfirmed: () -> Unit = {},
)

/** Facts the home needs from Android rather than from repositories. */
internal data class SettingsEnvironment(
    val notificationsAllowed: Boolean = true,
    val versionName: String = "",
    val dataBusy: Boolean = false,
)
