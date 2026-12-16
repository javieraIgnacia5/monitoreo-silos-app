package com.example.monitoreosilos

import androidx.room.Room
import com.example.monitoreosilos.data.local.SiloDatabase
import com.example.monitoreosilos.data.local.SiloEntity
import com.example.monitoreosilos.data.remote.SiloRemoteDataSource
import com.example.monitoreosilos.data.repository.SiloRepository
import com.example.monitoreosilos.domain.model.MovementType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SiloRepositorySuccessTest {

    private lateinit var database: SiloDatabase
    private lateinit var remote: SiloRemoteDataSource

    private fun silo(
        id: String = "S1",
        current: Double = 150.0,
        capacity: Int = 320
    ) = SiloEntity(
        id = id,
        name = "Silo Maíz",
        grain = "Maíz",
        farm = "Predio Central",
        capacityTon = capacity,
        currentTon = current,
        updatedAt = "2026-12-15"
    )

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            SiloDatabase::class.java
        ).allowMainThreadQueries().build()

        remote = mockk()

        coEvery { remote.obtenerSilos() } returns emptyList()
        coEvery { remote.crearSilo(any()) } answers { firstArg() }
        coEvery { remote.actualizarSilo(any()) } answers { firstArg() }
        coEvery { remote.eliminarSilo(any()) } just Runs

        val campoRemote = SiloRepository::class.java.getDeclaredField("remoteDataSource")
        campoRemote.isAccessible = true
        campoRemote.set(SiloRepository, remote)
    }

    private fun prepararEstado() {
        val campo = SiloRepository::class.java.getDeclaredField("database")
        campo.isAccessible = true
        campo.set(SiloRepository, database)

        val campoReady = SiloRepository::class.java.getDeclaredField("_isReady")
        campoReady.isAccessible = true

        val ready = campoReady.get(SiloRepository) as MutableStateFlow<Boolean>
        ready.value = true
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun crearSiloCorrectamente() = runTest {
        prepararEstado()

        SiloRepository.addSilo(
            "Silo Nuevo", "Trigo", "Predio 2", 200, 50.0
        )

        val guardados = database.siloDao().obtenerTodosLosSilos()

        assertEquals(1, guardados.size)
        assertEquals("Silo Nuevo", guardados[0].name)
        assertEquals(50.0, guardados[0].currentTon, 0.0)

        coVerify(exactly = 1) {
            remote.crearSilo(any())
        }
    }

    @Test
    fun actualizarSiloCorrectamente() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        SiloRepository.updateSilo(
            "S1", "Silo Actualizado", "Trigo", "Predio 2", 400
        )

        val actualizado = database.siloDao().obtenerSiloPorId("S1")

        assertEquals("Silo Actualizado", actualizado?.name)
        assertEquals("Trigo", actualizado?.grain)
        assertEquals(400, actualizado?.capacityTon)

        coVerify(exactly = 1) {
            remote.actualizarSilo(any())
        }
    }

    @Test
    fun actualizarUbicacionCorrectamente() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        SiloRepository.updateSiloLocation(
            "S1", "Melipilla", -33.69, -71.21
        )

        val actualizado = database.siloDao().obtenerSiloPorId("S1")

        assertEquals("Melipilla", actualizado?.locationAddress)
        assertEquals(-33.69, actualizado?.latitude ?: 0.0, 0.001)
        assertEquals(-71.21, actualizado?.longitude ?: 0.0, 0.001)
    }

    @Test
    fun eliminarSiloVacioSinMovimientos() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo(current = 0.0))

        SiloRepository.deleteSilo("S1")

        assertNull(database.siloDao().obtenerSiloPorId("S1"))

        coVerify(exactly = 1) {
            remote.eliminarSilo("S1")
        }
    }

    @Test
    fun registrarIngresoCorrectamente() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        SiloRepository.registerMovement(
            "S1", MovementType.INGRESO, 10.0,
            "2026-12-15", "Ingreso de prueba", "Maíz"
        )

        val actualizado = database.siloDao().obtenerSiloPorId("S1")
        val movimientos = database.movementDao().obtenerMovimientos().first()

        assertEquals(160.0, actualizado?.currentTon ?: 0.0, 0.001)
        assertEquals(1, movimientos.size)
        assertEquals("INGRESO", movimientos[0].type)
        assertEquals(10.0, movimientos[0].tons, 0.001)
    }

    @Test
    fun registrarSalidaCorrectamente() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        SiloRepository.registerMovement(
            "S1", MovementType.SALIDA, 20.0,
            "2026-12-15", "Salida de prueba", "Maíz"
        )

        val actualizado = database.siloDao().obtenerSiloPorId("S1")
        val movimientos = database.movementDao().obtenerMovimientos().first()

        assertEquals(130.0, actualizado?.currentTon ?: 0.0, 0.001)
        assertEquals(1, movimientos.size)
        assertEquals("SALIDA", movimientos[0].type)
    }

    private suspend fun esperarError(
        tipo: Class<out Throwable>,
        accion: suspend () -> Unit
    ) {
        var error: Throwable? = null

        try {
            accion()
        } catch (e: Throwable) {
            error = e
        }

        assertNotNull("Se esperaba una excepción", error)
        assertTrue("Tipo de error inesperado: $error", tipo.isInstance(error))
    }

    @Test
    fun rechazarIngresoQueSuperaCapacidad() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo(current = 315.0))

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.INGRESO, 10.0,
                "2026-12-15", "", "Maíz"
            )
        }

        assertEquals(
            315.0,
            database.siloDao().obtenerSiloPorId("S1")!!.currentTon,
            0.001
        )
    }

    @Test
    fun rechazarSalidaMayorAlContenido() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo(current = 5.0))

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.SALIDA, 10.0,
                "2026-12-15", "", "Maíz"
            )
        }

        assertEquals(
            5.0,
            database.siloDao().obtenerSiloPorId("S1")!!.currentTon,
            0.001
        )
    }

    @Test
    fun rechazarMovimientoConCantidadCero() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.INGRESO, 0.0,
                "2026-12-15", "", "Maíz"
            )
        }
    }

    @Test
    fun rechazarMovimientoConCantidadInfinita() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.INGRESO, Double.POSITIVE_INFINITY,
                "2026-12-15", "", "Maíz"
            )
        }
    }

    @Test
    fun rechazarMovimientoEnSiloInexistente() = runTest {
        prepararEstado()

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "NO_EXISTE", MovementType.INGRESO, 10.0,
                "2026-12-15", "", "Maíz"
            )
        }
    }

    @Test
    fun movimientoNoSeGuardaSiFallaElServidor() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        coEvery {
            remote.actualizarSilo(any())
        } throws RuntimeException("Error servidor")

        esperarError(RuntimeException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.INGRESO, 10.0,
                "2026-12-15", "", "Maíz"
            )
        }

        assertEquals(
            150.0,
            database.siloDao().obtenerSiloPorId("S1")!!.currentTon,
            0.001
        )

        assertTrue(
            database.movementDao().obtenerMovimientos().first().isEmpty()
        )
    }

    @Test
    fun rechazarActualizacionConNombreVacio() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.updateSilo(
                "S1", " ", "Trigo", "Predio", 400
            )
        }
    }

    @Test
    fun rechazarActualizacionConCapacidadMenorAlContenido() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo(current = 150.0))

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.updateSilo(
                "S1", "Nuevo", "Trigo", "Predio", 100
            )
        }
    }

    @Test
    fun rechazarActualizacionDeSiloInexistente() = runTest {
        prepararEstado()

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.updateSilo(
                "NO_EXISTE", "Nuevo", "Trigo", "Predio", 200
            )
        }
    }

    @Test
    fun rechazarUbicacionDeSiloInexistente() = runTest {
        prepararEstado()

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.updateSiloLocation(
                "NO_EXISTE", "Melipilla", null, null
            )
        }
    }

    @Test
    fun rechazarEliminacionDeSiloConContenido() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo(current = 50.0))

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.deleteSilo("S1")
        }
    }

    @Test
    fun rechazarEliminacionDeSiloConHistorial() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo(current = 0.0))

        SiloRepository.registerMovement(
            "S1", MovementType.INGRESO, 10.0,
            "2026-12-15", "", "Maíz"
        )

        SiloRepository.registerMovement(
            "S1", MovementType.SALIDA, 10.0,
            "2026-12-15", "", "Maíz"
        )

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.deleteSilo("S1")
        }
    }

    @Test
    fun rechazarMovimientoConCantidadNegativa() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.INGRESO, -10.0,
                "2026-12-15", "", "Maíz"
            )
        }
    }

    @Test
    fun rechazarMovimientoConNaN() = runTest {
        prepararEstado()
        database.siloDao().guardarSilo(silo())

        esperarError(IllegalArgumentException::class.java) {
            SiloRepository.registerMovement(
                "S1", MovementType.INGRESO, Double.NaN,
                "2026-12-15", "", "Maíz"
            )
        }
    }
}
