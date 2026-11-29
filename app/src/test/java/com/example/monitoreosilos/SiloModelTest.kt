package com.example.monitoreosilos

import com.example.monitoreosilos.domain.model.Movement
import com.example.monitoreosilos.domain.model.MovementType
import com.example.monitoreosilos.domain.model.Silo
import com.example.monitoreosilos.domain.model.SiloStatus
import com.example.monitoreosilos.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class SiloModelTest {

    @Test
    fun `percentage y status calculan correctamente los niveles Critico, Advertencia y Normal`() {
        val siloCritical = Silo("1", "Silo 1", "Trigo", "Predio A", 100, 15.0, "01/01/2026")
        assertEquals(15, siloCritical.percentage)
        assertEquals(SiloStatus.CRITICAL, siloCritical.status)

        val siloWarning = Silo("2", "Silo 2", "Maíz", "Predio A", 100, 40.0, "01/01/2026")
        assertEquals(40, siloWarning.percentage)
        assertEquals(SiloStatus.WARNING, siloWarning.status)

        val siloNormal = Silo("3", "Silo 3", "Cebada", "Predio A", 100, 80.0, "01/01/2026")
        assertEquals(80, siloNormal.percentage)
        assertEquals(SiloStatus.NORMAL, siloNormal.status)

        val siloSinCapacidad = Silo("4", "Silo 4", "Avena", "Predio A", 0, 0.0, "01/01/2026")
        assertEquals(0, siloSinCapacidad.percentage)
        assertEquals(SiloStatus.CRITICAL, siloSinCapacidad.status)
    }

    @Test
    fun `enums y modelo Movement mantienen etiquetas y propiedades correctas`() {
        assertEquals("Operario", UserRole.OPERARIO.label)
        assertEquals("Supervisor", UserRole.SUPERVISOR.label)
        assertEquals("Jefatura", UserRole.JEFATURA.label)

        assertEquals("Ingreso", MovementType.INGRESO.label)
        assertEquals("Salida", MovementType.SALIDA.label)

        val mov = Movement(1L, "s1", "Silo 1", "Trigo", MovementType.INGRESO, 12.5, "01/01/2026", "Ok")
        assertEquals("Silo 1", mov.siloName)
        assertEquals(12.5, mov.tons, 0.01)
    }
}