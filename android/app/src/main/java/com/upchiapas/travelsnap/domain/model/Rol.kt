package com.upchiapas.travelsnap.domain.model

enum class Rol(val texto: String) {
    EXPLORADOR("explorador"),
    GUIA("guia");

    companion object {
        // convierte el texto que manda la API al enum
        fun desdeTexto(texto: String?): Rol? = entries.firstOrNull { it.texto == texto }
    }
}
