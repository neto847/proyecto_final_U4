package com.upchiapas.travelsnap

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.upchiapas.travelsnap.presentation.navegacion.AppNavegacion
import com.upchiapas.travelsnap.ui.theme.TravelSnapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // lugar que se debe abrir porque el usuario toco una notificacion
    private var lugarDePush by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        leerLugarDeLaPush(intent)
        setContent {
            TravelSnapTheme {
                AppNavegacion(
                    lugarDePush = lugarDePush,
                    onPushAtendida = { lugarDePush = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        leerLugarDeLaPush(intent)
    }

    private fun leerLugarDeLaPush(intent: Intent?) {
        intent?.getStringExtra("lugarId")?.toIntOrNull()?.let { lugarDePush = it }
    }
}
