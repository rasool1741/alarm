package com.darooyad.ui.theme

import androidx.compose.ui.graphics.Color

// Brand / status palette (elderly-friendly, high-contrast)
val PrimaryBlue = Color(0xFF1565C0)
val PrimaryBlueDark = Color(0xFF0D47A1)
val PrimaryBlueLight = Color(0xFF5E92F3)

val SuccessGreen = Color(0xFF43A047)
val SuccessGreenLight = Color(0xFFE8F5E9)

val WarningAmber = Color(0xFFFB8C00)
val WarningAmberLight = Color(0xFFFFF3E0)

val DangerRed = Color(0xFFE53935)
val DangerRedLight = Color(0xFFFFEBEE)

val BackgroundLight = Color(0xFFF5F7FA)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceStrong = Color(0xFF1A2233)
val OnSurfaceMedium = Color(0xFF54627A)

// Accent colors used to tint individual medicine cards
val MedColors = listOf(
    Color(0xFF1565C0), // blue
    Color(0xFF43A047), // green
    Color(0xFFFB8C00), // amber
    Color(0xFF8E24AA), // purple
    Color(0xFF00897B), // teal
    Color(0xFFEC407A), // pink
    Color(0xFF5E35B1), // indigo
    Color(0xFF6D4C41)  // brown
)

fun medColor(index: Int): Color = MedColors[index % MedColors.size]
