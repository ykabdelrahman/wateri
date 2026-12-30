package com.wateri.feature.widgets.data

import android.content.Context
import com.wateri.core.domain.reminder.QuickLogHandler
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/** Hilt access for Glance widgets and action callbacks, which Hilt cannot inject. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun stateSource(): WidgetStateSource

    fun quickLogHandler(): QuickLogHandler

    companion object {
        fun get(context: Context): WidgetEntryPoint =
            EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
    }
}
