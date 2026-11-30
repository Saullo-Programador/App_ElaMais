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

val AppTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = AgravePro,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    headlineMedium = TextStyle(fontFamily = AgravePro, fontSize = 28.sp, fontWeight = FontWeight.Bold),
)