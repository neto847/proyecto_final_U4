package com.upchiapas.travelsnap.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.travelsnap.BuildConfig
import com.upchiapas.travelsnap.ui.theme.InterFontFamily
import com.upchiapas.travelsnap.ui.theme.TravelSnapAccent
import com.upchiapas.travelsnap.ui.theme.TravelSnapBackground
import com.upchiapas.travelsnap.ui.theme.TravelSnapBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapCardBorder
import com.upchiapas.travelsnap.ui.theme.TravelSnapError
import com.upchiapas.travelsnap.ui.theme.TravelSnapMarker
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimary
import com.upchiapas.travelsnap.ui.theme.TravelSnapPrimaryDark
import com.upchiapas.travelsnap.ui.theme.TravelSnapProfile
import com.upchiapas.travelsnap.ui.theme.TravelSnapSupport
import com.upchiapas.travelsnap.ui.theme.TravelSnapText
import com.upchiapas.travelsnap.ui.theme.TravelSnapTextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

// Caché en memoria para miniaturas de fotos descargadas desde /photos/{id}/image
object FotoMemoriaCache {
    private val cache = object : LruCache<Int, Bitmap>(64) {}

    fun obtener(id: Int): Bitmap? = cache.get(id)

    suspend fun cargar(id: Int): Bitmap? {
        obtener(id)?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val base = BuildConfig.API_URL.trimEnd('/')
                val bytes = URL("$base/photos/$id/image").readBytes()
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { bmp ->
                    cache.put(id, bmp)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    fun guardarBytes(id: Int, bytes: ByteArray): Bitmap? =
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { cache.put(id, it) }
}

/**
 * Tarjeta blanca flotante centrada estilo Figma (Iniciar sesión, Crear cuenta, Contáctame, Nuevo lugar).
 */
@Composable
fun TravelSnapFormCard(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 310.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .widthIn(max = maxWidth)
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(6.dp),
                ambientColor = Color(0x33000000),
                spotColor = Color(0x44000000)
            ),
        shape = RoundedCornerShape(6.dp),
        color = TravelSnapBackground,
        border = BorderStroke(0.8.dp, TravelSnapCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

/**
 * Campo de texto estilo Guía 4.2.4: fondo blanco, borde negro, esquinas redondeadas y sombra.
 */
@Composable
fun TravelSnapTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    singleLine: Boolean = true,
    minHeight: Dp = 38.dp,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val shape = RoundedCornerShape(5.dp)
    val borderColor = if (error != null) TravelSnapError else TravelSnapBorder

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
                .shadow(
                    elevation = 3.dp,
                    shape = shape,
                    ambientColor = Color(0x28000000),
                    spotColor = Color(0x38000000)
                ),
            shape = shape,
            color = TravelSnapBackground,
            border = BorderStroke(1.dp, borderColor)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(TravelSnapPrimary),
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = TravelSnapText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = TravelSnapTextMuted
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
        if (error != null) {
            Text(
                text = error,
                color = TravelSnapError,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 3.dp, start = 2.dp)
            )
        }
    }
}

/**
 * Botón principal estilo Guía 4.2.4: fondo azul (#4B81C8), borde negro, esquinas de 4 px y sombra.
 */
@Composable
fun TravelSnapPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fontSize: TextUnit = 17.sp,
    height: Dp = 40.dp
) {
    val shape = RoundedCornerShape(4.dp)
    val fondo = if (enabled) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF5D92D6), TravelSnapPrimary, TravelSnapPrimaryDark)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF9AB4D8), Color(0xFF88A4CC))
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = if (enabled) 4.dp else 1.dp,
                shape = shape,
                ambientColor = Color(0x33000000),
                spotColor = Color(0x44000000)
            )
            .clip(shape)
            .background(fondo)
            .border(1.dp, TravelSnapBorder, shape)
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Text(
                text = text,
                color = Color.White,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = fontSize
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Botón secundario blanco con borde negro, esquinas de 4 px y sombra (ej. "Usar mi ubicación", "Correo", "Llamar").
 */
@Composable
fun TravelSnapSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fontSize: TextUnit = 12.sp,
    height: Dp = 32.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
) {
    val shape = RoundedCornerShape(4.dp)
    Surface(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .height(height)
            .shadow(2.dp, shape),
        shape = shape,
        color = TravelSnapBackground,
        border = BorderStroke(1.dp, TravelSnapBorder)
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = TravelSnapPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Text(
                    text = text,
                    color = TravelSnapText,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Texto de opciones superiores sobre el mapa con sombra legible (Guía 4.2.2 y 4.2.4).
 */
@Composable
fun MapOverlayTabText(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = texto,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                color = TravelSnapText,
                shadow = Shadow(
                    color = Color.White,
                    offset = Offset(0f, 1f),
                    blurRadius = 6f
                )
            )
        )
        if (seleccionado) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(width = 26.dp, height = 2.5.dp)
                    .clip(CircleShape)
                    .background(TravelSnapPrimary)
            )
        }
    }
}

/**
 * Avatar circular oficial (#556080) para esquina superior derecha del mapa y pantalla de Perfil (Guía 4.2.3).
 */
@Composable
fun TravelSnapAvatarIcon(
    size: Dp = 40.dp,
    onClick: (() -> Unit)? = null
) {
    val mod = Modifier
        .size(size)
        .shadow(4.dp, CircleShape)
        .clip(CircleShape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Canvas(modifier = mod) {
        val r = this.size.minDimension / 2f
        drawCircle(color = TravelSnapProfile, radius = r)
        // Cabeza blanca
        drawCircle(
            color = Color.White,
            radius = r * 0.28f,
            center = Offset(r, r * 0.72f)
        )
        // Hombros blancos recortados dentro del círculo
        drawArc(
            color = Color.White,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = true,
            topLeft = Offset(r * 0.28f, r * 1.12f),
            size = Size(r * 1.44f, r * 1.1f)
        )
    }
}

/**
 * Botón flotante 1 del mapa: Tomar foto (círculo azul #2196F3 con cámara blanca, Guía 4.2.3).
 */
@Composable
fun MapCameraButton(
    onClick: () -> Unit,
    size: Dp = 46.dp
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = TravelSnapAccent,
        shadowElevation = 5.dp,
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.PhotoCamera,
                contentDescription = "Tomar foto",
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

/**
 * Botón flotante 2 del mapa: Centrar en mi ubicación (mira celeste #80D6FB con mini pin #FF5D5D, Guía 4.2.3).
 */
@Composable
fun MapLocationButton(
    onClick: () -> Unit,
    size: Dp = 46.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.48f
            val cy = h * 0.54f
            val ringR = w * 0.30f

            // Fondo translúcido suave para legibilidad sobre cualquier mapa
            drawCircle(
                color = Color.White.copy(alpha = 0.82f),
                radius = ringR * 1.25f,
                center = Offset(cx, cy)
            )
            // Anillo exterior e interior celeste/azul
            drawCircle(
                color = TravelSnapSupport,
                radius = ringR,
                center = Offset(cx, cy),
                style = Stroke(width = 6f)
            )
            drawCircle(
                color = TravelSnapPrimary,
                radius = ringR,
                center = Offset(cx, cy),
                style = Stroke(width = 2.2f)
            )
            // Líneas de la mira
            val tick = ringR * 0.42f
            drawLine(TravelSnapPrimary, Offset(cx, cy - ringR - tick * 0.5f), Offset(cx, cy - ringR + tick * 0.5f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(TravelSnapPrimary, Offset(cx, cy + ringR - tick * 0.5f), Offset(cx, cy + ringR + tick * 0.5f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(TravelSnapPrimary, Offset(cx - ringR - tick * 0.5f, cy), Offset(cx - ringR + tick * 0.5f, cy), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(TravelSnapPrimary, Offset(cx + ringR - tick * 0.5f, cy), Offset(cx + ringR + tick * 0.5f, cy), strokeWidth = 4f, cap = StrokeCap.Round)

            // Mini pin coral arriba a la izquierda/centro como en la guía 4.2.3
            val pinX = cx - ringR * 0.65f
            val pinY = cy - ringR * 0.55f
            drawCircle(color = TravelSnapMarker, radius = w * 0.10f, center = Offset(pinX, pinY))
            drawCircle(color = Color.White, radius = w * 0.04f, center = Offset(pinX, pinY))
        }
    }
}

/**
 * Botón flotante 3 del mapa: Buscar en el mapa (mapa plegado #80D6FB con lupa, Guía 4.2.3).
 */
@Composable
fun MapSearchButton(
    onClick: () -> Unit,
    size: Dp = 46.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Mapa plegado en 3 paneles
            val mapPath = Path().apply {
                moveTo(w * 0.10f, h * 0.20f)
                lineTo(w * 0.34f, h * 0.12f)
                lineTo(w * 0.58f, h * 0.20f)
                lineTo(w * 0.82f, h * 0.12f)
                lineTo(w * 0.82f, h * 0.68f)
                lineTo(w * 0.58f, h * 0.76f)
                lineTo(w * 0.34f, h * 0.68f)
                lineTo(w * 0.10f, h * 0.76f)
                close()
            }
            drawPath(path = mapPath, color = TravelSnapSupport)
            drawPath(
                path = mapPath,
                color = TravelSnapProfile,
                style = Stroke(width = 2.6f, join = StrokeJoin.Round)
            )
            // Pliegues internos
            drawLine(TravelSnapProfile, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.68f), strokeWidth = 2f)
            drawLine(TravelSnapProfile, Offset(w * 0.58f, h * 0.20f), Offset(w * 0.58f, h * 0.76f), strokeWidth = 2f)

            // Lupa abajo a la derecha
            val lx = w * 0.68f
            val ly = h * 0.68f
            val lr = w * 0.16f
            drawCircle(color = Color.White, radius = lr, center = Offset(lx, ly))
            drawCircle(color = TravelSnapAccent, radius = lr, center = Offset(lx, ly), style = Stroke(width = 4f))
            drawLine(
                color = TravelSnapProfile,
                start = Offset(lx + lr * 0.7f, ly + lr * 0.7f),
                end = Offset(w * 0.94f, h * 0.94f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Miniatura fotográfica con esquinas redondeadas y sombra (Guía 4.2.4: Cuadrícula de fotos y Ficha).
 * Si fotoId != null descarga y cachea la imagen real de la API; si no, muestra una tarjeta estética con el nombre.
 */
@Composable
fun TravelSnapPhotoThumb(
    fotoId: Int?,
    modifier: Modifier = Modifier,
    etiquetaFallback: String? = null,
    cornerRadius: Dp = 8.dp,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bitmap by produceState<Bitmap?>(initialValue = fotoId?.let { FotoMemoriaCache.obtener(it) }, key1 = fotoId) {
        value = if (fotoId != null) FotoMemoriaCache.cargar(fotoId) else null
    }

    Surface(
        modifier = modifier
            .shadow(4.dp, shape)
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = Color(0xFFE3EDF8)
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = etiquetaFallback ?: "Fotografía del lugar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF6DA4E0), TravelSnapPrimary)
                        )
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    if (!etiquetaFallback.isNullOrBlank()) {
                        Text(
                            text = etiquetaFallback,
                            color = Color.White,
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
