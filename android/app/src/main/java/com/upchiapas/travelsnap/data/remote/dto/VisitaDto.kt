package com.upchiapas.travelsnap.data.remote.dto

import com.upchiapas.travelsnap.domain.model.Foto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CheckinRequestDto(val latitud: Double, val longitud: Double)

@Serializable
data class CheckinResponseDto(val mensaje: String, val distancia: Int)

@Serializable
data class FotoDto(
    val id: Int,
    @SerialName("lugar_id") val lugarId: Int,
    val latitud: Double? = null,
    val longitud: Double? = null,
    @SerialName("usuario_id") val usuarioId: Int? = null,
    val autor: String? = null,
    @SerialName("lugar_nombre") val lugarNombre: String? = null
)

@Serializable
data class DispositivoRequestDto(val token: String)

fun FotoDto.toDomain() = Foto(id, lugarId, latitud, longitud, usuarioId, autor, lugarNombre)
