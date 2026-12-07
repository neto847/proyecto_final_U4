package com.upchiapas.travelsnap.domain.model

// Una foto tomada en un lugar
data class Foto(
    val id: Int,
    val lugarId: Int,
    val latitud: Double?,
    val longitud: Double?,
    val usuarioId: Int? = null,
    val autor: String? = null,
    val lugarNombre: String? = null
)

// Punto del mapa sin depender de ninguna libreria
data class Coordenada(
    val latitud: Double,
    val longitud: Double
)
