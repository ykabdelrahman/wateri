package com.wateri.feature.settings.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.wateri.core.designsystem.R as DesignR
import com.wateri.feature.settings.R

/** The groups of the settings home, top to bottom. */
internal enum class SettingsSection(@param:StringRes val title: Int, @param:StringRes val subtitle: Int? = null) {
    NOTIFICATIONS(R.string.settings_section_notifications),
    CUPS(R.string.settings_section_cups),
    APPEARANCE(R.string.settings_section_appearance),
    GENERAL(R.string.settings_section_general),
    DATA(R.string.settings_section_data, R.string.settings_section_data_sub),
    ABOUT(R.string.settings_section_about),
}

/** Every searchable row of the settings home, in display order. */
internal enum class SettingsEntry(
    val section: SettingsSection,
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
) {
    REMINDERS(SettingsSection.NOTIFICATIONS, R.string.settings_reminders, R.drawable.settings_ic_bell),
    NOTIFICATION_SOUNDS(
        SettingsSection.NOTIFICATIONS,
        R.string.settings_notification_sounds,
        R.drawable.settings_ic_music,
    ),
    ACHIEVEMENTS(SettingsSection.NOTIFICATIONS, R.string.settings_achievements, R.drawable.settings_ic_trophy),
    STICKERS(SettingsSection.NOTIFICATIONS, R.string.settings_stickers, R.drawable.settings_ic_sticker),
    NOTIFICATION_PERMISSION(SettingsSection.NOTIFICATIONS, R.string.settings_permission, R.drawable.settings_ic_shield),
    MY_CUPS(SettingsSection.CUPS, R.string.settings_my_cups, R.drawable.settings_ic_cup),
    OTHER_DRINKS(SettingsSection.CUPS, R.string.settings_other_drinks, R.drawable.settings_ic_drinks),
    COMPANIONS(SettingsSection.APPEARANCE, R.string.settings_characters, DesignR.drawable.ui_face),
    THEME(SettingsSection.APPEARANCE, R.string.settings_theme, R.drawable.settings_ic_palette),
    HOME_SCREEN(SettingsSection.APPEARANCE, R.string.settings_home_screen, R.drawable.settings_ic_home),
    LANGUAGE(SettingsSection.GENERAL, R.string.settings_language, R.drawable.settings_ic_globe),
    UNITS(SettingsSection.GENERAL, R.string.settings_units, R.drawable.settings_ic_ruler),
    WEEK_START(SettingsSection.GENERAL, R.string.settings_week_start, R.drawable.settings_ic_grid),
    DAY_RESET(SettingsSection.GENERAL, R.string.settings_day_reset, R.drawable.settings_ic_sunrise),
    SOUNDS(SettingsSection.GENERAL, R.string.settings_sounds, R.drawable.settings_ic_speaker),
    HAPTICS(SettingsSection.GENERAL, R.string.settings_haptics, R.drawable.settings_ic_vibrate),
    ADVANCED(SettingsSection.GENERAL, R.string.settings_advanced, R.drawable.settings_ic_tune),
    EXPORT_CSV(SettingsSection.DATA, R.string.settings_export_csv, R.drawable.settings_ic_export),
    SHARE_CSV(SettingsSection.DATA, R.string.settings_share_csv, R.drawable.settings_ic_share),
    IMPORT_CSV(SettingsSection.DATA, R.string.settings_import_csv, R.drawable.settings_ic_import),
    BACKUP(SettingsSection.DATA, R.string.settings_backup, R.drawable.settings_ic_backup),
    RESTORE(SettingsSection.DATA, R.string.settings_restore, R.drawable.settings_ic_restore),
    RESET_DATA(SettingsSection.DATA, R.string.settings_reset_data, DesignR.drawable.ui_trash),
    ABOUT(SettingsSection.ABOUT, R.string.settings_about, R.drawable.settings_ic_info),
}

/** Match all search terms within a localised setting name. */
internal object SettingsSearch {
    /** Entries whose title (resolved by [titleOf]) contains every word of [query]; all of them when blank. */
    fun filter(query: String, titleOf: (SettingsEntry) -> String): List<SettingsEntry> {
        val words = query.trim().lowercase().split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return SettingsEntry.entries
        return SettingsEntry.entries.filter { entry ->
            val title = titleOf(entry).lowercase()
            words.all { it in title }
        }
    }

    /** The profile card stays while the query is blank or matches the word "profile" / the user's name. */
    fun showsProfile(query: String, profileTitle: String, name: String): Boolean {
        val q = query.trim()
        return q.isEmpty() || profileTitle.contains(q, ignoreCase = true) || name.contains(q, ignoreCase = true)
    }
}
