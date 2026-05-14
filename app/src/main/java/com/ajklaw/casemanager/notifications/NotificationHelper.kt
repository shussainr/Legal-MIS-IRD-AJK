package com.ajklaw.casemanager.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.ajklaw.casemanager.MainActivity
import com.ajklaw.casemanager.R
import java.util.concurrent.TimeUnit

class NotificationHelper(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "case_reminders"
        const val CHANNEL_NAME = "Hearing Reminders"
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for upcoming case hearings"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(caseId: Long, caseTitle: String, hearingTime: Long, reminderMinutes: Int) {
        val delay = (hearingTime - System.currentTimeMillis()) - TimeUnit.MINUTES.toMillis(reminderMinutes.toLong())
        if (delay <= 0) return

        val data = Data.Builder()
            .putLong("caseId", caseId)
            .putString("caseTitle", caseTitle)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "reminder_$caseId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelReminder(caseId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("reminder_$caseId")
    }

    @SuppressLint("MissingPermission")
    fun showNotification(caseTitle: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Upcoming Hearing")
            .setContentText("Case: $caseTitle is starting soon.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val caseTitle = inputData.getString("caseTitle") ?: "Case Reminder"
        NotificationHelper(applicationContext).showNotification(caseTitle)
        return Result.success()
    }
}
