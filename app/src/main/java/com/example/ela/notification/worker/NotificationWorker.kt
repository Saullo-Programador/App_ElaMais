package com.example.ela.notification.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ela.domain.repository.PreferencesRepository
import com.example.ela.notification.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class NotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val preferencesRepository: PreferencesRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "notification_work"
        const val KEY_NOTIFICATION_ID = "notification_id"
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val KEY_TYPE = "type"
        const val KEY_OWNER_ID = "owner_id"
    }

    override suspend fun doWork(): Result {
        val preferences = preferencesRepository.getPreferences().first()
        if (preferences?.notificationsEnabled == false) {
            return Result.success()
        }

        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, 0)
        val title = inputData.getString(KEY_TITLE) ?: return Result.failure()
        val message = inputData.getString(KEY_MESSAGE) ?: return Result.failure()
        val type = inputData.getString(KEY_TYPE) ?: return Result.failure()

        val ownerId = inputData.getLong(KEY_OWNER_ID, -1L)

        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.showNotification(notificationId, title, message, type, ownerId)

        return Result.success()
    }
}