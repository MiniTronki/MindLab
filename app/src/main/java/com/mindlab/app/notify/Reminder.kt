package com.mindlab.app.notify

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mindlab.app.MainActivity
import com.mindlab.app.MindLabApp
import com.mindlab.app.R
import com.mindlab.app.domain.Analytics
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Programa un aviso diario local. Solo se muestra si ese día aún no has entrenado. */
object ReminderScheduler {
    private const val WORK_NAME = "daily_reminder"

    fun schedule(context: Context, hour: Int) {
        val now = LocalDateTime.now()
        var target = now.toLocalDate().atTime(hour, 0)
        if (!target.isAfter(now)) target = target.plusDays(1)
        val delayMs = Duration.between(now, target).toMillis()
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? MindLabApp ?: return Result.success()
        val real = Analytics.real(app.container.repository.results.first())
        val today = LocalDate.now()
        if (real.any { Analytics.dateOf(it) == today }) return Result.success()

        val notifications = NotificationManagerCompat.from(applicationContext)
        if (!notifications.areNotificationsEnabled()) return Result.success()

        val streak = Analytics.currentStreak(real, today)
        val text = if (streak > 0) {
            "Hoy aún no has entrenado: tu racha de $streak día(s) te espera."
        } else {
            "Un ejercicio al día mantiene la mente en forma. ¿Entrenamos?"
        }
        val intent = Intent(applicationContext, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(applicationContext, MindLabApp.REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("MindLab")
            .setContentText(text)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        try {
            notifications.notify(1001, notification)
        } catch (e: SecurityException) {
            // Sin permiso de notificaciones: no se muestra nada.
        }
        return Result.success()
    }
}
