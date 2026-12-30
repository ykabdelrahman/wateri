package com.wateri.feature.widgets.update

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.glance.appwidget.updateAll
import com.wateri.feature.widgets.character.CharacterWidget
import com.wateri.feature.widgets.character.CharacterWidgetReceiver
import com.wateri.feature.widgets.cup.CupWidget
import com.wateri.feature.widgets.cup.CupWidgetReceiver
import com.wateri.feature.widgets.progress.ProgressWidget
import com.wateri.feature.widgets.progress.ProgressWidgetReceiver
import com.wateri.feature.widgets.ring.RingWidget
import com.wateri.feature.widgets.ring.RingWidgetReceiver

/**
 * The one entry point to refresh Wateri's home-screen widgets. Anything that changes today's
 * total from outside a running widget session (notification quick-log, the periodic worker, the
 * app) calls [updateAll]; it is a cheap no-op when no widget is placed.
 */
object WidgetUpdater {
    internal val receivers = listOf(
        CupWidgetReceiver::class.java,
        RingWidgetReceiver::class.java,
        CharacterWidgetReceiver::class.java,
        ProgressWidgetReceiver::class.java,
    )

    suspend fun updateAll(context: Context) {
        if (!hasPlacedWidgets(context)) return
        val app = context.applicationContext
        listOf(CupWidget(), RingWidget(), CharacterWidget(), ProgressWidget()).forEach { widget ->
            runCatching { widget.updateAll(app) }.onFailure { Log.w(TAG, "update ${widget.javaClass.simpleName}", it) }
        }
    }

    /** Whether at least one Wateri widget is on a home screen. */
    fun hasPlacedWidgets(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context) ?: return false
        return receivers.any { manager.getAppWidgetIds(ComponentName(context, it)).isNotEmpty() }
    }

    private const val TAG = "WateriWidgets"
}
