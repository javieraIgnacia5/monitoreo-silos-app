package com.example.monitoreosilos.data.local

import androidx.room.Room
import org.robolectric.RuntimeEnvironment
import android.content.Context
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LocalDatabaseTest {

    private lateinit var database: SiloDatabase
    private lateinit var siloDao: SiloDao
    private lateinit var movementDao: MovementDao

    private val silo = SiloEntity(
        id = "S1",
        name = "Silo Maiz",
        grain = "Maiz",
        farm = "Predio Central",
        capacityTon = 320,
        currentTon = 150.0,
        updatedAt = "2026-12-15"
    )

    private val movement = MovementEntity(
        id = 1L,
        siloId = "S1",
        siloName = "Silo Maiz",
        grain = "Maiz",
        type = "INGRESO",
        tons = 25.0,
        date = "2026-12-15",
        notes = "Carga inicial"
    )

    @Before
    fun preparar() {
        val context = RuntimeEnvironment.getApplication()

        database = Room.inMemoryDatabaseBuilder(
            context,
            SiloDatabase::class.java
        ).allowMainThreadQueries().build()

        siloDao = database.siloDao()
        movementDao = database.movementDao()
    }

    @After
    fun cerrar() {
        database.close()
    }

    @Test
    fun guardarYObtenerSiloPorId() = runTest {
        siloDao.guardarSilo(silo)

        val resultado = siloDao.obtenerSiloPorId("S1")

        assertNotNull(resultado)
        assertEquals("Silo Maiz", resultado?.name)
    }

    @Test
    fun obtenerSiloInexistenteDevuelveNull() = runTest {
        val resultado = siloDao.obtenerSiloPorId("NO_EXISTE")

        assertNull(resultado)
    }

    @Test
    fun guardarVariosSilosYContarlos() = runTest {
        val segundo = silo.copy(id = "S2", name = "Silo Trigo")

        siloDao.guardarSilos(listOf(silo, segundo))

        assertEquals(2, siloDao.contarSilos())
    }

    @Test
    fun obtenerTodosLosSilosOrdenados() = runTest {
        siloDao.guardarSilos(
            listOf(
                silo.copy(id = "S2"),
                silo.copy(id = "S1")
            )
        )

        val resultado = siloDao.obtenerTodosLosSilos()

        assertEquals(listOf("S1", "S2"), resultado.map { it.id })
    }

    @Test
    fun observarSilosMedianteFlow() = runTest {
        siloDao.guardarSilo(silo)

        val resultado = siloDao.obtenerSilos().first()

        assertEquals(1, resultado.size)
        assertEquals("S1", resultado.first().id)
    }

    @Test
    fun eliminarSilo() = runTest {
        siloDao.guardarSilo(silo)
        siloDao.eliminarSilo("S1")

        assertEquals(0, siloDao.contarSilos())
    }

    @Test
    fun guardarYObtenerMovimientos() = runTest {
        movementDao.guardarMovimiento(movement)

        val resultado = movementDao.obtenerMovimientos().first()

        assertEquals(1, resultado.size)
        assertEquals("INGRESO", resultado.first().type)
    }

    @Test
    fun guardarVariosMovimientos() = runTest {
        val segundo = movement.copy(id = 2L, type = "SALIDA")

        movementDao.guardarMovimientos(listOf(movement, segundo))

        val resultado = movementDao.obtenerMovimientos().first()

        assertEquals(2, resultado.size)
    }

    @Test
    fun obtenerMovimientosPorSilo() = runTest {
        val otro = movement.copy(
            id = 2L,
            siloId = "S2",
            siloName = "Silo Trigo"
        )

        movementDao.guardarMovimientos(listOf(movement, otro))

        val resultado = movementDao.obtenerMovimientosPorSilo("S1").first()

        assertEquals(1, resultado.size)
        assertEquals("S1", resultado.first().siloId)
    }

    @Test
    fun eliminarMovimiento() = runTest {
        movementDao.guardarMovimiento(movement)
        movementDao.eliminarMovimiento(1L)

        val resultado = movementDao.obtenerMovimientos().first()

        assertTrue(resultado.isEmpty())
    }

    @Test
    fun guardarMovimientoYSiloEnUnaTransaccion() = runTest {
        database.guardarMovimientoConSilo(silo, movement)

        assertEquals("S1", siloDao.obtenerSiloPorId("S1")?.id)

        val movimientos = movementDao.obtenerMovimientos().first()
        assertEquals(1, movimientos.size)
    }
}

