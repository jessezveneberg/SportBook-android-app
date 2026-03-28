package ua.sportbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary          = Color(0xFF1565C0),
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFDCEAFF),
    onPrimaryContainer = Color(0xFF001B4D),
    secondary        = Color(0xFF0077B6),
    tertiary         = Color(0xFF00B4D8),
    background       = Color(0xFFF6FAFE),
    surface          = Color.White,
    error            = Color(0xFFB00020)
)

private val DarkColors = darkColorScheme(
    primary          = Color(0xFF90CAF9),
    onPrimary        = Color(0xFF003062),
    primaryContainer = Color(0xFF004494),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary        = Color(0xFF82D3F7),
    background       = Color(0xFF0D1117),
    surface          = Color(0xFF161B22),
    error            = Color(0xFFCF6679)
)

@Composable
fun SportBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography  = Typography(),
        content     = content
    )
}
