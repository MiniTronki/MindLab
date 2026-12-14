package com.mindlab.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MlBackground = Color(0xFF0B0D12)
val MlSurface = Color(0xFF14171F)
val MlSurfaceHigh = Color(0xFF1E222C)

/** Gris azulado semitransparente: se ve bien tanto sobre fondos oscuros como claros. */
val MlBorder = Color(0x667A8296)
val MlBlue = Color(0xFF2E90FF)
val MlViolet = Color(0xFF8B5CF6)
val MlTextPrimary = Color(0xFFE8EAF0)
val MlTextSecondary = Color(0xFF9AA3B5)
val MlSuccess = Color(0xFF34D399)
val MlError = Color(0xFFF87171)

private val DarkColors = darkColorScheme(
    primary = MlBlue,
    onPrimary = Color.White,
    secondary = MlViolet,
    onSecondary = Color.White,
    background = MlBackground,
    onBackground = MlTextPrimary,
    surface = MlSurface,
    onSurface = MlTextPrimary,
    surfaceVariant = MlSurfaceHigh,
    onSurfaceVariant = MlTextSecondary,
    outline = MlBorder,
    error = MlError,
    onError = Color.Black
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E6FE0),
    onPrimary = Color.White,
    secondary = Color(0xFF7C3AED),
    onSecondary = Color.White,
    background = Color(0xFFF5F6FA),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8EBF2),
    onSurfaceVariant = Color(0xFF5B6475),
    outline = MlBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun MindLabTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
