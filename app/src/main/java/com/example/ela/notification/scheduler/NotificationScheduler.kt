package com.example.ela.notification.scheduler

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.ela.domain.model.Preferences
import com.example.ela.notification.NotificationHelper
import com.example.ela.notification.worker.NotificationWorker
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class NotificationScheduler(private val context: Context) {

    companion object {
        // Tipos de notificação
        const val TYPE_IMPORTANT_DATE = "important_date"
        const val TYPE_FERTILE_WINDOW = "fertile_window"
        const val TYPE_MENSTRUATION = "menstruation"
        const val TYPE_PERIOD_CHECK = "period_check"

        // Antecedência das notificações
        const val DAYS_BEFORE_3 = 3L
        const val DAYS_BEFORE_1 = 1L
        const val DAYS_BEFORE_0 = 0L

        private const val TAG_PREFIX = "notification_"
    }

    private val workManager = WorkManager.getInstance(context)
    private val notificationHelper = NotificationHelper(context)

    /** Tag compartilhada por todos os trabalhos, usada para cancelamento global. */
    private val allWorkTag = NotificationWorker.WORK_NAME

    private fun ownerTag(type: String, ownerId: Long) = "$TAG_PREFIX${type}_$ownerId"

    /**
     * Agenda notificações para uma data importante
     * Notifica 3 dias antes, 1 dia antes e no dia
     */
    fun scheduleImportantDateNotification(
        dateId: Long,
        title: String,
        dateMillis: Long,
        preferences: Preferences
    ) {
        val baseDate = Instant.ofEpochMilli(dateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        // Cancela notificações existentes antes de criar as novas
        cancelImportantDateNotifications(dateId)

        scheduleNotification(
            notificationId = generateNotificationId(dateId, TYPE_IMPORTANT_DATE, DAYS_BEFORE_3),
            title = title,
            message = "$title em 3 dias",
            type = TYPE_IMPORTANT_DATE,
            sourceId = dateId,
            targetDate = baseDate.minusDays(DAYS_BEFORE_3),
            preferences = preferences
        )

        scheduleNotification(
            notificationId = generateNotificationId(dateId, TYPE_IMPORTANT_DATE, DAYS_BEFORE_1),
            title = title,
            message = "$title amanhã",
            type = TYPE_IMPORTANT_DATE,
            sourceId = dateId,
            targetDate = baseDate.minusDays(DAYS_BEFORE_1),
            preferences = preferences
        )

        scheduleNotification(
            notificationId = generateNotificationId(dateId, TYPE_IMPORTANT_DATE, DAYS_BEFORE_0),
            title = title,
            message = "$title é hoje!",
            type = TYPE_IMPORTANT_DATE,
            sourceId = dateId,
            targetDate = baseDate,
            preferences = preferences
        )
    }

    /**
     * Agenda notificações para período fértil
     * Calcula o período fértil baseado no ciclo e agenda notificações
     */
    fun scheduleFertileWindowNotifications(
        cycleId: Long,
        lastPeriodStart: Long,
        cycleLength: Int,
        preferences: Preferences
    ) {
        val periodStart = Instant.ofEpochMilli(lastPeriodStart)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        // Calcula período fértil (geralmente 14 dias antes da próxima menstruação)
        val fertileWindowStart = periodStart.plusDays((cycleLength - 16).toLong())

        cancelFertileWindowNotifications(cycleId)

        scheduleNotification(
            notificationId = generateNotificationId(cycleId, TYPE_FERTILE_WINDOW, DAYS_BEFORE_3),
            title = "Período Fértil",
            message = "Seu período fértil começa em 3 dias",
            type = TYPE_FERTILE_WINDOW,
            sourceId = cycleId,
            targetDate = fertileWindowStart.minusDays(DAYS_BEFORE_3),
            preferences = preferences
        )

        scheduleNotification(
            notificationId = generateNotificationId(cycleId, TYPE_FERTILE_WINDOW, DAYS_BEFORE_1),
            title = "Período Fértil",
            message = "Seu período fértil começa amanhã",
            type = TYPE_FERTILE_WINDOW,
            sourceId = cycleId,
            targetDate = fertileWindowStart.minusDays(DAYS_BEFORE_1),
            preferences = preferences
        )

        scheduleNotification(
            notificationId = generateNotificationId(cycleId, TYPE_FERTILE_WINDOW, DAYS_BEFORE_0),
            title = "Período Fértil",
            message = "Você está no período fértil!",
            type = TYPE_FERTILE_WINDOW,
            sourceId = cycleId,
            targetDate = fertileWindowStart,
            preferences = preferences
        )
    }

    /**
     * Agenda notificações para menstruação
     * Notifica 3 dias antes, 1 dia antes e no primeiro dia
     */
    fun scheduleMenstruationNotifications(
        cycleId: Long,
        lastPeriodStart: Long,
        cycleLength: Int,
        preferences: Preferences
    ) {
        val periodStart = Instant.ofEpochMilli(lastPeriodStart)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        val nextPeriodStart = periodStart.plusDays(cycleLength.toLong())

        cancelMenstruationNotifications(cycleId)

        scheduleNotification(
            notificationId = generateNotificationId(cycleId, TYPE_MENSTRUATION, DAYS_BEFORE_3),
            title = "Menstruação",
            message = "Sua menstruação deve começar em 3 dias",
            type = TYPE_MENSTRUATION,
            sourceId = cycleId,
            targetDate = nextPeriodStart.minusDays(DAYS_BEFORE_3),
            preferences = preferences
        )

        scheduleNotification(
            notificationId = generateNotificationId(cycleId, TYPE_MENSTRUATION, DAYS_BEFORE_1),
            title = "Menstruação",
            message = "Sua menstruação deve começar amanhã",
            type = TYPE_MENSTRUATION,
            sourceId = cycleId,
            targetDate = nextPeriodStart.minusDays(DAYS_BEFORE_1),
            preferences = preferences
        )

        scheduleNotification(
            notificationId = generateNotificationId(cycleId, TYPE_MENSTRUATION, DAYS_BEFORE_0),
            title = "Menstruação",
            message = "Sua menstruação deve começar hoje",
            type = TYPE_MENSTRUATION,
            sourceId = cycleId,
            targetDate = nextPeriodStart,
            preferences = preferences
        )

        // Agenda verificações diárias (3x ao dia) perto da data
        schedulePeriodCheckNotifications(cycleId, nextPeriodStart, preferences)
    }

    /**
     * Agenda verificações de "Já desceu?" respeitando as preferências da usuária
     */
    private fun schedulePeriodCheckNotifications(
        cycleId: Long,
        nextPeriodStart: LocalDate,
        preferences: Preferences
    ) {
        val daysToCheck = listOf(-2L, -1L, 0L, 1L) // 2 dias antes até 1 dia depois
        val (baseHour, baseMinute) = parseNotificationTime(preferences.notificationsTime)

        // Usamos o número de vezes configurado, garantindo pelo menos 3 para este alerta importante
        val timesPerDay = preferences.timesPerDay.coerceAtLeast(3)
        val intervalHours = 15 / timesPerDay

        daysToCheck.forEach { dayOffset ->
            val targetDate = nextPeriodStart.plusDays(dayOffset)

            for (i in 0 until timesPerDay) {
                val now = LocalDateTime.now()
                val scheduledTime = targetDate.atTime(baseHour, baseMinute)
                    .plusHours((i * intervalHours).toLong())

                if (scheduledTime.isAfter(now)) {
                    val delay = Duration.between(now, scheduledTime).toMillis()
                    val notificationId = generateNotificationId(cycleId, TYPE_PERIOD_CHECK, dayOffset) + (i * 10)

                    val inputData = Data.Builder()
                        .putInt(NotificationWorker.KEY_NOTIFICATION_ID, notificationId)
                        .putString(NotificationWorker.KEY_TITLE, "Ela+")
                        .putString(NotificationWorker.KEY_MESSAGE, "Já desceu por aí? 🩸")
                        .putString(NotificationWorker.KEY_TYPE, TYPE_PERIOD_CHECK)
                        .putLong(NotificationWorker.KEY_OWNER_ID, cycleId)
                        .build()

                    val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .setInputData(inputData)
                        .addTag(allWorkTag)
                        .addTag("$TAG_PREFIX$TYPE_PERIOD_CHECK")
                        .addTag(ownerTag(TYPE_PERIOD_CHECK, cycleId))
                        .build()

                    workManager.enqueueUniqueWork(
                        "${NotificationWorker.WORK_NAME}_period_check_$notificationId",
                        ExistingWorkPolicy.REPLACE,
                        workRequest
                    )
                }
            }
        }
    }

    /**
     * Agenda uma única notificação em cada horário configurado.
     * O tipo e o id de origem são enviados ao worker: sem KEY_TYPE o worker falha e a
     * notificação nunca é exibida.
     */
    private fun scheduleNotification(
        notificationId: Int,
        title: String,
        message: String,
        type: String,
        sourceId: Long,
        targetDate: LocalDate,
        preferences: Preferences
    ) {
        val now = LocalDateTime.now()
        val (hour, minute) = parseNotificationTime(preferences.notificationsTime)

        // Intervalo entre notificações se for mais de uma vez ao dia (ex: a cada 4 horas)
        val intervalHours = if (preferences.timesPerDay > 1) 12 / preferences.timesPerDay else 0

        for (i in 0 until preferences.timesPerDay) {
            val scheduledTime = targetDate.atTime(hour, minute).plusHours((i * intervalHours).toLong())

            if (scheduledTime.isBefore(now)) continue

            val delay = Duration.between(now, scheduledTime).toMillis()
            val currentNotificationId = notificationId + i

            val inputData = Data.Builder()
                .putInt(NotificationWorker.KEY_NOTIFICATION_ID, currentNotificationId)
                .putString(NotificationWorker.KEY_TITLE, title)
                .putString(NotificationWorker.KEY_MESSAGE, message)
                .putString(NotificationWorker.KEY_TYPE, type)
                .putLong(NotificationWorker.KEY_OWNER_ID, sourceId)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(inputData)
                .addTag(allWorkTag)
                .addTag("$TAG_PREFIX$type")
                .addTag(ownerTag(type, sourceId))
                .build()

            workManager.enqueueUniqueWork(
                "${NotificationWorker.WORK_NAME}_$currentNotificationId",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }

    private fun parseNotificationTime(value: String): Pair<Int, Int> {
        val parts = value.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return hour to minute
    }

    /**
     * Cancela todas as notificações relacionadas à menstruação (lembretes e verificações)
     */
    fun cancelAllMenstruationReminders() {
        workManager.cancelAllWorkByTag("$TAG_PREFIX$TYPE_MENSTRUATION")
        workManager.cancelAllWorkByTag("$TAG_PREFIX$TYPE_PERIOD_CHECK")
        notificationHelper.cancelNotificationsOfType(TYPE_MENSTRUATION)
        notificationHelper.cancelNotificationsOfType(TYPE_PERIOD_CHECK)
    }

    /** Cancela notificações de uma data importante */
    fun cancelImportantDateNotifications(dateId: Long) {
        cancelNotificationsForType(dateId, TYPE_IMPORTANT_DATE)
    }

    /** Cancela notificações do período fértil */
    fun cancelFertileWindowNotifications(cycleId: Long) {
        cancelNotificationsForType(cycleId, TYPE_FERTILE_WINDOW)
    }

    /** Cancela notificações de menstruação */
    fun cancelMenstruationNotifications(cycleId: Long) {
        cancelNotificationsForType(cycleId, TYPE_MENSTRUATION)
        cancelNotificationsForType(cycleId, TYPE_PERIOD_CHECK)
    }

    private fun cancelNotificationsForType(id: Long, type: String) {
        // Cancela trabalhos pendentes e notificações já exibidas daquele registro
        workManager.cancelAllWorkByTag(ownerTag(type, id))
        notificationHelper.cancelNotificationsOfType(type, id)
    }

    /**
     * Cancela todas as notificações (pendentes e já exibidas).
     */
    fun cancelAllNotifications() {
        workManager.cancelAllWorkByTag(allWorkTag)
        notificationHelper.cancelAllNotifications()
    }

    /**
     * Gera ID único para notificação baseado no ID original, tipo e dias de antecedência
     */
    private fun generateNotificationId(id: Long, type: String, daysBefore: Long): Int {
        return when (type) {
            TYPE_IMPORTANT_DATE -> (id * 100 + daysBefore).toInt()
            TYPE_FERTILE_WINDOW -> (id * 1000 + 100 + daysBefore).toInt()
            TYPE_MENSTRUATION -> (id * 1000 + 200 + daysBefore).toInt()
            TYPE_PERIOD_CHECK -> (id * 1000 + 300 + (daysBefore + 10)).toInt()
            else -> id.toInt()
        }
    }
}
