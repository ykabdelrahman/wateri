package com.wateri.core.domain.backup

/** Serialises a [BackupSnapshot] (JSON in `:core:data`). [decode] throws [BackupFormatException] on bad input. */
interface BackupCodec {
    fun encode(snapshot: BackupSnapshot): String

    fun decode(text: String): BackupSnapshot
}

class BackupFormatException(message: String, cause: Throwable? = null) : Exception(message, cause)
