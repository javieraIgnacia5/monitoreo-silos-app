package com.example.monitoreosilos.domain.validator

object AuthValidator {

    fun validateName(name: String): String? = when {
        name.isBlank() -> "Ingresa tu nombre completo"
        name.trim().length < 3 -> "El nombre es muy corto"
        !name.all { it.isLetter() || it == ' ' } ->
            "Solo se permiten letras"
        else -> null
    }

    fun validateEmail(email: String): String? {
        val correo = email.trim()
        val formatoCorreo = Regex(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )

        return when {
            correo.isBlank() -> "Ingresa tu correo"
            !formatoCorreo.matches(correo) ->
                "El correo no es v\u00E1lido"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? =
        if (password.isBlank()) "Ingresa tu contrase\u00F1a" else null

    fun validateNewPassword(password: String): String? = when {
        password.isBlank() -> "Ingresa una contrase\u00F1a"
        password.length < 8 -> "M\u00EDnimo 8 caracteres"
        !password.any { it.isDigit() } ->
            "Debe incluir al menos un n\u00FAmero"
        !password.any { it.isLetter() } ->
            "Debe incluir al menos una letra"
        else -> null
    }

    fun validateConfirm(password: String, confirm: String): String? = when {
        confirm.isBlank() -> "Confirma tu contrase\u00F1a"
        password != confirm -> "Las contrase\u00F1as no coinciden"
        else -> null
    }

    fun validateTerms(accepted: Boolean): String? =
        if (accepted) null else "Debes aceptar los t\u00E9rminos"
}