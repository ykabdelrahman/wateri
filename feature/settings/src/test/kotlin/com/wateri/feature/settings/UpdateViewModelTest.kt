package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.settings.update.UpdateEnvironment
import com.wateri.feature.settings.update.UpdateException
import com.wateri.feature.settings.update.UpdateFailure
import com.wateri.feature.settings.update.UpdateManifest
import com.wateri.feature.settings.update.UpdateNotes
import com.wateri.feature.settings.update.UpdatePhase
import com.wateri.feature.settings.update.UpdateService
import com.wateri.feature.settings.update.UpdateViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private val manifest = UpdateManifest(
        version = "1.1.0",
        versionCode = 5,
        sha256 = "abc123",
        sizeBytes = 2048,
        notes = UpdateNotes(en = listOf("Fixes"), ar = listOf("إصلاحات")),
    )

    private val service = FakeUpdateService()
    private val environment = FakeUpdateEnvironment()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = UpdateViewModel(service, environment)

    @Test
    fun `later lasts one visit and another open offers the same release again`() = runTest(dispatcher) {
        service.manifest = manifest
        val vm = viewModel()
        vm.onOpen()
        advanceUntilIdle()
        assertThat(vm.uiState.value.showPrompt).isTrue()
        vm.dismissPrompt()
        vm.onOpen()
        advanceUntilIdle()
        assertThat(vm.uiState.value.showPrompt).isFalse()
        assertThat(service.checks).isEqualTo(1)
        vm.onClose()
        vm.onOpen()
        advanceUntilIdle()
        assertThat(service.checks).isEqualTo(2)
        assertThat(vm.uiState.value.showPrompt).isTrue()
    }

    @Test
    fun `switch persists and manual checks still work without a launch prompt`() = runTest(dispatcher) {
        service.manifest = manifest
        viewModel().setAutomaticChecks(false)
        val vm = viewModel()
        vm.onOpen()
        advanceUntilIdle()
        assertThat(service.checks).isEqualTo(0)
        vm.check()
        advanceUntilIdle()
        assertThat(vm.uiState.value.phase).isInstanceOf(UpdatePhase.Available::class.java)
        assertThat(vm.uiState.value.showPrompt).isFalse()
        vm.reset()
        assertThat(vm.uiState.value.automaticChecks).isFalse()
    }

    @Test
    fun `automatic failures are silent and disabling cancels a pending check`() = runTest(dispatcher) {
        service.fetchError = UpdateException(UpdateFailure.Network)
        val vm = viewModel()
        vm.onOpen()
        advanceUntilIdle()
        assertThat(vm.uiState.value.phase).isEqualTo(UpdatePhase.Idle)
        vm.onClose()
        vm.onOpen()
        vm.setAutomaticChecks(false)
        advanceUntilIdle()
        assertThat(service.checks).isEqualTo(1)
        assertThat(vm.uiState.value.showPrompt).isFalse()
    }

    @Test
    fun `check reports up to date when the feed is not newer`() = runTest(dispatcher) {
        service.manifest = manifest
        environment.installedVersionCode = 5
        val vm = viewModel()
        vm.check()
        advanceUntilIdle()
        assertThat(vm.uiState.value.phase).isEqualTo(UpdatePhase.UpToDate)
    }

    @Test
    fun `check offers the newer release with localized notes`() = runTest(dispatcher) {
        service.manifest = manifest
        environment.installedVersionCode = 1
        environment.language = "ar"
        val vm = viewModel()
        vm.check()
        advanceUntilIdle()
        val phase = vm.uiState.value.phase
        assertThat(phase).isInstanceOf(UpdatePhase.Available::class.java)
        val release = (phase as UpdatePhase.Available).release
        assertThat(release.versionName).isEqualTo("1.1.0")
        assertThat(release.notes).containsExactly("إصلاحات")
    }

    @Test
    fun `a failed check surfaces a network failure`() = runTest(dispatcher) {
        service.fetchError = UpdateException(UpdateFailure.Network)
        val vm = viewModel()
        vm.check()
        advanceUntilIdle()
        assertThat(vm.uiState.value.phase).isEqualTo(UpdatePhase.Failed(UpdateFailure.Network))
    }

    @Test
    fun `download reports progress and ends ready to install`() = runTest(dispatcher) {
        service.manifest = manifest
        environment.installedVersionCode = 1
        val vm = viewModel()
        vm.check()
        advanceUntilIdle()

        val seen = mutableListOf<Float>()
        service.onDownload = { onProgress ->
            onProgress(0.5f)
            seen += 0.5f
        }
        vm.download()
        advanceUntilIdle()
        val phase = vm.uiState.value.phase
        assertThat(phase).isInstanceOf(UpdatePhase.ReadyToInstall::class.java)
        assertThat((phase as UpdatePhase.ReadyToInstall).apk).isEqualTo(environment.apk)
        assertThat(seen).contains(0.5f)
    }

    @Test
    fun `a corrupt download fails and keeps the release so the user can retry`() = runTest(dispatcher) {
        service.manifest = manifest
        environment.installedVersionCode = 1
        service.downloadError = UpdateException(UpdateFailure.Corrupt)
        val vm = viewModel()
        vm.check()
        advanceUntilIdle()
        vm.download()
        advanceUntilIdle()
        val phase = vm.uiState.value.phase
        assertThat(phase).isInstanceOf(UpdatePhase.Failed::class.java)
        assertThat((phase as UpdatePhase.Failed).failure).isEqualTo(UpdateFailure.Corrupt)
        assertThat(phase.release).isNotNull()

        // Retry from a failure that kept the release downloads again.
        service.downloadError = null
        vm.download()
        advanceUntilIdle()
        assertThat(vm.uiState.value.phase).isInstanceOf(UpdatePhase.ReadyToInstall::class.java)
    }

    @Test
    fun `reset returns to idle`() = runTest(dispatcher) {
        service.manifest = manifest
        environment.installedVersionCode = 5
        val vm = viewModel()
        vm.check()
        advanceUntilIdle()
        vm.reset()
        assertThat(vm.uiState.value.phase).isEqualTo(UpdatePhase.Idle)
    }
}

private class FakeUpdateService : UpdateService {
    var manifest: UpdateManifest? = null
    var fetchError: UpdateException? = null
    var downloadError: UpdateException? = null
    var onDownload: ((onProgress: (Float) -> Unit) -> Unit)? = null

    var checks = 0

    override suspend fun fetchManifest(): UpdateManifest {
        checks++
        fetchError?.let { throw it }
        return manifest ?: error("no manifest set")
    }

    override suspend fun downloadApk(
        manifest: UpdateManifest,
        destination: File,
        onProgress: (Float) -> Unit,
    ): File {
        onDownload?.invoke(onProgress)
        downloadError?.let { throw it }
        return destination
    }
}

private class FakeUpdateEnvironment : UpdateEnvironment {
    override var automaticChecks = true
    override var installedVersionCode: Long = 1
    override var language: String = "en"
    val apk: File = File.createTempFile("wateri-fake", ".apk").apply { deleteOnExit() }

    override fun apkFile(version: String): File = apk
}
