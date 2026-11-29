package com.example.monitoreosilos

import com.example.monitoreosilos.data.remote.CurrentWeatherDto
import com.example.monitoreosilos.data.remote.WeatherApi
import com.example.monitoreosilos.data.remote.WeatherResponse
import com.example.monitoreosilos.data.remote.mapWeatherCodeToDescription
import com.example.monitoreosilos.viewmodel.WeatherViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var mockApi: WeatherApi

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockApi = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchWeather actualiza el estado con datos reales cuando la API responde correctamente`() = runTest {
        val fakeResponse = WeatherResponse(
            current = CurrentWeatherDto(
                temperature = 19.6,
                humidity = 68,
                weatherCode = 2,
                windSpeed = 14.2
            )
        )
        coEvery { mockApi.getCurrentWeather(any(), any(), any()) } returns fakeResponse

        val viewModel = WeatherViewModel(mockApi)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("20°", state.temperature)
        assertEquals("68%", state.humidity)
        assertEquals("14 km/h", state.windSpeed)
        assertEquals("Parcialmente nublado", state.description)
        assertNull(state.error)
    }

    @Test
    fun `fetchWeather maneja respuesta nula sin romper la aplicacion`() = runTest {
        coEvery { mockApi.getCurrentWeather(any(), any(), any()) } returns WeatherResponse(current = null)

        val viewModel = WeatherViewModel(mockApi)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Sin datos disponibles", state.description)
        assertEquals("Respuesta vacía", state.error)
    }

    @Test
    fun `fetchWeather captura excepciones de red y actualiza el mensaje de error`() = runTest {
        coEvery { mockApi.getCurrentWeather(any(), any(), any()) } throws RuntimeException("Timeout de red")

        val viewModel = WeatherViewModel(mockApi)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Sin conexión al servicio", state.description)
        assertNotNull(state.error)
        assertEquals("Timeout de red", state.error)
    }

    @Test
    fun `mapWeatherCodeToDescription traduce correctamente los codigos WMO`() {
        assertEquals("Despejado", mapWeatherCodeToDescription(0))
        assertEquals("Parcialmente nublado", mapWeatherCodeToDescription(1))
        assertEquals("Neblina", mapWeatherCodeToDescription(45))
        assertEquals("Llovizna", mapWeatherCodeToDescription(53))
        assertEquals("Lluvia", mapWeatherCodeToDescription(61))
        assertEquals("Nieve", mapWeatherCodeToDescription(71))
        assertEquals("Chubascos", mapWeatherCodeToDescription(80))
        assertEquals("Tormenta eléctrica", mapWeatherCodeToDescription(95))
        assertEquals("Condición variable", mapWeatherCodeToDescription(999))
    }
}