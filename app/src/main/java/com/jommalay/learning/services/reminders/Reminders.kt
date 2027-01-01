package com.jommalay.learning.services.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.jommalay.learning.JomMalayApp
import com.jommalay.learning.MainActivity
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.AppSettings
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** A daily reminder that comes from the phone itself. Nothing is sent over the internet. */
object Reminders {
    private const val CHANNEL = "daily_reminder"
    private const val NOTIFICATION_ID = 1

    fun hasPermission(context: Context): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

    /** Sets the next alarm, or removes it. Android may deliver it a few minutes late to save battery. */
    fun schedule(context: Context, settings: AppSettings) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_REMIND),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarms.cancel(intent)
        if (!settings.reminderOn) return
        val time = nextTime(ZonedDateTime.now(), LocalTime.of(settings.reminderHour, settings.reminderMinute))
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time.toInstant().toEpochMilli(), intent)
    }

    /** Today at [time], or tomorrow if that has already passed. */
    fun nextTime(now: ZonedDateTime, time: LocalTime): ZonedDateTime {
        val today = now.with(time)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    fun show(context: Context) {
        if (!hasPermission(context)) return
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Daily reminder", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Jom belajar! Time for some Malay")
            .setContentText("A short lesson keeps your streak going.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        // The user can take the permission away at any moment, so a refusal must not crash the app.
        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            return
        }
    }
}

/** Shows the reminder, and sets the alarm again after a restart or a clock change. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val container = (context.applicationContext as JomMalayApp).container
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = container.settingsStore.settings.first()
                // No reminder is needed if the user has already studied today.
                if (intent.action == ACTION_REMIND && settings.reminderOn && !container.progress.studiedToday()) {
                    Reminders.show(context)
                }
                Reminders.schedule(context, settings)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "com.jommalay.learning.REMIND"
    }
}
