package com.wateri.feature.widgets.ui

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import com.wateri.core.common.locale.AppLocales
import com.wateri.feature.widgets.data.WidgetEntryPoint
import com.wateri.feature.widgets.state.WidgetState
import kotlinx.coroutines.flow.first

/**
 * Base of the Wateri widgets: collects [WidgetState] live from the repositories while the Glance
 * session runs (so the app's own logs show up), and renders sample data for the picker preview.
 */
abstract class WateriGlanceWidget : GlanceAppWidget() {
    @Composable
    abstract fun Content(state: WidgetState)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val flow = WidgetEntryPoint.get(context).stateSource().observe()
        val initial = flow.first()
        // Glance reads strings through LocalContext; give it the app language (it may differ from the system's).
        val localized = AppLocales.localized(context)
        provideContent {
            val state by flow.collectAsState(initial)
            CompositionLocalProvider(LocalContext provides localized) { Content(state) }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val localized = AppLocales.localized(context)
        val sample = WidgetSamples.state(localized.resources.configuration.locales[0])
        provideContent { CompositionLocalProvider(LocalContext provides localized) { Content(sample) } }
    }
}

/** The rounded card every widget sits on; tapping it opens the app. */
@Composable
fun WidgetCard(colors: WidgetColors, padding: Dp = 12.dp, content: @Composable () -> Unit) {
    Box(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(24.dp)
            .background(colors.card)
            .clickable(openAppAction())
            .padding(padding),
        content = content,
    )
}

@Composable
private fun openAppAction(): Action {
    val context = LocalContext.current
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        ?: Intent().setPackage(context.packageName)
    return actionStartActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
