package com.ganada.hangeul.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Paper = Color(0xFFFDF8F2)
val Ink = Color(0xFF1F1B16)
val Red = Color(0xFFC8102E)
val Blue = Color(0xFF0047A0)
val Good = Color(0xFF2E7D32)
val GoodSoft = Color(0xFFE3F1E4)
val Bad = Color(0xFFC62828)
val BadSoft = Color(0xFFFBE4E4)
val Muted = Color(0xFF8A8178)
val Line = Color(0xFFE6DDD2)

private val scheme = lightColorScheme(
    primary = Red,
    onPrimary = Color.White,
    secondary = Blue,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF3ECE3),
    outline = Line,
)

@Composable
fun GanadaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
