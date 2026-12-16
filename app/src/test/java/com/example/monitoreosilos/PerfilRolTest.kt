package com.example.monitoreosilos

import com.example.monitoreosilos.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class PerfilRolTest {

    @Test
    fun verificarCreacionDeLosCuatroPerfiles() {
        assertTrue(UserRole.OPERARIO.obtenerPerfil() is PerfilOperario)
        assertTrue(UserRole.SUPERVISOR.obtenerPerfil() is PerfilSupervisor)
        assertTrue(UserRole.JEFATURA.obtenerPerfil() is PerfilJefatura)
        assertTrue(UserRole.ADMINISTRADOR.obtenerPerfil() is PerfilAdministrador)
    }

    @Test
    fun verificarPermisosDelOperario() {
        val perfil = PerfilOperario()

        assertEquals(UserRole.OPERARIO, perfil.role)
        assertEquals(1, perfil.nivelAcceso)
        assertFalse(perfil.puedeCrearSilo())
        assertFalse(perfil.puedeEditarSilo())
        assertFalse(perfil.puedeEliminarSilo())
        assertTrue(perfil.puedeRegistrarMovimiento())
        assertFalse(perfil.resumenPermisos().isBlank())
    }

    @Test
    fun verificarPermisosDelSupervisor() {
        val perfil = PerfilSupervisor()

        assertEquals(UserRole.SUPERVISOR, perfil.role)
        assertEquals(2, perfil.nivelAcceso)
        assertFalse(perfil.puedeCrearSilo())
        assertTrue(perfil.puedeEditarSilo())
        assertFalse(perfil.puedeEliminarSilo())
        assertTrue(perfil.puedeRegistrarMovimiento())
        assertFalse(perfil.resumenPermisos().isBlank())
    }

    @Test
    fun verificarPermisosDeJefatura() {
        val perfil = PerfilJefatura()

        assertEquals(UserRole.JEFATURA, perfil.role)
        assertEquals(3, perfil.nivelAcceso)
        assertTrue(perfil.puedeCrearSilo())
        assertTrue(perfil.puedeEditarSilo())
        assertFalse(perfil.puedeEliminarSilo())
        assertTrue(perfil.puedeRegistrarMovimiento())
        assertFalse(perfil.resumenPermisos().isBlank())
    }

    @Test
    fun verificarPermisosDelAdministrador() {
        val perfil = PerfilAdministrador()

        assertEquals(UserRole.ADMINISTRADOR, perfil.role)
        assertEquals(4, perfil.nivelAcceso)
        assertTrue(perfil.puedeCrearSilo())
        assertTrue(perfil.puedeEditarSilo())
        assertTrue(perfil.puedeEliminarSilo())
        assertTrue(perfil.puedeRegistrarMovimiento())
        assertFalse(perfil.resumenPermisos().isBlank())
    }

    @Test
    fun verificarPermisosPredeterminadosDePerfilBase() {
        val perfil = PerfilRol(UserRole.OPERARIO, 1)

        assertFalse(perfil.puedeCrearSilo())
        assertFalse(perfil.puedeEditarSilo())
        assertFalse(perfil.puedeEliminarSilo())
        assertTrue(perfil.puedeRegistrarMovimiento())
        assertFalse(perfil.resumenPermisos().isBlank())
    }

    @Test
    fun verificarEtiquetasDeRoles() {
        assertEquals("Operario", UserRole.OPERARIO.label)
        assertEquals("Supervisor", UserRole.SUPERVISOR.label)
        assertEquals("Jefatura", UserRole.JEFATURA.label)
        assertEquals("Administrador", UserRole.ADMINISTRADOR.label)
    }
}
