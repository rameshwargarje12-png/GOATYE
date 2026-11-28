package com.htg.yesaid

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object Notifications {

    private const val CHANNEL_ID = "daily_quote"
    private const val LOCK_CHANNEL_ID = "lock_quote"
    private const val DAILY_ID = 1001
    private const val LOCK_ID = 1002

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Daily quote",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "A daily quote from Ye"
                }
            )
        }
        if (manager.getNotificationChannel(LOCK_CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    LOCK_CHANNEL_ID,
                    "Quote on lock screen",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps the current quote on your lock screen"
                    setShowBadge(false)
                }
            )
        }
    }

    fun schedule(context: Context, hour: Int, minute: Int) {
        val now = LocalDateTime.now()
        var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = Duration.between(now, next).toMillis()
        val request = PeriodicWorkRequestBuilder<DailyQuoteWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork("daily_quote", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("daily_quote")
    }

    fun show(context: Context, quote: String) {
        if (!canNotify(context)) return
        NotificationManagerCompat.from(context).notify(DAILY_ID, build(context, quote, ongoing = false))
    }

    fun showLockQuote(context: Context, quote: String) {
        if (!canNotify(context)) return
        NotificationManagerCompat.from(context)
            .notify(LOCK_ID, build(context, quote, ongoing = true, channelId = LOCK_CHANNEL_ID))
    }

    fun cancelLockQuote(context: Context) {
        NotificationManagerCompat.from(context).cancel(LOCK_ID)
    }

    private fun canNotify(context: Context): Boolean {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun build(
        context: Context,
        quote: String,
        ongoing: Boolean,
        channelId: String = CHANNEL_ID
    ): android.app.Notification {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Ye said:")
            .setContentText(quote)
            .setStyle(NotificationCompat.BigTextStyle().bigText(quote))
            .setContentIntent(pending)
            .setAutoCancel(!ongoing)
            .setOngoing(ongoing)
            .setOnlyAlertOnce(ongoing)
            .setSilent(ongoing)
            .setPriority(if (ongoing) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }
}

class DailyQuoteWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        Notifications.show(applicationContext, randomQuote().text)
        return Result.success()
    }
}
