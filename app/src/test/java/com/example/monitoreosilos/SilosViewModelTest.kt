package com.example.monitoreosilos

import com.example.monitoreosilos.data.repository.SiloRepository
import com.example.monitoreosilos.domain.model.Silo
import com.example.monitoreosilos.viewmodel.SilosViewModel
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SilosViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val sampleSilos = listOf(
        Silo("1", "Silo Norte", "Trigo", "Predio A", 100, 50.0, "01/01/2026"),
        Silo("2", "Silo Sur", "Maíz", "Predio B", 80, 20.0, "01/01/2026")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(SiloRepository)
        every { SiloRepository.silos } returns MutableStateFlow(sampleSilos)
    }

    @After
    fun tearDown() {
        unmockkObject(SiloRepository)
        Dispatchers.resetMain()
    }

    @Test
    fun `filtered devuelve todos los silos sin filtro y filtra por nombre o grano`() = runTest {
        val viewModel = SilosViewModel()

        // Sin búsqueda devuelve la lista completa
        val all = viewModel.filtered.first { it.isNotEmpty() }
        assertEquals(2, all.size)

        // Filtrar por nombre (insensible a mayúsculas)
        viewModel.onQueryChange("norte")
        val byName = viewModel.filtered.first { it.size == 1 }
        assertEquals("Silo Norte", byName.first().name)

        // Filtrar por tipo de grano
        viewModel.onQueryChange("MAÍZ")
        val byGrain = viewModel.filtered.first { it.first().name == "Silo Sur" }
        assertEquals(1, byGrain.size)

        // Limpiar búsqueda
        viewModel.onQueryChange("")
        val reset = viewModel.filtered.first { it.size == 2 }
        assertEquals(2, reset.size)
    }
}