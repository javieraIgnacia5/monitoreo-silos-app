package com.example.monitoreosilos

import com.example.monitoreosilos.data.repository.SiloRepository
import com.example.monitoreosilos.domain.model.MovementType
import com.example.monitoreosilos.domain.model.Silo
import com.example.monitoreosilos.viewmodel.MovementViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovementViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val readyFlow = MutableStateFlow(true)
    private val sampleSilo = Silo("s1", "Silo Central", "Trigo", "Predio Sur", 100, 40.0, "01/01/2026")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(SiloRepository)
        every { SiloRepository.isReady } returns readyFlow
        every { SiloRepository.siloById("s1") } returns sampleSilo
        every { SiloRepository.siloById("") } returns null
    }

    @After
    fun tearDown() {
        unmockkObject(SiloRepository)
        Dispatchers.resetMain()
    }

    @Test
    fun `preselect y cambios de formulario actualizan estado y validaciones`() {
        val viewModel = MovementViewModel()

        viewModel.preselect("s1")
        assertEquals("s1", viewModel.state.value.siloId)
        assertEquals("Trigo", viewModel.state.value.grain)

        viewModel.preselect("otro")
        assertEquals("s1", viewModel.state.value.siloId)

        viewModel.onTypeChange(MovementType.SALIDA)
        assertEquals(MovementType.SALIDA, viewModel.state.value.type)

        viewModel.onTonsChange("15.5")
        assertEquals("15.5", viewModel.state.value.tons)

        viewModel.onDateChange("01/01/2025")
        assertNull(viewModel.state.value.dateError)

        viewModel.onGrainChange("Cebada")
        assertEquals("Cebada", viewModel.state.value.grain)

        viewModel.onNotesChange("Carga verificada")
        assertEquals("Carga verificada", viewModel.state.value.notes)
    }

    @Test
    fun `onSubmit muestra errores cuando los campos estan vacios o invalidos`() {
        val viewModel = MovementViewModel()
        viewModel.onDateChange("fecha-mala")
        viewModel.onSubmit()

        val state = viewModel.state.value
        assertFalse(state.success)
        assertNotNull(state.siloError)
        assertNotNull(state.tonsError)
        assertNotNull(state.dateError)
        assertNotNull(state.grainError)
    }

    @Test
    fun `onSubmit no ejecuta nada si SiloRepository aun no esta listo`() {
        readyFlow.value = false
        val viewModel = MovementViewModel()
        viewModel.onSubmit()

        assertFalse(viewModel.state.value.isSaving)
        assertNull(viewModel.state.value.siloError)
    }

    @Test
    fun `onSubmit registra el movimiento exitosamente cuando los datos son validos`() = runTest {
        coEvery {
            SiloRepository.registerMovement(any(), any(), any(), any(), any(), any())
        } returns 0

        val viewModel = MovementViewModel()
        viewModel.onSiloChange("s1")
        viewModel.onTypeChange(MovementType.INGRESO)
        viewModel.onTonsChange("20")
        viewModel.onDateChange("01/01/2025")
        viewModel.onNotesChange("Ingreso normal")

        viewModel.onSubmit()
        advanceUntilIdle()

        assertTrue(viewModel.state.value.success)
        assertFalse(viewModel.state.value.isSaving)
        assertNull(viewModel.state.value.saveError)
        coVerify(exactly = 1) {
            SiloRepository.registerMovement("s1", MovementType.INGRESO, 20.0, any(), "Ingreso normal", "Trigo")
        }
    }

    @Test
    fun `onSubmit captura excepciones del repositorio y asigna saveError`() = runTest {
        coEvery {
            SiloRepository.registerMovement(any(), any(), any(), any(), any(), any())
        } throws RuntimeException("Error de conexión con MySQL")

        val viewModel = MovementViewModel()
        viewModel.onSiloChange("s1")
        viewModel.onTonsChange("10")
        viewModel.onDateChange("01/01/2025")

        viewModel.onSubmit()
        advanceUntilIdle()

        assertFalse(viewModel.state.value.success)
        assertFalse(viewModel.state.value.isSaving)
        assertEquals("Error de conexión con MySQL", viewModel.state.value.saveError)
    }

    @Test
    fun `revalidacion limpia errores al corregir toneladas o cambiar tipo de movimiento`() {
        every { SiloRepository.siloById("inexistente") } returns null
        val viewModel = MovementViewModel()

        viewModel.preselect("")
        viewModel.onSiloChange("inexistente")
        viewModel.onSubmit()
        assertNotNull(viewModel.state.value.tonsError)

        viewModel.onSiloChange("s1")
        viewModel.onTonsChange("15")
        assertNull(viewModel.state.value.tonsError)

        viewModel.onTonsChange("999")
        viewModel.onSubmit()
        assertNotNull(viewModel.state.value.tonsError)

        viewModel.onTypeChange(MovementType.SALIDA)
        assertNotNull(viewModel.state.value.tonsError)
    }
}