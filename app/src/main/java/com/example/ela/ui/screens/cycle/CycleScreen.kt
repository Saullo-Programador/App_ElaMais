package com.example.ela.ui.screens.cycle

import android.util.Log
import com.example.ela.BuildConfig
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ela.domain.model.Cycle
import com.example.ela.ui.components.ButtonComponent
import com.example.ela.ui.components.ElaSurfaceCard
import com.example.ela.ui.components.InputComponent
import com.example.ela.ui.components.LoadingView
import com.example.ela.ui.theme.ElaTheme
import com.example.ela.viewmodel.CycleViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleScreen(
    viewModel: CycleViewModel = hiltViewModel(),
    onOpenHistory: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.success, state.error) {
        state.success?.let {
            scope.launch {
                snackbarHostState.showSnackbar(message = it)
                viewModel.clearMessage()
            }
        }
        state.error?.let {
            scope.launch {
                snackbarHostState.showSnackbar(message = it)
                viewModel.clearMessage()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Configurar Ciclo",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Personalize seu ciclo para previsões mais precisas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            CycleContent(
                state = state,
                onSave = { cycle ->
                    viewModel.saveCycle(cycle)
                },
                onOpenHistory = onOpenHistory
            )
            if (state.isSaving) {
                LoadingView()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleContent(
    state: CycleUiState,
    onSave: (Cycle) -> Unit,
    onOpenHistory: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var cycleLength by remember { mutableStateOf(state.cycle?.cycleLength?.toString() ?: "28") }
    var periodLength by remember { mutableStateOf(state.cycle?.periodLength?.toString() ?: "5") }
    var lastPeriodStart by remember { mutableLongStateOf(state.cycle?.lastPeriodStart ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    var dateText by remember {
        mutableStateOf(
            dateFormatter.format(Date(lastPeriodStart))
        )
    }

    // Atualiza campos quando o ciclo é carregado
    LaunchedEffect(state.cycle) {
        state.cycle?.let {
            cycleLength = it.cycleLength.toString()
            periodLength = it.periodLength.toString()
            lastPeriodStart = it.lastPeriodStart
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Resumo visual rápido em dois cards blush
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CycleStatPill(
                label = "Duração do ciclo",
                value = "${cycleLength.ifBlank { "28" }} dias",
                modifier = Modifier.weight(1f)
            )
            CycleStatPill(
                label = "Menstruação",
                value = "${periodLength.ifBlank { "5" }} dias",
                modifier = Modifier.weight(1f)
            )
        }

        // Formulário principal em card branco suave
        ElaSurfaceCard(cornerRadius = 24.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                InputComponent(
                    value = cycleLength,
                    onValueChange = { cycleLength = it.filter { char -> char.isDigit() } },
                    label = "Duração do ciclo (dias)",
                    placeholder = "28",
                    supportingText = "Geralmente entre 21-35 dias",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )

                InputComponent(
                    value = periodLength,
                    onValueChange = { periodLength = it.filter { char -> char.isDigit() } },
                    label = "Duração da menstruação (dias)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = "Geralmente entre 2-7 dias"
                )

                InputComponent(
                    value = dateFormatter.format(Date(lastPeriodStart)),
                    onValueChange = { input ->
                        val numberOnly = input.filter { it.isDigit() }
                        val limited = numberOnly.take(8)

                        dateText = when {
                            limited.length <= 2 -> limited
                            limited.length <= 4 -> "${limited.substring(0, 2)}/${limited.substring(2)}"
                            else -> "${limited.substring(0, 2)}/${limited.substring(2, 4)}/${limited.substring(4)}"
                        }
                        if (dateText.length == 10) {
                            try {
                                val date = dateFormatter.parse(dateText)
                                if (date != null) {
                                    lastPeriodStart = date.time
                                }
                            } catch (e: Exception) {
                                if (BuildConfig.DEBUG) Log.e("ERRO_DATA", "Data inválida, mantém o texto digitado: $e")
                            }
                        }
                    },
                    label = "Início da última menstruação",
                    placeholder = "dd/MM/yyyy",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = Icons.Default.DateRange,
                    trailingIconDescription = "Selecionar data",
                    onTrailingIconClick = { showDatePicker = true }
                )
            }
        }

        ButtonComponent(
            onClick = {
                val cycleLen = cycleLength.toIntOrNull() ?: 28
                val periodLen = periodLength.toIntOrNull() ?: 5

                val cycle = Cycle(
                    id = state.cycle?.id ?: 0,
                    cycleLength = cycleLen,
                    periodLength = periodLen,
                    lastPeriodStart = lastPeriodStart
                )
                onSave(cycle)
            },
            shape = RoundedCornerShape(18.dp),
            text = "Salvar Configurações",
            textColor = Color.White,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .height(56.dp)
                .fillMaxWidth()
        )

        // Atalho para Histórico de Ciclos
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenHistory),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Histórico de Ciclos",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Veja e gerencie os seus ciclos registrados",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = lastPeriodStart
        )

        DatePickerDialog(
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDate ->
                            lastPeriodStart = selectedDate
                            dateText = dateFormatter.format(Date(selectedDate))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    }
}

@Composable
private fun CycleStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CycleScreenPreview() {
    ElaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CycleContent(
                state = CycleUiState(),
                onSave = {},
                onOpenHistory = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CycleContentPreview() {
    ElaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CycleContent(
                state = CycleUiState(),
                onSave = {}
            )
        }
    }
}
