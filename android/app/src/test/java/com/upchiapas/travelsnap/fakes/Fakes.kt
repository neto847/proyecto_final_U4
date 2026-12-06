package com.upchiapas.travelsnap.fakes

import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.model.Usuario
import com.upchiapas.travelsnap.domain.repository.AuthRepository
import com.upchiapas.travelsnap.domain.repository.LugarRepository
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// Repositorios falsos para probar sin API ni base de datos

class AuthFalso : AuthRepository {
    var respuestaLogin: Resultado<Usuario> =
        Resultado.Exito(Usuario(1, "Ana", "ana@correo.com", Rol.EXPLORADOR))
    var ultimoCorreo: String? = null
    var llamadasLogin = 0
    var sesionCerrada = false

    override suspend fun login(correo: String, password: String): Resultado<Usuario> {
        llamadasLogin++
        ultimoCorreo = correo
        return respuestaLogin
    }

    override suspend fun registrar(
        nombre: String, correo: String, password: String, rol: Rol
    ): Resultado<Usuario> = Resultado.Exito(Usuario(2, nombre, correo, rol))

    override suspend fun cerrarSesion() {
        sesionCerrada = true
    }
}

class LugarFalso(lugares: List<Lugar> = emptyList()) : LugarRepository {
    val guardados = MutableStateFlow(lugares)
    var respuestaActualizar: Resultado<Unit> = Resultado.Exito(Unit)

    override fun observarLugares(): Flow<List<Lugar>> = guardados
    override fun observarLugar(id: Int): Flow<Lugar?> =
        guardados.map { lista -> lista.firstOrNull { it.id == id } }

    override suspend fun actualizar() = respuestaActualizar

    override suspend fun crear(
        nombre: String, descripcion: String, latitud: Double, longitud: Double
    ): Resultado<Lugar> {
        val nuevo = Lugar(guardados.value.size + 1, nombre, descripcion, latitud, longitud, 1)
        guardados.value = guardados.value + nuevo
        return Resultado.Exito(nuevo)
    }

    override suspend fun editar(
        id: Int, nombre: String, descripcion: String, latitud: Double, longitud: Double
    ): Resultado<Lugar> = Resultado.Error("no se usa en las pruebas")

    override suspend fun eliminar(id: Int): Resultado<Unit> {
        guardados.value = guardados.value.filter { it.id != id }
        return Resultado.Exito(Unit)
    }
}

class SesionFalsa(usuarioId: Int? = null) : SesionRepository {
    private val id = MutableStateFlow(usuarioId)
    override val token: Flow<String?> = MutableStateFlow(null)
    override val rol: Flow<Rol?> = MutableStateFlow(null)
    override val usuarioId: Flow<Int?> = id

    override suspend fun guardar(token: String, rol: Rol, usuarioId: Int) {
        id.value = usuarioId
    }

    override suspend fun limpiar() {
        id.value = null
    }
}
