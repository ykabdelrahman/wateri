package com.wateri.feature.widgets.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.wateri.core.model.platform.WateriActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Widget receivers keep the 30-minute refresh scheduled while any Wateri widget is placed. */
abstract class WateriWidgetReceiver : GlanceAppWidgetReceiver() {
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetRefreshWorker.schedule(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        if (!WidgetUpdater.hasPlacedWidgets(context)) WidgetRefreshWorker.cancel(context)
    }
}

/**
 * [WateriActions.DRINK_LOGGED] (sent by the notification quick-log with `setPackage`, so it
 * reaches this manifest receiver): refresh the widgets right away.
 */
class DrinkLoggedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WateriActions.DRINK_LOGGED) return
        val pending = goAsync()
        val app = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                WidgetUpdater.updateAll(app)
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Log.w("WateriWidgets", "refresh after drink logged failed", e)
            } finally {
                pending.finish()
            }
        }
    }
}
