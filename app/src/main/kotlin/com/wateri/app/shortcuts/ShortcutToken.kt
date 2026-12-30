package com.wateri.app.shortcuts

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A random per-install secret carried by the per-cup shortcut intents. MainActivity is exported (launchers need
 * that), so without it any app could make Wateri log drinks; only intents we built know the token.
 */
@Singleton
class ShortcutToken @Inject constructor(@param:ApplicationContext private val context: Context) {
    val value: String by lazy {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY, null) ?: UUID.randomUUID().toString().also { prefs.edit { putString(KEY, it) } }
    }

    private companion object {
        const val PREFS = "wateri_shortcuts"
        const val KEY = "token"
    }
}
