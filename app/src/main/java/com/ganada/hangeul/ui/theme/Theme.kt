package com.ganada.hangeul.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Paleta clara de CorMen Data (BRAND.md): contenido claro, acción primaria teal, atención coral.
private val scheme = lightColorScheme(
    primary = CormenTealOnLight,
    onPrimary = Color.White,
    primaryContainer = CormenTealSoft,
    onPrimaryContainer = CormenNavyDeep,
    secondary = CormenNavy,
    onSecondary = Color.White,
    tertiary = CormenCoralOnLight,
    onTertiary = Color.White,
    error = CormenCoralOnLight,
    onError = Color.White,
    errorContainer = CormenCoralSoft,
    onErrorContainer = CormenNavyDeep,
    background = CormenSurface,
    onBackground = CormenNavyDeep,
    surface = Color.White,
    onSurface = CormenNavyDeep,
    surfaceContainer = CormenSurface,
    surfaceContainerHighest = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerLow = Color.White,
    surfaceVariant = CormenBorder,
    onSurfaceVariant = CormenTextSecondary,
    outline = CormenBorderStrong,
    outlineVariant = CormenBorder,
)

/** Tarjetas con radio de ~18 dp, como indica la guía de marca. */
private val shapes = Shapes(
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
)

/** Fondo oscuro estándar de la marca (135°, navy → navy profundo). */
val BrandGradient = Brush.linearGradient(listOf(CormenNavy, CormenNavyDeep))

@Composable
fun GanadaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = AppTypography, shapes = shapes, content = content)
}
