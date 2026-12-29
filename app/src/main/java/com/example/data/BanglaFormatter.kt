package com.example.data

import java.util.Calendar
import java.util.TimeZone

object BanglaFormatter {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(value: String): String = buildString(value.length) {
        for (ch in value) {
            if (ch in '0'..'9') {
                append(banglaDigits[ch - '0'])
            } else {
                append(ch)
            }
        }
    }

    fun toBanglaNumber(number: Int, minDigits: Int = 1): String {
        val formatted = if (minDigits > 1) {
            number.toString().padStart(minDigits, '0')
        } else {
            number.toString()
        }
        return toBanglaDigits(formatted)
    }

    fun dayPeriodLabel(hour24: Int): String = when (hour24) {
        in 4..5 -> "ভোর"
        in 6..11 -> "সকাল"
        in 12..15 -> "দুপুর"
        in 16..17 -> "বিকাল"
        in 18..19 -> "সন্ধ্যা"
        else -> "রাত"
    }

    /** Formats e.g. 6:30 -> "০৬:৩০" (12-hour Bengali clock) */
    fun formatClock12(hour24: Int, minute: Int): String {
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "${toBanglaNumber(hour12, 2)}:${toBanglaNumber(minute, 2)}"
    }

    /** Formats e.g. 13:30 -> "দুপুর ০১:৩০" */
    fun formatFullTime(hour24: Int, minute: Int): String {
        return "${dayPeriodLabel(hour24)} ${formatClock12(hour24, minute)}"
    }

    /** Formats e.g. 6:30 -> "06:30" (24-hour badge for technical clarity) */
    fun formatClock24(hour24: Int, minute: Int): String {
        return "${hour24.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }

    /**
     * Pure calculation for the next alarm trigger timestamp in device local timezone.
     * If today's target hour:minute has already passed (or equals nowMillis), schedules for tomorrow.
     */
    fun computeNextTriggerMillis(
        hour24: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val target = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return target.timeInMillis
    }

    fun formatCountdown(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMillis = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalMinutes = ((diffMillis + 59_999L) / 60_000L).toInt()
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours == 0 && minutes <= 1 -> "১ মিনিটের মধ্যে"
            hours == 0 -> "${toBanglaNumber(minutes)} মিনিট পরে"
            minutes == 0 -> "${toBanglaNumber(hours)} ঘণ্টা পরে"
            else -> "${toBanglaNumber(hours)} ঘণ্টা ${toBanglaNumber(minutes)} মিনিট পরে"
        }
    }

    fun formatScheduledDateLabel(
        targetMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val targetCal = Calendar.getInstance(timeZone).apply { timeInMillis = targetMillis }
        val isToday = nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)
        return if (isToday) "আজ" else "আগামীকাল"
    }

    fun formatTimestamp(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        if (millis <= 0L) return "এখনও শিডিউল হয়নি"
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        return formatFullTime(hour, minute)
    }
}
