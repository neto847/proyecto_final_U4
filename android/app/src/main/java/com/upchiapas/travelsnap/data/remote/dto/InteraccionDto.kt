package com.upchiapas.travelsnap.data.remote.dto

import com.upchiapas.travelsnap.domain.model.Comentario
import com.upchiapas.travelsnap.domain.model.ResumenCalificacion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ComentarioDto(val id: Int, val texto: String, val autor: String)

@Serializable
data class ComentarioRequestDto(val texto: String)

@Serializable
data class CalificacionDto(val promedio: Double, val total: Int, val mia: Int)

@Serializable
data class CalificacionRequestDto(val estrellas: Int)

fun ComentarioDto.toDomain() = Comentario(id, autor, texto)

fun CalificacionDto.toDomain() = ResumenCalificacion(promedio, total, mia)

@Serializable
data class PromedioLugarDto(
    @SerialName("lugar_id") val lugarId: Int,
    val promedio: Double,
    val total: Int
)
