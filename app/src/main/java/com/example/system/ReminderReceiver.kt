package com.example.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.R
import com.example.data.local.VowDatabase
import com.example.model.NotificationSettings
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

const val VOW_NOTIFICATION_CHANNEL_ID = "vow_daily_wellness"
private const val WORK_DAILY_REMINDER = "vow_daily_8pm_reminder"
private const val WORK_MOTIVATION = "vow_motivation_prompt"
private const val WORK_ACTIVITY = "vow_activity_alert"

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra("title") ?: "Daily Wellness Check-In"
        val message = intent?.getStringExtra("message")
            ?: "Take 60 seconds to log your mood, sleep, and complete your remaining VOW goals."
        ReminderScheduler.showNotification(context, title, message)
    }
}

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val kind = inputData.getString("kind") ?: "daily"
        return try {
            when (kind) {
                "daily" -> {
                    val goals = runCatching {
                        VowDatabase.getInstance(applicationContext).wellnessGoalDao().observeGoals().first()
                    }.getOrDefault(emptyList())
                    val remaining = goals.count { it.progress < it.target }
                    val msg = if (remaining > 0) {
                        "You have $remaining daily goal${if (remaining == 1) "" else "s"} still open. Log a quick check-in before bed."
                    } else {
                        "All goals checked off today! Record your reflection to lock in your DWI."
                    }
                    ReminderScheduler.showNotification(applicationContext, "8:00 PM Wellness Check-In", msg, 8001)
                }
                "motivation" -> {
                    ReminderScheduler.showNotification(
                        applicationContext,
                        "Midday VOW Moment",
                        "Take three slow breaths and step away from your screen for 2 minutes.",
                        8002
                    )
                }
                "activity" -> {
                    ReminderScheduler.showNotification(
                        applicationContext,
                        "Movement Nudge",
                        "A 10-minute walk boosts Mind and Body pillars by up to +18 DWI points.",
                        8003
                    )
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

object ReminderScheduler {
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                VOW_NOTIFICATION_CHANNEL_ID,
                "VOW Wellness Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily 8:00 PM goal check-ins, motivation prompts, and activity alerts."
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun delayUntilHour(hourOfDay: Int, minute: Int = 0): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (target.timeInMillis - now.timeInMillis).coerceAtLeast(TimeUnit.MINUTES.toMillis(1))
    }

    fun applySettings(context: Context, settings: NotificationSettings) {
        ensureChannel(context)
        val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return

        if (settings.dailyReminder) {
            val req = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayUntilHour(20, 0), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("kind" to "daily"))
                .build()
            wm.enqueueUniquePeriodicWork(WORK_DAILY_REMINDER, ExistingPeriodicWorkPolicy.UPDATE, req)
        } else {
            wm.cancelUniqueWork(WORK_DAILY_REMINDER)
        }

        if (settings.motivation) {
            val req = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayUntilHour(12, 30), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("kind" to "motivation"))
                .build()
            wm.enqueueUniquePeriodicWork(WORK_MOTIVATION, ExistingPeriodicWorkPolicy.UPDATE, req)
        } else {
            wm.cancelUniqueWork(WORK_MOTIVATION)
        }

        if (settings.activity) {
            val req = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayUntilHour(16, 0), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("kind" to "activity"))
                .build()
            wm.enqueueUniquePeriodicWork(WORK_ACTIVITY, ExistingPeriodicWorkPolicy.UPDATE, req)
        } else {
            wm.cancelUniqueWork(WORK_ACTIVITY)
        }
    }

    fun scheduleDailyReminder(context: Context, enabled: Boolean) {
        applySettings(context, NotificationSettings(dailyReminder = enabled, motivation = enabled, activity = enabled))
    }

    fun showNotification(context: Context, title: String, message: String, notificationId: Int = 8001) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val notification = NotificationCompat.Builder(context, VOW_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
