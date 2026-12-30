package com.wateri.feature.settings.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A newer release the feed offers, with its notes already resolved to the app language. */
data class UpdateRelease(val manifest: UpdateManifest, val notes: List<String>) {
    val versionName: String get() = manifest.version
    val versionCode: Int get() = manifest.versionCode
    val sizeBytes: Long get() = manifest.sizeBytes
}

/** Where the update flow is. Only the version check can be automatic. Nothing downloads or installs on its own. */
sealed interface UpdatePhase {
    /** Nothing checked yet. */
    data object Idle : UpdatePhase

    /** Fetching the feed. */
    data object Checking : UpdatePhase

    /** The feed's build is not newer than the installed one. */
    data object UpToDate : UpdatePhase

    /** A newer [release] is available to download. */
    data class Available(val release: UpdateRelease) : UpdatePhase

    /** Downloading [release]; [progress] is 0f‥1f. */
    data class Downloading(val release: UpdateRelease, val progress: Float) : UpdatePhase

    /** [apk] passed its hash check and is ready to hand to the system installer. */
    data class ReadyToInstall(val release: UpdateRelease, val apk: File) : UpdatePhase

    /** A step failed; [failure] says which and [release] is kept when the user can retry a download. */
    data class Failed(val failure: UpdateFailure, val release: UpdateRelease? = null) : UpdatePhase
}

data class UpdateUiState(
    val phase: UpdatePhase = UpdatePhase.Idle,
    val automaticChecks: Boolean = true,
    val showPrompt: Boolean = false,
)

/**
 * Settings › About › App updates. Shares the launch and manual checks, download (with progress and SHA-256
 * verification) and the hand-off to the system installer. Metrolist-style flow against Wateri's own feed.
 */
@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val service: UpdateService,
    private val environment: UpdateEnvironment,
) : ViewModel() {
    private val state = MutableStateFlow(UpdateUiState(automaticChecks = environment.automaticChecks))
    val uiState: StateFlow<UpdateUiState> = state.asStateFlow()

    private var foreground = false
    private var automaticJob: kotlinx.coroutines.Job? = null

    fun setAutomaticChecks(enabled: Boolean) {
        environment.automaticChecks = enabled
        state.update { it.copy(automaticChecks = enabled, showPrompt = false) }
        if (!enabled) cancelAutomaticCheck()
    }

    /** The activity survives rotation through its ViewModel. A real stop starts a new visit. */
    fun onOpen() {
        if (foreground) return
        foreground = true
        if (state.value.automaticChecks) fetch(automatic = true)
    }

    fun onClose() {
        foreground = false
        dismissPrompt()
        cancelAutomaticCheck()
    }

    private fun cancelAutomaticCheck() {
        if (automaticJob?.isActive == true) {
            automaticJob?.cancel()
            state.update { it.copy(phase = UpdatePhase.Idle) }
        }
        automaticJob = null
    }

    fun dismissPrompt() = state.update { it.copy(showPrompt = false) }

    fun check() = fetch(automatic = false)

    private fun fetch(automatic: Boolean) {
        when (state.value.phase) {
            UpdatePhase.Checking, is UpdatePhase.Downloading, is UpdatePhase.ReadyToInstall -> return
            else -> Unit
        }
        state.update { it.copy(phase = UpdatePhase.Checking, showPrompt = false) }
        val job = viewModelScope.launch {
            val phase = try {
                val manifest = service.fetchManifest()
                if (UpdateCheck.isNewer(manifest.versionCode, environment.installedVersionCode)) {
                    UpdatePhase.Available(UpdateRelease(manifest, manifest.notes.forLanguage(environment.language)))
                } else {
                    UpdatePhase.UpToDate
                }
            } catch (e: UpdateException) {
                if (automatic) UpdatePhase.Idle else UpdatePhase.Failed(e.failure)
            }
            state.update { it.copy(phase = phase, showPrompt = automatic && phase is UpdatePhase.Available) }
        }
        if (automatic) automaticJob = job
    }

    /** Download and verify the available release. Only acts when a release is known. */
    fun download() {
        val release = when (val phase = state.value.phase) {
            is UpdatePhase.Available -> phase.release
            is UpdatePhase.Failed -> phase.release ?: return
            else -> return
        }
        state.update { it.copy(phase = UpdatePhase.Downloading(release, 0f), showPrompt = false) }
        viewModelScope.launch {
            val phase = try {
                val destination = environment.apkFile(release.versionName)
                val apk = service.downloadApk(release.manifest, destination) { progress ->
                    state.update { current ->
                        if (current.phase is UpdatePhase.Downloading) {
                            current.copy(phase = UpdatePhase.Downloading(release, progress))
                        } else {
                            current
                        }
                    }
                }
                UpdatePhase.ReadyToInstall(release, apk)
            } catch (e: UpdateException) {
                UpdatePhase.Failed(e.failure, release)
            }
            state.update { it.copy(phase = phase) }
        }
    }

    /** Forget any result and return to the starting state. */
    fun reset() = state.update { it.copy(phase = UpdatePhase.Idle, showPrompt = false) }
}
