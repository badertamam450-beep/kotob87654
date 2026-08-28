package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppReadingTheme {
    PARCHMENT,
    DARK_NIGHT,
    SEPIA,
    EMERALD_LUXURY
}

private val LightColorScheme = lightColorScheme(
    primary = Emerald700,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = Gold700,
    onSecondary = Color.White,
    secondaryContainer = Gold100,
    onSecondaryContainer = Gold900,
    tertiary = TealAccent,
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = Color(0xFF1E2822),
    surface = ParchmentSurface,
    onSurface = Color(0xFF1E2822),
    surfaceVariant = Color(0xFFEBE4D5),
    onSurfaceVariant = Color(0xFF4A4437),
    outline = Color(0xFFD6CCA8),
    outlineVariant = ParchmentBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = Emerald900,
    primaryContainer = Emerald800,
    onPrimaryContainer = Emerald100,
    secondary = Gold400,
    onSecondary = Gold900,
    secondaryContainer = Gold800,
    onSecondaryContainer = Gold100,
    tertiary = TealAccent,
    onTertiary = Color.Black,
    background = DarkBg,
    onBackground = Color(0xFFEDE9DF),
    surface = DarkSurface,
    onSurface = Color(0xFFEDE9DF),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB5C2BA),
    outline = DarkBorder,
    outlineVariant = Color(0xFF1C382E)
)

private val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF8B5E1E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E5C8),
    onPrimaryContainer = Color(0xFF422806),
    secondary = Color(0xFF6E5B3D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEADBCE),
    onSecondaryContainer = Color(0xFF2E2211),
    background = SepiaBg,
    onBackground = SepiaText,
    surface = SepiaSurface,
    onSurface = SepiaText,
    surfaceVariant = Color(0xFFEADBCE),
    onSurfaceVariant = Color(0xFF5D4F3E),
    outline = Color(0xFFD4C3A3),
    outlineVariant = Color(0xFFE0D2B8)
)

private val EmeraldLuxuryColorScheme = darkColorScheme(
    primary = Gold400,
    onPrimary = Color(0xFF2A1C02),
    primaryContainer = Gold800,
    onPrimaryContainer = Gold100,
    secondary = Emerald400,
    onSecondary = Emerald900,
    secondaryContainer = Emerald700,
    onSecondaryContainer = Emerald100,
    background = Color(0xFF041910),
    onBackground = Color(0xFFF0FDF6),
    surface = Color(0xFF08261A),
    onSurface = Color(0xFFF0FDF6),
    surfaceVariant = Color(0xFF0F3A29),
    onSurfaceVariant = Color(0xFFB7DFCE),
    outline = Gold700,
    outlineVariant = Color(0xFF1B553C)
)

@Composable
fun KitabAlRizqTheme(
    readingTheme: AppReadingTheme = AppReadingTheme.PARCHMENT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when (readingTheme) {
        AppReadingTheme.PARCHMENT -> if (darkTheme) DarkColorScheme else LightColorScheme
        AppReadingTheme.DARK_NIGHT -> DarkColorScheme
        AppReadingTheme.SEPIA -> SepiaColorScheme
        AppReadingTheme.EMERALD_LUXURY -> EmeraldLuxuryColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
