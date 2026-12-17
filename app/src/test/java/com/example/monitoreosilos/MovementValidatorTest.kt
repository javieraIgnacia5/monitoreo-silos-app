package com.example.monitoreosilos

import com.example.monitoreosilos.domain.model.MovementType
import com.example.monitoreosilos.domain.model.Silo
import com.example.monitoreosilos.domain.validator.MovementValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovementValidatorTest {

    // Silo de 100 ton de capacidad con 50 ton almacenadas
    private val silo = Silo("1", "Silo 1", "Trigo", "Predio A", 100, 50.0, "01/01/2026")

    @Test
    fun siloVacioMuestraError() {
        assertEquals("Selecciona un silo", MovementValidator.validateSilo(""))
    }

    @Test
    fun siloSeleccionadoEsValido() {
        assertNull(MovementValidator.validateSilo("1"))
    }

    @Test
    fun toneladasVaciasMuestraError() {
        assertEquals(
            "Ingresa la cantidad",
            MovementValidator.validateTons("", MovementType.INGRESO, silo)
        )
    }

    @Test
    fun toneladasNoNumericasMuestraError() {
        assertEquals(
            "Ingresa un número válido",
            MovementValidator.validateTons("abc", MovementType.INGRESO, silo)
        )
    }

    @Test
    fun toneladasCeroONegativasMuestraError() {
        assertEquals(
            "Debe ser mayor a 0",
            MovementValidator.validateTons("0", MovementType.INGRESO, silo)
        )
        assertEquals(
            "Debe ser mayor a 0",
            MovementValidator.validateTons("-5", MovementType.SALIDA, silo)
        )
    }

    @Test
    fun ingresoQueSuperaCapacidadMuestraEspacioLibre() {
        assertEquals(
            "Supera la capacidad (espacio libre: 50 ton)",
            MovementValidator.validateTons("60", MovementType.INGRESO, silo)
        )
    }

    @Test
    fun salidaQueSuperaStockMuestraDisponible() {
        assertEquals(
            "Supera el stock (disponible: 50 ton)",
            MovementValidator.validateTons("60", MovementType.SALIDA, silo)
        )
    }

    @Test
    fun toneladasValidasAceptaComaDecimal() {
        assertNull(MovementValidator.validateTons("10,5", MovementType.INGRESO, silo))
        assertNull(MovementValidator.validateTons("10.5", MovementType.SALIDA, silo))
    }

    @Test
    fun sinSiloSoloValidaFormato() {
        assertNull(MovementValidator.validateTons("999", MovementType.INGRESO, null))
    }

    @Test
    fun fechaVaciaMuestraError() {
        assertEquals("Ingresa la fecha", MovementValidator.validateDate(""))
    }

    @Test
    fun fechaConFormatoIncorrectoMuestraError() {
        assertEquals(
            "Usa el formato dd/mm/aaaa",
            MovementValidator.validateDate("2026-01-01")
        )
    }

    @Test
    fun fechaInexistenteMuestraError() {
        assertEquals("La fecha no es válida", MovementValidator.validateDate("31/02/2025"))
    }

    @Test
    fun fechaFuturaMuestraError() {
        assertEquals(
            "La fecha no puede ser futura",
            MovementValidator.validateDate("01/01/2999")
        )
    }

    @Test
    fun fechaPasadaEsValida() {
        assertNull(MovementValidator.validateDate("01/01/2020"))
    }

    @Test
    fun granoVacioMuestraError() {
        assertEquals("Selecciona el tipo de grano", MovementValidator.validateGrain(" "))
    }

    @Test
    fun granoSeleccionadoEsValido() {
        assertNull(MovementValidator.validateGrain("Trigo"))
    }
}
