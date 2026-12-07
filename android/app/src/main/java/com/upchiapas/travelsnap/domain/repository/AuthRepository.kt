package com.upchiapas.travelsnap.domain.repository

import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.model.Usuario

interface AuthRepository {
    suspend fun login(correo: String, password: String): Resultado<Usuario>
    suspend fun registrar(nombre: String, correo: String, password: String, rol: Rol): Resultado<Usuario>
    suspend fun cerrarSesion()
    suspend fun obtenerPerfil(): Resultado<Usuario> = Resultado.Error("No disponible")
    suspend fun actualizarNombre(nombre: String): Resultado<Usuario> = Resultado.Error("No disponible")
    suspend fun eliminarCuenta(): Resultado<Unit> = Resultado.Error("No disponible")
}
