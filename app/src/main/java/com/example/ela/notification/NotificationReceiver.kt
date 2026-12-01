package com.example.ela.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ela.domain.usecase.cycle_record.SaveCycleRecordUseCase
import com.example.ela.notification.scheduler.NotificationScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var saveCycleRecordUseCase: SaveCycleRecordUseCase

    @Inject
    lateinit var notificationScheduler: NotificationScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val notificationId = intent.getIntExtra("notification_id", -1)

        // Fecha a notificação imediatamente após a ação do usuário
        if (notificationId != -1) {
            NotificationHelper(context).cancelNotification(notificationId)
        }

        // goAsync() mantém o receiver vivo enquanto a suspensão termina; sem ele o
        // processo pode ser morto antes de salvar o registro do ciclo.
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_PERIOD_STARTED -> {
                        saveCycleRecordUseCase(System.currentTimeMillis())
                        notificationScheduler.cancelAllMenstruationReminders()
                    }
                    ACTION_NOT_YET -> {
                        // Nada a fazer: a notificação já foi fechada acima.
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_PERIOD_STARTED = "com.example.ela.ACTION_PERIOD_STARTED"
        const val ACTION_NOT_YET = "com.example.ela.ACTION_NOT_YET"
    }
}
