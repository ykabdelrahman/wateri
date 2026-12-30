package com.wateri.feature.settings.data

/**
 * Reads and writes the user's documents for export/import/backup/restore. Uris are passed as strings so
 * view models stay free of Android types (and testable on the JVM).
 */
interface SettingsDocuments {
    /** Writes [text] (UTF-8) to a document the user picked with `ACTION_CREATE_DOCUMENT`. */
    suspend fun write(uri: String, text: String)

    /** Reads a document the user picked with `ACTION_OPEN_DOCUMENT` as UTF-8 text. */
    suspend fun read(uri: String): String

    /** Writes [text] to a private cache file and returns a shareable `content://` uri for it. */
    suspend fun shareable(fileName: String, text: String): String

    /** Deletes the cached share copies whose names start with [prefix]. */
    suspend fun deleteShared(prefix: String)
}
