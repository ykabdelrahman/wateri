package com.wateri.feature.settings.about

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat

/**
 * The installed version as "name (code)", e.g. "1.0.0 (1)", shown on the Settings home row and in About.
 * versionName/versionCode come from gradle.properties (wateri.versionName / wateri.versionCode).
 */
internal fun appVersionLabel(context: Context): String = runCatching {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    "${info.versionName} (${PackageInfoCompat.getLongVersionCode(info)})"
}.getOrNull().orEmpty()
