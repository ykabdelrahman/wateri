package com.wateri.feature.settings.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.ConfirmDialog
import com.wateri.feature.settings.home.SettingsEntry

/**
 * System document pickers for the Data rows (SAF: no storage permission needed), the restore confirmation
 * and the share sheet for a prepared export. Returns the handler for a tapped Data row.
 */
@Composable
internal fun rememberDataActions(state: DataUiState, viewModel: DataViewModel): (SettingsEntry) -> Unit {
    val context = LocalContext.current
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(CSV_MIME)) { uri ->
        uri?.let { viewModel.exportCsvTo(it.toString()) }
    }
    val backup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(JSON_MIME)) { uri ->
        uri?.let { viewModel.backupTo(it.toString()) }
    }
    val importCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importCsvFrom(it.toString()) }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.onRestorePicked(it.toString()) }
    }
    val shareTitle = stringResource(R.string.settings_share_csv)
    LaunchedEffect(state.shareUri) {
        val uri = state.shareUri ?: return@LaunchedEffect
        context.startChooser(
            Intent(Intent.ACTION_SEND)
                .setType(CSV_MIME)
                .putExtra(Intent.EXTRA_STREAM, uri.toUri())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            shareTitle,
        )
        viewModel.onShareHandled()
    }
    if (state.pendingRestoreUri != null) {
        ConfirmDialog(
            title = stringResource(R.string.settings_restore_title),
            message = stringResource(R.string.settings_restore_body),
            confirmLabel = stringResource(R.string.settings_restore_confirm),
            onConfirm = viewModel::confirmRestore,
            onDismiss = viewModel::cancelRestore,
            destructive = true,
        )
    }
    return { entry ->
        when (entry) {
            SettingsEntry.EXPORT_CSV -> exportCsv.launch(viewModel.csvFileName)
            SettingsEntry.SHARE_CSV -> viewModel.shareCsv()
            SettingsEntry.IMPORT_CSV -> importCsv.launch(OPEN_CSV_TYPES)
            SettingsEntry.BACKUP -> backup.launch(viewModel.backupFileName)
            SettingsEntry.RESTORE -> restore.launch(OPEN_JSON_TYPES)
            else -> Unit
        }
    }
}

/** Snackbar text for a data outcome. */
@Composable
internal fun dataMessageText(message: DataMessage): String = when (message) {
    DataMessage.Exported -> stringResource(R.string.settings_msg_exported)
    is DataMessage.Imported -> importedText(message)
    DataMessage.BackedUp -> stringResource(R.string.settings_msg_backed_up)
    DataMessage.Restored -> stringResource(R.string.settings_msg_restored)
    DataMessage.RestoreInvalid -> stringResource(R.string.settings_msg_restore_invalid)
    DataMessage.ResetDone -> stringResource(R.string.settings_msg_reset)
    DataMessage.FileFailed -> stringResource(R.string.settings_msg_file_failed)
    DataMessage.RestoreFailed -> stringResource(R.string.settings_msg_restore_failed)
    DataMessage.Failed -> stringResource(R.string.settings_msg_failed)
}

@Composable
private fun importedText(message: DataMessage.Imported): String {
    val count = message.count
    return when {
        message.duplicates == 0 && message.skipped == 0 ->
            pluralStringResource(R.plurals.settings_msg_imported, count, count)

        message.duplicates == 0 ->
            pluralStringResource(R.plurals.settings_msg_imported_skipped, count, count, message.skipped)

        message.skipped == 0 ->
            pluralStringResource(R.plurals.settings_msg_imported_duplicates, count, count, message.duplicates)

        else -> pluralStringResource(
            R.plurals.settings_msg_imported_duplicates_skipped,
            count,
            count,
            message.duplicates,
            message.skipped,
        )
    }
}

/** Opens the share sheet; silently ignores devices without any share target. */
internal fun Context.startChooser(intent: Intent, title: String) {
    try {
        startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        // Nothing can receive it; there is no better fallback than doing nothing.
    }
}

private const val CSV_MIME = "text/csv"
private const val JSON_MIME = "application/json"
private val OPEN_CSV_TYPES =
    arrayOf("text/*", "application/csv", "application/vnd.ms-excel", "application/octet-stream")
private val OPEN_JSON_TYPES = arrayOf("application/json", "text/*", "application/octet-stream")
