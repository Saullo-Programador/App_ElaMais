package com.example.ela.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.ela.MainActivity
import com.example.ela.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "ela_notifications_channel"
        const val CHANNEL_NAME = "Notificações Ela+"
        const val CHANNEL_DESCRIPTION = "Lembretes de datas importantes, período fértil e menstruação"

        // IDs de notificação por tipo
        const val NOTIFICATION_TYPE_IMPORTANT_DATE = "important_date"
        const val NOTIFICATION_TYPE_FERTILE_WINDOW = "fertile_window"
        const val NOTIFICATION_TYPE_MENSTRUATION = "menstruation"
        const val NOTIFICATION_TYPE_PERIOD_CHECK = "period_check"

        private const val EXTRA_TYPE = "notification_type"
        private const val EXTRA_OWNER_ID = "notification_owner_id"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(
        notificationId: Int,
        title: String,
        message: String,
        type: String,
        ownerId: Long = -1L
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TYPE, type)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val extras = android.os.Bundle().apply {
            putString(EXTRA_TYPE, type)
            putLong(EXTRA_OWNER_ID, ownerId)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addExtras(extras)

        // Adiciona botões se for verificação de menstruação
        if (type == NOTIFICATION_TYPE_PERIOD_CHECK) {
            val desceuIntent = Intent(context, NotificationReceiver::class.java).apply {
                action = NotificationReceiver.ACTION_PERIOD_STARTED
                putExtra("notification_id", notificationId)
            }
            val desceuPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 100,
                desceuIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val aindaNaoIntent = Intent(context, NotificationReceiver::class.java).apply {
                action = NotificationReceiver.ACTION_NOT_YET
                putExtra("notification_id", notificationId)
            }
            val aindaNaoPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 200,
                aindaNaoIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.addAction(0, "Desceu 🩸", desceuPendingIntent)
            builder.addAction(0, "Ainda não", aindaNaoPendingIntent)
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    fun cancelNotification(notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)
    }

    /** Cancela notificações já exibidas, opcionalmente filtrando pelo registro de origem. */
    fun cancelNotificationsOfType(type: String, ownerId: Long? = null) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        notificationManager.activeNotifications.forEach { statusBarNotification ->
            val extras = statusBarNotification.notification.extras ?: return@forEach
            val matchesType = extras.getString(EXTRA_TYPE) == type
            val matchesOwner = ownerId == null || extras.getLong(EXTRA_OWNER_ID, -1L) == ownerId
            if (matchesType && matchesOwner) {
                notificationManager.cancel(statusBarNotification.tag, statusBarNotification.id)
            }
        }
    }

    /** Cancela todas as notificações já exibidas pelo app. */
    fun cancelAllNotifications() {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        notificationManager.cancelAll()
    }
}