package com.upchiapas.travelsnap.presentation.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.EliminarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugarUseCase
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

data class DetalleUiState(
    val lugar: Lugar? = null,
    val esDueno: Boolean = false,
    val eliminando: Boolean = false,
    val eliminado: Boolean = false,
    val error: String? = null
)

private data class EstadoLocal(
    val eliminando: Boolean = false,
    val eliminado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DetalleLugarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observarLugar: ObservarLugarUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val eliminarLugar: EliminarLugarUseCase
) : ViewModel() {

    // el id llega como argumento de la navegacion
    private val lugarId: Int = checkNotNull(savedStateHandle["id"])

    private val local = MutableStateFlow(EstadoLocal())

    val uiState: StateFlow<DetalleUiState> = combine(
        observarLugar(lugarId), observarUsuarioId(), local
    ) { lugar, miId, estado ->
        DetalleUiState(
            lugar = lugar,
            esDueno = lugar != null && lugar.guiaId == miId,
            eliminando = estado.eliminando,
            eliminado = estado.eliminado,
            error = estado.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetalleUiState()
    )

    fun eliminar() {
        viewModelScope.launch {
            local.update { it.copy(eliminando = true, error = null) }
            val resultado = eliminarLugar(lugarId)
            local.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(eliminando = false, eliminado = true)
                    is Resultado.Error -> it.copy(eliminando = false, error = resultado.mensaje)
                }
            }
        }
    }
}
