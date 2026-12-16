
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
class UserRepositoryTest {

    private val email = "prueba.usuario@silocontrol.cl"
    private val password = "Clave12345"

    @Before
    fun preparar() {
        val context = RuntimeEnvironment.getApplication()
        UserRepository.init(context)

        context.getSharedPreferences("usuarios", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        UserRepository.logout()

        UserRepository.register(
            "Usuario de prueba",
            email,
            password,
            UserRole.OPERARIO
        )
    }

    @Test
    fun verificarLosCuatroRolesYSusPermisos() {
        val operario = UserRole.OPERARIO.obtenerPerfil()
        assertEquals(1, operario.nivelAcceso)
        assertFalse(operario.puedeCrearSilo())
        assertFalse(operario.puedeEditarSilo())
        assertFalse(operario.puedeEliminarSilo())
        assertTrue(operario.puedeRegistrarMovimiento())

        val supervisor = UserRole.SUPERVISOR.obtenerPerfil()
        assertEquals(2, supervisor.nivelAcceso)
        assertFalse(supervisor.puedeCrearSilo())
        assertTrue(supervisor.puedeEditarSilo())
        assertFalse(supervisor.puedeEliminarSilo())

        val jefatura = UserRole.JEFATURA.obtenerPerfil()
        assertEquals(3, jefatura.nivelAcceso)
        assertTrue(jefatura.puedeCrearSilo())
        assertTrue(jefatura.puedeEditarSilo())
        assertFalse(jefatura.puedeEliminarSilo())

        val administrador = UserRole.ADMINISTRADOR.obtenerPerfil()
        assertEquals(4, administrador.nivelAcceso)
        assertTrue(administrador.puedeCrearSilo())
        assertTrue(administrador.puedeEditarSilo())
        assertTrue(administrador.puedeEliminarSilo())
    }

    @Test
    fun registrarUsuarioYComprobarCorreo() {
        assertTrue(UserRepository.emailExists(email))
        assertFalse(UserRepository.emailExists("noexiste@test.cl"))
    }

    @Test
    fun iniciarSesionCorrectamente() {
        assertTrue(UserRepository.login(email, password))
        assertEquals(email, UserRepository.currentUser.value?.email)
        assertEquals(UserRole.OPERARIO, UserRepository.currentUser.value?.role)
    }

    @Test
    fun rechazarContrasenaIncorrecta() {
        assertFalse(UserRepository.login(email, "Incorrecta123"))
        assertNull(UserRepository.currentUser.value)
    }

    @Test
    fun rechazarCorreoInexistente() {
        assertFalse(UserRepository.login("inexistente@test.cl", password))
    }

    @Test
    fun recuperarContrasenaCorrectamente() {
        assertTrue(UserRepository.recoverPassword(email, "NuevaClave123"))
        assertTrue(UserRepository.login(email, "NuevaClave123"))
    }

    @Test
    fun rechazarRecuperacionDeCorreoInexistente() {
        assertFalse(UserRepository.recoverPassword("inexistente@test.cl", "NuevaClave123"))
    }

    @Test
    fun actualizarNombreYRolDelPerfil() {
        assertTrue(UserRepository.login(email, password))
        assertTrue(UserRepository.updateProfile("Nombre actualizado", newRole = UserRole.SUPERVISOR))
        assertEquals("Nombre actualizado", UserRepository.currentUser.value?.name)
        assertEquals(UserRole.SUPERVISOR, UserRepository.currentUser.value?.role)
    }

    @Test
    fun actualizarContrasenaDelPerfil() {
        assertTrue(UserRepository.login(email, password))
        assertTrue(UserRepository.updateProfile("Usuario de prueba", newPassword = "NuevaClave456"))
        UserRepository.logout()
        assertTrue(UserRepository.login(email, "NuevaClave456"))
    }

    @Test
    fun actualizarPerfilSinCambiarContrasena() {
        assertTrue(UserRepository.login(email, password))
        assertTrue(UserRepository.updateProfile("Otro nombre"))
        UserRepository.logout()
        assertTrue(UserRepository.login(email, password))
    }

    @Test
    fun noActualizarPerfilSinSesion() {
        assertFalse(UserRepository.updateProfile("Otro nombre"))
    }

    @Test
    fun cerrarSesionCorrectamente() {
        assertTrue(UserRepository.login(email, password))
        UserRepository.logout()
        assertNull(UserRepository.currentUser.value)
    }

    @Test
    fun iniciarSesionConCorreoEnMayusculasYEspacios() {
        assertTrue(UserRepository.login("  PRUEBA.USUARIO@SILOCONTROL.CL  ", password))
    }

    @Test
    fun recuperarContrasenaConCorreoEnMayusculas() {
        assertTrue(
            UserRepository.recoverPassword(
                " PRUEBA.USUARIO@SILOCONTROL.CL ",
                "NuevaClave123"
            )
        )
        assertTrue(UserRepository.login(email, "NuevaClave123"))
    }

    @Test
    fun recuperarSesionAlReiniciarRepositorio() {
        assertTrue(UserRepository.login(email, password))

        val context = RuntimeEnvironment.getApplication()
        UserRepository.init(context)

        assertEquals(email, UserRepository.currentUser.value?.email)
    }

    @Test
    fun rechazarPerfilCuandoUsuarioYaNoExiste() {
        assertTrue(UserRepository.login(email, password))

        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("usuarios", Context.MODE_PRIVATE)
            .edit()
            .putString("users", "[]")
            .commit()

        assertFalse(UserRepository.updateProfile("Nuevo nombre"))
    }

    @Test
    fun manejarDatosDeUsuariosDanados() {
        val context = RuntimeEnvironment.getApplication()

        context.getSharedPreferences("usuarios", Context.MODE_PRIVATE)
            .edit()
            .putString("users", "datos incorrectos")
            .commit()

        assertFalse(UserRepository.emailExists(email))
    }
}
