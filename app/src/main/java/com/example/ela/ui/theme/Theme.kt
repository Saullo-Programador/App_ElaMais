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

    // Cor principal
    primary = Color(0xFFF472B6),
    onPrimary = Color(0xFF3A1626),

    // Container principal
    primaryContainer = Color(0xFF51243A),
    onPrimaryContainer = Color(0xFFFFE4EF),

    // Secundária
    secondary = Color(0xFFD8A0CE),
    onSecondary = Color(0xFF35172F),
    secondaryContainer = Color(0xFF45283F),
    onSecondaryContainer = Color(0xFFF8DDEE),

    // Terciária
    tertiary = Color(0xFFF5C477),
    onTertiary = Color(0xFF38230A),
    tertiaryContainer = Color(0xFF593808),
    onTertiaryContainer = Color(0xFFFFE8BD),

    // Fundo
    background = Color(0xFF1A1015),
    onBackground = Color(0xFFFAF0F4),

    // Superfícies
    surface = Color(0xFF25171F),
    onSurface = Color(0xFFFAF0F4),

    surfaceVariant = Color(0xFF3A202E),
    onSurfaceVariant = Color(0xFFD9BFCB),

    // Erros
    error = Color(0xFFFF8A9E),
    onError = Color(0xFF3A0B20),
    errorContainer = Color(0xFF6B1830),
    onErrorContainer = Color(0xFFFFD9E1),

    // Bordas
    outline = Color(0xFF997184),
    outlineVariant = Color(0xFF604353),

    // Superfície inversa
    inverseSurface = Color(0xFFFAF0F4),
    inverseOnSurface = Color(0xFF25171F),

    inversePrimary = Color(0xFFC81E65),

    surfaceTint = Color(0xFFF472B6),
    scrim = Color(0xFF000000)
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
