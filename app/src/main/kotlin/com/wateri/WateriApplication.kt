package com.wateri

import android.app.Application
import com.wateri.app.startup.AppStartup
import com.wateri.core.common.diagnostics.CrashRecorder
import com.wateri.core.common.diagnostics.DiagnosticsCrashHandler
import com.wateri.core.common.format.UnitSymbols
import com.wateri.core.common.locale.AppLocales
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WateriApplication : Application() {
    @Inject
    lateinit var startup: AppStartup

    @Inject
    lateinit var crashRecorder: CrashRecorder

    override fun onCreate() {
        super.onCreate()
        // Right after injection: crashes are kept in the local diagnostics log, then reach Android as usual.
        DiagnosticsCrashHandler.install(crashRecorder)
        AppLocales.restore(this)
        UnitSymbols.install(this)
        startup.launch()
    }
}
