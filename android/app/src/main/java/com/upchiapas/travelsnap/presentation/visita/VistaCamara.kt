package com.upchiapas.travelsnap.presentation.visita

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

// Camara en vivo (flujo continuo). Al tomar la foto devuelve los bytes del JPEG.
@Composable
fun VistaCamara(
    onFoto: (ByteArray) -> Unit,
    onError: (String) -> Unit,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val captura = remember { ImageCapture.Builder().build() }
    val hilo = remember { Executors.newSingleThreadExecutor() }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val vista = PreviewView(ctx)
                val futuro = ProcessCameraProvider.getInstance(ctx)
                futuro.addListener({
                    val proveedor = futuro.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = vista.surfaceProvider
                    }
                    try {
                        proveedor.unbindAll()
                        // al ligarla al ciclo de vida, la camara se apaga sola al salir
                        proveedor.bindToLifecycle(
                            lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, captura
                        )
                    } catch (e: Exception) {
                        onError("No se pudo abrir la cámara")
                    }
                }, ContextCompat.getMainExecutor(ctx))
                vista
            }
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
        ) {
            OutlinedButton(onClick = onCerrar) { Text("Cancelar") }
            Button(
                onClick = {
                    captura.takePicture(hilo, object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(imagen: ImageProxy) {
                            val bytes = try {
                                convertirAJpeg(imagen)
                            } finally {
                                imagen.close()
                            }
                            ContextCompat.getMainExecutor(context).execute { onFoto(bytes) }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            ContextCompat.getMainExecutor(context).execute {
                                onError("No se pudo tomar la foto")
                            }
                        }
                    })
                },
                modifier = Modifier.padding(start = 16.dp)
            ) { Text("Tomar foto") }
        }
    }
}

// Gira la foto como corresponde y la comprime para que no pese tanto
private fun convertirAJpeg(imagen: ImageProxy): ByteArray {
    val original = imagen.toBitmap()
    val matriz = Matrix().apply { postRotate(imagen.imageInfo.rotationDegrees.toFloat()) }
    val girada = Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)

    val ladoMayor = maxOf(girada.width, girada.height)
    val final = if (ladoMayor > 1280) {
        val escala = 1280f / ladoMayor
        Bitmap.createScaledBitmap(girada, (girada.width * escala).toInt(), (girada.height * escala).toInt(), true)
    } else {
        girada
    }

    val salida = ByteArrayOutputStream()
    final.compress(Bitmap.CompressFormat.JPEG, 85, salida)
    return salida.toByteArray()
}
