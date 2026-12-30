package com.wateri.core.domain.backup

import java.util.Locale

/** Minimal RFC 4180 helpers shared by [CsvExporter] and [CsvImporter]. */
internal object CsvFormat {
    val HEADER = listOf("date", "time", "drink", "volume_ml", "hydrated_ml", "cup", "goal_ml")

    fun escape(field: String): String = if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
        "\"" + field.replace("\"", "\"\"") + "\""
    } else {
        field
    }

    fun number(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.ROOT, "%.1f", value)

    /** Splits [text] into records of fields, honouring quotes (including quoted newlines). */
    fun parse(text: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        val fields = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        fun endField() {
            fields += field.toString()
            field.clear()
        }
        fun endRecord() {
            endField()
            if (fields.any { it.isNotBlank() }) records += fields.toList()
            fields.clear()
        }
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes && c == '"' && text.getOrNull(i + 1) == '"' -> field.append('"').also { i++ }

                c == '"' -> inQuotes = !inQuotes

                !inQuotes && c == ',' -> endField()

                !inQuotes && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && text.getOrNull(i + 1) == '\n') i++
                    endRecord()
                }

                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || fields.isNotEmpty()) endRecord()
        return records
    }
}
