package com.upchiapas.travelsnap.domain.model

data class Lugar(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val guiaId: Int,
    val portadaFotoId: Int? = null
)
