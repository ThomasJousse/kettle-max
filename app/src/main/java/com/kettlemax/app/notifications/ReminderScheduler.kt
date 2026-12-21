package com.kettlemax.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.kettlemax.app.MainActivity
import com.kettlemax.app.R
import com.kettlemax.app.data.preferences.UserPreferencesRepository
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

const val REMINDER_CHANNEL_ID = "kettlemax_reminders"
private const val REMINDER_WORK_NAME = "kettlemax_daily_reminder"

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext)
        val profile = prefs.getProfile()
        if (!profile.remindersEnabled) return Result.success()

        val todayIsoDay = LocalDateTime.now().dayOfWeek.value // 1 = Monday .. 7 = Sunday
        if (todayIsoDay in profile.reminderDays) {
            showReminderNotification(profile.defaultWeightKg)
        }

        // Schedule next day's reminder
        ReminderScheduler.scheduleNext(
            context = applicationContext,
            enabled = true,
            hour = profile.reminderHour,
            minute = profile.reminderMinute
        )
        return Result.success()
    }

    private fun showReminderNotification(weightKg: Double) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ReminderScheduler.ensureChannel(applicationContext)

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val weightText = AdjustableKettlebellEngine.formatKg(weightKg)
        val notification = NotificationCompat.Builder(applicationContext, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Séance Kettle Max du jour")
            .setContentText("Ta kettlebell de $weightText t'attend pour 20 min de renforcement full body !")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(1001, notification)
    }
}

object ReminderScheduler {

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "Rappels d'entraînement",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications locales pour tes jours d'entraînement Kettle Max"
        }
        manager.createNotificationChannel(channel)
    }

    fun scheduleNext(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(REMINDER_WORK_NAME)
            return
        }
        ensureChannel(context)

        val now = LocalDateTime.now()
        var target = now.withHour(hour.coerceIn(0, 23)).withMinute(minute.coerceIn(0, 59)).withSecond(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val delayMs = Duration.between(now, target).toMillis().coerceAtLeast(60_000L)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()

        wm.enqueueUniqueWork(REMINDER_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}
