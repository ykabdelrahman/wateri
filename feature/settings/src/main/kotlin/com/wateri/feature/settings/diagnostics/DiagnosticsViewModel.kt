package com.wateri.feature.settings.diagnostics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.diagnostics.DiagnosticsFiles
import com.wateri.feature.settings.data.SettingsDocuments
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DiagnosticsUiState(
    val sizeBytes: Long = 0,
    val lastCrashAt: Instant? = null,
    /** A `content://` uri waiting for the share sheet. */
    val shareUri: String? = null,
)

/** Settings › Advanced › Diagnostics: the local log's size and last crash, share it as text, or clear it. */
@HiltViewModel
class DiagnosticsViewModel @Inject constructor(
    private val files: DiagnosticsFiles,
    private val documents: SettingsDocuments,
    private val dispatchers: DispatcherProvider,
    private val clock: Clock,
) : ViewModel() {
    private val state = MutableStateFlow(DiagnosticsUiState())
    val uiState: StateFlow<DiagnosticsUiState> = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val (size, crash) = withContext(dispatchers.io) { files.sizeBytes() to files.lastCrashAt() }
            state.update { it.copy(sizeBytes = size, lastCrashAt = crash) }
        }
    }

    /** Copies the log into the share cache; the screen opens the share sheet for [DiagnosticsUiState.shareUri]. */
    fun share() {
        viewModelScope.launch {
            val uri = try {
                val text = withContext(dispatchers.io) { files.exportText() }
                documents.shareable("$SHARE_PREFIX${LocalDate.now(clock)}.txt", text)
            } catch (_: IOException) {
                null
            }
            state.update { it.copy(shareUri = uri) }
        }
    }

    fun onShareHandled() = state.update { it.copy(shareUri = null) }

    fun clear() {
        viewModelScope.launch {
            withContext(dispatchers.io) { files.clear() }
            // The copy made for the share sheet is the same log; "Clear" must not leave it behind.
            runCatching { documents.deleteShared(SHARE_PREFIX) }
            refresh()
        }
    }

    private companion object {
        const val SHARE_PREFIX = "wateri-diagnostics-"
    }
}
