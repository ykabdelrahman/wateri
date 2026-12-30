package com.wateri.feature.settings

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.drinks.CustomDrinkViewModel
import com.wateri.feature.settings.drinks.FactorExample
import com.wateri.feature.settings.navigation.CustomDrinkRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomDrinkViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val mint = DrinkType(99, "Mint water", "glass", "#00ff99", HydrationFactor(1.0), 0.0, true, 60, true)
    private val types = FakeDrinkTypeRepository(DrinkCatalog.all + mint)
    private val profiles = FakeProfileRepository(ProfileDefaults.PROFILE.copy(volumeUnit = VolumeUnit.US_OZ))

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(id: Long = CustomDrinkRoute.NEW): CustomDrinkViewModel {
        val vm = CustomDrinkViewModel(SavedStateHandle(mapOf(CustomDrinkRoute.DRINK_TYPE_ID to id)), types, profiles)
        advanceUntilIdle()
        return vm
    }

    @Test
    fun `a new drink is active, custom and has no caffeine`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.setName("Kale juice")
        vm.save()
        advanceUntilIdle()

        val saved = types.rows.value.single { it.name == "Kale juice" }
        assertThat(saved.isCustom).isTrue()
        assertThat(saved.isActive).isTrue()
        assertThat(saved.caffeineMgPer100ml).isEqualTo(0.0)
        assertThat(vm.uiState.value.done).isTrue()
    }

    @Test
    fun `editing loads the drink and saves changes in place`() = runTest(dispatcher) {
        val vm = viewModel(mint.id)
        assertThat(vm.uiState.value.isNew).isFalse()
        assertThat(vm.uiState.value.name).isEqualTo("Mint water")
        assertThat(vm.uiState.value.canDelete).isTrue()
        assertThat(vm.uiState.value.unit).isEqualTo(VolumeUnit.US_OZ)

        vm.setName("Mint tea")
        vm.setFactor(0.8)
        vm.save()
        advanceUntilIdle()

        val edited = types.rows.value.single { it.id == mint.id }
        assertThat(edited.name).isEqualTo("Mint tea")
        assertThat(edited.hydrationFactor.value).isEqualTo(0.8)
        assertThat(edited.orderIndex).isEqualTo(mint.orderIndex)
        assertThat(types.rows.value.count { it.isCustom }).isEqualTo(1)
    }

    @Test
    fun `the factor stays between half and full volume`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.setFactor(1.4)
        assertThat(vm.uiState.value.factor).isEqualTo(1.0)
        vm.setFactor(0.2)
        assertThat(vm.uiState.value.factor).isEqualTo(0.5)
    }

    @Test
    fun `an old custom drink above one opens capped`() = runTest(dispatcher) {
        types.rows.value =
            types.rows.value.map { if (it.id == mint.id) it.copy(hydrationFactor = HydrationFactor(1.3)) else it }
        assertThat(viewModel(mint.id).uiState.value.factor).isEqualTo(1.0)
    }

    @Test
    fun `the drink's own name is not taken, another drink's is`() = runTest(dispatcher) {
        val vm = viewModel(mint.id)
        vm.setName("mint water ")
        assertThat(vm.uiState.value.nameTaken).isFalse()
        vm.setName("Water")
        assertThat(vm.uiState.value.nameTaken).isTrue()
        assertThat(vm.uiState.value.canSave).isFalse()
    }

    @Test
    fun `an unreferenced drink is deleted`() = runTest(dispatcher) {
        val vm = viewModel(mint.id)
        vm.delete()
        advanceUntilIdle()

        assertThat(types.rows.value.none { it.id == mint.id }).isTrue()
        assertThat(vm.uiState.value.done).isTrue()
    }

    @Test
    fun `a drink that logs point at is archived and inactive`() = runTest(dispatcher) {
        types.referencedIds = setOf(mint.id)
        val vm = viewModel(mint.id)
        vm.delete()
        advanceUntilIdle()

        val archived = types.rows.value.single { it.id == mint.id }
        assertThat(archived.isArchived).isTrue()
        assertThat(archived.isActive).isFalse()
    }

    @Test
    fun `seeded or archived drinks cannot be opened`() = runTest(dispatcher) {
        assertThat(viewModel(DrinkCatalog.WATER_ID).uiState.value.done).isTrue()
        types.upsert(mint.copy(isArchived = true, isActive = false))
        assertThat(viewModel(mint.id).uiState.value.done).isTrue()
    }

    @Test
    fun `the last active drink cannot be deleted`() = runTest(dispatcher) {
        types.rows.value = types.rows.value.map { it.copy(isActive = it.id == mint.id) }
        val vm = viewModel(mint.id)
        assertThat(vm.uiState.value.canDelete).isFalse()
        vm.delete()
        advanceUntilIdle()
        assertThat(types.rows.value.any { it.id == mint.id }).isTrue()
    }

    @Test
    fun `the factor example uses a 250 ml glass or 8 ounces`() {
        assertThat(FactorExample.glass(VolumeUnit.ML)).isEqualTo(Milliliters(250.0))
        assertThat(FactorExample.glass(VolumeUnit.L)).isEqualTo(Milliliters(250.0))
        assertThat(FactorExample.glass(VolumeUnit.US_OZ).toUnit(VolumeUnit.US_OZ)).isWithin(1e-9).of(8.0)
        assertThat(FactorExample.glass(VolumeUnit.UK_OZ).toUnit(VolumeUnit.UK_OZ)).isWithin(1e-9).of(8.0)
        assertThat(FactorExample.counted(Milliliters(250.0), 0.8).value).isWithin(1e-9).of(200.0)
    }
}
