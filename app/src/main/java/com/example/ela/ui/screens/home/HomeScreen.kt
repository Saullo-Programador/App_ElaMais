package com.example.ela.ui.screens.home

import android.content.res.Configuration
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ela.domain.model.CycleInfo
import com.example.ela.domain.model.CyclePhase
import com.example.ela.ui.components.ButtonComponent
import com.example.ela.ui.components.CycleCalendar
import com.example.ela.ui.components.CyclePhaseTimeline
import com.example.ela.ui.components.CycleProgressRing
import com.example.ela.ui.components.ElaBrandHeader
import com.example.ela.ui.components.ElaSurfaceCard
import com.example.ela.ui.components.ErrorView
import com.example.ela.ui.components.LoadingView
import com.example.ela.ui.theme.*
import com.example.ela.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onGoToCare: (CyclePhase) -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenCycleConfig: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    var showCalendar by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ElaBrandHeader(onSettingsClick = onOpenSettings)
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HomeContent(
                state = state,
                onGoToCare = onGoToCare,
                onOpenCalendar = { showCalendar = true },
                onPeriodStarted = { viewModel.onPeriodStarted() },
                onOpenCycleConfig = onOpenCycleConfig
            )
        }
    }

    if (showCalendar) {
        ModalBottomSheet(
            onDismissRequest = { showCalendar = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            val dates = state.calendarDates
            if (dates != null) {
                CycleCalendar(
                    menstruationDays = dates.menstruationDays,
                    fertileDays = dates.fertileDays,
                    pmsDays = dates.pmsDays,
                    predictedDays = dates.predictedDays,
                    daysUntilNextPeriod = state.cycleInfo?.daysUntilNextPeriod
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onGoToCare: (CyclePhase) -> Unit,
    onOpenCalendar: () -> Unit,
    onPeriodStarted: () -> Unit,
    onOpenCycleConfig: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    when {
        state.isLoading -> LoadingView()
        state.error != null -> ErrorView(state.error!!)
        state.cycleInfo == null || !state.cycleInfo.hasData -> EmptyView(onOpenCycleConfig = onOpenCycleConfig)
        else -> {
            val info = state.cycleInfo
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Saudação / Painel
                Column(modifier = Modifier.padding(top = 2.dp)) {
                    Text(
                        text = "Painel 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Cuide de você em todas as fases!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Card do próximo período (estilo blush pink da referência)
                NextPeriodHighlightCard(
                    info = info,
                    onOpenCalendar = onOpenCalendar
                )

                // Card principal do ciclo atual com anel de progresso + linha do tempo
                CurrentCycleHeroCard(
                    info = info,
                    onPeriodStarted = onPeriodStarted
                )

                // Alertas contextuais (TPM / Período fértil)
                if (info.isPms || info.isFertileWindow) {
                    CycleAlertBanner(info = info)
                }

                // Card "Dica de hoje" com sugestões e atalho para Cuidados
                DailyTipCard(
                    info = info,
                    onClick = { onGoToCare(info.currentPhase) }
                )

                // CTA principal para Cuidados
                ButtonComponent(
                    onClick = { onGoToCare(info.currentPhase) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                    text = "Ver cuidados recomendados ❤️",
                    textColor = MaterialTheme.colorScheme.onPrimary,
                    icon = Icons.Default.Spa,
                    iconColor = MaterialTheme.colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NextPeriodHighlightCard(
    info: CycleInfo,
    onOpenCalendar: () -> Unit
) {
    val predictedDateMillis = info.nextPeriodDateMillis
        ?: (System.currentTimeMillis() + TimeUnit.DAYS.toMillis(info.daysUntilNextPeriod.toLong()))
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val predictedFormatted = dateFormatter.format(Date(predictedDateMillis))
    val daysText = "${info.daysUntilNextPeriod} ${if (info.daysUntilNextPeriod == 1) "dia" else "dias"}"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenCalendar),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Seu próximo período",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "em",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = daysText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "(Prev. $predictedFormatted)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.68f)
                )
            }

            Surface(
                onClick = onOpenCalendar,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = "Ver calendário completo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Calendário",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentCycleHeroCard(
    info: CycleInfo,
    onPeriodStarted: () -> Unit
) {
    val phaseColor = getPhaseColor(info.currentPhase)
    val totalDays = info.totalCycleDays.coerceAtLeast(1)
    val currentDay = info.currentDayOfCycle.coerceIn(1, totalDays)
    val progress = currentDay.toFloat() / totalDays.toFloat()

    val infoText = when {
        info.currentPhase == CyclePhase.MENSTRUAL -> {
            "Faltam ${info.daysRemainingInPhase} ${if (info.daysRemainingInPhase == 1) "dia" else "dias"} para acabar"
        }
        info.isFertileWindow -> {
            "Você está no período fértil! 💕"
        }
        info.daysUntilFertileWindow > 0 -> {
            "Faltam ${info.daysUntilFertileWindow} ${if (info.daysUntilFertileWindow == 1) "dia" else "dias"} para o período fértil"
        }
        info.daysUntilPms > 0 -> {
            "Faltam ${info.daysUntilPms} ${if (info.daysUntilPms == 1) "dia" else "dias"} para a TPM"
        }
        else -> {
            "Faltam ${info.daysUntilNextPeriod} ${if (info.daysUntilNextPeriod == 1) "dia" else "dias"} para a menstruação"
        }
    }

    ElaSurfaceCard(cornerRadius = 24.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CycleProgressRing(
                    progress = progress,
                    size = 118.dp,
                    strokeWidth = 12.dp,
                    gradientColors = listOf(phaseColor, LavenderAccent),
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Dia",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$currentDay",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "de $totalDays",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Seu ciclo atual",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = phaseColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = getPhaseDisplayName(info.currentPhase),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = phaseColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = infoText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (info.daysUntilNextPeriod <= 5 && info.currentPhase != CyclePhase.MENSTRUAL) {
                        Button(
                            onClick = onPeriodStarted,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = "Já desceu? 🩸",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(14.dp))

            CyclePhaseTimeline(currentPhase = info.currentPhase)
        }
    }
}

@Composable
private fun CycleAlertBanner(info: CycleInfo) {
    val bgColor = when {
        info.isPms -> TpmColor.copy(alpha = 0.15f)
        info.isFertileWindow -> FollicularColor.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val accentColor = phaseOnSurfaceColor(
        if (info.isPms) CyclePhase.TPM else CyclePhase.FOLLICULAR
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (info.isPms) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚠️")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TPM chegando — seja paciente 😅",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (info.isFertileWindow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💕")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Período fértil ativo",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyTipCard(
    info: CycleInfo,
    onClick: () -> Unit
) {
    val suggestions = info.suggestions.ifEmpty {
        listOf("Beba água e mantenha uma alimentação equilibrada!")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = themeColor(Amber800, Amber300),
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Dica de hoje",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                suggestions.forEach { tip ->
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyView(onOpenCycleConfig: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ElaSurfaceCard(cornerRadius = 28.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Cadastre seu ciclo para começar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Acompanhe suas fases, previsões e receba dicas personalizadas todos os dias.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onOpenCycleConfig,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Configurar Ciclo ❤️",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

fun getPhaseDisplayName(phase: CyclePhase): String {
    return when (phase) {
        CyclePhase.MENSTRUAL -> "Período Menstrual"
        CyclePhase.FOLLICULAR -> "Fase Folicular"
        CyclePhase.OVULATION -> "Ovulação"
        CyclePhase.LUTEAL -> "Fase Lútea"
        CyclePhase.TPM -> "TPM"
    }
}

@Composable
fun getPhaseColor(phase: CyclePhase): Color {
    return when (phase) {
        CyclePhase.MENSTRUAL -> MenstrualColor
        CyclePhase.FOLLICULAR -> FollicularColor
        CyclePhase.OVULATION -> OvulationColor
        CyclePhase.LUTEAL -> LutealColor
        CyclePhase.TPM -> TpmColor
    }
}

@Preview(showBackground = true)
@Composable
fun HomeEmptyViewPreview() {
    ElaTheme {
        HomeContent(
            state = HomeUiState(isLoading = false),
            onGoToCare = {},
            onOpenCalendar = {},
            onPeriodStarted = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentPreview() {
    ElaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeContent(
                state = HomeUiState(
                    isLoading = false,
                    cycleInfo = CycleInfo(
                        currentPhase = CyclePhase.OVULATION,
                        daysUntilNextPeriod = 12,
                        daysRemainingInPhase = 0,
                        daysUntilFertileWindow = 0,
                        daysUntilPms = 7,
                        isFertileWindow = true,
                        isPms = false,
                        suggestions = listOf("Beba água e mantenha uma alimentação equilibrada!"),
                        hasData = true,
                        currentDayOfCycle = 18,
                        totalCycleDays = 28
                    )
                ),
                onGoToCare = {},
                onOpenCalendar = {},
                onPeriodStarted = {}
            )
        }
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun HomeContentPreviewDark() {
    ElaTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeContent(
                state = HomeUiState(
                    isLoading = false,
                    cycleInfo = CycleInfo(
                        currentPhase = CyclePhase.MENSTRUAL,
                        daysUntilNextPeriod = 25,
                        daysRemainingInPhase = 3,
                        isFertileWindow = false,
                        isPms = false,
                        suggestions = listOf("Oferecer conforto 🛌"),
                        hasData = true,
                        currentDayOfCycle = 3,
                        totalCycleDays = 28
                    )
                ),
                onGoToCare = {},
                onOpenCalendar = {},
                onPeriodStarted = {}
            )
        }
    }
}
