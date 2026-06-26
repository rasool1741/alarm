package com.darooyad.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

private val DarkBackground = Color(0xFF0F141C)
private val DarkOnBackground = Color(0xFFE6EAF2)
private val DarkSurface = Color(0xFF1A2233)
private val DarkSurfaceVariant = Color(0xFF243044)
private val DarkOnSurfaceVariant = Color(0xFFB8C2D2)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceLight,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = PrimaryBlueDark,
    secondary = SuccessGreen,
    onSecondary = SurfaceLight,
    tertiary = WarningAmber,
    error = DangerRed,
    background = BackgroundLight,
    onBackground = OnSurfaceStrong,
    surface = SurfaceLight,
    onSurface = OnSurfaceStrong,
    surfaceVariant = BackgroundLight,
    onSurfaceVariant = OnSurfaceMedium
)

private val DarkColors = darkColorScheme(
    primary = PrimaryBlueLight,
    onPrimary = OnSurfaceStrong,
    secondary = SuccessGreen,
    onSecondary = SurfaceLight,
    tertiary = WarningAmber,
    error = DangerRed,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant
)

/** Global multiplier applied to every sp font size — controlled from Settings. */
enum class FontScale(val factor: Float, val label: String) {
    SMALL(0.9f, "کوچک"),
    MEDIUM(1.0f, "متوسط"),
    LARGE(1.15f, "بزرگ"),
    EXTRA_LARGE(1.3f, "خیلی بزرگ")
}

val LocalFontScale = compositionLocalOf { FontScale.MEDIUM }

@Composable
fun DarooYadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: FontScale = FontScale.MEDIUM,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalFontScale provides fontScale) {
        MaterialTheme(
            colorScheme = colors,
            typography = scaledTypography(fontScale),
            content = content
        )
    }
}

/** Re-derives typography with a scale factor applied to all font sizes. */
private fun scaledTypography(scale: FontScale): Typography {
    val base = DarooTypography
    val f = scale.factor
    fun ts(s: TextStyle) = s.copy(fontSize = (s.fontSize.value * f).sp)
    return base.copy(
        displayLarge = ts(base.displayLarge),
        displayMedium = ts(base.displayMedium),
        headlineLarge = ts(base.headlineLarge),
        headlineMedium = ts(base.headlineMedium),
        titleLarge = ts(base.titleLarge),
        titleMedium = ts(base.titleMedium),
        bodyLarge = ts(base.bodyLarge),
        bodyMedium = ts(base.bodyMedium),
        labelLarge = ts(base.labelLarge),
        labelMedium = ts(base.labelMedium)
    )
}
