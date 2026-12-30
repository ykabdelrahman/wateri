package com.wateri.core.common.diagnostics

import android.content.Context
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat

/** App version, device model, OEM and Android version: the header of a crash entry and of a shared log. */
object DeviceInfo {
    fun describe(context: Context): String {
        val version = runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            "${info.versionName} (${PackageInfoCompat.getLongVersionCode(info)})"
        }.getOrDefault("unknown")
        return "Wateri $version; ${Build.MANUFACTURER} ${Build.MODEL} (brand ${Build.BRAND}); " +
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    }
}
