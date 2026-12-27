package com.toecly.toecly

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.toecly.core.ToeclyCore
import com.toecly.ui.strings.stringsFor
import kotlinx.datetime.toJavaLocalTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Locale

/** Same channel as the Flutter app (1.x), so the user's choices for it are kept. */
private const val CHANNEL = "streak_reminder"
private const val NOTIFICATION_ID = 1

private val Context.core: ToeclyCore get() = (applicationContext as ToeclyApplication).core

/** Sets the next daily reminder, or cancels it when it is off. */
fun scheduleReminder(context: Context) {
    val alarms = context.getSystemService(AlarmManager::class.java)
    val alarm = PendingIntent.getBroadcast(context, 0, Intent(context, ReminderReceiver::class.java), PendingIntent.FLAG_IMMUTABLE)
    val reminder = context.core.settings.settings.value.reminder
    if (!reminder.enabled) return alarms.cancel(alarm)
    // A few minutes late at worst, which needs no special permission.
    val next = nextReminder(ZonedDateTime.now(), reminder.time.toJavaLocalTime())
    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), alarm)
}

internal fun nextReminder(now: ZonedDateTime, time: LocalTime): ZonedDateTime {
    val today = now.with(time)
    return if (today > now) today else now.plusDays(1).with(time)
}

/** Receives the alarm, and the system events after which it has to be set again. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isAlarm = intent.action == null
        val core = context.core
        if (isAlarm && core.settings.settings.value.reminder.enabled && !core.progress.isDailyGoalReached) notify(context, core)
        scheduleReminder(context)
    }

    private fun notify(context: Context, core: ToeclyCore) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val manager = NotificationManagerCompat.from(context)
        val strings = stringsFor(core.settings.settings.value.language, Locale.getDefault().language)
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT).setName(strings.reminder).build(),
        )
        val openApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val text = strings.reminderText(core.progress.streak)
        manager.notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getColor(R.color.notification_accent))
                .setContentTitle("Toecly")
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .build(),
        )
    }
}
