package com.upchiapas.travelsnap.presentation.visita

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Coordenada
import com.upchiapas.travelsnap.domain.model.Foto
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.BorrarFotoUseCase
import com.upchiapas.travelsnap.domain.usecase.CalcularDistanciaUseCase
import com.upchiapas.travelsnap.domain.usecase.CalcularRumboUseCase
import com.upchiapas.travelsnap.domain.usecase.HacerCheckinUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarRumboUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerImagenFotoUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerMisFotosUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerUbicacionUseCase
import com.upchiapas.travelsnap.domain.usecase.SubirFotoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VisitaUiState(
    val lugar: Lugar? = null,
    val ubicacion: Coordenada? = null,
    val distanciaMetros: Int? = null,
    // grados que debe girar la flecha de la brujula (null si no hay sensor o ubicacion)
    val giroFlecha: Float? = null,
    val buscandoUbicacion: Boolean = false,
    val checkinHecho: Boolean = false,
    val fotos: List<Foto> = emptyList(),
    val trabajando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

// Lo que cambia por acciones del usuario; lo demas viene de los flujos
private data class EstadoLocal(
    val ubicacion: Coordenada? = null,
    val buscandoUbicacion: Boolean = false,
    val checkinHecho: Boolean = false,
    val fotos: List<Foto> = emptyList(),
    val trabajando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

@HiltViewModel
class VisitaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observarLugar: ObservarLugarUseCase,
    observarRumbo: ObservarRumboUseCase,
    private val obtenerUbicacion: ObtenerUbicacionUseCase,
    private val calcularDistancia: CalcularDistanciaUseCase,
    private val calcularRumbo: CalcularRumboUseCase,
    private val hacerCheckin: HacerCheckinUseCase,
    private val obtenerFotos: ObtenerMisFotosUseCase,
    private val subirFoto: SubirFotoUseCase,
    private val borrarFoto: BorrarFotoUseCase,
    private val obtenerImagen: ObtenerImagenFotoUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase
) : ViewModel() {

    private val lugarId: Int = checkNotNull(savedStateHandle["id"])
    private val local = MutableStateFlow(EstadoLocal())

    // la brujula es un flujo continuo: solo trabaja mientras la pantalla se ve
    private val rumbo = observarRumbo().map<Float, Float?> { it }.onStart { emit(null) }

    val uiState: StateFlow<VisitaUiState> = combine(
        observarLugar(lugarId), rumbo, local
    ) { lugar, rumboTelefono, estado ->
        var distancia: Int? = null
        var giro: Float? = null
        if (lugar != null && estado.ubicacion != null) {
            val destino = Coordenada(lugar.latitud, lugar.longitud)
            distancia = calcularDistancia(estado.ubicacion, destino).toInt()
            if (rumboTelefono != null) {
                giro = (calcularRumbo(estado.ubicacion, destino) - rumboTelefono + 360f) % 360f
            }
        }
        VisitaUiState(
            lugar = lugar,
            ubicacion = estado.ubicacion,
            distanciaMetros = distancia,
            giroFlecha = giro,
            buscandoUbicacion = estado.buscandoUbicacion,
            checkinHecho = estado.checkinHecho,
            fotos = estado.fotos,
            trabajando = estado.trabajando,
            mensaje = estado.mensaje,
            error = estado.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VisitaUiState()
    )

    init {
        cargarFotos()
    }

    // GPS de respuesta unica: se llama cuando el permiso ya esta concedido
    fun buscarUbicacion() {
        viewModelScope.launch {
            local.update { it.copy(buscandoUbicacion = true, error = null) }
            val ubicacion = obtenerUbicacion()
            local.update {
                if (ubicacion == null) {
                    it.copy(buscandoUbicacion = false, error = "No se pudo obtener tu ubicación. ¿Está activo el GPS?")
                } else {
                    it.copy(buscandoUbicacion = false, ubicacion = ubicacion)
                }
            }
        }
    }

    fun registrarVisita() {
        val ubicacion = local.value.ubicacion ?: return
        viewModelScope.launch {
            local.update { it.copy(trabajando = true, error = null, mensaje = null) }
            val r = hacerCheckin(lugarId, ubicacion)
            local.update {
                when (r) {
                    is Resultado.Exito -> it.copy(
                        trabajando = false, checkinHecho = true,
                        mensaje = "Visita registrada (a ${r.dato} m del lugar)"
                    )
                    is Resultado.Error -> it.copy(trabajando = false, error = r.mensaje)
                }
            }
        }
    }

    fun guardarFoto(jpeg: ByteArray) {
        viewModelScope.launch {
            local.update { it.copy(trabajando = true, error = null, mensaje = null) }
            val r = subirFoto(lugarId, jpeg, local.value.ubicacion)
            if (r is Resultado.Exito) {
                com.upchiapas.travelsnap.ui.components.FotoMemoriaCache.guardarBytes(r.dato.id, jpeg)
                actualizarLugares()
            }
            local.update {
                when (r) {
                    is Resultado.Exito -> it.copy(
                        trabajando = false, mensaje = "Fotografía publicada en el lugar",
                        fotos = listOf(r.dato) + it.fotos
                    )
                    is Resultado.Error -> it.copy(trabajando = false, error = r.mensaje)
                }
            }
        }
    }

    fun eliminarFoto(id: Int) {
        viewModelScope.launch {
            val r = borrarFoto(id)
            if (r is Resultado.Exito) {
                actualizarLugares()
            }
            local.update {
                when (r) {
                    is Resultado.Exito -> it.copy(fotos = it.fotos.filter { f -> f.id != id })
                    is Resultado.Error -> it.copy(error = r.mensaje)
                }
            }
        }
    }

    fun errorDeCamara(texto: String) {
        local.update { it.copy(error = texto) }
    }

    suspend fun imagenDe(id: Int): ByteArray? =
        (obtenerImagen(id) as? Resultado.Exito)?.dato

    private fun cargarFotos() {
        viewModelScope.launch {
            val r = obtenerFotos(lugarId)
            if (r is Resultado.Exito) {
                local.update { it.copy(fotos = r.dato, checkinHecho = it.checkinHecho || r.dato.isNotEmpty()) }
            }
        }
    }
}
