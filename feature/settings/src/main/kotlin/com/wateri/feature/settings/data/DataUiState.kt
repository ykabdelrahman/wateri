package com.wateri.feature.settings.data

/** Outcome of a data action, shown once as a snackbar. */
sealed interface DataMessage {
    data object Exported : DataMessage

    /** [skipped] = unreadable lines; [duplicates] = rows already in the history (not imported again). */
    data class Imported(val count: Int, val skipped: Int, val duplicates: Int = 0) : DataMessage

    data object BackedUp : DataMessage

    data object Restored : DataMessage

    data object RestoreInvalid : DataMessage

    data object ResetDone : DataMessage

    /** Reading or writing the chosen file failed (permissions, storage full, provider gone, file too large). */
    data object FileFailed : DataMessage

    /** The backup decoded but writing it failed; the database transaction was rolled back. */
    data object RestoreFailed : DataMessage

    /** Any other error: reported instead of crashing the app. */
    data object Failed : DataMessage
}

/**
 * Data section state. [busy] blocks a second action while one runs; [pendingRestoreUri] holds a picked
 * backup until the user confirms; [shareUri] is a ready `content://` export for the share sheet.
 */
data class DataUiState(
    val busy: Boolean = false,
    val fileStamp: String = "",
    val pendingRestoreUri: String? = null,
    val shareUri: String? = null,
    val message: DataMessage? = null,
)
