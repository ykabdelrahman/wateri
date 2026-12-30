package com.wateri.core.common.diagnostics

import android.content.Context
import android.content.pm.ApplicationInfo
import com.wateri.core.common.time.AppClock
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.util.concurrent.Executors
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DiagnosticsModule {
    @Binds
    fun bindLog(impl: FileDiagnosticsLog): DiagnosticsLog

    @Binds
    fun bindFiles(impl: FileDiagnosticsLog): DiagnosticsFiles

    @Binds
    fun bindCrashRecorder(impl: FileDiagnosticsLog): CrashRecorder

    companion object {
        @Provides
        @Singleton
        fun provideFileLog(@ApplicationContext context: Context, clock: AppClock): FileDiagnosticsLog {
            val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
            return FileDiagnosticsLog(
                dir = File(context.filesDir, DIR),
                clock = clock,
                writer = Executors.newSingleThreadExecutor {
                    Thread(it, "wateri-diagnostics").apply { isDaemon = true }
                },
                header = { DeviceInfo.describe(context) },
                mirror = if (debuggable) LogcatDiagnosticsLog else DiagnosticsLog.NONE,
            )
        }

        private const val DIR = "diagnostics"
    }
}
