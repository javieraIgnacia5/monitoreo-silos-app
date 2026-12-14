package com.example.monitoreosilos.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.monitoreosilos.domain.model.PerfilRol
import com.example.monitoreosilos.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

data class AppUser(
    val name: String,
    val email: String,
    val role: UserRole = UserRole.OPERARIO
) {
    val perfil: PerfilRol
        get() = role.obtenerPerfil()
}

object UserRepository {

    private lateinit var prefs: SharedPreferences

    private val _currentUser = MutableStateFlow<AppUser?>(null)
    val currentUser: StateFlow<AppUser?> = _currentUser.asStateFlow()

    /** Se llama una sola vez desde MainActivity. Precarga los 4 roles y recupera sesión. */
    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences("usuarios", Context.MODE_PRIVATE)
        seedDefaultUsers()
        val sessionEmail = prefs.getString("session_email", null)
        if (sessionEmail != null) {
            _currentUser.value = findUser(sessionEmail)?.toAppUser()
        }
    }

    /** Crea 4 cuentas base (una por rol) si aún no existen para pruebas y defensa. */
    private fun seedDefaultUsers() {
        val defaults = listOf(
            Triple("Administrador General", "admin@silocontrol.cl", Pair("Admin1234", UserRole.ADMINISTRADOR)),
            Triple("Jefe de Planta", "jefatura@silocontrol.cl", Pair("Jefe1234", UserRole.JEFATURA)),
            Triple("Supervisor Turno", "supervisor@silocontrol.cl", Pair("Super1234", UserRole.SUPERVISOR)),
            Triple("Operario Silos", "operario@silocontrol.cl", Pair("Oper1234", UserRole.OPERARIO))
        )
        for ((name, email, cred) in defaults) {
            if (!emailExists(email)) {
                register(name, email, cred.first, cred.second)
            }
        }
    }

    fun emailExists(email: String): Boolean = findUser(email) != null

    fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole = UserRole.OPERARIO
    ) {
        val users = loadUsers()
        users.put(JSONObject().apply {
            put("name", name.trim())
            put("email", email.trim().lowercase())
            put("password", hash(password))
            put("role", role.name)
        })
        prefs.edit().putString("users", users.toString()).apply()
    }

    /** Devuelve true si el correo y la contraseña coinciden con una cuenta registrada. */
    fun login(email: String, password: String): Boolean {
        val user = findUser(email) ?: return false
        if (user.getString("password") != hash(password)) return false
        val appUser = user.toAppUser()
        _currentUser.value = appUser
        prefs.edit().putString("session_email", appUser.email).apply()
        return true
    }

    /** Restablece la contraseña de un correo registrado. Devuelve false si el correo no existe. */
    fun recoverPassword(email: String, newPassword: String): Boolean {
        val users = loadUsers()
        val wanted = email.trim().lowercase()
        for (i in 0 until users.length()) {
            val u = users.getJSONObject(i)
            if (u.getString("email") == wanted) {
                u.put("password", hash(newPassword))
                prefs.edit().putString("users", users.toString()).apply()
                return true
            }
        }
        return false
    }

    /** Actualiza nombre, contraseña (opcional) y/o rol (opcional) del usuario activo. */
    fun updateProfile(
        newName: String,
        newPassword: String? = null,
        newRole: UserRole? = null
    ): Boolean {
        val current = _currentUser.value ?: return false
        val users = loadUsers()
        for (i in 0 until users.length()) {
            val u = users.getJSONObject(i)
            if (u.getString("email") == current.email) {
                u.put("name", newName.trim())
                if (!newPassword.isNullOrBlank()) {
                    u.put("password", hash(newPassword))
                }
                val finalRole = newRole ?: current.role
                u.put("role", finalRole.name)
                prefs.edit().putString("users", users.toString()).apply()
                _currentUser.value = AppUser(newName.trim(), current.email, finalRole)
                return true
            }
        }
        return false
    }

    fun logout() {
        _currentUser.value = null
        prefs.edit().remove("session_email").apply()
    }

    private fun JSONObject.toAppUser(): AppUser {
        val roleName = optString("role", UserRole.OPERARIO.name)
        val parsedRole = runCatching { UserRole.valueOf(roleName) }.getOrDefault(UserRole.OPERARIO)
        return AppUser(
            name = getString("name"),
            email = getString("email"),
            role = parsedRole
        )
    }

    private fun loadUsers(): JSONArray =
        try { JSONArray(prefs.getString("users", "[]")) } catch (e: Exception) { JSONArray() }

    private fun findUser(email: String): JSONObject? {
        val users = loadUsers()
        val wanted = email.trim().lowercase()
        for (i in 0 until users.length()) {
            val u = users.getJSONObject(i)
            if (u.getString("email") == wanted) return u
        }
        return null
    }

    private fun hash(text: String):  String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }
}