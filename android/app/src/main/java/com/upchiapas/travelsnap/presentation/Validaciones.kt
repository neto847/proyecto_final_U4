package com.upchiapas.travelsnap.presentation

// Validaciones sencillas de formularios. Devuelven el mensaje de error o null si todo bien.

private val formatoCorreo = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

fun validarCorreo(correo: String): String? = when {
    correo.isBlank() -> "Escribe tu correo"
    !formatoCorreo.matches(correo.trim()) -> "El correo no es válido"
    else -> null
}

fun validarPassword(password: String): String? = when {
    password.isEmpty() -> "Escribe tu contraseña"
    password.length < 6 -> "Mínimo 6 caracteres"
    else -> null
}

fun validarNoVacio(texto: String, campo: String): String? =
    if (texto.isBlank()) "Escribe $campo" else null
