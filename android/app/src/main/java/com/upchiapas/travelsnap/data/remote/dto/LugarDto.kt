package com.upchiapas.travelsnap.data.remote.dto

import com.upchiapas.travelsnap.data.local.LugarEntity
import com.upchiapas.travelsnap.domain.model.Lugar
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LugarDto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    @SerialName("guia_id") val guiaId: Int,
    @SerialName("portada_foto_id") val portadaFotoId: Int? = null
)

@Serializable
data class LugarRequestDto(
    val nombre: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double
)

// DTO -> Entity (para guardar en Room) y Entity -> dominio (para la UI)
fun LugarDto.toEntity() = LugarEntity(id, nombre, descripcion, latitud, longitud, guiaId, portadaFotoId)

fun LugarEntity.toDomain() = Lugar(id, nombre, descripcion, latitud, longitud, guiaId, portadaFotoId)

fun LugarDto.toDomain() = Lugar(id, nombre, descripcion, latitud, longitud, guiaId, portadaFotoId)
