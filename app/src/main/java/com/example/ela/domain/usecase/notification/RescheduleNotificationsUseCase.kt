package com.example.ela.domain.usecase.notification

import com.example.ela.domain.usecase.cycle.GetCycleUseCase
import com.example.ela.domain.usecase.important_date.GetImportantDatesUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Reagenda todas as notificações após uma mudança nas preferências.
 * As preferências já foram salvas quando este use case é chamado, então os
 * use cases de agendamento leem o novo horário/frequência do repositório.
 */
class RescheduleNotificationsUseCase @Inject constructor(
    private val getImportantDatesUseCase: GetImportantDatesUseCase,
    private val getCycleUseCase: GetCycleUseCase,
    private val scheduleImportantDateNotificationUseCase: ScheduleImportantDateNotificationUseCase,
    private val scheduleCycleNotificationsUseCase: ScheduleCycleNotificationsUseCase
) {
    suspend operator fun invoke() {
        getImportantDatesUseCase().first().forEach { date ->
            scheduleImportantDateNotificationUseCase(
                dateId = date.id,
                title = date.title,
                dateMillis = date.date
            )
        }

        getCycleUseCase().first()?.let { cycle ->
            scheduleCycleNotificationsUseCase(
                cycleId = cycle.id,
                lastPeriodStart = cycle.lastPeriodStart,
                cycleLength = cycle.cycleLength
            )
        }
    }
}
