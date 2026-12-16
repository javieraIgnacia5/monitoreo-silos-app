package com.example.monitoreosilos

import android.content.Context
import com.example.monitoreosilos.data.repository.UserRepository
import com.example.monitoreosilos.domain.model.UserRole
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class UserRepositoryCoverageTest {

    private lateinit var context: Context

    @Before
    fun preparar() {
        context = RuntimeEnvironment.getApplication()
        UserRepository.init(context)
        UserRepository.logout()
    }

    @Test
    fun cargarUsuariosPredeterminados() {
        assertTrue(UserRepository.emailExists("admin@silocontrol.cl"))
        assertTrue(UserRepository.emailExists("jefatura@silocontrol.cl"))
        assertTrue(UserRepository.emailExists("supervisor@silocontrol.cl"))
        assertTrue(UserRepository.emailExists("operario@silocontrol.cl"))
    }

    @Test
    fun registrarUsuario() {
        UserRepository.register("Prueba", "prueba1@mail.cl", "Clave123")
        assertTrue(UserRepository.emailExists("prueba1@mail.cl"))
    }

    @Test
    fun registrarUsuarioConDatosConEspacios() {
        UserRepository.register("  Javiera  ", "  JAVIERA1@MAIL.CL  ", "Clave123")
        assertTrue(UserRepository.emailExists("javiera1@mail.cl"))
    }

    @Test
    fun iniciarSesionCorrectamente() {
        UserRepository.register("Prueba", "login1@mail.cl", "Clave123")
        assertTrue(UserRepository.login("login1@mail.cl", "Clave123"))
        assertEquals("login1@mail.cl", UserRepository.currentUser.value?.email)
    }

    @Test
    fun rechazarContrasenaIncorrecta() {
        UserRepository.register("Prueba", "login2@mail.cl", "Clave123")
        assertFalse(UserRepository.login("login2@mail.cl", "Incorrecta"))
    }

    @Test
    fun rechazarCorreoInexistente() {
        assertFalse(UserRepository.login("nadie@mail.cl", "Clave123"))
    }

    @Test
    fun recuperarContrasena() {
        UserRepository.register("Prueba", "recuperar1@mail.cl", "Clave123")

        assertTrue(UserRepository.recoverPassword("recuperar1@mail.cl", "Nueva123"))
        assertTrue(UserRepository.login("recuperar1@mail.cl", "Nueva123"))
    }

    @Test
    fun recuperarContrasenaDeCorreoInexistente() {
        assertFalse(UserRepository.recoverPassword("nadie2@mail.cl", "Nueva123"))
    }

    @Test
    fun actualizarNombreDelPerfil() {
        UserRepository.register("Nombre anterior", "perfil1@mail.cl", "Clave123")
        assertTrue(UserRepository.login("perfil1@mail.cl", "Clave123"))

        assertTrue(UserRepository.updateProfile("Nombre nuevo"))
        assertEquals("Nombre nuevo", UserRepository.currentUser.value?.name)
    }

    @Test
    fun actualizarContrasenaDelPerfil() {
        UserRepository.register("Prueba", "perfil2@mail.cl", "Clave123")
        assertTrue(UserRepository.login("perfil2@mail.cl", "Clave123"))

        assertTrue(UserRepository.updateProfile("Prueba", "Nueva123"))
        assertTrue(UserRepository.login("perfil2@mail.cl", "Nueva123"))
    }

    @Test
    fun actualizarRolDelPerfil() {
        UserRepository.register("Prueba", "perfil3@mail.cl", "Clave123")
        assertTrue(UserRepository.login("perfil3@mail.cl", "Clave123"))

        assertTrue(UserRepository.updateProfile("Prueba", newRole = UserRole.SUPERVISOR))
        assertEquals(UserRole.SUPERVISOR, UserRepository.currentUser.value?.role)
    }

    @Test
    fun actualizarPerfilSinCambiarContrasena() {
        UserRepository.register("Prueba", "perfil4@mail.cl", "Clave123")
        assertTrue(UserRepository.login("perfil4@mail.cl", "Clave123"))

        assertTrue(UserRepository.updateProfile("Nuevo nombre", " "))
        assertTrue(UserRepository.login("perfil4@mail.cl", "Clave123"))
    }

    @Test
    fun actualizarPerfilSinSesion() {
        assertFalse(UserRepository.updateProfile("Sin sesión"))
    }

    @Test
    fun cerrarSesion() {
        UserRepository.register("Prueba", "logout1@mail.cl", "Clave123")
        assertTrue(UserRepository.login("logout1@mail.cl", "Clave123"))

        UserRepository.logout()

        assertNull(UserRepository.currentUser.value)
        assertFalse(
            context.getSharedPreferences("usuarios", Context.MODE_PRIVATE)
                .contains("session_email")
        )
    }
}
