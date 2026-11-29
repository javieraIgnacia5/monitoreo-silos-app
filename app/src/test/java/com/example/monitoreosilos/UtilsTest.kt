package com.example.monitoreosilos

import com.example.monitoreosilos.util.DateUtils
import com.example.monitoreosilos.util.formatTon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilsTest {

    @Test
    fun `DateUtils formatea y convierte fechas correctamente`() {
        assertTrue(DateUtils.today().matches(Regex("^\\d{2}/\\d{2}/\\d{4}$")))
        assertTrue(DateUtils.now().contains(":"))
        assertTrue(DateUtils.time().matches(Regex("^\\d{2}:\\d{2}$")))

        assertNotNull(DateUtils.parse("29/09/2026"))
        assertNull(DateUtils.parse("32/13/2026"))
        assertNull(DateUtils.parse("fecha-invalida"))

        assertEquals("29 de septiembre de 2026", DateUtils.longDate("29/09/2026"))
        assertEquals("invalido", DateUtils.longDate("invalido"))

        val millis = DateUtils.toPickerMillis("29/09/2026")
        assertNotNull(millis)
        assertEquals("29/09/2026", DateUtils.fromPickerMillis(millis!!))
        assertNull(DateUtils.toPickerMillis("invalido"))
    }

    @Test
    fun `formatTon formatea enteros sin decimales y decimales a un digito`() {
        assertEquals("25", 25.0.formatTon())
        assertEquals("%.1f".format(12.5), 12.5.formatTon())
    }
}