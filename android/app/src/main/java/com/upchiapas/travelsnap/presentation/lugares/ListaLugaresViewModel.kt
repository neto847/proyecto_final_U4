package com.upchiapas.travelsnap.presentation.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.travelsnap.domain.model.Coordenada
import com.upchiapas.travelsnap.domain.model.Foto
import com.upchiapas.travelsnap.domain.model.Lugar
import com.upchiapas.travelsnap.domain.model.Resultado
import com.upchiapas.travelsnap.domain.usecase.ActualizarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.CalcularRumboUseCase
import com.upchiapas.travelsnap.domain.usecase.CalificarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.CambiarFavoritoUseCase
import com.upchiapas.travelsnap.domain.usecase.EliminarLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarLugaresUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarRumboUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarSesionUseCase
import com.upchiapas.travelsnap.domain.usecase.ObservarUsuarioIdUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerCalificacionUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerComentariosUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerFavoritosUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerFotosLugarUseCase
import com.upchiapas.travelsnap.domain.usecase.ObtenerPromediosUseCase
import com.upchiapas.travelsnap.domain.usecase.PublicarComentarioUseCase
import com.upchiapas.travelsnap.presentation.UbicacionHelper
import com.upchiapas.travelsnap.ui.components.FotoMemoriaCache
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.net.URL
import javax.inject.Inject
import kotlin.math.roundToInt

enum class FiltroExploracion {
    SUGERENCIA,
    CERCA_DE_TI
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
    val calificacion: Int,
    val portadaFotoId: Int?
)

data class RutaActivaUi(
    val destino: Lugar,
    val puntos: List<GeoPoint>,
    val distanciaTexto: String,
    val duracionTexto: String?,
    val esLineaDirecta: Boolean = false
)

data class ListaLugaresUiState(
    val lugares: List<LugarExploracionUi> = emptyList(),
    val filtro: FiltroExploracion = FiltroExploracion.SUGERENCIA,
    val busqueda: String = "",
    val buscadorAbierto: Boolean = false,
    val ubicacionActual: Pair<Double, Double>? = null,
    val centrarEnUsuarioTick: Int = 0,
    val centrarEnPunto: Pair<Double, Double>? = null,
    val centrarEnPuntoTick: Int = 0,
    val fotosMapaTick: Int = 0,
    val lugarSeleccionado: LugarExploracionUi? = null,
    val comentariosSeleccionado: List<ComentarioLugar> = emptyList(),
    val fotosSeleccionado: List<Foto> = emptyList(),
    val rutaActiva: RutaActivaUi? = null,
    val giroBrujulaRuta: Float? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

private data class EstadoInternoMapa(
    val filtro: FiltroExploracion = FiltroExploracion.SUGERENCIA,
    val busqueda: String = "",
    val buscadorAbierto: Boolean = false,
    val ubicacionActual: Pair<Double, Double>? = null,
    val centrarEnUsuarioTick: Int = 0,
    val centrarEnPunto: Pair<Double, Double>? = null,
    val centrarEnPuntoTick: Int = 0,
    val fotosMapaTick: Int = 0,
    val lugarSeleccionadoId: Int? = null,
    val favoritosIds: Set<Int> = emptySet(),
    val calificaciones: Map<Int, Int> = emptyMap(),
    val portadasExtra: Map<Int, Int> = emptyMap(),
    val comentariosPorLugar: Map<Int, List<ComentarioLugar>> = emptyMap(),
    val fotosPorLugar: Map<Int, List<Foto>> = emptyMap(),
    val rutaActiva: RutaActivaUi? = null,
    val rumboDispositivo: Float? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ListaLugaresViewModel @Inject constructor(
    observarLugares: ObservarLugaresUseCase,
    private val observarSesion: ObservarSesionUseCase,
    observarUsuarioId: ObservarUsuarioIdUseCase,
    private val actualizarLugares: ActualizarLugaresUseCase,
    private val eliminarLugar: EliminarLugarUseCase,
    private val ubicacionHelper: UbicacionHelper,
    private val obtenerComentarios: ObtenerComentariosUseCase,
    private val publicarComentario: PublicarComentarioUseCase,
    private val obtenerCalificacion: ObtenerCalificacionUseCase,
    private val calificar: CalificarLugarUseCase,
    private val obtenerPromedios: ObtenerPromediosUseCase,
    private val obtenerFavoritos: ObtenerFavoritosUseCase,
    private val cambiarFavorito: CambiarFavoritoUseCase,
    private val obtenerFotosLugar: ObtenerFotosLugarUseCase,
    private val observarRumbo: ObservarRumboUseCase,
    private val calcularRumbo: CalcularRumboUseCase
) : ViewModel() {

    private val estadoInterno = MutableStateFlow(EstadoInternoMapa())
    private var brujulaJob: Job? = null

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
            val portada = interno.portadasExtra[lugar.id] ?: lugar.portadaFotoId
            LugarExploracionUi(
                lugar = lugar,
                distanciaMetros = dist,
                distanciaTexto = dist?.let { ubicacionHelper.formatearDistancia(it) },
                esFavorito = lugar.id in interno.favoritosIds,
                esDueno = miId != null && lugar.guiaId == miId,
                calificacion = interno.calificaciones[lugar.id] ?: 0,
                portadaFotoId = portada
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

        val fotosSel = interno.lugarSeleccionadoId?.let { idSel ->
            interno.fotosPorLugar[idSel].orEmpty()
        }.orEmpty()

        // Giro de la flecha de brújula cuando hay una ruta activa y ubicación
        val giroBrujula = if (interno.rutaActiva != null && miUbicacion != null && interno.rumboDispositivo != null) {
            val origen = Coordenada(miUbicacion.first, miUbicacion.second)
            val dest = Coordenada(interno.rutaActiva.destino.latitud, interno.rutaActiva.destino.longitud)
            calcularRumbo(origen, dest) - interno.rumboDispositivo
        } else {
            null
        }

        ListaLugaresUiState(
            lugares = visibles,
            filtro = interno.filtro,
            busqueda = interno.busqueda,
            buscadorAbierto = interno.buscadorAbierto,
            ubicacionActual = miUbicacion,
            centrarEnUsuarioTick = interno.centrarEnUsuarioTick,
            centrarEnPunto = interno.centrarEnPunto,
            centrarEnPuntoTick = interno.centrarEnPuntoTick,
            fotosMapaTick = interno.fotosMapaTick,
            lugarSeleccionado = seleccionado,
            comentariosSeleccionado = comentariosSel,
            fotosSeleccionado = fotosSel,
            rutaActiva = interno.rutaActiva,
            giroBrujulaRuta = giroBrujula,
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
        actualizarUbicacion(centrar = false)
        cargarPromedios()

        // Precargar miniaturas de portada para que los pines del mapa muestren la foto real del sitio
        viewModelScope.launch {
            observarLugares().collect { lista ->
                lista.forEach { lugar ->
                    val fotoId = lugar.portadaFotoId ?: return@forEach
                    if (FotoMemoriaCache.obtener(fotoId) == null) {
                        launch {
                            val bmp = FotoMemoriaCache.cargar(fotoId)
                            if (bmp != null) {
                                estadoInterno.update { it.copy(fotosMapaTick = it.fotosMapaTick + 1) }
                            }
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            observarSesion().distinctUntilChanged().collect { rol ->
                if (rol == null) {
                    estadoInterno.update { it.copy(favoritosIds = emptySet()) }
                } else {
                    val r = obtenerFavoritos()
                    if (r is Resultado.Exito) estadoInterno.update { it.copy(favoritosIds = r.dato) }
                }
            }
        }
    }

    private fun cargarPromedios() {
        viewModelScope.launch {
            val r = obtenerPromedios()
            if (r is Resultado.Exito) {
                estadoInterno.update { actual ->
                    actual.copy(calificaciones = r.dato.mapValues { it.value.roundToInt() })
                }
            }
        }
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

    fun seleccionarLugar(lugarId: Int?, centrarMapa: Boolean = false) {
        estadoInterno.update { it.copy(lugarSeleccionadoId = lugarId, buscadorAbierto = false) }
        if (lugarId != null) {
            cargarDetalle(lugarId)
            if (centrarMapa) {
                val encontrado = uiState.value.lugares.firstOrNull { it.lugar.id == lugarId }?.lugar
                if (encontrado != null) {
                    estadoInterno.update {
                        it.copy(
                            centrarEnPunto = Pair(encontrado.latitud, encontrado.longitud),
                            centrarEnPuntoTick = it.centrarEnPuntoTick + 1
                        )
                    }
                }
            }
        }
    }

    private fun cargarDetalle(lugarId: Int) {
        viewModelScope.launch {
            val comentarios = obtenerComentarios(lugarId)
            if (comentarios is Resultado.Exito) {
                val lista = comentarios.dato.map { ComentarioLugar(it.id, it.autor, it.texto) }
                estadoInterno.update {
                    it.copy(comentariosPorLugar = it.comentariosPorLugar + (lugarId to lista))
                }
            }
        }
        viewModelScope.launch {
            val fotos = obtenerFotosLugar(lugarId)
            if (fotos is Resultado.Exito) {
                val primera = fotos.dato.firstOrNull()?.id
                estadoInterno.update { actual ->
                    actual.copy(
                        fotosPorLugar = actual.fotosPorLugar + (lugarId to fotos.dato),
                        portadasExtra = if (primera != null) actual.portadasExtra + (lugarId to primera) else actual.portadasExtra
                    )
                }
                if (primera != null && FotoMemoriaCache.obtener(primera) == null) {
                    if (FotoMemoriaCache.cargar(primera) != null) {
                        estadoInterno.update { it.copy(fotosMapaTick = it.fotosMapaTick + 1) }
                    }
                }
            }
        }
        viewModelScope.launch {
            val cal = obtenerCalificacion(lugarId)
            if (cal is Resultado.Exito) {
                estadoInterno.update { actual ->
                    actual.copy(calificaciones = actual.calificaciones + (lugarId to cal.dato.promedio.roundToInt()))
                }
            }
        }
    }

    fun alternarFavorito(lugarId: Int) {
        val eraFavorito = lugarId in estadoInterno.value.favoritosIds
        estadoInterno.update { actual ->
            actual.copy(
                favoritosIds = if (eraFavorito) actual.favoritosIds - lugarId else actual.favoritosIds + lugarId
            )
        }
        viewModelScope.launch {
            val r = cambiarFavorito(lugarId, !eraFavorito)
            if (r is Resultado.Error) {
                estadoInterno.update { actual ->
                    actual.copy(
                        favoritosIds = if (eraFavorito) actual.favoritosIds + lugarId else actual.favoritosIds - lugarId,
                        error = r.mensaje
                    )
                }
            }
        }
    }

    fun calificarLugar(lugarId: Int, estrellas: Int) {
        viewModelScope.launch {
            val r = calificar(lugarId, estrellas)
            estadoInterno.update { actual ->
                when (r) {
                    is Resultado.Exito -> actual.copy(
                        calificaciones = actual.calificaciones + (lugarId to r.dato.promedio.roundToInt())
                    )
                    is Resultado.Error -> actual.copy(error = r.mensaje)
                }
            }
        }
    }

    fun agregarComentario(lugarId: Int, texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return
        viewModelScope.launch {
            val r = publicarComentario(lugarId, limpio)
            estadoInterno.update { actual ->
                when (r) {
                    is Resultado.Exito -> {
                        val nuevo = ComentarioLugar(r.dato.id, r.dato.autor, r.dato.texto)
                        val lista = actual.comentariosPorLugar[lugarId].orEmpty()
                        actual.copy(comentariosPorLugar = actual.comentariosPorLugar + (lugarId to (listOf(nuevo) + lista)))
                    }
                    is Resultado.Error -> actual.copy(error = r.mensaje)
                }
            }
        }
    }

    fun trazarRutaHacia(destino: Lugar) {
        viewModelScope.launch {
            val origen = estadoInterno.value.ubicacionActual
                ?: ubicacionHelper.obtenerUbicacionActual()
                ?: Pair(16.7528, -93.1156)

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
                        duracionTexto = duracionTexto,
                        esLineaDirecta = duracionTexto == null
                    )
                )
            }
            iniciarSensorBrujula()
        }
    }

    private fun iniciarSensorBrujula() {
        if (brujulaJob?.isActive == true) return
        brujulaJob = viewModelScope.launch {
            observarRumbo().collect { grados ->
                estadoInterno.update { it.copy(rumboDispositivo = grados) }
            }
        }
    }

    fun limpiarRuta() {
        brujulaJob?.cancel()
        brujulaJob = null
        estadoInterno.update { it.copy(rutaActiva = null, rumboDispositivo = null) }
    }

    override fun onCleared() {
        brujulaJob?.cancel()
        super.onCleared()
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
                    centrarEnUsuarioTick = if (centrar && coords != null) {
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
            cargarPromedios()
            val fav = obtenerFavoritos()
            if (fav is Resultado.Exito) {
                estadoInterno.update { it.copy(favoritosIds = fav.dato) }
            }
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
