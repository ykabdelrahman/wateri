package com.wateri.feature.settings.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The update feed published at [UpdateUrls.MANIFEST]. Fetched on launch by default or manually in
 * Settings › About › App updates. Inspired by Metrolist's GitHub-release check, but served from
 * Wateri's own site so the app never talks to a third party.
 *
 * ```json
 * {"version":"1.0.0","versionCode":1,"sha256":"<lowercase hex>","sizeBytes":123,"notes":{"en":["…"],"ar":["…"]}}
 * ```
 *
 * [sha256] is the hash of the published APK, checked after download so a corrupted or tampered file is never handed
 * to the installer. It is integrity only; Android still refuses any APK not signed with the app's own key.
 */
@Serializable
data class UpdateManifest(
    /** Marketing version of the newest release, e.g. "1.0.0". Also the APK file name (see [UpdateUrls.apk]). */
    val version: String,
    /** Monotonic version code of the newest release; compared against the installed code. */
    val versionCode: Int,
    /** Lower-case hex SHA-256 of the published APK. */
    val sha256: String,
    /** Size of the published APK in bytes; shown before downloading and used for the progress bar. */
    val sizeBytes: Long = 0,
    /** Release notes per language; see [UpdateNotes]. */
    val notes: UpdateNotes = UpdateNotes(),
)

/** Release notes as short bullet lines, one list per language. Unknown languages fall back to English. */
@Serializable
data class UpdateNotes(
    @SerialName("en") val en: List<String> = emptyList(),
    @SerialName("ar") val ar: List<String> = emptyList(),
) {
    /** Notes for [language] ("ar"), or English when that language has none. */
    fun forLanguage(language: String): List<String> {
        val localized = if (language == "ar") ar else en
        return localized.ifEmpty { en }
    }
}

/** The addresses the updater talks to. Everything lives under Wateri's own site; see `docs/UPDATES.md`. */
object UpdateUrls {
    const val BASE = "https://wateri.vercel.app"

    /** The update feed ([UpdateManifest]). */
    const val MANIFEST = "$BASE/update.json"

    /** The signed APK for [version], e.g. `…/download/wateri-1.0.0.apk`. */
    fun apk(version: String): String = "$BASE/download/wateri-$version.apk"
}

/** Pure version-comparison and notes-resolution rules, kept out of Android so they unit-test directly. */
object UpdateCheck {
    /** True when the feed advertises a newer build than the one installed. */
    fun isNewer(manifestVersionCode: Int, installedVersionCode: Long): Boolean =
        manifestVersionCode > installedVersionCode
}
