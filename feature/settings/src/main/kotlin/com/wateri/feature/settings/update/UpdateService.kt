package com.wateri.feature.settings.update

import com.wateri.core.common.coroutines.DispatcherProvider
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Why an update step failed, mapped to a message by the screen. */
enum class UpdateFailure {
    /** The feed or the APK could not be reached or read. */
    Network,

    /** The downloaded APK did not match the published SHA-256; it was deleted, nothing was installed. */
    Corrupt,
}

/** A recoverable updater error carrying the [failure] the UI should explain. */
class UpdateException(val failure: UpdateFailure, cause: Throwable? = null) :
    IOException(failure.name, cause)

/**
 * Fetches the [UpdateManifest] and downloads the APK. Checks may run on launch. Downloads require a tap. See [HttpUpdateService] and `docs/UPDATES.md`.
 */
interface UpdateService {
    /** Reads [UpdateUrls.MANIFEST]. Throws [UpdateException] with [UpdateFailure.Network] when it cannot. */
    suspend fun fetchManifest(): UpdateManifest

    /**
     * Downloads the APK for [manifest] into [destination], reporting progress 0f‥1f, and verifies its SHA-256.
     * Returns the verified file. Throws [UpdateException]: [UpdateFailure.Network] when the download fails,
     * [UpdateFailure.Corrupt] (after deleting the file) when the hash does not match.
     */
    suspend fun downloadApk(manifest: UpdateManifest, destination: File, onProgress: (Float) -> Unit): File
}

/** [UpdateService] over [HttpURLConnection]; no third-party HTTP library, matching the app's lean dependency set. */
class HttpUpdateService @Inject constructor(
    private val dispatchers: DispatcherProvider,
) : UpdateService {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchManifest(): UpdateManifest = withContext(dispatchers.io) {
        val body = try {
            readText(URL(UpdateUrls.MANIFEST))
        } catch (e: IOException) {
            throw UpdateException(UpdateFailure.Network, e)
        }
        try {
            json.decodeFromString<UpdateManifest>(body).also {
                require(it.version.matches(Regex("[0-9][a-zA-Z0-9._-]{0,63}")))
                require(it.sha256.matches(Regex("[a-fA-F0-9]{64}")))
                require(it.versionCode > 0 && it.sizeBytes >= 0)
            }
        } catch (e: Exception) {
            // A feed we reached but could not parse is still "could not get an answer": treat it as a network miss.
            throw UpdateException(UpdateFailure.Network, e)
        }
    }

    override suspend fun downloadApk(
        manifest: UpdateManifest,
        destination: File,
        onProgress: (Float) -> Unit,
    ): File = withContext(dispatchers.io) {
        coroutineScope {
            destination.parentFile?.mkdirs()
            val connection = (URL(UpdateUrls.apk(manifest.version)).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = false
            }
            try {
                val total = manifest.sizeBytes.takeIf { it > 0 } ?: connection.contentLengthLong
                connection.inputStream.use { input ->
                    destination.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var read = 0L
                        while (true) {
                            ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            read += n
                            if (total > 0) onProgress((read.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
                if (!destination.sha256Hex().equals(manifest.sha256, ignoreCase = true)) {
                    throw UpdateException(UpdateFailure.Corrupt)
                }
            } catch (e: IOException) {
                destination.delete()
                throw if (e is UpdateException) e else UpdateException(UpdateFailure.Network, e)
            } finally {
                connection.disconnect()
            }
            onProgress(1f)
            destination
        }
    }

    private fun readText(url: URL): String {
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = false
        }
        return try {
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 20_000
    }
}

/** Lower-case hex of a byte array, as published in the feed's `sha256`. */
internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

/** Lower-case hex SHA-256 of a file's bytes, streamed so a large APK never loads into memory at once. */
internal fun File.sha256Hex(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            digest.update(buffer, 0, n)
        }
    }
    return digest.digest().toHex()
}
