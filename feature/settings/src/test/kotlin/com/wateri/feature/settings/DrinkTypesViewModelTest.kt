package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.feature.settings.drinks.DrinkTypesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DrinkTypesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `retired drinks with alcohol are neither listed nor active`() = runTest(dispatcher) {
        // An old install where Beer and Kvass are still active and not archived must still not show them.
        val rows = DrinkCatalog.all.map {
            if (it.id == 16L || it.id == 30L) it.copy(isActive = true, isArchived = false) else it
        }
        val vm = DrinkTypesViewModel(FakeDrinkTypeRepository(rows), FakeProfileRepository())
        val state = vm.uiState.first { !it.loading }

        val listed = state.catalogue.flatMap { it.second }.map { it.id } + state.active.map { it.id }
        assertThat(listed).containsNoneIn(DrinkCatalog.RETIRED_IDS)
        assertThat(state.catalogue.flatMap { it.second }).hasSize(43)
    }
}
