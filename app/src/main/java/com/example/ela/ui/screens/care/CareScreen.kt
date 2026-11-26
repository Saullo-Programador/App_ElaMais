package com.example.ela.ui.screens.care

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ela.domain.model.CareAction
import com.example.ela.domain.model.CyclePhase
import com.example.ela.ui.components.ElaSurfaceCard
import com.example.ela.ui.components.ErrorView
import com.example.ela.ui.components.InputComponent
import com.example.ela.ui.components.LoadingView
import com.example.ela.ui.theme.*
import com.example.ela.viewmodel.CareActionViewModel

@Composable
fun CareScreen(
    phase: CyclePhase,
    viewModel: CareActionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(phase) {
        viewModel.load(phase)
    }

    CareScreenContent(
        state = state,
        onToggle = viewModel::toggleDone,
        onSave = viewModel::save
    )
}

@Composable
fun CareScreenContent(
    state: CareActionUiState,
    onToggle: (CareAction) -> Unit,
    onSave: (CareAction) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                state.isLoading -> LoadingView()
                state.error != null -> ErrorView(state.error)
                else -> CareContent(
                    phase = state.phase,
                    actions = state.actions,
                    onToggle = onToggle,
                    onSave = onSave
                )
            }
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CareContent(
    phase: CyclePhase?,
    actions: List<CareAction>,
    onToggle: (CareAction) -> Unit,
    onSave: (CareAction) -> Unit
) {
    val phaseColor = getPhaseColor(phase)
    val gradientColors = listOf(
        phaseColor.copy(alpha = 0.90f),
        MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
    )

    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = "Cuidados",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Rotina personalizada para sua fase atual",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                // Hero Card com gradiente suave da fase
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(brush = Brush.linearGradient(gradientColors))
                            .padding(20.dp)
                    ) {
                        Column {
                            val phaseEmoji = when (phase) {
                                CyclePhase.MENSTRUAL -> "🩸"
                                CyclePhase.FOLLICULAR -> "🌱"
                                CyclePhase.OVULATION -> "💕"
                                CyclePhase.LUTEAL -> "🌙"
                                CyclePhase.TPM -> "😅"
                                null -> "✨"
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "$phaseEmoji Fase Atual",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = getPhaseTitle(phase),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = getPhaseDescription(phase),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            val completedCount = actions.count { it.isCompleted }
                            val totalCount = actions.size
                            val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.30f),
                                    gapSize = 0.dp,
                                    drawStopIndicator = {}
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "$completedCount/$totalCount",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (actions.isEmpty()) {
                item {
                    ElaSurfaceCard(cornerRadius = 20.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Nenhum cuidado para esta fase",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Toque no + para adicionar seu primeiro cuidado personalizado.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(actions) { action ->
                    CareItem(
                        action = action,
                        phaseColor = phaseColor,
                        onToggle = { onToggle(action) }
                    )
                }
            }

            item {
                // Card "Dica extra" inspirado na tela Cuidados de referência
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dica extra",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = getExtraTip(phase),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Adicionar novos Cuidados")
        }
    }

    if (showAddDialog) {
        AddCareDialog(
            onDismiss = { showAddDialog = false },
            onSave = { care ->
                onSave(care)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCareDialog(
    onDismiss: () -> Unit,
    onSave: (CareAction) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPhase by remember { mutableStateOf(CyclePhase.MENSTRUAL) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Novo Cuidados",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                InputComponent(
                    value = title,
                    onValueChange = { title = it },
                    label = "Título",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                InputComponent(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descrição (opcional)",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    InputComponent(
                        value = getPhaseTitle(selectedPhase),
                        onValueChange = {},
                        readOnly = true,
                        label = "Fase do ciclo",
                        trailingIcon = Icons.Default.ArrowDropDown,
                        trailingIconDescription = "Selecionar fase",
                        onTrailingIconClick = { expanded = !expanded },
                        modifier = Modifier
                            .menuAnchor(
                                type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                enabled = true
                            )
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        CyclePhase.entries.forEach { phase ->
                            DropdownMenuItem(
                                text = { Text(getPhaseTitle(phase)) },
                                onClick = {
                                    selectedPhase = phase
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            CareAction(
                                id = 0,
                                title = title,
                                description = description,
                                phase = selectedPhase,
                                isCompleted = false
                            )
                        )
                    }
                }
            ) {
                Text("Salvar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun CareItem(
    action: CareAction,
    phaseColor: Color,
    onToggle: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (action.isCompleted)
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        else
            MaterialTheme.colorScheme.surface,
        label = "background"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(
            width = 1.dp,
            color = if (action.isCompleted) {
                phaseColor.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (action.isCompleted) 0.dp else 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (action.isCompleted) phaseColor
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    )
                    .border(
                        width = if (action.isCompleted) 0.dp else 1.5.dp,
                        color = if (action.isCompleted) Color.Transparent else phaseColor.copy(alpha = 0.5f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (action.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (action.isCompleted) TextDecoration.LineThrough else null,
                    color = if (action.isCompleted)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    else
                        MaterialTheme.colorScheme.onSurface
                )

                if (action.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = action.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (action.isCompleted) 0.45f else 0.85f
                        ),
                        textDecoration = if (action.isCompleted) TextDecoration.LineThrough else null
                    )
                }
            }
        }
    }
}

@Composable
fun getPhaseTitle(phase: CyclePhase?): String {
    return when (phase) {
        CyclePhase.MENSTRUAL -> "Período Menstrual"
        CyclePhase.FOLLICULAR -> "Fase Folicular"
        CyclePhase.OVULATION -> "Ovulação"
        CyclePhase.LUTEAL -> "Fase Lútea"
        CyclePhase.TPM -> "TPM"
        null -> "Cuidados"
    }
}

@Composable
fun getPhaseDescription(phase: CyclePhase?): String {
    return when (phase) {
        CyclePhase.MENSTRUAL -> "Momento de cuidar de si. Priorize descanso e conforto."
        CyclePhase.FOLLICULAR -> "Energia renovada! Ótimo momento para novos projetos."
        CyclePhase.OVULATION -> "Seu pico de energia e fertilidade. Aproveite!"
        CyclePhase.LUTEAL -> "Fase de integração. Organize e planeje."
        CyclePhase.TPM -> "Seja gentil com você mesma. Cuide do seu bem-estar."
        null -> "Complete as ações para cuidar de você"
    }
}

private fun getExtraTip(phase: CyclePhase?): String {
    return when (phase) {
        CyclePhase.MENSTRUAL -> "Bolsas térmicas e chás mornos ajudam a aliviar desconfortos."
        CyclePhase.FOLLICULAR -> "Aproveite a disposição para experimentar novas atividades!"
        CyclePhase.OVULATION -> "Mantenha-se hidratada e valorize momentos de conexão."
        CyclePhase.LUTEAL -> "Exercícios leves ajudam a reduzir o estresse e melhorar o sono!"
        CyclePhase.TPM -> "Reserve um momento de pausa só para você hoje."
        null -> "Exercícios leves ajudam a reduzir o estresse!"
    }
}

@Composable
fun getPhaseColor(phase: CyclePhase?): Color {
    return when (phase) {
        CyclePhase.MENSTRUAL -> MenstrualColor
        CyclePhase.FOLLICULAR -> FollicularColor
        CyclePhase.OVULATION -> OvulationColor
        CyclePhase.LUTEAL -> LutealColor
        CyclePhase.TPM -> TpmColor
        null -> Lavender500
    }
}

@Preview(showBackground = true)
@Composable
fun CareScreenPreview() {
    ElaTheme {
        CareScreenContent(
            state = CareActionUiState(
                phase = CyclePhase.MENSTRUAL,
                actions = listOf(
                    CareAction(1, "Beber Água", "Mantenha-se hidratada", CyclePhase.MENSTRUAL, false),
                    CareAction(2, "Descansar", "Dê um tempo para o seu corpo", CyclePhase.MENSTRUAL, true),
                    CareAction(3, "Comer chocolate", "Você merece 🍫", CyclePhase.MENSTRUAL, false)
                )
            ),
            onToggle = {},
            onSave = {}
        )
    }
}
