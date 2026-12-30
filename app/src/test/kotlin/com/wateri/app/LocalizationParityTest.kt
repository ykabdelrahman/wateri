package com.wateri.app

import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Test
import org.w3c.dom.Element

/**
 * Every translatable string in each module's `values/` must exist in every translation (`values-ar/`, and any
 * language added later) with the same placeholders, so a missing or broken key fails here rather than showing
 * English or crashing `String.format` on a device. See docs/LOCALIZATION.md.
 */
class LocalizationParityTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").exists() }

    private val resDirs: List<File> = root.walkTopDown()
        .onEnter { it.name != "build" && it.name != "research" && !it.name.startsWith(".") }
        .filter { it.isDirectory && it.path.endsWith("src${File.separator}main${File.separator}res") }
        .filter { File(it, "values").isDirectory }
        .toList()

    @Test
    fun `there is at least one translation`() {
        assertWithMessage("no values-* translation folders found under $root")
            .that(resDirs.flatMap(::translations))
            .isNotEmpty()
    }

    @Test
    fun `every translatable key is translated with matching placeholders`() {
        val problems = resDirs.flatMap { res ->
            val defaults = entries(File(res, "values"))
            translations(res).flatMap { dir ->
                val translated = entries(dir)
                val where = dir.relativeTo(root).path
                val missing = defaults.filterValues { it.translatable }.keys - translated.keys
                val stale = translated.keys - defaults.keys
                val mismatched = translated.mapNotNull { (key, entry) ->
                    val base = defaults[key] ?: return@mapNotNull null
                    if (!base.translatable) return@mapNotNull "$where: $key is translatable=\"false\" in values/"
                    "$where: $key placeholders ${entry.placeholders} != ${base.placeholders}"
                        .takeIf { entry.placeholders != base.placeholders }
                }
                missing.map { "$where: missing $it" } + stale.map { "$where: $it is not in values/" } + mismatched
            }
        }
        assertWithMessage(problems.joinToString("\n")).that(problems).isEmpty()
    }

    @Test
    fun `default strings use positional placeholders`() {
        val problems = resDirs.flatMap { res ->
            entries(File(res, "values")).filter { (_, entry) -> entry.unnumbered }
                .map { (key, _) -> "${res.relativeTo(root).path}: $key uses %d / %s, write %1\$d / %1\$s" }
        }
        assertWithMessage(problems.joinToString("\n")).that(problems).isEmpty()
    }

    private fun translations(res: File): List<File> = res.listFiles().orEmpty()
        .filter { it.isDirectory && LANGUAGE_DIR.matches(it.name) }
        .filter { dir -> dir.listFiles().orEmpty().any { it.extension == "xml" } }

    private data class Entry(val translatable: Boolean, val placeholders: Set<String>, val unnumbered: Boolean)

    /** string / plurals / string-array resources of one folder, by "type/name". */
    private fun entries(dir: File): Map<String, Entry> = dir.listFiles().orEmpty()
        .filter { it.extension == "xml" }
        .flatMap { file ->
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val nodes = doc.documentElement.childNodes
            (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                .filter { it.tagName in setOf("string", "plurals", "string-array") }
                .map { element -> "${element.tagName}/${element.getAttribute("name")}" to entryOf(element) }
        }
        .toMap()

    private fun entryOf(element: Element): Entry {
        val translatable = element.getAttribute("translatable") != "false"
        // Plurals: compare the "other" form, the one that always carries every argument (Arabic's "one" and
        // "two" forms may spell the number out).
        val text = if (element.tagName == "plurals") {
            val items = element.getElementsByTagName("item")
            (0 until items.length).map { items.item(it) as Element }
                .firstOrNull { it.getAttribute("quantity") == "other" }?.textContent.orEmpty()
        } else {
            element.textContent
        }
        val specs = PLACEHOLDER.findAll(text.replace("%%", "")).map { it.value }.toList()
        val numbered = specs.mapNotNull { NUMBERED.find(it)?.let { m -> "${m.groupValues[1]}\$${m.groupValues[2]}" } }
        return Entry(translatable, numbered.toSet(), unnumbered = specs.size > numbered.size)
    }

    private companion object {
        val LANGUAGE_DIR = Regex("""values-([a-z]{2,3}(-r[A-Z]{2})?|b\+[A-Za-z0-9+]+)""")
        val PLACEHOLDER = Regex("""%(\d+\$)?[-#+0,(]*\d*(\.\d+)?[a-zA-Z]""")
        val NUMBERED = Regex("""%(\d+)\$[-#+0,(]*\d*(?:\.\d+)?([a-zA-Z])""")
    }
}
