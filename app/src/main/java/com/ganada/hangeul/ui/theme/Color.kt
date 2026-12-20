package com.ganada.hangeul.ui.theme

import androidx.compose.ui.graphics.Color

// Tokens de marca CorMen Data (BRAND.md). Las pantallas usan estos nombres, nunca hex directos.
val CormenNavy = Color(0xFF1E2A5E)
val CormenNavyDeep = Color(0xFF10132E)
val CormenChip = Color(0xFF161F49)
val CormenTeal = Color(0xFF00D9C0)
val CormenTealBright = Color(0xFF3AEED4)
val CormenTealOnLight = Color(0xFF00A896)
val CormenCoral = Color(0xFFFF6B4A)
val CormenCoralOnLight = Color(0xFFE85C3A)
val CormenSurface = Color(0xFFF4F6FB)
val CormenBorder = Color(0xFFE4E7F1)
val CormenBorderStrong = Color(0xFFD8DCEA)
val CormenTextSecondary = Color(0xFF4A4F66)
val CormenTextTertiary = Color(0xFF8A8FA3)

// Tintes suaves derivados de teal y coral para fondos de chips y estados (solo fondos, nunca texto).
val CormenTealSoft = Color(0xFFE0F7F4)
val CormenCoralSoft = Color(0xFFFFEBE6)

// Roles semánticos de la app, definidos sobre los tokens de marca.
// Acción primaria: teal. Atención/destructivo: coral. El estado nunca se comunica solo con color.
val Paper = CormenSurface
val Ink = CormenNavyDeep
val Primary = CormenTealOnLight
val Accent = CormenCoralOnLight
val Good = CormenTealOnLight
val GoodSoft = CormenTealSoft
val Bad = CormenCoralOnLight
val BadSoft = CormenCoralSoft
val Muted = CormenTextSecondary
val Line = CormenBorder
