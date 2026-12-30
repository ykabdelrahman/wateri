package com.wateri.app.shortcuts

import android.content.Context
import android.content.res.Resources
import android.util.Log
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.wateri.R
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.common.text.DrinkNames
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.VolumeUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Keeps one dynamic launcher shortcut per cup, for the first [MAX_CUP_SHORTCUTS] cups in My Cups order, refreshed
 * whenever the cups or the volume unit change. Long labels read "Log 250 ml Water" (no "of") so they fit the XOS
 * launcher instead of falling back to the short label. "Log a drink" (Other drinks) is published with them as
 * the first dynamic shortcut: a manifest shortcut's label is resolved by the launcher in the system language, so
 * it would stay English after switching the app to Arabic.
 */
@Singleton
class AppShortcuts @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val cups: CupRepository,
    private val profiles: ProfileRepository,
    private val token: ShortcutToken,
    dispatchers: DispatcherProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.default)

    @Volatile
    private var last: Pair<List<Cup>, VolumeUnit>? = null

    fun start() {
        combine(cups.observeActive(), profiles.observe().map { it.volumeUnit }.distinctUntilChanged()) { list, unit ->
            list to unit
        }
            .distinctUntilChanged()
            .onEach { (list, unit) ->
                last = list to unit
                publish(list, unit)
            }
            .catch { Log.w(TAG, "Updating shortcuts failed", it) }
            .launchIn(scope)
    }

    /** Re-publishes the labels in the current app language (called after a language switch). */
    fun refresh() {
        val (list, unit) = last ?: return
        scope.launch { runCatching { publish(list, unit) }.onFailure { Log.w(TAG, "Refreshing shortcuts failed", it) } }
    }

    private fun publish(cups: List<Cup>, unit: VolumeUnit) {
        val res = AppLocales.localized(context).resources
        val locale = AppLocales.locale(context)
        val room = ShortcutManagerCompat.getMaxShortcutCountPerActivity(context) - FIXED_SHORTCUTS
        val cupShortcuts = cups.sortedBy { it.orderIndex }
            .take(minOf(MAX_CUP_SHORTCUTS, room).coerceAtLeast(0))
            .mapIndexed { rank, cup -> shortcutFor(cup, unit, rank + FIXED_SHORTCUTS, res, locale) }
        ShortcutManagerCompat.setDynamicShortcuts(context, listOf(logDrinkShortcut(res)) + cupShortcuts)
    }

    private fun logDrinkShortcut(res: Resources): ShortcutInfoCompat = ShortcutInfoCompat.Builder(context, LOG_DRINK_ID)
        .setShortLabel(res.getString(R.string.shortcut_log_drink_short))
        .setLongLabel(res.getString(R.string.shortcut_log_drink_long))
        .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut_log_drink))
        .setIntent(ShortcutIntents.otherDrinks(context))
        .setRank(0)
        .build()

    private fun shortcutFor(cup: Cup, unit: VolumeUnit, rank: Int, res: Resources, locale: Locale): ShortcutInfoCompat {
        val volume = VolumeFormatter.format(cup.volume, unit, locale)
        val name = DrinkNames.localized(res, cup.name)
        return ShortcutInfoCompat.Builder(context, "cup_${cup.id}")
            .setShortLabel(res.getString(R.string.shortcut_cup_short, volume, name))
            .setLongLabel(res.getString(R.string.shortcut_cup_long, volume, name))
            .setIcon(ShortcutIcons.forCup(context, cup))
            .setIntent(ShortcutIntents.logCup(context, cup.id, token.value))
            .setRank(rank)
            .build()
    }

    private companion object {
        const val TAG = "WateriShortcuts"
        const val MAX_CUP_SHORTCUTS = 4
        const val FIXED_SHORTCUTS = 1

        /** Not the old manifest id "log_drink": a pinned copy of that one stays immutable after the update. */
        const val LOG_DRINK_ID = "other_drinks"
    }
}
