package com.upchiapas.travelsnap.domain.model

// Una foto que el usuario tomo en un lugar
data class Foto(
    val id: Int,
    val lugarId: Int,
    val latitud: Double?,
    val longitud: Double?
)

// Punto del mapa sin depender de ninguna libreria
data class Coordenada(
    val latitud: Double,
    val longitud: Double
)
