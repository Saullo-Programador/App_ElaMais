package com.example.ela.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ela.domain.model.CyclePhase
import com.example.ela.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ícone floral da marca Ela+, desenhado em Canvas para manter a identidade
 * suave e feminina das telas de referência.
 */
@Composable
fun ElaFlowerIcon(
    modifier: Modifier = Modifier,
    petalColor: Color = MaterialTheme.colorScheme.primary,
    centerColor: Color = Amber300
) {
    Canvas(modifier = modifier.size(28.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val petalDistance = size.minDimension * 0.25f
        val petalRadius = size.minDimension * 0.21f

        for (i in 0 until 5) {
            val angleRad = ((i * 72f) - 90f) * (PI / 180f)
            val px = center.x + (cos(angleRad) * petalDistance).toFloat()
            val py = center.y + (sin(angleRad) * petalDistance).toFloat()
            drawCircle(
                color = petalColor.copy(alpha = 0.88f),
                radius = petalRadius,
                center = Offset(px, py)
            )
        }

        drawCircle(
            color = centerColor,
            radius = size.minDimension * 0.14f,
            center = center
        )
    }
}

/**
 * Cabeçalho superior com a marca "Ela+" à esquerda e ação opcional de configurações à direita.
 */
@Composable
fun ElaBrandHeader(
    modifier: Modifier = Modifier,
    onSettingsClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElaFlowerIcon(modifier = Modifier.size(28.dp))
            Text(
                text = "Ela+",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (onSettingsClick != null) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Configurações",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Anel circular animado representando o progresso do ciclo atual.
 */
@Composable
fun CycleProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp,
    strokeWidth: Dp = 14.dp,
    gradientColors: List<Color> = listOf(BerryPrimary, LavenderAccent),
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer,
    content: @Composable BoxScope.() -> Unit
) {
    val clampedProgress = progress.coerceIn(0.03f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 700),
        label = "cycleRingProgress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = gradientColors + gradientColors.first()
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        content()
    }
}

/**
 * Linha do tempo horizontal das 4 fases principais do ciclo (Menstrual, Folicular, Ovulatória, Lútea).
 */
@Composable
fun CyclePhaseTimeline(
    currentPhase: CyclePhase,
    modifier: Modifier = Modifier
) {
    val phases = listOf(
        CyclePhase.MENSTRUAL to "Menstrual",
        CyclePhase.FOLLICULAR to "Folicular",
        CyclePhase.OVULATION to "Ovulatória",
        CyclePhase.LUTEAL to "Lútea"
    )

    val activeIndex = when (currentPhase) {
        CyclePhase.MENSTRUAL -> 0
        CyclePhase.FOLLICULAR -> 1
        CyclePhase.OVULATION -> 2
        CyclePhase.LUTEAL, CyclePhase.TPM -> 3
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Fases do ciclo",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (currentPhase == CyclePhase.TPM) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = TpmColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "TPM ativa",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = phaseOnSurfaceColor(CyclePhase.TPM),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            // Track line connecting the phase dots
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = 11.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                phases.forEachIndexed { index, (phase, label) ->
                    val isActive = index == activeIndex
                    val isCompleted = index < activeIndex
                    val dotColor = when (phase) {
                        CyclePhase.MENSTRUAL -> MenstrualColor
                        CyclePhase.FOLLICULAR -> FollicularColor
                        CyclePhase.OVULATION -> OvulationColor
                        CyclePhase.LUTEAL, CyclePhase.TPM -> LutealColor
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) dotColor.copy(alpha = 0.22f)
                                    else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isActive) 14.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> dotColor
                                            isCompleted -> dotColor.copy(alpha = 0.65f)
                                            else -> dotColor.copy(alpha = 0.30f)
                                        }
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isActive) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card branco suave com borda sutil em tom blush, base visual padrão do app.
 */
@Composable
fun ElaSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
    cornerRadius: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        content = content
    )
}
