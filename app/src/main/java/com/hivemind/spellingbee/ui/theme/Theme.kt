package com.hivemind.spellingbee.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HoneyGold = Color(0xFFF59E0B)
val HoneyDeep = Color(0xFFD97706)
val HoneyInk = Color(0xFF1C1400)
val SuccessGreen = Color(0xFF16A34A)
val SuccessGreenLight = Color(0xFF34D399)
val ErrorRose = Color(0xFFE11D48)
val ErrorRoseLight = Color(0xFFFB7185)

private val LightColors = lightColorScheme(
    primary = HoneyDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    background = Color(0xFFFFFBF2),
    onBackground = Color(0xFF1C1917),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFF5EFE2),
    onSurfaceVariant = Color(0xFF57534E),
    outline = Color(0xFFE7DFCF)
)

private val DarkColors = darkColorScheme(
    primary = HoneyGold,
    onPrimary = HoneyInk,
    primaryContainer = Color(0xFF452A00),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    background = Color(0xFF141210),
    onBackground = Color(0xFFF5F5F4),
    surface = Color(0xFF1E1B18),
    onSurface = Color(0xFFF5F5F4),
    surfaceVariant = Color(0xFF292520),
    onSurfaceVariant = Color(0xFFA8A29E),
    outline = Color(0xFF3F3933)
)

@Composable
fun HiveMindTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
