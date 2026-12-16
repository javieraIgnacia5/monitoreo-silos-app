package com.example.monitoreosilos.data.remote

import com.example.monitoreosilos.domain.model.Silo
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class SiloRemoteDataSourceTest {

    private lateinit var api: SiloApi
    private lateinit var dataSource: SiloRemoteDataSource

    private val silo = Silo(
        id = "S1",
        name = "Silo Maiz",
        grain = "Maiz",
        farm = "Predio Central",
        capacityTon = 320,
        currentTon = 150.0,
        updatedAt = "2026-12-15"
    )

    @Before
    fun preparar() {
        api = mockk()
        dataSource = SiloRemoteDataSource(api)
    }

    @Test
    fun obtenerSilosCorrectamente() = runTest {
        coEvery { api.obtenerSilos() } returns listOf(silo)

        val resultado = dataSource.obtenerSilos()

        assertEquals(1, resultado.size)
        assertEquals("S1", resultado[0].id)
    }

    @Test
    fun crearSiloCorrectamente() = runTest {
        coEvery { api.crearSilo(silo) } returns Response.success(silo)

        val resultado = dataSource.crearSilo(silo)

        assertEquals(silo, resultado)
    }

    @Test
    fun rechazarCreacionCuandoServidorRespondeError() = runTest {
        coEvery { api.crearSilo(silo) } returns
            Response.error(400, "".toResponseBody(null))

        try {
            dataSource.crearSilo(silo)
            fail("Debió lanzar una excepción")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("400"))
        }
    }

    @Test
    fun rechazarCreacionCuandoServidorNoDevuelveSilo() = runTest {
        coEvery { api.crearSilo(silo) } returns Response.success<Silo>(null)

        try {
            dataSource.crearSilo(silo)
            fail("Debió lanzar una excepción")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("no devolvió"))
        }
    }

    @Test
    fun actualizarSiloCorrectamente() = runTest {
        coEvery {
            api.actualizarSilo(silo.id, silo)
        } returns Response.success(silo)

        val resultado = dataSource.actualizarSilo(silo)

        assertEquals(silo, resultado)
    }

    @Test
    fun rechazarActualizacionCuandoServidorRespondeError() = runTest {
        coEvery {
            api.actualizarSilo(silo.id, silo)
        } returns Response.error(500, "".toResponseBody(null))

        try {
            dataSource.actualizarSilo(silo)
            fail("Debió lanzar una excepción")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("500"))
        }
    }

    @Test
    fun rechazarActualizacionCuandoServidorNoDevuelveSilo() = runTest {
        coEvery {
            api.actualizarSilo(silo.id, silo)
        } returns Response.success<Silo>(null)

        try {
            dataSource.actualizarSilo(silo)
            fail("Debió lanzar una excepción")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("no devolvió"))
        }
    }

    @Test
    fun eliminarSiloCorrectamente() = runTest {
        coEvery {
            api.eliminarSilo("S1")
        } returns Response.success(Unit)

        dataSource.eliminarSilo("S1")
    }

    @Test
    fun rechazarEliminacionCuandoServidorRespondeError() = runTest {
        coEvery {
            api.eliminarSilo("S1")
        } returns Response.error(500, "".toResponseBody(null))

        try {
            dataSource.eliminarSilo("S1")
            fail("Debió lanzar una excepción")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("500"))
        }
    }
}
