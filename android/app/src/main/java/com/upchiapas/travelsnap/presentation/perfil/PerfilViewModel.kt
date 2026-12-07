package com.upchiapas.travelsnap.presentation.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Foto
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ActualizarNombrePerfilUseCase
import com.upchiapas.travelsnap.domain.usecase.BorrarFotoUseCase
import com.upchiapas.travelsnap.domain.usecase.CerrarSesionUseCase
import com.upchiapas.travelsnap.domain.usecase.EliminarCuentaUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerLugaresFavoritosUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerPerfilUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerTodasMisFotosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PerfilUiState(
    val nombre: String = "Usuario",
    val correo: String = "",
    val rol: Rol? = null,
    val publicaciones: List<Foto> = emptyList(),
    val favoritos: List<Lugar> = emptyList(),
    val cargando: Boolean = true,
    val procesandoCuenta: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val obtenerPerfil: ObtenerPerfilUseCase,
    private val actualizarNombrePerfil: ActualizarNombrePerfilUseCase,
    private val obtenerMisFotos: ObtenerTodasMisFotosUseCase,
    private val obtenerFavoritos: ObtenerLugaresFavoritosUseCase,
    private val borrarFoto: BorrarFotoUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val eliminarCuentaUseCase: EliminarCuentaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        cargarTodo()
    }

    fun cargarTodo() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            val perfilRes = obtenerPerfil()
            val fotosRes = obtenerMisFotos()
            val favsRes = obtenerFavoritos()

            _uiState.update { actual ->
                val usuario = (perfilRes as? Resultado.Exito)?.dato
                val errorRed = (perfilRes as? Resultado.Error)?.mensaje
                    ?: (fotosRes as? Resultado.Error)?.mensaje
                    ?: (favsRes as? Resultado.Error)?.mensaje

                actual.copy(
                    nombre = usuario?.nombre ?: actual.nombre,
                    correo = usuario?.correo ?: actual.correo,
                    rol = usuario?.rol ?: actual.rol,
                    publicaciones = (fotosRes as? Resultado.Exito)?.dato ?: actual.publicaciones,
                    favoritos = (favsRes as? Resultado.Exito)?.dato ?: actual.favoritos,
                    cargando = false,
                    error = errorRed
                )
            }
        }
    }

    fun cambiarNombre(nuevoNombre: String) {
        val limpio = nuevoNombre.trim()
        if (limpio.length < 2) {
            _uiState.update { it.copy(error = "El nombre debe tener al menos 2 caracteres") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(procesandoCuenta = true, error = null, mensaje = null) }
            when (val r = actualizarNombrePerfil(limpio)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(
                        procesandoCuenta = false,
                        nombre = r.dato.nombre,
                        mensaje = "Nombre actualizado"
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(procesandoCuenta = false, error = r.mensaje)
                }
            }
        }
    }

    fun eliminarPublicacion(fotoId: Int) {
        viewModelScope.launch {
            when (val r = borrarFoto(fotoId)) {
                is Resultado.Exito -> {
                    actualizarLugares()
                    _uiState.update {
                        it.copy(publicaciones = it.publicaciones.filter { f -> f.id != fotoId })
                    }
                }
                is Resultado.Error -> _uiState.update { it.copy(error = r.mensaje) }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            _uiState.update { it.copy(procesandoCuenta = true) }
            cerrarSesionUseCase()
            _uiState.update { it.copy(procesandoCuenta = false) }
        }
    }

    fun eliminarCuenta(onEliminada: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(procesandoCuenta = true, error = null) }
            when (val r = eliminarCuentaUseCase()) {
                is Resultado.Exito -> {
                    _uiState.update { it.copy(procesandoCuenta = false) }
                    onEliminada()
                }
                is Resultado.Error -> {
                    _uiState.update { it.copy(procesandoCuenta = false, error = r.mensaje) }
                }
            }
        }
    }
}
