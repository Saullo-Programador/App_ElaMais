package com.example.ela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ela.domain.model.Cycle
import com.example.ela.domain.usecase.care.ResetCompletedActionsUseCase
import com.example.ela.domain.usecase.care.SaveCareActionUseCase
import com.example.ela.domain.usecase.cycle.GetCycleUseCase
import com.example.ela.domain.usecase.cycle.SaveCycleUseCase
import com.example.ela.domain.usecase.notification.ScheduleCycleNotificationsUseCase
import com.example.ela.ui.screens.cycle.CycleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CycleViewModel @Inject constructor(
    private val getCycleUseCase: GetCycleUseCase,
    private val saveCycleUseCase: SaveCycleUseCase,
    private val scheduleCycleNotificationsUseCase: ScheduleCycleNotificationsUseCase,
    private val resetCompletedActionsUseCase: ResetCompletedActionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CycleUiState())
    val state: StateFlow<CycleUiState> = _state

    init {
        loadCycle()
    }

    private fun loadCycle() {
        viewModelScope.launch {
            getCycleUseCase().collect {
                _state.value = _state.value.copy(cycle = it)
            }
        }
    }

    fun saveCycle(cycle: Cycle) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isSaving = true)

                saveCycleUseCase(cycle)

                // Resetar marcações de cuidados ao iniciar novo ciclo
                resetCompletedActionsUseCase()

                // O Room gera o ID quando cycle.id == 0; usa o ID salvo para que
                // cancelamentos futuros encontrem os trabalhos agendados.
                val savedId = if (cycle.id > 0) {
                    cycle.id
                } else {
                    getCycleUseCase().first()?.id?.takeIf { it > 0 }
                        ?: System.currentTimeMillis()
                }

                // Agenda notificações para período fértil e menstruação
                scheduleCycleNotificationsUseCase(
                    cycleId = savedId,
                    lastPeriodStart = cycle.lastPeriodStart,
                    cycleLength = cycle.cycleLength
                )

                _state.value = _state.value.copy(
                    isSaving = false,
                    success = "Configurações de ciclo salvas com sucesso! ✨"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = e.message
                )
            }
        }
    }

    fun clearMessage() {
        _state.value = _state.value.copy(
            success = null,
            error = null
        )
    }
}
