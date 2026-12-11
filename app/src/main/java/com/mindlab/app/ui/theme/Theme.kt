package com.mindlab.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MlBackground = Color(0xFF0B0D12)
val MlSurface = Color(0xFF14171F)
val MlSurfaceHigh = Color(0xFF1E222C)
val MlBorder = Color(0xFF262B38)
val MlBlue = Color(0xFF2E90FF)
val MlViolet = Color(0xFF8B5CF6)
val MlTextPrimary = Color(0xFFE8EAF0)
val MlTextSecondary = Color(0xFF9AA3B5)
val MlSuccess = Color(0xFF34D399)
val MlError = Color(0xFFF87171)

private val MindLabColors = darkColorScheme(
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

@Composable
fun MindLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MindLabColors, content = content)
}
