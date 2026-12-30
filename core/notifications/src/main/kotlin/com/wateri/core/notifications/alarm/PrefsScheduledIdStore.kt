package com.wateri.core.notifications.alarm

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** [ScheduledIdStore] in a tiny private SharedPreferences file (not part of backups). */
internal class PrefsScheduledIdStore @Inject constructor(@ApplicationContext context: Context) : ScheduledIdStore {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun load(): Set<Int> =
        prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

    override fun save(ids: Set<Int>) {
        prefs.edit(commit = true) { putStringSet(KEY_IDS, ids.map { it.toString() }.toSet()) }
    }

    override fun loadExactAllowed(): Boolean? =
        if (prefs.contains(KEY_EXACT)) prefs.getBoolean(KEY_EXACT, false) else null

    override fun saveExactAllowed(allowed: Boolean) {
        prefs.edit(commit = true) { putBoolean(KEY_EXACT, allowed) }
    }

    private companion object {
        const val FILE = "wateri_reminder_alarms"
        const val KEY_IDS = "planned_ids"
        const val KEY_EXACT = "exact_allowed"
    }
}
