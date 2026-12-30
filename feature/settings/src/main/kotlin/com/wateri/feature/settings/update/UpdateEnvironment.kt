package com.wateri.feature.settings.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.wateri.core.common.locale.AppLocales
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Inject

/** The device facts the updater needs: what is installed, the app language, and where a download goes. */
interface UpdateEnvironment {
    var automaticChecks: Boolean

    /** Version code of the running app, read from the package manager. */
    val installedVersionCode: Long

    /** App language primary tag ("en", "ar"), to pick the release notes and the external help links. */
    val language: String

    /** The file a download for [version] is written to (inside the cache, cleared of older downloads first). */
    fun apkFile(version: String): File
}

/** [UpdateEnvironment] backed by the package manager, [AppLocales] and the app cache. */
class AndroidUpdateEnvironment @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : UpdateEnvironment {
    private val preferences by lazy { context.getSharedPreferences("app_updates", Context.MODE_PRIVATE) }

    override var automaticChecks: Boolean
        get() = preferences.getBoolean("automatic_checks", true)
        set(value) {
            preferences.edit().putBoolean("automatic_checks", value).apply()
        }

    override val installedVersionCode: Long
        get() = runCatching {
            PackageInfoCompat.getLongVersionCode(context.packageManager.getPackageInfo(context.packageName, 0))
        }.getOrDefault(0L)

    override val language: String
        get() = AppLocales.locale(context).language

    override fun apkFile(version: String): File {
        val dir = File(context.cacheDir, DIR).apply { mkdirs() }
        // Only ever keep the current download around; a half-written or stale APK must never reach the installer.
        dir.listFiles()?.forEach { it.delete() }
        return File(dir, "wateri-$version.apk")
    }

    internal companion object {
        /** Must match the `update_downloads` path in `res/xml/settings_file_paths.xml`. */
        const val DIR = "update_downloads"
    }
}

/**
 * The Android package installer. Builds the intent that opens the system "do you want to install this update?"
 * confirmation; the user, never the app, approves it. Needs the `REQUEST_INSTALL_PACKAGES` permission.
 */
object ApkInstaller {
    private const val APK_MIME = "application/vnd.android.package-archive"
    private const val AUTHORITY_SUFFIX = ".settings.files"

    /** Intent that hands [apk] to the system installer with temporary read access. */
    fun installIntent(context: Context, apk: File): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}$AUTHORITY_SUFFIX", apk)
        return Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, APK_MIME)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal interface UpdateModule {
    @Binds
    fun bindUpdateService(impl: HttpUpdateService): UpdateService

    @Binds
    fun bindUpdateEnvironment(impl: AndroidUpdateEnvironment): UpdateEnvironment
}
