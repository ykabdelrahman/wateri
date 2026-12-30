package com.wateri.feature.home.banner

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The reminder banner's last dismissal; faked in tests. */
interface BannerDismissals {
    val reminderBannerDismissal: StateFlow<BannerDismissal?>

    fun dismissReminderBanner(dismissal: BannerDismissal)

    /** Forgets the dismissal so the banner shows again (debug builds expose this to testers via adb). */
    fun clear()
}

/** Per-device UI state, so it lives in plain preferences rather than in `AppSettings` (and stays out of backups). */
@Singleton
internal class PrefsBannerDismissals @Inject constructor(@param:ApplicationContext context: Context) :
    BannerDismissals {
    private val prefs by lazy { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    private val state by lazy { MutableStateFlow(read()) }

    override val reminderBannerDismissal: StateFlow<BannerDismissal?> get() = state.asStateFlow()

    override fun dismissReminderBanner(dismissal: BannerDismissal) {
        prefs.edit {
            putLong(KEY_AT, dismissal.at.toEpochMilli())
            putString(KEY_PROBLEMS, dismissal.problemKey)
        }
        state.value = dismissal
    }

    override fun clear() {
        prefs.edit { clear() }
        state.value = null
    }

    private fun read(): BannerDismissal? {
        val at = prefs.getLong(KEY_AT, 0L).takeIf { it > 0L } ?: return null
        return BannerDismissal(Instant.ofEpochMilli(at), prefs.getString(KEY_PROBLEMS, "").orEmpty())
    }

    private companion object {
        const val PREFS = "wateri_home"
        const val KEY_AT = "reminder_banner_dismissed_at"
        const val KEY_PROBLEMS = "reminder_banner_dismissed_problems"
    }
}
