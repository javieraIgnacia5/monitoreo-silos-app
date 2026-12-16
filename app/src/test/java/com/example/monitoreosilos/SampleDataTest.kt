package com.example.monitoreosilos.data

import org.junit.Assert.*
import org.junit.Test
import com.example.monitoreosilos.domain.model.MovementType

class SampleDataTest {

    @Test
    fun silosContieneCincoSilos() {
        assertEquals(5, SampleData.silos.size)
    }

    @Test
    fun silosTienenIdentificadoresUnicos() {
        val ids = SampleData.silos.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun silosTienenCapacidadYStockValidos() {
        SampleData.silos.forEach { silo ->
            assertTrue(silo.capacityTon > 0)
            assertTrue(silo.currentTon >= 0)
            assertTrue(silo.currentTon <= silo.capacityTon)
        }
    }

    @Test
    fun movimientosInicialesContienenCuatroRegistros() {
        assertEquals(4, SampleData.initialMovements().size)
    }

    @Test
    fun movimientosInicialesTienenTiposValidos() {
        val movimientos = SampleData.initialMovements()

        assertTrue(movimientos.any { it.type == MovementType.INGRESO })
        assertTrue(movimientos.any { it.type == MovementType.SALIDA })
    }

    @Test
    fun movimientosInicialesPertenecenAlSiloS2() {
        SampleData.initialMovements().forEach {
            assertEquals("S2", it.siloId)
        }
    }
}
