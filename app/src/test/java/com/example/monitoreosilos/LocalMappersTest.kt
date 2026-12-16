package com.example.monitoreosilos.data.local

import com.example.monitoreosilos.domain.model.Movement
import com.example.monitoreosilos.domain.model.MovementType
import com.example.monitoreosilos.domain.model.Silo
import org.junit.Assert.*
import org.junit.Test

class LocalMappersTest {

    @Test
    fun convertirSiloAEntityConTodosSusDatos() {
        val silo = Silo(
            id = "S1",
            name = "Silo Maiz",
            grain = "Maiz",
            farm = "Predio Central",
            capacityTon = 320,
            currentTon = 150.0,
            updatedAt = "2026-12-15",
            locationAddress = "Melipilla",
            latitude = -33.69,
            longitude = -71.21
        )

        val resultado = silo.toEntity()

        assertEquals(silo.id, resultado.id)
        assertEquals(silo.name, resultado.name)
        assertEquals(silo.grain, resultado.grain)
        assertEquals(silo.farm, resultado.farm)
        assertEquals(silo.capacityTon, resultado.capacityTon)
        assertEquals(silo.currentTon, resultado.currentTon, 0.001)
        assertEquals(silo.updatedAt, resultado.updatedAt)
        assertEquals(silo.locationAddress, resultado.locationAddress)
        assertEquals(silo.latitude, resultado.latitude)
        assertEquals(silo.longitude, resultado.longitude)
    }

    @Test
    fun convertirSiloEntityADomainConTodosSusDatos() {
        val entity = SiloEntity(
            id = "S2",
            name = "Silo Trigo",
            grain = "Trigo",
            farm = "Predio Sur",
            capacityTon = 250,
            currentTon = 100.0,
            updatedAt = "2026-12-15",
            locationAddress = "Melipilla",
            latitude = -33.69,
            longitude = -71.21
        )

        val resultado = entity.toDomain()

        assertEquals(entity.id, resultado.id)
        assertEquals(entity.name, resultado.name)
        assertEquals(entity.grain, resultado.grain)
        assertEquals(entity.farm, resultado.farm)
        assertEquals(entity.capacityTon, resultado.capacityTon)
        assertEquals(entity.currentTon, resultado.currentTon, 0.001)
        assertEquals(entity.updatedAt, resultado.updatedAt)
        assertEquals(entity.locationAddress, resultado.locationAddress)
        assertEquals(entity.latitude, resultado.latitude)
        assertEquals(entity.longitude, resultado.longitude)
    }

    @Test
    fun convertirMovimientoAEntity() {
        val movement = Movement(
            id = 1L,
            siloId = "S1",
            siloName = "Silo Maiz",
            grain = "Maiz",
            type = MovementType.INGRESO,
            tons = 25.0,
            date = "2026-12-15",
            notes = "Carga inicial"
        )

        val resultado = movement.toEntity()

        assertEquals(movement.id, resultado.id)
        assertEquals(movement.siloId, resultado.siloId)
        assertEquals(movement.siloName, resultado.siloName)
        assertEquals(movement.grain, resultado.grain)
        assertEquals("INGRESO", resultado.type)
        assertEquals(movement.tons, resultado.tons, 0.001)
        assertEquals(movement.date, resultado.date)
        assertEquals(movement.notes, resultado.notes)
    }

    @Test
    fun convertirMovementEntityADomain() {
        val entity = MovementEntity(
            id = 2L,
            siloId = "S2",
            siloName = "Silo Trigo",
            grain = "Trigo",
            type = "SALIDA",
            tons = 15.0,
            date = "2026-12-15",
            notes = "Despacho"
        )

        val resultado = entity.toDomain()

        assertEquals(entity.id, resultado.id)
        assertEquals(entity.siloId, resultado.siloId)
        assertEquals(entity.siloName, resultado.siloName)
        assertEquals(entity.grain, resultado.grain)
        assertEquals(MovementType.SALIDA, resultado.type)
        assertEquals(entity.tons, resultado.tons, 0.001)
        assertEquals(entity.date, resultado.date)
        assertEquals(entity.notes, resultado.notes)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rechazarTipoDeMovimientoDesconocido() {
        val entity = MovementEntity(
            id = 3L,
            siloId = "S1",
            siloName = "Silo Maiz",
            grain = "Maiz",
            type = "DESCONOCIDO",
            tons = 10.0,
            date = "2026-12-15",
            notes = ""
        )

        entity.toDomain()
    }
}
