package com.wateri.feature.settings.data

import android.content.Context
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.wateri.core.common.coroutines.DispatcherProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.withContext

/** [SettingsDocuments] over the content resolver and this module's own [SettingsFileProvider]. */
class AndroidSettingsDocuments @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : SettingsDocuments {
    override suspend fun write(uri: String, text: String) = withContext(dispatchers.io) {
        val stream =
            context.contentResolver.openOutputStream(uri.toUri(), "wt") ?: throw IOException("No stream for $uri")
        stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
    }

    override suspend fun read(uri: String): String = withContext(dispatchers.io) {
        val stream = context.contentResolver.openInputStream(uri.toUri()) ?: throw IOException("No stream for $uri")
        stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    override suspend fun shareable(fileName: String, text: String): String = withContext(dispatchers.io) {
        val dir = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, fileName).apply { writeText(text, Charsets.UTF_8) }
        FileProvider.getUriForFile(context, "${context.packageName}$AUTHORITY_SUFFIX", file).toString()
    }

    override suspend fun deleteShared(prefix: String) = withContext(dispatchers.io) {
        File(context.cacheDir, SHARE_DIR).listFiles { file -> file.name.startsWith(prefix) }?.forEach { it.delete() }
        Unit
    }

    private companion object {
        /** Must match `res/xml/settings_file_paths.xml` and the manifest authority. */
        const val SHARE_DIR = "settings_exports"
        const val AUTHORITY_SUFFIX = ".settings.files"
    }
}

/** Own subclass so the merged manifest never clashes with another module's FileProvider. */
class SettingsFileProvider : FileProvider()

@Module
@InstallIn(SingletonComponent::class)
internal interface SettingsDataModule {
    @Binds
    fun bindDocuments(impl: AndroidSettingsDocuments): SettingsDocuments
}
