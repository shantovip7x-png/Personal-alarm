package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local offline storage backed by SharedPreferences.
 * Chosen specifically for zero-latency synchronous access inside BroadcastReceivers on reboot,
 * timezone change, or alarm trigger without requiring any backend or database setup.
 */
class ReminderRepository(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadReminders(): List<Reminder> {
        val raw = prefs.getString(KEY_REMINDERS_JSON, null) ?: return Reminder.defaultList()
        return runCatching {
            val array = JSONArray(raw)
            val defaults = Reminder.defaultList().associateBy { it.id }
            val loadedMap = mutableMapOf<String, Reminder>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val fallback = defaults[id] ?: continue
                val hour = obj.optInt("hour", fallback.hour).coerceIn(0, 23)
                val minute = obj.optInt("minute", fallback.minute).coerceIn(0, 59)
                val enabled = obj.optBoolean("enabled", fallback.enabled)
                val title = obj.optString("title", fallback.title).ifBlank { fallback.title }
                val body = obj.optString("notificationBody", fallback.notificationBody)
                    .ifBlank { fallback.notificationBody }
                loadedMap[id] = Reminder(
                    id = id,
                    title = title,
                    hour = hour,
                    minute = minute,
                    enabled = enabled,
                    notificationBody = body
                )
            }
            ReminderKind.entries.map { kind ->
                loadedMap[kind.id] ?: defaults.getValue(kind.id)
            }
        }.getOrElse { Reminder.defaultList() }
    }

    fun saveReminders(reminders: List<Reminder>) {
        val array = JSONArray()
        reminders.forEach { reminder ->
            val obj = JSONObject().apply {
                put("id", reminder.id)
                put("title", reminder.title)
                put("hour", reminder.hour.coerceIn(0, 23))
                put("minute", reminder.minute.coerceIn(0, 59))
                put("enabled", reminder.enabled)
                put("notificationBody", reminder.notificationBody)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_REMINDERS_JSON, array.toString()).apply()
    }

    fun getThemeMode(): ThemeMode {
        val name = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(name ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun getLastRescheduledAt(): Long = prefs.getLong(KEY_LAST_RESCHEDULED_AT, 0L)

    fun getLastScheduleMode(): ScheduleMode {
        val mode = prefs.getString(KEY_LAST_SCHEDULE_MODE, ScheduleMode.EXACT.name)
        return runCatching { ScheduleMode.valueOf(mode ?: ScheduleMode.EXACT.name) }
            .getOrDefault(ScheduleMode.EXACT)
    }

    fun recordRescheduleMetadata(mode: ScheduleMode, timestamp: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putString(KEY_LAST_SCHEDULE_MODE, mode.name)
            .putLong(KEY_LAST_RESCHEDULED_AT, timestamp)
            .apply()
    }

    fun getLastTimezoneId(): String = prefs.getString(KEY_LAST_TIMEZONE_ID, "") ?: ""

    fun saveLastTimezoneId(zoneId: String) {
        prefs.edit().putString(KEY_LAST_TIMEZONE_ID, zoneId).apply()
    }

    companion object {
        private const val PREFS_NAME = "daily_reminder_prefs"
        private const val KEY_REMINDERS_JSON = "reminders_json"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LAST_RESCHEDULED_AT = "last_rescheduled_at"
        private const val KEY_LAST_SCHEDULE_MODE = "last_schedule_mode"
        private const val KEY_LAST_TIMEZONE_ID = "last_timezone_id"
    }
}
