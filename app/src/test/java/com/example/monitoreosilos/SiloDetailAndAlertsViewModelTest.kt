package com.example.monitoreosilos

import com.example.monitoreosilos.data.repository.SiloRepository
import com.example.monitoreosilos.domain.model.Silo
import com.example.monitoreosilos.viewmodel.AlertsViewModel
import com.example.monitoreosilos.viewmodel.SiloDetailViewModel
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SiloDetailAndAlertsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val silo1 = Silo("1", "Silo 1", "Trigo", "Predio A", 100, 85.0, "01/01/2026")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(SiloRepository)
        every { SiloRepository.silos } returns MutableStateFlow(listOf(silo1))
        every { SiloRepository.siloById("1") } returns silo1
        every { SiloRepository.siloById("99") } returns null
    }

    @After
    fun tearDown() {
        unmockkObject(SiloRepository)
        Dispatchers.resetMain()
    }

    @Test
    fun `SiloDetailViewModel encuentra el silo por id y devuelve null si no existe`() = runTest {
        val viewModel = SiloDetailViewModel()
        val foundFlow = viewModel.silo("1")
        val missingFlow = viewModel.silo("99")

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            foundFlow.collect()
            missingFlow.collect()
        }

        assertEquals("Silo 1", foundFlow.value?.name)
        assertNull(missingFlow.value)
    }

    @Test
    fun `AlertsViewModel expone la lista de silos desde SiloRepository`() {
        val viewModel = AlertsViewModel()
        assertEquals(1, viewModel.silos.value.size)
        assertEquals("Silo 1", viewModel.silos.value.first().name)
    }
}