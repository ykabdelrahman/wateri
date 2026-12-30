package com.wateri.feature.widgets.update

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.feature.widgets.data.WidgetStateSource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Keeps the widgets in step with the app while its process runs: every change of today's widget
 * state (a log, undo, goal, theme, unit, cup edit) re-renders the placed widgets. Also makes sure
 * the periodic refresh is scheduled and publishes the generated picker previews on Android 15+.
 * `:app` calls [start] once from its startup.
 */
@Singleton
class WidgetSync @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val source: WidgetStateSource,
    dispatchers: DispatcherProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)

    fun start() {
        scope.launch {
            if (WidgetUpdater.hasPlacedWidgets(context)) WidgetRefreshWorker.schedule(context)
            publishPreviews()
            source.observe().collectLatest { WidgetUpdater.updateAll(context) }
        }
    }

    /** Re-renders the placed widgets, e.g. after the app language changed. */
    fun refresh() {
        scope.launch { WidgetUpdater.updateAll(context) }
    }

    private suspend fun publishPreviews() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        val manager = GlanceAppWidgetManager(context)
        WidgetUpdater.receivers.forEach { receiver ->
            // Rate-limited by the platform; a refused call keeps the XML preview, which is fine.
            runCatching { manager.setWidgetPreviews(receiver.kotlin) }
                .onFailure { Log.w(TAG, "preview for ${receiver.simpleName}", it) }
        }
    }

    private companion object {
        const val TAG = "WateriWidgets"
    }
}
