package com.upchiapas.travelsnap.domain.model

data class Comentario(
    val id: Int,
    val autor: String,
    val texto: String
)

// promedio y total de calificaciones de un lugar, y la que puso el usuario (0 si no ha calificado)
data class ResumenCalificacion(
    val promedio: Double,
    val total: Int,
    val mia: Int
)
