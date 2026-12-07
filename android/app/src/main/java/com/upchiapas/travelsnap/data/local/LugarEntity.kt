package com.upchiapas.travelsnap.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla de Room donde se guardan los lugares en el telefono
@Entity(tableName = "lugares")
data class LugarEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val guiaId: Int,
    val portadaFotoId: Int? = null
)
