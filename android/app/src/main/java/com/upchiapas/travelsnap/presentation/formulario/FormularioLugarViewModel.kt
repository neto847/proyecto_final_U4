package com.upchiapas.travelsnap.presentation.formulario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.CrearLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.EditarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerUbicacionUseCase
import com.upchiapas.travelsnap.presentation.validarNoVacio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FormularioUiState(
    val esEdicion: Boolean = false,
    val nombre: String = "",
    val descripcion: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val errorNombre: String? = null,
    val errorDescripcion: String? = null,
    val errorLatitud: String? = null,
    val errorLongitud: String? = null,
    val errorServidor: String? = null,
    val buscandoUbicacion: Boolean = false,
    val cargando: Boolean = false,
    val guardado: Boolean = false
)

// Sirve para crear (id = 0) y para editar (id > 0)
@HiltViewModel
class FormularioLugarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observarLugar: ObservarLugarUseCase,
    private val crearLugar: CrearLugarUseCase,
    private val editarLugar: EditarLugarUseCase,
    private val obtenerUbicacion: ObtenerUbicacionUseCase
) : ViewModel() {

    private val lugarId: Int = savedStateHandle["id"] ?: 0

    private val _uiState = MutableStateFlow(FormularioUiState(esEdicion = lugarId > 0))
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    init {
        // si es edicion se llenan los campos con el lugar guardado
        if (lugarId > 0) {
            viewModelScope.launch {
                observarLugar(lugarId).first()?.let { lugar ->
                    _uiState.update {
                        it.copy(
                            nombre = lugar.nombre,
                            descripcion = lugar.descripcion,
                            latitud = lugar.latitud.toString(),
                            longitud = lugar.longitud.toString()
                        )
                    }
                }
            }
        }
    }

    fun cambiarNombre(v: String) = _uiState.update { it.copy(nombre = v, errorNombre = null) }
    fun cambiarDescripcion(v: String) = _uiState.update { it.copy(descripcion = v, errorDescripcion = null) }
    fun cambiarLatitud(v: String) {
        // si pegan "16.75, -93.11" (como lo copia Google Maps) se llenan las dos
        val partes = v.split(",").map { it.trim() }
        val lat = partes.getOrNull(0)?.toDoubleOrNull()
        val lon = partes.getOrNull(1)?.toDoubleOrNull()
        if (partes.size == 2 && lat != null && lon != null) {
            _uiState.update {
                it.copy(latitud = lat.toString(), longitud = lon.toString(), errorLatitud = null, errorLongitud = null)
            }
        } else {
            _uiState.update { it.copy(latitud = v, errorLatitud = null) }
        }
    }
    fun cambiarLongitud(v: String) = _uiState.update { it.copy(longitud = v, errorLongitud = null) }

    // coordenadas elegidas en el mapa
    fun fijarUbicacion(lat: Double, lon: Double) {
        _uiState.update {
            it.copy(
                latitud = "%.6f".format(java.util.Locale.US, lat),
                longitud = "%.6f".format(java.util.Locale.US, lon),
                errorLatitud = null,
                errorLongitud = null
            )
        }
    }

    // llena latitud y longitud con el GPS (se llama cuando ya hay permiso)
    fun usarMiUbicacion() {
        viewModelScope.launch {
            _uiState.update { it.copy(buscandoUbicacion = true, errorServidor = null) }
            val ubicacion = obtenerUbicacion()
            _uiState.update {
                if (ubicacion == null) {
                    it.copy(buscandoUbicacion = false, errorServidor = "No se pudo obtener tu ubicación. ¿Está activo el GPS?")
                } else {
                    it.copy(
                        buscandoUbicacion = false,
                        latitud = ubicacion.latitud.toString(),
                        longitud = ubicacion.longitud.toString(),
                        errorLatitud = null,
                        errorLongitud = null
                    )
                }
            }
        }
    }

    // acepta coma o punto como separador decimal
    private fun comoNumero(texto: String): Double? = texto.trim().replace(',', '.').toDoubleOrNull()

    fun guardar() {
        val e = _uiState.value
        val errorNombre = validarNoVacio(e.nombre, "el nombre")
        val errorDescripcion = validarNoVacio(e.descripcion, "la descripción")
        val lat = comoNumero(e.latitud)
        val lon = comoNumero(e.longitud)
        val errorLatitud = if (lat == null || lat < -90 || lat > 90) "Latitud entre -90 y 90" else null
        val errorLongitud = if (lon == null || lon < -180 || lon > 180) "Longitud entre -180 y 180" else null

        if (errorNombre != null || errorDescripcion != null || errorLatitud != null || errorLongitud != null) {
            _uiState.update {
                it.copy(
                    errorNombre = errorNombre,
                    errorDescripcion = errorDescripcion,
                    errorLatitud = errorLatitud,
                    errorLongitud = errorLongitud
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorServidor = null) }
            val nombre = e.nombre.trim()
            val descripcion = e.descripcion.trim()
            val resultado = if (lugarId > 0) {
                editarLugar(lugarId, nombre, descripcion, lat!!, lon!!)
            } else {
                crearLugar(nombre, descripcion, lat!!, lon!!)
            }
            _uiState.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(cargando = false, guardado = true)
                    is Resultado.Error -> it.copy(cargando = false, errorServidor = resultado.mensaje)
                }
            }
        }
    }
}
