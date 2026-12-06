package com.upchiapas.travelsnap.presentation.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.EliminarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerComentariosUseCase
import com.upchiapas.travelsnap.domain.usecase.PublicarComentarioUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarUsuarioIdUseCase
import com.upchiapas.travelsnap.presentation.UbicacionHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.net.URL
import javax.inject.Inject

data class ComentarioUi(
    val id: Int,
    val autor: String,
    val texto: String
)

data class DetalleUiState(
    val lugar: Lugar? = null,
    val esDueno: Boolean = false,
    val ubicacionActual: Pair<Double, Double>? = null,
    val puntosRuta: List<GeoPoint> = emptyList(),
    val distanciaTexto: String? = null,
    val duracionTexto: String? = null,
    val comentarios: List<ComentarioUi> = emptyList(),
    val nuevoComentario: String = "",
    val eliminando: Boolean = false,
    val eliminado: Boolean = false,
    val error: String? = null
)

private data class EstadoLocal(
    val ubicacionActual: Pair<Double, Double>? = null,
    val puntosRuta: List<GeoPoint> = emptyList(),
    val distanciaTexto: String? = null,
    val duracionTexto: String? = null,
    val comentarios: List<ComentarioUi> = emptyList(),
    val nuevoComentario: String = "",
    val eliminando: Boolean = false,
    val eliminado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DetalleLugarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observarLugar: ObservarLugarUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val eliminarLugar: EliminarLugarUseCase,
    private val ubicacionHelper: UbicacionHelper,
    private val obtenerComentarios: ObtenerComentariosUseCase,
    private val publicarComentarioApi: PublicarComentarioUseCase
) : ViewModel() {

    private val lugarId: Int = checkNotNull(savedStateHandle["id"])
    private val local = MutableStateFlow(EstadoLocal())

    val uiState: StateFlow<DetalleUiState> = combine(
        observarLugar(lugarId), observarUsuarioId(), local
    ) { lugar, miId, estado ->
        DetalleUiState(
            lugar = lugar,
            esDueno = lugar != null && lugar.guiaId == miId,
            ubicacionActual = estado.ubicacionActual,
            puntosRuta = estado.puntosRuta,
            distanciaTexto = estado.distanciaTexto,
            duracionTexto = estado.duracionTexto,
            comentarios = estado.comentarios,
            nuevoComentario = estado.nuevoComentario,
            eliminando = estado.eliminando,
            eliminado = estado.eliminado,
            error = estado.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetalleUiState()
    )

    init {
        viewModelScope.launch {
            val r = obtenerComentarios(lugarId)
            if (r is Resultado.Exito) {
                local.update { it.copy(comentarios = r.dato.map { c -> ComentarioUi(c.id, c.autor, c.texto) }) }
            }
        }
    }

    fun calcularRutaHacia(destinoLat: Double, destinoLon: Double) {
        viewModelScope.launch {
            val origen = ubicacionHelper.obtenerUbicacionActual() ?: return@launch
            local.update { it.copy(ubicacionActual = origen) }

            val rutaCalculada = obtenerRutaOsrm(
                origen.first, origen.second,
                destinoLat, destinoLon
            )
            local.update {
                it.copy(
                    puntosRuta = rutaCalculada.first,
                    distanciaTexto = rutaCalculada.second,
                    duracionTexto = rutaCalculada.third
                )
            }
        }
    }

    private suspend fun obtenerRutaOsrm(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Triple<List<GeoPoint>, String, String?> = withContext(Dispatchers.IO) {
        try {
            val url = "https://router.project-osrm.org/route/v1/driving/$lon1,$lat1;$lon2,$lat2?overview=full&geometries=geojson"
            val respuesta = URL(url).readText()
            val json = JSONObject(respuesta)
            val rutas = json.getJSONArray("routes")
            if (rutas.length() > 0) {
                val ruta = rutas.getJSONObject(0)
                val distanciaM = ruta.getDouble("distance").toFloat()
                val duracionSeg = ruta.getDouble("duration")
                val coords = ruta.getJSONObject("geometry").getJSONArray("coordinates")

                val puntos = mutableListOf<GeoPoint>()
                for (i in 0 until coords.length()) {
                    val par = coords.getJSONArray(i)
                    puntos.add(GeoPoint(par.getDouble(1), par.getDouble(0)))
                }
                val minutos = (duracionSeg / 60).toInt().coerceAtLeast(1)
                return@withContext Triple(
                    puntos,
                    ubicacionHelper.formatearDistancia(distanciaM),
                    "$minutos min"
                )
            }
        } catch (_: Exception) {
            // Respaldo linea directa si no hay conexion con OSRM
        }
        val distDirecta = ubicacionHelper.calcularDistanciaMetros(lat1, lon1, lat2, lon2)
        Triple(
            listOf(GeoPoint(lat1, lon1), GeoPoint(lat2, lon2)),
            ubicacionHelper.formatearDistancia(distDirecta),
            null
        )
    }

    fun cambiarComentario(texto: String) {
        local.update { it.copy(nuevoComentario = texto) }
    }

    fun publicarComentario() {
        val texto = local.value.nuevoComentario.trim()
        if (texto.isEmpty()) return
        viewModelScope.launch {
            val r = publicarComentarioApi(lugarId, texto)
            local.update {
                when (r) {
                    is Resultado.Exito -> it.copy(
                        comentarios = listOf(ComentarioUi(r.dato.id, r.dato.autor, r.dato.texto)) + it.comentarios,
                        nuevoComentario = "",
                        error = null
                    )
                    is Resultado.Error -> it.copy(error = r.mensaje)
                }
            }
        }
    }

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