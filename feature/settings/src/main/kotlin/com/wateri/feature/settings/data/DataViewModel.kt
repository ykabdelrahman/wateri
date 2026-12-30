package com.wateri.feature.settings.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.usecase.BackupUseCase
import com.wateri.core.domain.usecase.ExportCsvUseCase
import com.wateri.core.domain.usecase.ImportCsvUseCase
import com.wateri.core.domain.usecase.ResetDataUseCase
import com.wateri.core.domain.usecase.RestoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Export / import CSV, backup / restore JSON, share an export and reset history (Settings › Data). */
@HiltViewModel
class DataViewModel @Inject constructor(
    private val exportCsv: ExportCsvUseCase,
    private val importCsv: ImportCsvUseCase,
    private val backup: BackupUseCase,
    private val restore: RestoreUseCase,
    private val resetData: ResetDataUseCase,
    private val documents: SettingsDocuments,
    clock: Clock,
) : ViewModel() {
    private val state = MutableStateFlow(DataUiState(fileStamp = LocalDate.now(clock).toString()))
    val uiState: StateFlow<DataUiState> = state.asStateFlow()

    /** Suggested file names for the system "save as" dialog. */
    val csvFileName: String get() = "wateri-history-${state.value.fileStamp}.csv"
    val backupFileName: String get() = "wateri-backup-${state.value.fileStamp}.json"

    fun exportCsvTo(uri: String) = run(DataMessage.Exported) { documents.write(uri, exportCsv()) }

    fun backupTo(uri: String) = run(DataMessage.BackedUp) { documents.write(uri, backup()) }

    fun importCsvFrom(uri: String) = run(null) {
        val result = importCsv(documents.read(uri))
        state.update {
            it.copy(message = DataMessage.Imported(result.imported, result.invalidRows, result.skippedDuplicates))
        }
    }

    fun shareCsv() = run(null) {
        val shared = documents.shareable(csvFileName, exportCsv())
        state.update { it.copy(shareUri = shared) }
    }

    fun onShareHandled() = state.update { it.copy(shareUri = null) }

    /** A backup was picked: ask before replacing everything. */
    fun onRestorePicked(uri: String) = state.update { it.copy(pendingRestoreUri = uri) }

    fun cancelRestore() = state.update { it.copy(pendingRestoreUri = null) }

    fun confirmRestore() {
        val uri = state.value.pendingRestoreUri ?: return
        state.update { it.copy(pendingRestoreUri = null) }
        run(DataMessage.Restored) {
            val text = documents.read(uri)
            try {
                restore(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: BackupFormatException) {
                throw InvalidBackup(e)
            } catch (e: Exception) {
                throw RestoreFailed(e)
            }
        }
    }

    /** Called after the second confirmation. */
    fun reset() = run(DataMessage.ResetDone) { resetData() }

    fun onMessageShown() = state.update { it.copy(message = null) }

    /** Runs one action at a time; every failure becomes a message instead of a crash. */
    private fun run(success: DataMessage?, block: suspend () -> Unit) {
        if (state.value.busy) return
        state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val message = try {
                block()
                success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failureMessage(e)
            } catch (_: OutOfMemoryError) {
                // A huge file read whole by readText(); the allocation failed before anything was written.
                DataMessage.FileFailed
            }
            state.update { it.copy(busy = false, message = message ?: it.message) }
        }
    }

    private fun failureMessage(e: Exception): DataMessage = when (e) {
        is InvalidBackup -> DataMessage.RestoreInvalid
        is RestoreFailed -> DataMessage.RestoreFailed
        is IOException, is SecurityException -> DataMessage.FileFailed
        else -> DataMessage.Failed
    }

    private class InvalidBackup(cause: Throwable) : Exception(cause)

    private class RestoreFailed(cause: Throwable) : Exception(cause)
}
