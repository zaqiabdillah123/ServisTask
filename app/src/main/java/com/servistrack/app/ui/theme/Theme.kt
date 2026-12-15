package com.servistrack.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Navy900,
    onPrimary = Surface,
    primaryContainer = Blue100,
    onPrimaryContainer = Navy900,
    secondary = Blue600,
    onSecondary = Surface,
    secondaryContainer = Blue100,
    onSecondaryContainer = Navy900,
    tertiary = Success,
    background = Background,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEEF2F7),
    onSurfaceVariant = Muted,
    outline = Outline,
    outlineVariant = Color(0xFFE2E8F0),
    error = Danger,
    onError = Surface
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Navy900,
    primaryContainer = Navy800,
    onPrimaryContainer = Blue100,
    secondary = Color(0xFF8FB6F5),
    onSecondary = Navy900,
    background = DarkNavy,
    onBackground = Color(0xFFE7EDF6),
    surface = DarkSurface,
    onSurface = Color(0xFFE7EDF6),
    surfaceVariant = Color(0xFF1B2637),
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF4A5A72),
    error = Color(0xFFF2B8B5)
)

private val ServisTrackShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ServisTrackTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = ServisTrackShapes,
        content = content
    )
}
