package com.upchiapas.travelsnap.presentation.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarSesionUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarUsuarioIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListaLugaresUiState(
    val lugares: List<Lugar> = emptyList(),
    val busqueda: String = "",
    val cargando: Boolean = true,
    val error: String? = null,
    val esGuia: Boolean = false
)

// datos que cambian por las acciones de la pantalla
private data class EstadoLocal(
    val busqueda: String = "",
    val cargando: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ListaLugaresViewModel @Inject constructor(
    observarLugares: ObservarLugaresUseCase,
    observarSesion: ObservarSesionUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase
) : ViewModel() {

    private val local = MutableStateFlow(EstadoLocal())

    // Une lo guardado en Room, la busqueda y el rol.
    // El guia solo ve sus lugares; el viajero ve todos.
    val uiState: StateFlow<ListaLugaresUiState> = combine(
        observarLugares(), local, observarSesion(), observarUsuarioId()
    ) { lugares, estado, rol, miId ->
        val esGuia = rol == Rol.GUIA
        val visibles = lugares.filter { lugar ->
            (!esGuia || lugar.guiaId == miId) &&
                lugar.nombre.contains(estado.busqueda, ignoreCase = true)
        }
        ListaLugaresUiState(visibles, estado.busqueda, estado.cargando, estado.error, esGuia)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ListaLugaresUiState()
    )

    init {
        refrescar()
    }

    fun cambiarBusqueda(texto: String) {
        local.update { it.copy(busqueda = texto) }
    }

    // pide los lugares a la API; si falla se queda lo que hay guardado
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
