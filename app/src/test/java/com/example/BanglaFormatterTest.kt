package com.example

import com.example.data.BanglaFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class BanglaFormatterTest {

    @Test
    fun formatsBanglaTimeAndPeriodLabels() {
        assertEquals("সকাল ০৬:৩০", BanglaFormatter.formatFullTime(6, 30))
        assertEquals("দুপুর ০১:৩০", BanglaFormatter.formatFullTime(13, 30))
        assertEquals("রাত ১০:৩০", BanglaFormatter.formatFullTime(22, 30))
        assertEquals("06:30", BanglaFormatter.formatClock24(6, 30))
    }

    @Test
    fun schedulesTomorrowWhenTimeAlreadyPassedToday() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.MAY, 10, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nextWake = BanglaFormatter.computeNextTriggerMillis(6, 30, now, tz)
        val wakeCal = Calendar.getInstance(tz).apply { timeInMillis = nextWake }
        assertEquals(11, wakeCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(6, wakeCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, wakeCal.get(Calendar.MINUTE))
        assertEquals("আগামীকাল", BanglaFormatter.formatScheduledDateLabel(nextWake, now, tz))

        val nextSleep = BanglaFormatter.computeNextTriggerMillis(22, 30, now, tz)
        val sleepCal = Calendar.getInstance(tz).apply { timeInMillis = nextSleep }
        assertEquals(10, sleepCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(22, sleepCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, sleepCal.get(Calendar.MINUTE))
        assertEquals("আজ", BanglaFormatter.formatScheduledDateLabel(nextSleep, now, tz))
        assertTrue(nextSleep > now)
    }
}
