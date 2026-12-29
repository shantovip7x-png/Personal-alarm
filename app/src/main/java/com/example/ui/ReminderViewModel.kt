package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BanglaFormatter
import com.example.data.Reminder
import com.example.data.ReminderRepository
import com.example.data.ScheduleMode
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.TimeZone

data class UpcomingReminderInfo(
    val reminder: Reminder,
    val triggerMillis: Long,
    val dayLabel: String,
    val countdownLabel: String
)

data class ReminderUiState(
    val reminders: List<Reminder> = Reminder.defaultList(),
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val isIgnoringBatteryOptimizations: Boolean = false,
    val scheduleMode: ScheduleMode = ScheduleMode.EXACT,
    val timezoneId: String = TimeZone.getDefault().id,
    val lastRescheduledAt: Long = 0L,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val nowMillis: Long = System.currentTimeMillis(),
    val editingTimeReminder: Reminder? = null,
    val editingMessageReminder: Reminder? = null,
    val timezoneChangedNotice: Boolean = false
) {
    val activeCount: Int
        get() = reminders.count { it.enabled }

    val upcomingReminder: UpcomingReminderInfo?
        get() {
            val active = reminders.filter { it.enabled }
            if (active.isEmpty()) return null
            val tz = TimeZone.getDefault()
            val pair = active.map { reminder ->
                reminder to BanglaFormatter.computeNextTriggerMillis(
                    hour24 = reminder.hour,
                    minute = reminder.minute,
                    nowMillis = nowMillis,
                    timeZone = tz
                )
            }.minByOrNull { it.second } ?: return null

            return UpcomingReminderInfo(
                reminder = pair.first,
                triggerMillis = pair.second,
                dayLabel = BanglaFormatter.formatScheduledDateLabel(pair.second, nowMillis, tz),
                countdownLabel = BanglaFormatter.formatCountdown(pair.second, nowMillis)
            )
        }
}

sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
}

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ReminderRepository(appContext)

    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        NotificationHelper.ensureNotificationChannel(appContext)
        initializeAndRescheduleIfNeeded()
        startMinuteTicker()
    }

    private fun initializeAndRescheduleIfNeeded() {
        val loaded = repository.loadReminders()
        val theme = repository.getThemeMode()
        val currentTz = TimeZone.getDefault().id
        val savedTz = repository.getLastTimezoneId()
        val timezoneChanged = savedTz.isNotBlank() && savedTz != currentTz

        // Always keep alarms synced with local timezone on app startup
        val mode = ReminderScheduler.rescheduleAllEnabled(appContext)

        _uiState.update {
            it.copy(
                reminders = loaded,
                themeMode = theme,
                scheduleMode = mode,
                timezoneId = currentTz,
                lastRescheduledAt = repository.getLastRescheduledAt(),
                hasNotificationPermission = NotificationHelper.hasNotificationPermission(appContext),
                canScheduleExactAlarms = NotificationHelper.canScheduleExactAlarms(appContext),
                isIgnoringBatteryOptimizations = NotificationHelper.isIgnoringBatteryOptimizations(appContext),
                timezoneChangedNotice = timezoneChanged,
                nowMillis = System.currentTimeMillis()
            )
        }
    }

    private fun startMinuteTicker() {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _uiState.update {
                    it.copy(
                        nowMillis = System.currentTimeMillis(),
                        timezoneId = TimeZone.getDefault().id
                    )
                }
            }
        }
    }

    fun refreshSystemStatus() {
        val currentTz = TimeZone.getDefault().id
        val savedTz = repository.getLastTimezoneId()
        val prevExact = _uiState.value.canScheduleExactAlarms
        val nowExact = NotificationHelper.canScheduleExactAlarms(appContext)
        val timezoneChanged = savedTz.isNotBlank() && savedTz != currentTz

        val updatedMode = if (nowExact != prevExact || timezoneChanged) {
            ReminderScheduler.rescheduleAllEnabled(appContext)
        } else {
            repository.getLastScheduleMode()
        }

        _uiState.update {
            it.copy(
                hasNotificationPermission = NotificationHelper.hasNotificationPermission(appContext),
                canScheduleExactAlarms = nowExact,
                isIgnoringBatteryOptimizations = NotificationHelper.isIgnoringBatteryOptimizations(appContext),
                scheduleMode = updatedMode,
                timezoneId = currentTz,
                lastRescheduledAt = repository.getLastRescheduledAt(),
                timezoneChangedNotice = timezoneChanged,
                nowMillis = System.currentTimeMillis()
            )
        }
    }

    fun toggleReminder(reminderId: String, enabled: Boolean) {
        updateReminder(reminderId) { it.copy(enabled = enabled) }
    }

    fun openTimePicker(reminder: Reminder) {
        _uiState.update { it.copy(editingTimeReminder = reminder) }
    }

    fun dismissTimePicker() {
        _uiState.update { it.copy(editingTimeReminder = null) }
    }

    fun saveReminderTime(reminderId: String, hour: Int, minute: Int) {
        _uiState.update { it.copy(editingTimeReminder = null) }
        updateReminder(reminderId) { it.copy(hour = hour, minute = minute, enabled = true) }
    }

    fun openMessageEditor(reminder: Reminder) {
        _uiState.update { it.copy(editingMessageReminder = reminder) }
    }

    fun dismissMessageEditor() {
        _uiState.update { it.copy(editingMessageReminder = null) }
    }

    fun saveReminderMessage(reminderId: String, newBody: String) {
        val trimmed = newBody.trim()
        _uiState.update { it.copy(editingMessageReminder = null) }
        if (trimmed.isEmpty()) return
        updateReminder(reminderId) { it.copy(notificationBody = trimmed) }
    }

    private fun updateReminder(reminderId: String, transform: (Reminder) -> Reminder) {
        val updatedList = _uiState.value.reminders.map { reminder ->
            if (reminder.id == reminderId) transform(reminder) else reminder
        }
        repository.saveReminders(updatedList)
        val changed = updatedList.firstOrNull { it.id == reminderId }
        val mode = if (changed != null) {
            if (changed.enabled) {
                ReminderScheduler.scheduleReminder(appContext, changed)
            } else {
                ReminderScheduler.cancelReminder(appContext, changed)
                if (NotificationHelper.canScheduleExactAlarms(appContext)) ScheduleMode.EXACT else ScheduleMode.INEXACT
            }
        } else {
            _uiState.value.scheduleMode
        }
        repository.recordRescheduleMetadata(mode)

        _uiState.update {
            it.copy(
                reminders = updatedList,
                scheduleMode = mode,
                lastRescheduledAt = repository.getLastRescheduledAt(),
                nowMillis = System.currentTimeMillis()
            )
        }
        emitSnackbar("রিমাইন্ডার সেভ হয়েছে")
    }

    fun sendTestNotification() {
        val hasPermission = NotificationHelper.hasNotificationPermission(appContext)
        _uiState.update { it.copy(hasNotificationPermission = hasPermission) }
        if (!hasPermission) {
            emitSnackbar("নোটিফিকেশন দেখাতে আগে পারমিশন দিন")
            return
        }
        val posted = NotificationHelper.showTestNotification(appContext)
        if (posted) {
            emitSnackbar("টেস্ট নোটিফিকেশন পাঠানো হয়েছে")
        } else {
            emitSnackbar("নোটিফিকেশন পাঠানো যায়নি — পারমিশন চেক করুন")
        }
    }

    fun triggerQuickSnooze() {
        val hasPermission = NotificationHelper.hasNotificationPermission(appContext)
        if (!hasPermission) {
            emitSnackbar("নোটিফিকেশন দেখাতে আগে পারমিশন দিন")
            return
        }
        val target = _uiState.value.upcomingReminder?.reminder ?: _uiState.value.reminders.first()
        ReminderScheduler.scheduleSnooze(
            context = appContext,
            reminderId = target.id,
            baseNotificationId = target.notificationId,
            title = target.title,
            body = target.notificationBody,
            minutes = 5
        )
        emitSnackbar("৫ মিনিট পর স্নুজ রিমাইন্ডার সেট হয়েছে")
    }

    fun rescheduleAll() {
        val mode = ReminderScheduler.rescheduleAllEnabled(appContext)
        _uiState.update {
            it.copy(
                scheduleMode = mode,
                timezoneId = TimeZone.getDefault().id,
                lastRescheduledAt = repository.getLastRescheduledAt(),
                timezoneChangedNotice = false,
                nowMillis = System.currentTimeMillis()
            )
        }
        emitSnackbar("সব চালু রিমাইন্ডার পুনরায় সেট হয়েছে")
    }

    fun setThemeMode(mode: ThemeMode) {
        repository.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun onPermissionResult(granted: Boolean) {
        refreshSystemStatus()
        if (granted) {
            emitSnackbar("পারমিশন পাওয়া গেছে — রিমাইন্ডার প্রস্তুত")
        } else {
            emitSnackbar("পারমিশন দেওয়া হয়নি; ফলব্যাক মোড সক্রিয় থাকবে")
        }
    }

    fun emitSnackbar(message: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.ShowSnackbar(message))
        }
    }
}
