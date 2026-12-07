package com.upchiapas.travelsnap.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TravelSnapLightColorScheme = lightColorScheme(
    primary = TravelSnapPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F0FF),
    onPrimaryContainer = TravelSnapProfile,
    secondary = TravelSnapAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1F5FE),
    onSecondaryContainer = TravelSnapText,
    tertiary = TravelSnapSupport,
    onTertiary = TravelSnapText,
    background = TravelSnapBackground,
    onBackground = TravelSnapText,
    surface = TravelSnapBackground,
    onSurface = TravelSnapText,
    surfaceVariant = TravelSnapSurfaceSoft,
    onSurfaceVariant = TravelSnapTextMuted,
    outline = TravelSnapBorder,
    outlineVariant = TravelSnapCardBorder,
    error = TravelSnapError,
    onError = Color.White
)

@Composable
fun TravelSnapTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = TravelSnapLightColorScheme,
        typography = Typography,
        content = content
    )
}
