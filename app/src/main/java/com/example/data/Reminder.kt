package com.example.data

import com.example.R

enum class ReminderKind(
    val id: String,
    val notificationId: Int,
    val defaultTitle: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val defaultBody: String,
    val illustrationRes: Int,
    val periodLabel: String
) {
    WAKE_UP(
        id = "wake_up",
        notificationId = 1001,
        defaultTitle = "সকালে ওঠা",
        defaultHour = 6,
        defaultMinute = 30,
        defaultBody = "সুপ্রভাত! নতুন দিন শুরু করার সময় হয়েছে। এক গ্লাস পানি খেয়ে নিন।",
        illustrationRes = R.drawable.img_routine_morning_1798571036242,
        periodLabel = "সকাল"
    ),
    BATH(
        id = "bath",
        notificationId = 1002,
        defaultTitle = "গোসল",
        defaultHour = 13,
        defaultMinute = 30,
        defaultBody = "দুপুরের গোসলের সময় হয়েছে। সতেজ ও ফুরফুরে হয়ে নিন!",
        illustrationRes = R.drawable.img_routine_bath_1798571036457,
        periodLabel = "দুপুর"
    ),
    SLEEP(
        id = "sleep",
        notificationId = 1003,
        defaultTitle = "ঘুমানো",
        defaultHour = 22,
        defaultMinute = 30,
        defaultBody = "ঘুমানোর সময় হয়েছে। ফোন রেখে শান্ত মনে বিশ্রাম নিন।",
        illustrationRes = R.drawable.img_routine_sleep_1798571036454,
        periodLabel = "রাত"
    );

    companion object {
        fun fromId(id: String?): ReminderKind? = entries.firstOrNull { it.id == id }
    }
}

data class Reminder(
    val id: String,
    val title: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
    val notificationBody: String
) {
    val kind: ReminderKind
        get() = ReminderKind.fromId(id) ?: ReminderKind.WAKE_UP

    val notificationId: Int
        get() = kind.notificationId

    companion object {
        fun defaultList(): List<Reminder> = ReminderKind.entries.map { kind ->
            Reminder(
                id = kind.id,
                title = kind.defaultTitle,
                hour = kind.defaultHour,
                minute = kind.defaultMinute,
                enabled = true,
                notificationBody = kind.defaultBody
            )
        }
    }
}

enum class ScheduleMode {
    EXACT,
    INEXACT
}
