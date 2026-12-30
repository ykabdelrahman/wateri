package com.wateri.feature.settings

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.feature.settings.cups.CupFormError
import com.wateri.feature.settings.cups.EditCupViewModel
import com.wateri.feature.settings.navigation.EditCupRoute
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
class EditCupViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val custom = DrinkType(99, "Mint water", "glass", "#00ff99", HydrationFactor(1.0), 0.0, true, 60, true)
    private val cups = FakeCupRepository(DefaultCups.all)
    private val types = FakeDrinkTypeRepository(DrinkCatalog.all + custom)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(id: Long = EditCupRoute.NEW): EditCupViewModel {
        val vm =
            EditCupViewModel(SavedStateHandle(mapOf(EditCupRoute.CUP_ID to id)), cups, types, FakeProfileRepository())
        advanceUntilIdle()
        return vm
    }

    @Test
    fun `invalid cup is not saved and shows its errors`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.setName(" ")
        vm.save()
        advanceUntilIdle()

        assertThat(vm.uiState.value.showErrors).isTrue()
        assertThat(vm.uiState.value.errors).containsExactly(CupFormError.NAME_REQUIRED)
        assertThat(vm.uiState.value.done).isFalse()
        assertThat(cups.rows.value).hasSize(4)
    }

    @Test
    fun `new cup is appended after the last one`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.setAmount(330)
        vm.save()
        advanceUntilIdle()

        val added = cups.rows.value.last()
        assertThat(added.volume.value).isEqualTo(330.0)
        assertThat(added.orderIndex).isEqualTo(4)
        assertThat(vm.uiState.value.done).isTrue()
    }

    @Test
    fun `seeded types keep their factor, custom types can change it`() = runTest(dispatcher) {
        val vm = viewModel(1)
        vm.setFactor(1.4)
        assertThat(vm.uiState.value.form!!.factor).isEqualTo(1.0)

        vm.setDrinkType(custom.id)
        vm.setFactor(0.7)
        assertThat(vm.uiState.value.factorEditable).isTrue()
        assertThat(vm.uiState.value.form!!.factor).isEqualTo(0.7)
        // No drink counts for more than its volume.
        vm.setFactor(1.4)
        assertThat(vm.uiState.value.form!!.factor).isEqualTo(1.0)
    }

    @Test
    fun `retired alcoholic drinks are never offered`() = runTest(dispatcher) {
        // Even a retired row that is somehow active and not archived (an odd restore) stays out of the picker.
        types.rows.value =
            types.rows.value.map { if (it.id == 16L) it.copy(isActive = true, isArchived = false) else it }
        val vm = viewModel(1)
        assertThat(vm.uiState.value.drinkTypes.map { it.id }).containsNoneIn(DrinkCatalog.RETIRED_IDS)
    }

    @Test
    fun `editing keeps the cup's id and place`() = runTest(dispatcher) {
        val vm = viewModel(3)
        vm.setName("Green smoothie")
        vm.save()
        advanceUntilIdle()

        val saved = cups.rows.value.single { it.id == 3L }
        assertThat(saved.name).isEqualTo("Green smoothie")
        assertThat(saved.orderIndex).isEqualTo(2)
    }

    @Test
    fun `the last remaining cup cannot be deleted`() = runTest(dispatcher) {
        cups.rows.value = DefaultCups.all.take(1)
        val vm = viewModel(1)
        assertThat(vm.uiState.value.canDelete).isFalse()

        vm.delete()
        advanceUntilIdle()
        assertThat(cups.rows.value.single().isArchived).isFalse()
    }
}
