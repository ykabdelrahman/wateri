package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.settings.about.AboutLinks
import com.wateri.feature.settings.update.UpdateCheck
import com.wateri.feature.settings.update.UpdateManifest
import com.wateri.feature.settings.update.UpdateUrls
import com.wateri.feature.settings.update.formatSize
import com.wateri.feature.settings.update.sha256Hex
import java.io.File
import java.security.MessageDigest
import kotlinx.serialization.json.Json
import org.junit.Test

/** Pure rules of the updater: version compare, URLs, notes, manifest parsing, hashing and the About links. */
class UpdateLogicTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `isNewer only when the feed advertises a higher code`() {
        assertThat(UpdateCheck.isNewer(manifestVersionCode = 2, installedVersionCode = 1)).isTrue()
        assertThat(UpdateCheck.isNewer(manifestVersionCode = 1, installedVersionCode = 1)).isFalse()
        assertThat(UpdateCheck.isNewer(manifestVersionCode = 1, installedVersionCode = 2)).isFalse()
    }

    @Test
    fun `the apk url carries the version`() {
        assertThat(UpdateUrls.apk("1.2.3")).isEqualTo("https://wateri.vercel.app/download/wateri-1.2.3.apk")
        assertThat(UpdateUrls.MANIFEST).isEqualTo("https://wateri.vercel.app/update.json")
    }

    @Test
    fun `notes pick the language and fall back to english`() {
        val manifest = UpdateManifest(
            version = "1.0.0",
            versionCode = 1,
            sha256 = "ab",
            notes = com.wateri.feature.settings.update.UpdateNotes(
                en = listOf("English note"),
                ar = listOf("ملاحظة"),
            ),
        )
        assertThat(manifest.notes.forLanguage("ar")).containsExactly("ملاحظة")
        assertThat(manifest.notes.forLanguage("en")).containsExactly("English note")
        assertThat(manifest.notes.forLanguage("fr")).containsExactly("English note")

        val arabicMissing = manifest.notes.copy(ar = emptyList())
        assertThat(arabicMissing.forLanguage("ar")).containsExactly("English note")
    }

    @Test
    fun `the feed parses and ignores unknown fields`() {
        val body = """
            {"version":"1.0.0","versionCode":3,"sha256":"DEADbeef","sizeBytes":4096,
             "notes":{"en":["Fixes"],"ar":["إصلاحات"]},"publishedAt":"2026-12-29"}
        """.trimIndent()
        val manifest = json.decodeFromString<UpdateManifest>(body)
        assertThat(manifest.version).isEqualTo("1.0.0")
        assertThat(manifest.versionCode).isEqualTo(3)
        assertThat(manifest.sizeBytes).isEqualTo(4096L)
        assertThat(manifest.notes.forLanguage("ar")).containsExactly("إصلاحات")
    }

    @Test
    fun `sha256Hex matches a known digest, lower-case hex`() {
        val file = File.createTempFile("wateri-update", ".apk").apply { writeBytes("wateri".toByteArray()) }
        val expected = MessageDigest.getInstance("SHA-256").digest("wateri".toByteArray())
            .joinToString("") { "%02x".format(it) }
        try {
            assertThat(file.sha256Hex()).isEqualTo(expected)
            assertThat(file.sha256Hex()).matches("[0-9a-f]{64}")
        } finally {
            file.delete()
        }
    }

    @Test
    fun `download size reads in KB and MB`() {
        assertThat(formatSize(512)).isEqualTo("512 B")
        assertThat(formatSize(4_096)).isEqualTo("4 KB")
        assertThat(formatSize(5_300_000)).isEqualTo("5.3 MB")
    }

    @Test
    fun `about links localize only arabic`() {
        assertThat(AboutLinks.privacy("en")).isEqualTo("https://wateri.vercel.app/privacy")
        assertThat(AboutLinks.privacy("ar")).isEqualTo("https://wateri.vercel.app/ar/privacy")
        assertThat(AboutLinks.terms("ar")).isEqualTo("https://wateri.vercel.app/ar/terms")
        assertThat(AboutLinks.support("fr")).isEqualTo("https://wateri.vercel.app/support")
    }
}
