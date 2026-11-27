package com.upchiapas.travelsnap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upchiapas.travelsnap.presentation.navegacion.AppNavegacion
import com.upchiapas.travelsnap.ui.theme.TravelSnapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TravelSnapTheme {
                AppNavegacion()
            }
        }
    }
}
