package com.wateri.core.common.diagnostics

import java.io.File

/**
 * Append-only text log in [dir] that never exceeds two files of [maxBytes] each: when [CURRENT] would grow past
 * [maxBytes] it becomes [PREVIOUS] (replacing the older one) and a new [CURRENT] starts. Not thread-safe; callers
 * serialise access.
 */
class RotatingLogFile(private val dir: File, private val maxBytes: Long) {
    private val current get() = File(dir, CURRENT)
    private val previous get() = File(dir, PREVIOUS)

    fun append(text: String) {
        dir.mkdirs()
        val bytes = text.toByteArray(Charsets.UTF_8)
        val file = current
        if (file.length() > 0 && file.length() + bytes.size > maxBytes) {
            previous.delete()
            file.renameTo(previous)
        }
        // A single entry larger than the limit (a huge stack trace) is cut rather than breaking the bound.
        current.appendBytes(if (bytes.size > maxBytes) bytes.copyOf(maxBytes.toInt()) else bytes)
    }

    /** Oldest first. */
    fun readAll(): String = listOf(previous, current).filter { it.exists() }.joinToString("") { it.readText() }

    fun sizeBytes(): Long = previous.length() + current.length()

    fun clear() {
        previous.delete()
        current.delete()
    }

    companion object {
        const val CURRENT = "wateri.log"
        const val PREVIOUS = "wateri.log.1"
    }
}
