package com.upchiapas.travelsnap.presentation.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarSesionUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarUsuarioIdUseCase
import com.upchiapas.travelsnap.presentation.UbicacionHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LugarConDistancia(
    val lugar: Lugar,
    val distanciaMetros: Float?,
    val distanciaTexto: String?
)

data class ListaLugaresUiState(
    val lugares: List<LugarConDistancia> = emptyList(),
    val busqueda: String = "",
    val soloCercanos: Boolean = false,
    val vistaMapa: Boolean = true,
    val ubicacionActual: Pair<Double, Double>? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val sesionIniciada: Boolean = false
)

private data class EstadoLocal(
    val busqueda: String = "",
    val soloCercanos: Boolean = false,
    val vistaMapa: Boolean = true,
    val ubicacionActual: Pair<Double, Double>? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ListaLugaresViewModel @Inject constructor(
    observarLugares: ObservarLugaresUseCase,
    observarSesion: ObservarSesionUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase,
    private val ubicacionHelper: UbicacionHelper
) : ViewModel() {

    private val local = MutableStateFlow(EstadoLocal())

    val uiState: StateFlow<ListaLugaresUiState> = combine(
        observarLugares(), local, observarSesion(), observarUsuarioId()
    ) { lugares, estado, rol, _ ->
        val sesionIniciada = rol != null
        val miUbicacion = estado.ubicacionActual

        val procesados = lugares
            .filter { it.nombre.contains(estado.busqueda, ignoreCase = true) }
            .map { lugar ->
                val dist = miUbicacion?.let { (lat, lon) ->
                    ubicacionHelper.calcularDistanciaMetros(lat, lon, lugar.latitud, lugar.longitud)
                }
                LugarConDistancia(
                    lugar = lugar,
                    distanciaMetros = dist,
                    distanciaTexto = dist?.let { ubicacionHelper.formatearDistancia(it) }
                )
            }
            .filter { item ->
                // Si activa "Cerca de mi", filtra a un radio de 10 km
                !estado.soloCercanos || (item.distanciaMetros != null && item.distanciaMetros <= 10_000f)
            }
            .sortedBy { it.distanciaMetros ?: Float.MAX_VALUE }

        ListaLugaresUiState(
            lugares = procesados,
            busqueda = estado.busqueda,
            soloCercanos = estado.soloCercanos,
            vistaMapa = estado.vistaMapa,
            ubicacionActual = miUbicacion,
            cargando = estado.cargando,
            error = estado.error,
            sesionIniciada = sesionIniciada
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ListaLugaresUiState()
    )

    init {
        refrescar()
        actualizarUbicacion()
    }

    fun cambiarBusqueda(texto: String) {
        local.update { it.copy(busqueda = texto) }
    }

    fun alternarVistaMapa(mostrarMapa: Boolean) {
        local.update { it.copy(vistaMapa = mostrarMapa) }
    }

    fun alternarSoloCercanos() {
        local.update { it.copy(soloCercanos = !it.soloCercanos) }
    }

    fun actualizarUbicacion() {
        viewModelScope.launch {
            val coords = ubicacionHelper.obtenerUbicacionActual()
            if (coords != null) {
                local.update { it.copy(ubicacionActual = coords) }
            }
        }
    }

    fun refrescar() {
        viewModelScope.launch {
            local.update { it.copy(cargando = true, error = null) }
            val resultado = actualizarLugares()
            local.update {
                it.copy(cargando = false, error = (resultado as? Resultado.Error)?.mensaje)
            }
        }
    }
}