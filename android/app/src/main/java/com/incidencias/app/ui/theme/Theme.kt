package com.incidencias.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Azul tinta del encabezado de inicio de sesión. */
val Tinta = Color(0xFF14213D)

// Paleta: azul cobalto (acción), ámbar (incidencia abierta) y verde (resuelta).
private val Light = lightColorScheme(
    primary = Color(0xFF1F4FD8), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4FF), onPrimaryContainer = Color(0xFF001A5C),
    secondary = Color(0xFF1E8E5A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3F3E2), onSecondaryContainer = Color(0xFF0B3D25),
    tertiary = Color(0xFFE0A100), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEFC2), onTertiaryContainer = Color(0xFF4A3300),
    background = Color(0xFFF2F5F9), onBackground = Color(0xFF171B26),
    surface = Color.White, onSurface = Color(0xFF171B26),
    surfaceVariant = Color(0xFFE3E8F1), onSurfaceVariant = Color(0xFF454C5E),
    outline = Color(0xFF7A8296)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFB4C5FF), onPrimary = Color(0xFF002A7A),
    primaryContainer = Color(0xFF223EA3), onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFF6FD6A3), onSecondary = Color(0xFF00391F),
    secondaryContainer = Color(0xFF0F5535), onSecondaryContainer = Color(0xFFD3F3E2),
    tertiary = Color(0xFFFFC53D), onTertiary = Color(0xFF3B2800),
    tertiaryContainer = Color(0xFF5A4000), onTertiaryContainer = Color(0xFFFFEFC2),
    background = Color(0xFF0F1219), onBackground = Color(0xFFE3E6EF),
    surface = Color(0xFF181C26), onSurface = Color(0xFFE3E6EF),
    surfaceVariant = Color(0xFF2A3040), onSurfaceVariant = Color(0xFFC3C8D8),
    outline = Color(0xFF8B93A8)
)

private val Tipografia = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp)
)

@Composable
fun IncidenciasTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        typography = Tipografia,
        content = content
    )
}
