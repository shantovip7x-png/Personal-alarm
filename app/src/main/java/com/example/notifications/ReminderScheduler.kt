package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.BanglaFormatter
import com.example.data.Reminder
import com.example.data.ReminderRepository
import com.example.data.ScheduleMode
import java.util.TimeZone

/**
 * Reliable offline daily alarm scheduler.
 * - Uses exactAllowWhileIdle (setExactAndAllowWhileIdle) on Android 12+ when SCHEDULE_EXACT_ALARM is granted.
 * - Gracefully falls back to inexactAllowWhileIdle (setAndAllowWhileIdle) if denied or unavailable so the app never crashes.
 * - Each reminder has a dedicated notification ID and PendingIntent requestCode.
 * - When an alarm fires, ReminderAlarmReceiver immediately reschedules the next day's trigger at local time.
 */
object ReminderScheduler {

    const val ACTION_TRIGGER_REMINDER = "com.example.action.TRIGGER_REMINDER"
    const val ACTION_SNOOZE_5_MIN = "com.example.action.SNOOZE_5_MIN"
    const val ACTION_DISMISS_REMINDER = "com.example.action.DISMISS_REMINDER"

    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_IS_SNOOZE = "extra_is_snooze"

    private const val SNOOZE_REQUEST_CODE_OFFSET = 2000

    fun scheduleReminder(context: Context, reminder: Reminder): ScheduleMode {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
            ?: return ScheduleMode.INEXACT

        if (!reminder.enabled) {
            cancelReminder(context, reminder)
            return if (NotificationHelper.canScheduleExactAlarms(context)) {
                ScheduleMode.EXACT
            } else {
                ScheduleMode.INEXACT
            }
        }

        val triggerAtMillis = BanglaFormatter.computeNextTriggerMillis(
            hour24 = reminder.hour,
            minute = reminder.minute,
            nowMillis = System.currentTimeMillis(),
            timeZone = TimeZone.getDefault()
        )

        val pendingIntent = buildReminderPendingIntent(context, reminder)
        return scheduleAtMillis(context, alarmManager, triggerAtMillis, pendingIntent)
    }

    fun cancelReminder(context: Context, reminder: Reminder) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = buildReminderPendingIntent(context, reminder)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
        NotificationHelper.cancelNotification(context, reminder.notificationId)
    }

    fun rescheduleAllEnabled(context: Context): ScheduleMode {
        val repository = ReminderRepository(context)
        val reminders = repository.loadReminders()
        val alarmManager = context.getSystemService(AlarmManager::class.java)

        var usedMode = if (NotificationHelper.canScheduleExactAlarms(context)) {
            ScheduleMode.EXACT
        } else {
            ScheduleMode.INEXACT
        }

        if (alarmManager != null) {
            reminders.forEach { reminder ->
                if (reminder.enabled) {
                    val mode = scheduleReminder(context, reminder)
                    if (mode == ScheduleMode.INEXACT) {
                        usedMode = ScheduleMode.INEXACT
                    }
                } else {
                    cancelReminder(context, reminder)
                }
            }
        }

        repository.saveLastTimezoneId(TimeZone.getDefault().id)
        repository.recordRescheduleMetadata(usedMode)
        return usedMode
    }

    /**
     * Schedules a one-shot 5-minute snooze alarm with its own request code so it never
     * overwrites the repeating daily reminder schedule.
     */
    fun scheduleSnooze(
        context: Context,
        reminderId: String,
        baseNotificationId: Int,
        title: String,
        body: String,
        minutes: Int = 5
    ): ScheduleMode {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
            ?: return ScheduleMode.INEXACT

        val triggerAtMillis = System.currentTimeMillis() + (minutes * 60_000L)
        val snoozeNotificationId = baseNotificationId + NotificationHelper.SNOOZE_NOTIFICATION_ID_OFFSET

        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_NOTIFICATION_ID, snoozeNotificationId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_IS_SNOOZE, true)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            baseNotificationId + SNOOZE_REQUEST_CODE_OFFSET,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return scheduleAtMillis(context, alarmManager, triggerAtMillis, pendingIntent)
    }

    private fun scheduleAtMillis(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ): ScheduleMode {
        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canUseExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
                return ScheduleMode.EXACT
            } catch (_: SecurityException) {
                // Fall through safely to inexactAllowWhileIdle
            }
        }

        return runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            ScheduleMode.INEXACT
        }.getOrElse {
            ScheduleMode.INEXACT
        }
    }

    private fun buildReminderPendingIntent(
        context: Context,
        reminder: Reminder
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_NOTIFICATION_ID, reminder.notificationId)
            putExtra(EXTRA_TITLE, reminder.title)
            putExtra(EXTRA_BODY, reminder.notificationBody)
            putExtra(EXTRA_IS_SNOOZE, false)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
