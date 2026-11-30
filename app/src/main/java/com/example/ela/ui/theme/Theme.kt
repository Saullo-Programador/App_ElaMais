package com.example.ela.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    // Principal
    primary = Color(0xFFF472B6),
    onPrimary = Color(0xFF3A0B20),

    // Container da cor principal
    primaryContainer = Color(0xFF5C1838),
    onPrimaryContainer = BlushCard,

    // Secundária
    secondary = Color(0xFFC084FC),
    onSecondary = Color(0xFF2E104E),
    secondaryContainer = Color(0xFF3B245A),
    onSecondaryContainer = LavenderSoft,

    // Terciária
    tertiary = Amber300,
    onTertiary = Amber900,
    tertiaryContainer = Color(0xFF593808),
    onTertiaryContainer = Amber100,

    // Fundo geral do aplicativo
    background = WarmGray900,
    onBackground = Color(0xFFFAF0F4),

    // Superfícies / Cards
    surface = WarmGray800,
    onSurface = Color(0xFFFAF0F4),

    surfaceVariant = Color(0xFF33202B),
    onSurfaceVariant = Color(0xFFD1B8C4),

    // Erros
    error = Color(0xFFFB7185),
    onError = Color(0xFF3A0B20),
    errorContainer = Color(0xFF6B1830),
    onErrorContainer = BlushCard,

    // Bordas
    outline = Color(0xFFA07C8E),
    outlineVariant = Color(0xFF7D5A6B),

    // Superfície inversa
    inverseSurface = Color(0xFFFAF0F4),
    inverseOnSurface = WarmGray900,

    // Cor principal inversa
    inversePrimary = BerryPrimary,

    surfaceTint = Color(0xFFF472B6),
    scrim = WarmGray900
)

private val LightColorScheme = lightColorScheme(
    // Principal
    primary = BerryPrimary,
    onPrimary = Color.White,

    // Container da cor principal
    primaryContainer = BlushCard,
    onPrimaryContainer = PlumInk,

    // Secundária
    secondary = LavenderAccent,
    onSecondary = Color.White,
    secondaryContainer = LavenderSoft,
    onSecondaryContainer = Lavender900,

    // Terciária
    tertiary = Amber700,
    onTertiary = Color.White,
    tertiaryContainer = Amber100,
    onTertiaryContainer = Amber900,

    // Fundo geral do aplicativo
    background = BlushBg,
    onBackground = PlumInk,

    // Superfícies / Cards
    surface = Color.White,
    onSurface = PlumInk,

    surfaceVariant = BlushCardSoft,
    onSurfaceVariant = PlumMuted,

    // Erros
    error = Color(0xFFD92D58),
    onError = Color.White,
    errorContainer = BlushCard,
    onErrorContainer = PlumInk,

    // Bordas
    outline = Color(0xFFB07C96),
    outlineVariant = Color(0xFFE9C7D7),

    // Superfície inversa
    inverseSurface = PlumInk,
    inverseOnSurface = BlushBg,

    // Cor principal inversa
    inversePrimary = Rose300,

    surfaceTint = BerryPrimary,
    scrim = PlumInk
)

@Composable
fun ElaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Desativamos cores dinâmicas para manter a identidade visual
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
