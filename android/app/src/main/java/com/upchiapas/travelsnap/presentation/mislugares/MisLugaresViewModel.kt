package com.upchiapas.travelsnap.presentation.mislugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.EliminarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarUsuarioIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MisLugaresUiState(
    val lugares: List<Lugar> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MisLugaresViewModel @Inject constructor(
    observarLugares: ObservarLugaresUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase,
    private val eliminarLugar: EliminarLugarUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MisLugaresUiState())
    val uiState: StateFlow<MisLugaresUiState> = _uiState.asStateFlow()

    init {
        // solo los lugares que publico yo
        viewModelScope.launch {
            combine(observarLugares(), observarUsuarioId()) { lugares, usuarioId ->
                lugares.filter { it.guiaId == usuarioId }
            }.collect { propios ->
                _uiState.update { it.copy(lugares = propios) }
            }
        }
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val resultado = actualizarLugares()
            _uiState.update {
                it.copy(
                    cargando = false,
                    error = (resultado as? Resultado.Error)?.mensaje
                )
            }
        }
    }

    fun borrar(id: Int) {
        viewModelScope.launch {
            val resultado = eliminarLugar(id)
            if (resultado is Resultado.Error) {
                _uiState.update { it.copy(error = resultado.mensaje) }
            }
        }
    }
}
