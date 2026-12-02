package com.upchiapas.travelsnap.presentation.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.EliminarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarSesionUseCase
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

enum class FiltroExploracion {
    SUGERENCIA,
    CERCA_DE_TI,
    MIS_PUBLICACIONES,
    FAVORITOS
}

data class ComentarioLugar(
    val id: Int,
    val autor: String,
    val texto: String
)

data class LugarExploracionUi(
    val lugar: Lugar,
    val distanciaMetros: Float?,
    val distanciaTexto: String?,
    val esFavorito: Boolean,
    val esDueno: Boolean,
    val calificacion: Int
)

data class RutaActivaUi(
    val destino: Lugar,
    val puntos: List<GeoPoint>,
    val distanciaTexto: String,
    val duracionTexto: String?
)

data class ListaLugaresUiState(
    val lugares: List<LugarExploracionUi> = emptyList(),
    val filtro: FiltroExploracion = FiltroExploracion.SUGERENCIA,
    val busqueda: String = "",
    val buscadorAbierto: Boolean = false,
    val ubicacionActual: Pair<Double, Double>? = null,
    val centrarEnUsuarioTick: Int = 0,
    val lugarSeleccionado: LugarExploracionUi? = null,
    val comentariosSeleccionado: List<ComentarioLugar> = emptyList(),
    val rutaActiva: RutaActivaUi? = null,
    val totalPublicacionesUsuario: Int = 0,
    val totalFavoritos: Int = 0,
    val cargando: Boolean = true,
    val error: String? = null
)

private data class EstadoInternoMapa(
    val filtro: FiltroExploracion = FiltroExploracion.SUGERENCIA,
    val busqueda: String = "",
    val buscadorAbierto: Boolean = false,
    val ubicacionActual: Pair<Double, Double>? = null,
    val centrarEnUsuarioTick: Int = 0,
    val lugarSeleccionadoId: Int? = null,
    val favoritosIds: Set<Int> = emptySet(),
    val calificaciones: Map<Int, Int> = emptyMap(),
    val comentariosPorLugar: Map<Int, List<ComentarioLugar>> = emptyMap(),
    val rutaActiva: RutaActivaUi? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ListaLugaresViewModel @Inject constructor(
    observarLugares: ObservarLugaresUseCase,
    observarSesion: ObservarSesionUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase,
    private val eliminarLugar: EliminarLugarUseCase,
    private val ubicacionHelper: UbicacionHelper
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoInternoMapa())

    val uiState: StateFlow<ListaLugaresUiState> = combine(
        observarLugares(),
        estadoInterno,
        observarSesion(),
        observarUsuarioId()
    ) { lugares, interno, _, miId ->
        val miUbicacion = interno.ubicacionActual

        val enriquecidos = lugares.map { lugar ->
            val dist = miUbicacion?.let { (lat, lon) ->
                ubicacionHelper.calcularDistanciaMetros(lat, lon, lugar.latitud, lugar.longitud)
            }
            LugarExploracionUi(
                lugar = lugar,
                distanciaMetros = dist,
                distanciaTexto = dist?.let { ubicacionHelper.formatearDistancia(it) },
                esFavorito = lugar.id in interno.favoritosIds,
                esDueno = miId != null && lugar.guiaId == miId,
                calificacion = interno.calificaciones[lugar.id] ?: 5
            )
        }

        val filtradosPorModo = when (interno.filtro) {
            FiltroExploracion.SUGERENCIA -> enriquecidos
            FiltroExploracion.CERCA_DE_TI -> {
                val cercanos = enriquecidos.filter {
                    it.distanciaMetros != null && it.distanciaMetros <= 15_000f
                }
                cercanos.ifEmpty { enriquecidos }.sortedBy { it.distanciaMetros ?: Float.MAX_VALUE }
            }
            FiltroExploracion.MIS_PUBLICACIONES -> enriquecidos.filter { it.esDueno }
            FiltroExploracion.FAVORITOS -> enriquecidos.filter { it.esFavorito }
        }

        val visibles = if (interno.busqueda.isBlank()) {
            filtradosPorModo
        } else {
            filtradosPorModo.filter {
                it.lugar.nombre.contains(interno.busqueda, ignoreCase = true) ||
                        it.lugar.descripcion.contains(interno.busqueda, ignoreCase = true)
            }
        }

        val seleccionado = interno.lugarSeleccionadoId?.let { idSel ->
            enriquecidos.firstOrNull { it.lugar.id == idSel }
        }

        val comentariosSel = interno.lugarSeleccionadoId?.let { idSel ->
            interno.comentariosPorLugar[idSel].orEmpty()
        }.orEmpty()

        ListaLugaresUiState(
            lugares = visibles,
            filtro = interno.filtro,
            busqueda = interno.busqueda,
            buscadorAbierto = interno.buscadorAbierto,
            ubicacionActual = miUbicacion,
            centrarEnUsuarioTick = interno.centrarEnUsuarioTick,
            lugarSeleccionado = seleccionado,
            comentariosSeleccionado = comentariosSel,
            rutaActiva = interno.rutaActiva,
            totalPublicacionesUsuario = enriquecidos.count { it.esDueno },
            totalFavoritos = interno.favoritosIds.size,
            cargando = interno.cargando,
            error = interno.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ListaLugaresUiState()
    )

    init {
        refrescar()
        actualizarUbicacion(centrar = true)
    }

    fun cambiarFiltro(nuevoFiltro: FiltroExploracion) {
        estadoInterno.update { it.copy(filtro = nuevoFiltro) }
        if (nuevoFiltro == FiltroExploracion.CERCA_DE_TI) {
            actualizarUbicacion(centrar = true)
        }
    }

    fun alternarBuscador(abierto: Boolean? = null) {
        estadoInterno.update {
            val estadoNuevo = abierto ?: !it.buscadorAbierto
            it.copy(
                buscadorAbierto = estadoNuevo,
                busqueda = if (!estadoNuevo) "" else it.busqueda
            )
        }
    }

    fun cambiarBusqueda(texto: String) {
        estadoInterno.update { it.copy(busqueda = texto) }
    }

    fun seleccionarLugar(lugarId: Int?) {
        estadoInterno.update { it.copy(lugarSeleccionadoId = lugarId, buscadorAbierto = false) }
    }

    fun alternarFavorito(lugarId: Int) {
        estadoInterno.update { actual ->
            val nuevos = if (lugarId in actual.favoritosIds) {
                actual.favoritosIds - lugarId
            } else {
                actual.favoritosIds + lugarId
            }
            actual.copy(favoritosIds = nuevos)
        }
    }

    fun calificarLugar(lugarId: Int, estrellas: Int) {
        estadoInterno.update { actual ->
            actual.copy(calificaciones = actual.calificaciones + (lugarId to estrellas))
        }
    }

    fun agregarComentario(lugarId: Int, texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return
        estadoInterno.update { actual ->
            val listaActual = actual.comentariosPorLugar[lugarId].orEmpty()
            val nuevo = ComentarioLugar(
                id = listaActual.size + 1,
                autor = "Explorador",
                texto = limpio
            )
            actual.copy(
                comentariosPorLugar = actual.comentariosPorLugar + (lugarId to (listOf(nuevo) + listaActual))
            )
        }
    }

    fun trazarRutaHacia(destino: Lugar) {
        viewModelScope.launch {
            val origen = estadoInterno.value.ubicacionActual
                ?: ubicacionHelper.obtenerUbicacionActual()
                ?: Pair(16.7528, -93.1156) // Respaldo centro Tuxtla si el emulador no tiene GPS

            estadoInterno.update { it.copy(ubicacionActual = origen, lugarSeleccionadoId = null) }

            val (puntos, distTexto, duracionTexto) = obtenerRutaOsrm(
                origen.first, origen.second,
                destino.latitud, destino.longitud
            )

            estadoInterno.update {
                it.copy(
                    rutaActiva = RutaActivaUi(
                        destino = destino,
                        puntos = puntos,
                        distanciaTexto = distTexto,
                        duracionTexto = duracionTexto
                    )
                )
            }
        }
    }

    fun limpiarRuta() {
        estadoInterno.update { it.copy(rutaActiva = null) }
    }

    fun eliminarLugarSeleccionado(lugarId: Int) {
        viewModelScope.launch {
            val res = eliminarLugar(lugarId)
            if (res is Resultado.Exito) {
                estadoInterno.update { it.copy(lugarSeleccionadoId = null) }
            }
        }
    }

    fun actualizarUbicacion(centrar: Boolean = false) {
        if (centrar && estadoInterno.value.ubicacionActual != null) {
            estadoInterno.update { it.copy(centrarEnUsuarioTick = it.centrarEnUsuarioTick + 1) }
        }
        viewModelScope.launch {
            val coords = ubicacionHelper.obtenerUbicacionActual()
            estadoInterno.update {
                it.copy(
                    ubicacionActual = coords ?: it.ubicacionActual,
                    centrarEnUsuarioTick = if (centrar && it.ubicacionActual == null && coords != null) {
                        it.centrarEnUsuarioTick + 1
                    } else {
                        it.centrarEnUsuarioTick
                    }
                )
            }
        }
    }

    fun refrescar() {
        viewModelScope.launch {
            estadoInterno.update { it.copy(cargando = true, error = null) }
            val resultado = actualizarLugares()
            estadoInterno.update {
                it.copy(cargando = false, error = (resultado as? Resultado.Error)?.mensaje)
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
            // Respaldo linea directa si falla la red
        }
        val distDirecta = ubicacionHelper.calcularDistanciaMetros(lat1, lon1, lat2, lon2)
        Triple(
            listOf(GeoPoint(lat1, lon1), GeoPoint(lat2, lon2)),
            ubicacionHelper.formatearDistancia(distDirecta),
            null
        )
    }
}