package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ReminderRepository

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val reminderId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: "reminder"
        val notificationId = intent.getIntExtra(
            ReminderScheduler.EXTRA_NOTIFICATION_ID,
            NotificationHelper.TEST_NOTIFICATION_ID
        )
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "দৈনিক রিমাইন্ডার"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "আপনার রিমাইন্ডারের সময় হয়েছে।"
        val isSnooze = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_SNOOZE, false)

        when (action) {
            ReminderScheduler.ACTION_TRIGGER_REMINDER -> {
                NotificationHelper.showReminderNotification(
                    context = context,
                    notificationId = notificationId,
                    reminderId = reminderId,
                    title = if (isSnooze) "$title (স্নুজ)" else title,
                    body = body
                )

                // Daily repeat: reschedule next day's alarm immediately after firing
                if (!isSnooze && reminderId != "test") {
                    val repository = ReminderRepository(context)
                    val matched = repository.loadReminders().firstOrNull { it.id == reminderId }
                    if (matched != null && matched.enabled) {
                        val mode = ReminderScheduler.scheduleReminder(context, matched)
                        repository.recordRescheduleMetadata(mode)
                    }
                }
            }

            ReminderScheduler.ACTION_SNOOZE_5_MIN -> {
                NotificationHelper.cancelNotification(context, notificationId)
                ReminderScheduler.scheduleSnooze(
                    context = context,
                    reminderId = reminderId,
                    baseNotificationId = notificationId,
                    title = title,
                    body = body,
                    minutes = 5
                )
            }

            ReminderScheduler.ACTION_DISMISS_REMINDER -> {
                NotificationHelper.cancelNotification(context, notificationId)
            }
        }
    }
}
