package com.example.monitoreosilos.domain.model

enum class UserRole(val label: String) {
    OPERARIO("Operario"),
    SUPERVISOR("Supervisor"),
    JEFATURA("Jefatura"),
    ADMINISTRADOR("Administrador");

    /** Polimorfismo: devuelve la subclase correspondiente al rol */
    fun obtenerPerfil(): PerfilRol = when (this) {
        OPERARIO -> PerfilOperario()
        SUPERVISOR -> PerfilSupervisor()
        JEFATURA -> PerfilJefatura()
        ADMINISTRADOR -> PerfilAdministrador()
    }
}

/** Clase base (Superclase) para aplicar Herencia y Polimorfismo (IE 1.3.1) */
open class PerfilRol(
    val role: UserRole,
    val nivelAcceso: Int
) {
    open fun puedeCrearSilo(): Boolean = false
    open fun puedeEditarSilo(): Boolean = false
    open fun puedeEliminarSilo(): Boolean = false
    open fun puedeRegistrarMovimiento(): Boolean = true
    open fun resumenPermisos(): String = "Consulta general y registro de movimientos."
}

class PerfilOperario : PerfilRol(UserRole.OPERARIO, nivelAcceso = 1) {
    override fun resumenPermisos(): String =
        "Nivel 1 (Operario): Consulta silos y registra ingresos/salidas."
}

class PerfilSupervisor : PerfilRol(UserRole.SUPERVISOR, nivelAcceso = 2) {
    override fun puedeEditarSilo(): Boolean = true
    override fun resumenPermisos(): String =
        "Nivel 2 (Supervisor): Edita parámetros de silos y gestiona movimientos."
}

class PerfilJefatura : PerfilRol(UserRole.JEFATURA, nivelAcceso = 3) {
    override fun puedeCrearSilo(): Boolean = true
    override fun puedeEditarSilo(): Boolean = true
    override fun resumenPermisos(): String =
        "Nivel 3 (Jefatura): Crea y edita silos, supervisa alertas y reportes."
}

class PerfilAdministrador : PerfilRol(UserRole.ADMINISTRADOR, nivelAcceso = 4) {
    override fun puedeCrearSilo(): Boolean = true
    override fun puedeEditarSilo(): Boolean = true
    override fun puedeEliminarSilo(): Boolean = true
    override fun resumenPermisos(): String =
        "Nivel 4 (Administrador): Control total (crear, editar y eliminar silos)."
}

enum class SiloStatus(val label: String) {
    NORMAL("Normal"),
    WARNING("Advertencia"),
    CRITICAL("Crítico")
}

enum class MovementType(val label: String) {
    INGRESO("Ingreso"),
    SALIDA("Salida")
}

data class Silo(
    val id: String,
    val name: String,
    val grain: String,
    val farm: String,
    val capacityTon: Int,
    val currentTon: Double,
    val updatedAt: String,
    val locationAddress: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val percentage: Int
        get() = if (capacityTon == 0) 0 else ((currentTon * 100) / capacityTon).toInt()

    val status: SiloStatus
        get() = when {
            percentage <= 20 -> SiloStatus.CRITICAL
            percentage <= 50 -> SiloStatus.WARNING
            else -> SiloStatus.NORMAL
        }
}

data class Movement(
    val id: Long,
    val siloId: String,
    val siloName: String,
    val grain: String,
    val type: MovementType,
    val tons: Double,
    val date: String,
    val notes: String
)