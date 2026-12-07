package com.upchiapas.travelsnap.data.remote.dto

import kotlinx.serialization.Serializable

// DTOs: forma de los JSON de la API. No salen de la capa data.

@Serializable
data class LoginRequestDto(
    val correo: String,
    val password: String
)

@Serializable
data class RegistroRequestDto(
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String
)

@Serializable
data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String
)

@Serializable
data class LoginResponseDto(
    val token: String,
    val usuario: UsuarioDto
)

@Serializable
data class ContactoRequestDto(
    val nombre: String,
    val correo: String,
    val mensaje: String
)

@Serializable
data class MensajeDto(
    val mensaje: String
)

@Serializable
data class ErrorDto(
    val error: String
)

@Serializable
data class ActualizarPerfilRequestDto(
    val nombre: String
)
