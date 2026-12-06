package com.upchiapas.travelsnap.presentation.permisos

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

// Flujo de permisos en 5 pasos:
// 1. Revisar si ya lo tengo
// 2. Explicar para que se necesita (antes de pedirlo)
// 3. Pedirlo con el dialogo del sistema
// 4. Si lo niega: la app sigue funcionando sin esa funcion (se avisa con onResultado(false))
// 5. Si lo niega con "no volver a preguntar": mandar a Ajustes de la app
//
// Devuelve una funcion; se llama cuando el usuario toca el boton que necesita el permiso.
// onResultado(true) = ya se puede usar la funcion.
@Composable
fun rememberPedirPermiso(
    permiso: String,
    motivo: String,
    onResultado: (Boolean) -> Unit
): () -> Unit {
    val context = LocalContext.current
    var mostrarMotivo by remember { mutableStateOf(false) }
    var mostrarAjustes by remember { mutableStateOf(false) }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            onResultado(true)
        } else {
            onResultado(false)
            // paso 5: si ya no sale el dialogo del sistema, solo queda Ajustes
            val actividad = context.buscarActividad()
            if (actividad != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(actividad, permiso)
            ) {
                mostrarAjustes = true
            }
        }
    }

    if (mostrarMotivo) {
        AlertDialog(
            onDismissRequest = { mostrarMotivo = false; onResultado(false) },
            title = { Text("Necesitamos tu permiso") },
            text = { Text(motivo) },
            confirmButton = {
                TextButton(onClick = {
                    mostrarMotivo = false
                    lanzador.launch(permiso)
                }) { Text("Continuar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarMotivo = false; onResultado(false) }) { Text("Ahora no") }
            }
        )
    }

    if (mostrarAjustes) {
        AlertDialog(
            onDismissRequest = { mostrarAjustes = false },
            title = { Text("Permiso desactivado") },
            text = { Text("$motivo\n\nActívalo desde los ajustes de la app.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarAjustes = false
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                }) { Text("Abrir ajustes") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAjustes = false }) { Text("Cancelar") }
            }
        )
    }

    return {
        val yaLoTengo = ContextCompat.checkSelfPermission(context, permiso) ==
            PackageManager.PERMISSION_GRANTED
        if (yaLoTengo) onResultado(true) else mostrarMotivo = true
    }
}

// el context de Compose a veces viene envuelto, hay que sacar la Activity
private fun Context.buscarActividad(): Activity? {
    var actual: Context = this
    while (actual is ContextWrapper) {
        if (actual is Activity) return actual
        actual = actual.baseContext
    }
    return null
}
