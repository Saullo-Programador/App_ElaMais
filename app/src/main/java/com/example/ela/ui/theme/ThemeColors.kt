package com.example.ela.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ela.domain.model.CyclePhase

/**
 * Escolhe a variante clara ou escura de uma cor conforme o tema ativo.
 * Usada para cores de fase/tipo que não são tokens do MaterialTheme.
 */
@Composable
fun themeColor(light: Color, dark: Color): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) dark else light

/** Cor da fase para texto/ícone sobre as superfícies do tema. */
@Composable
fun phaseOnSurfaceColor(phase: CyclePhase?): Color = when (phase) {
    CyclePhase.MENSTRUAL -> themeColor(Rose700, Rose300)
    CyclePhase.FOLLICULAR -> themeColor(Lavender700, Lavender300)
    CyclePhase.OVULATION -> themeColor(Amber800, Amber300)
    CyclePhase.LUTEAL -> themeColor(LutealDeep, LutealColor)
    CyclePhase.TPM -> themeColor(Amber800, Amber300)
    null -> themeColor(Lavender600, Lavender300)
}

/** Cor sólida da fase para fundos que recebem conteúdo branco. */
@Composable
fun phaseSolidColor(phase: CyclePhase?): Color = when (phase) {
    CyclePhase.MENSTRUAL -> Rose700
    CyclePhase.FOLLICULAR -> Lavender700
    CyclePhase.OVULATION -> Amber700
    CyclePhase.LUTEAL -> LutealDeep
    CyclePhase.TPM -> Amber800
    null -> primarySolidColor()
}

/** Versão escura do primary para fundos com texto branco (o primary do dark é claro). */
@Composable
fun primarySolidColor(): Color = themeColor(BerryPrimary, Rose700)
