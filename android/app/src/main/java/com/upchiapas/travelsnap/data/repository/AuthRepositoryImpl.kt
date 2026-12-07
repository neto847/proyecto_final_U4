package com.upchiapas.travelsnap.data.repository

import com.upchiapas.travelsnap.data.local.LugarDao
import com.upchiapas.travelsnap.data.remote.ApiService
import com.upchiapas.travelsnap.data.remote.dto.ActualizarPerfilRequestDto
import com.upchiapas.travelsnap.data.remote.dto.LoginRequestDto
import com.upchiapas.travelsnap.data.remote.dto.RegistroRequestDto
import com.upchiapas.travelsnap.data.remote.dto.toDomain
import com.upchiapas.travelsnap.data.remote.llamarApi
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.model.Usuario
import com.upchiapas.travelsnap.domain.repository.AuthRepository
import com.upchiapas.travelsnap.domain.repository.DispositivoRepository
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val sesion: SesionRepository,
    private val lugarDao: LugarDao,
    private val dispositivo: DispositivoRepository
) : AuthRepository {

    override suspend fun login(correo: String, password: String): Resultado<Usuario> {
        val r = llamarApi { api.login(LoginRequestDto(correo, password)) }
        return when (r) {
            is Resultado.Exito -> {
                val usuario = r.dato.usuario.toDomain()
                // guardamos token, rol e id, asi la sesion sigue al reabrir la app
                sesion.guardar(r.dato.token, usuario.rol, usuario.id)
                // para recibir las notificaciones push de este usuario
                dispositivo.registrar()
                Resultado.Exito(usuario)
            }
            is Resultado.Error -> r
        }
    }

    override suspend fun registrar(
        nombre: String, correo: String, password: String, rol: Rol
    ): Resultado<Usuario> {
        val r = llamarApi { api.registrar(RegistroRequestDto(nombre, correo, password, rol.texto)) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun cerrarSesion() {
        // primero se quita el dispositivo, todavia hay token para hablar con la API
        dispositivo.quitar()
        sesion.limpiar()
    }

    override suspend fun obtenerPerfil(): Resultado<Usuario> {
        val r = llamarApi { api.miPerfil() }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun actualizarNombre(nombre: String): Resultado<Usuario> {
        val r = llamarApi { api.actualizarPerfil(ActualizarPerfilRequestDto(nombre)) }
        return when (r) {
            is Resultado.Exito -> Resultado.Exito(r.dato.toDomain())
            is Resultado.Error -> r
        }
    }

    override suspend fun eliminarCuenta(): Resultado<Unit> {
        dispositivo.quitar()
        val r = llamarApi { api.eliminarCuenta() }
        if (r is Resultado.Exito) {
            sesion.limpiar()
            lugarDao.borrarTodos()
        }
        return r
    }
}
