package com.example.ela.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ela.R

val AgravePro = FontFamily(
    Font(R.font.agrave_pro_medium, FontWeight.Medium),
    Font(R.font.agrave_pro_regular, FontWeight.Normal),
    Font(R.font.agrave_pro_light, FontWeight.Light),
    Font(R.font.agrave_pro_semi_bold, FontWeight.SemiBold),
    Font(R.font.agrave_pro_bold, FontWeight.Bold),
    Font(R.font.agrave_pro_thin, FontWeight.Thin),
    Font(R.font.agrave_pro_extra_light, FontWeight.ExtraLight),
)

// Base do Material 3: mantém tamanhos, alturas e espaçamentos padrão,
// alterando apenas a família tipográfica.
private val MaterialTypography = Typography()

private fun TextStyle.withAgravePro(): TextStyle = copy(fontFamily = AgravePro)

val AppTypography = MaterialTypography.copy(
    displayLarge = MaterialTypography.displayLarge.withAgravePro(),
    displayMedium = MaterialTypography.displayMedium.withAgravePro(),
    displaySmall = MaterialTypography.displaySmall.withAgravePro(),
    headlineLarge = MaterialTypography.headlineLarge.withAgravePro(),
    headlineMedium = TextStyle(fontFamily = AgravePro, fontSize = 28.sp, fontWeight = FontWeight.Bold),
    headlineSmall = MaterialTypography.headlineSmall.withAgravePro(),
    titleLarge = MaterialTypography.titleLarge.withAgravePro(),
    titleMedium = MaterialTypography.titleMedium.withAgravePro(),
    titleSmall = MaterialTypography.titleSmall.withAgravePro(),
    bodyLarge = TextStyle(
        fontFamily = AgravePro,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = MaterialTypography.bodyMedium.withAgravePro(),
    bodySmall = MaterialTypography.bodySmall.withAgravePro(),
    labelLarge = MaterialTypography.labelLarge.withAgravePro(),
    labelMedium = MaterialTypography.labelMedium.withAgravePro(),
    labelSmall = MaterialTypography.labelSmall.withAgravePro(),
)
