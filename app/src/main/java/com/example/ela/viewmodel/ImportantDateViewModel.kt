package com.example.ela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ela.domain.model.ImportantDate
import com.example.ela.domain.usecase.important_date.GetImportantDatesUseCase
import com.example.ela.domain.usecase.important_date.SaveImportantDateUseCase
import com.example.ela.domain.usecase.important_date.SyncImportantDatesUseCase
import com.example.ela.domain.usecase.notification.ScheduleImportantDateNotificationUseCase
import com.example.ela.ui.screens.importantDate.ImportantDateUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImportantDateViewModel @Inject constructor(
    private val getImportantDatesUseCase: GetImportantDatesUseCase,
    private val saveImportantDateUseCase: SaveImportantDateUseCase,
    private val scheduleImportantDateNotificationUseCase: ScheduleImportantDateNotificationUseCase,
    private val syncImportantDatesUseCase: SyncImportantDatesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ImportantDateUiState())
    val state: StateFlow<ImportantDateUiState> = _state

    init {
        viewModelScope.launch {
            syncImportantDatesUseCase()
            getImportantDatesUseCase().collect {
                _state.value = ImportantDateUiState(it)
            }
        }
    }

    fun save(date: ImportantDate) {
        viewModelScope.launch {
            saveImportantDateUseCase(date)

            // O Room gera o ID quando date.id == 0. Busca o registro salvo para agendar
            // com o mesmo ID usado em edições/exclusões posteriores.
            val savedId = if (date.id > 0) {
                date.id
            } else {
                getImportantDatesUseCase().first()
                    .firstOrNull { it.title == date.title && it.date == date.date }?.id
                    ?: System.currentTimeMillis()
            }

            // Agenda notificações para a data importante
            scheduleImportantDateNotificationUseCase(
                dateId = savedId,
                title = date.title,
                dateMillis = date.date
            )
        }
    }
}
