
package com.example.monitoreosilos

import com.example.monitoreosilos.domain.validator.AuthValidator
import org.junit.Assert.*
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun validarNombreCorrecto() {
        assertNull(AuthValidator.validateName("Javiera Perez"))
    }

    @Test
    fun validarNombreVacio() {
        assertEquals("Ingresa tu nombre completo", AuthValidator.validateName(""))
    }

    @Test
    fun validarNombreMuyCorto() {
        assertEquals("El nombre es muy corto", AuthValidator.validateName("AB"))
    }

    @Test
    fun validarNombreConNumeros() {
        assertEquals("Solo se permiten letras", AuthValidator.validateName("Javiera123"))
    }

    @Test
    fun validarCorreoCorrecto() {
        assertNull(AuthValidator.validateEmail("operario@silocontrol.cl"))
    }

    @Test
    fun validarCorreoVacio() {
        assertEquals("Ingresa tu correo", AuthValidator.validateEmail(""))
    }

    @Test
    fun validarCorreoIncorrecto() {
        assertEquals("El correo no es válido", AuthValidator.validateEmail("correo-invalido"))
    }

    @Test
    fun validarContrasenaLogin() {
        assertNull(AuthValidator.validateLoginPassword("Oper1234"))
    }

    @Test
    fun validarContrasenaLoginVacia() {
        assertEquals("Ingresa tu contraseña", AuthValidator.validateLoginPassword(""))
    }

    @Test
    fun validarContrasenaNueva() {
        assertNull(AuthValidator.validateNewPassword("Clave123"))
    }

    @Test
    fun validarContrasenaNuevaVacia() {
        assertEquals("Ingresa una contraseña", AuthValidator.validateNewPassword(""))
    }

    @Test
    fun validarContrasenaCorta() {
        assertEquals("Mínimo 8 caracteres", AuthValidator.validateNewPassword("Ab123"))
    }

    @Test
    fun validarContrasenaSinNumeros() {
        assertEquals("Debe incluir al menos un número", AuthValidator.validateNewPassword("ClaveSegura"))
    }

    @Test
    fun validarContrasenaSinLetras() {
        assertEquals("Debe incluir al menos una letra", AuthValidator.validateNewPassword("12345678"))
    }

    @Test
    fun confirmarContrasenaCorrecta() {
        assertNull(AuthValidator.validateConfirm("Clave123", "Clave123"))
    }

    @Test
    fun confirmarContrasenaVacia() {
        assertEquals("Confirma tu contraseña", AuthValidator.validateConfirm("Clave123", ""))
    }

    @Test
    fun confirmarContrasenasDiferentes() {
        assertEquals("Las contraseñas no coinciden", AuthValidator.validateConfirm("Clave123", "Otra1234"))
    }

    @Test
    fun validarTerminosAceptados() {
        assertNull(AuthValidator.validateTerms(true))
    }

    @Test
    fun validarTerminosNoAceptados() {
        assertEquals("Debes aceptar los términos", AuthValidator.validateTerms(false))
    }
}
