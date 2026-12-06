package com.upchiapas.travelsnap.data.remote.dto

import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.model.Usuario

// Convierte los DTOs de la API a los modelos del dominio
fun UsuarioDto.toDomain(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    rol = Rol.desdeTexto(rol) ?: Rol.EXPLORADOR
)
