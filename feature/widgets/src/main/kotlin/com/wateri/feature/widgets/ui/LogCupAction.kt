package com.wateri.feature.widgets.ui

import android.content.Context
import android.util.Log
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.feature.widgets.data.WidgetEntryPoint
import com.wateri.feature.widgets.update.WidgetUpdater

/**
 * A cup button: logs the cup through `QuickLogHandler` (source WIDGET, which also re-plans reminders and posts
 * "Achievement unlocked" when the setting is on), then refreshes every placed widget.
 */
class LogCupAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val cupId = parameters[CupId] ?: return
        runCatching { WidgetEntryPoint.get(context).quickLogHandler().logCup(cupId, DrinkLogSource.WIDGET) }
            .onFailure { Log.e(TAG, "log cup $cupId from widget failed", it) }
        WidgetUpdater.updateAll(context)
    }

    companion object {
        val CupId = ActionParameters.Key<Long>("widgets_cup_id")
        private const val TAG = "WateriWidgets"
    }
}
