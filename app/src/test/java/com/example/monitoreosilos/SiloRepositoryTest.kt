package com.example.monitoreosilos.data.repository

import androidx.room.RoomDatabase
import com.example.monitoreosilos.data.local.SiloDatabase
import com.example.monitoreosilos.data.local.SiloDao
import com.example.monitoreosilos.data.local.MovementDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import io.mockk.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SiloRepositoryTest {

    private lateinit var database: SiloDatabase
    private lateinit var siloDao: SiloDao
    private lateinit var movementDao: MovementDao

    private fun prepararRepositorio() {
        database = mockk(relaxed = true)
        siloDao = mockk(relaxed = true)
        movementDao = mockk(relaxed = true)

        every { database.siloDao() } returns siloDao
        every { database.movementDao() } returns movementDao

        val campoDatabase = SiloRepository::class.java
            .getDeclaredField("database")
        campoDatabase.isAccessible = true
        campoDatabase.set(SiloRepository, database)

        val campoReady = SiloRepository::class.java
            .getDeclaredField("_isReady")
        campoReady.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val ready = campoReady.get(SiloRepository) as MutableStateFlow<Boolean>
        ready.value = true
    }

    private suspend fun comprobarError(
        mensajeEsperado: String,
        accion: suspend () -> Unit
    ) {
        try {
            accion()
            fail("Se esperaba una excepción")
        } catch (e: Exception) {
            assertTrue(
                "Mensaje recibido: ${e.message}",
                e.message?.contains(mensajeEsperado) == true
            )
        }
    }

    @Before
    fun setUp() {
        prepararRepositorio()
    }

    @Test
    fun agregarSiloConNombreVacio() = runTest {
        comprobarError("nombre") {
            SiloRepository.addSilo("", "Maíz", "Predio 1", 100, 20.0)
        }
    }

    @Test
    fun agregarSiloConGranoVacio() = runTest {
        comprobarError("grano") {
            SiloRepository.addSilo("Silo 1", "", "Predio 1", 100, 20.0)
        }
    }

    @Test
    fun agregarSiloConPredioVacio() = runTest {
        comprobarError("grano") {
            SiloRepository.addSilo("Silo 1", "Maíz", "", 100, 20.0)
        }
    }

    @Test
    fun agregarSiloConCapacidadCero() = runTest {
        comprobarError("cantidad") {
            SiloRepository.addSilo("Silo 1", "Maíz", "Predio 1", 0, 0.0)
        }
    }

    @Test
    fun agregarSiloConCantidadMayorALaCapacidad() = runTest {
        comprobarError("cantidad") {
            SiloRepository.addSilo("Silo 1", "Maíz", "Predio 1", 100, 150.0)
        }
    }

    @Test
    fun agregarSiloConCantidadNegativa() = runTest {
        comprobarError("cantidad") {
            SiloRepository.addSilo("Silo 1", "Maíz", "Predio 1", 100, -5.0)
        }
    }

    @Test
    fun actualizarSiloConNombreVacio() = runTest {
        comprobarError("nombre") {
            SiloRepository.updateSilo("1", "", "Maíz", "Predio 1", 100)
        }
    }

    @Test
    fun actualizarSiloConCapacidadCero() = runTest {
        comprobarError("capacidad") {
            SiloRepository.updateSilo("1", "Silo 1", "Maíz", "Predio 1", 0)
        }
    }

    @Test
    fun actualizarSiloInexistente() = runTest {
        coEvery { siloDao.obtenerSiloPorId("inexistente") } returns null

        comprobarError("No se") {
            SiloRepository.updateSilo(
                "inexistente", "Silo 1", "Maíz", "Predio 1", 100
            )
        }
    }

    @Test
    fun actualizarUbicacionDeSiloInexistente() = runTest {
        coEvery { siloDao.obtenerSiloPorId("inexistente") } returns null

        comprobarError("No se") {
            SiloRepository.updateSiloLocation(
                "inexistente", "Melipilla", null, null
            )
        }
    }

    @Test
    fun eliminarSiloInexistente() = runTest {
        coEvery { siloDao.obtenerSiloPorId("inexistente") } returns null

        comprobarError("No se") {
            SiloRepository.deleteSilo("inexistente")
        }
    }

    @Test
    fun registrarMovimientoConCantidadCero() = runTest {
        comprobarError("mayor que cero") {
            SiloRepository.registerMovement(
                "1",
                com.example.monitoreosilos.domain.model.MovementType.INGRESO,
                0.0,
                "2026-12-15",
                "",
                "Maíz"
            )
        }
    }

    @Test
    fun registrarMovimientoConCantidadNegativa() = runTest {
        comprobarError("mayor que cero") {
            SiloRepository.registerMovement(
                "1",
                com.example.monitoreosilos.domain.model.MovementType.SALIDA,
                -5.0,
                "2026-12-15",
                "",
                "Maíz"
            )
        }
    }

    @Test
    fun registrarMovimientoEnSiloInexistente() = runTest {
        coEvery { siloDao.obtenerSiloPorId("inexistente") } returns null

        comprobarError("No se") {
            SiloRepository.registerMovement(
                "inexistente",
                com.example.monitoreosilos.domain.model.MovementType.INGRESO,
                10.0,
                "2026-12-15",
                "",
                "Maíz"
            )
        }
    }
}

