package com.wateri.app.startup

import android.content.Context
import com.wateri.app.shortcuts.AppShortcuts
import com.wateri.core.common.locale.AppLocales
import com.wateri.feature.widgets.update.WidgetSync
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Widgets and launcher shortcuts bake their text in when published, so they go stale when the language
 * changes. A language switch (in Settings, the system's App languages screen or the system language)
 * recreates the activity; [onActivityCreated] notices the new locale and republishes both.
 */
@Singleton
class LanguageRefresh @Inject constructor(
    private val widgets: Lazy<WidgetSync>,
    private val shortcuts: Lazy<AppShortcuts>,
) {
    @Volatile
    private var lastTag: String? = null

    fun onActivityCreated(context: Context) {
        val tag = AppLocales.locale(context).toLanguageTag()
        val previous = lastTag
        lastTag = tag
        if (previous != null && previous != tag) {
            widgets.get().refresh()
            shortcuts.get().refresh()
        }
    }
}
