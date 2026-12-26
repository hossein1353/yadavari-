package com.example

import com.example.data.RepeatCalculator
import com.example.data.RepeatRule
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliCalendarTest {

    @Test
    fun knownDatesConvertAccurately() {
        // 2024-03-20 = 1403/01/01 (leap year Nowruz)
        assertEquals(JalaliDate(1403, 1, 1), JalaliCalendar.gregorianToJalali(2024, 3, 20))
        // 2025-03-21 = 1404/01/01
        assertEquals(JalaliDate(1404, 1, 1), JalaliCalendar.gregorianToJalali(2025, 3, 21))
        // 2026-03-21 = 1405/01/01
        assertEquals(JalaliDate(1405, 1, 1), JalaliCalendar.gregorianToJalali(2026, 3, 21))
        // 2026-12-25 = 1405/10/04 (Dey 4, 1405)
        assertEquals(JalaliDate(1405, 10, 4), JalaliCalendar.gregorianToJalali(2026, 12, 25))
    }

    @Test
    fun leapYearsAndMonthLengthsAreCorrect() {
        assertTrue(JalaliCalendar.isLeapYear(1403))
        assertEquals(30, JalaliCalendar.monthLength(1403, 12))
        assertFalse(JalaliCalendar.isLeapYear(1404))
        assertEquals(29, JalaliCalendar.monthLength(1404, 12))
        assertFalse(JalaliCalendar.isLeapYear(1405))
        assertEquals(29, JalaliCalendar.monthLength(1405, 12))
        assertEquals(31, JalaliCalendar.monthLength(1405, 6))
        assertEquals(30, JalaliCalendar.monthLength(1405, 7))
    }

    @Test
    fun roundTripConversionsMatch() {
        val sample = JalaliDate(1405, 10, 4)
        val g = JalaliCalendar.jalaliToGregorian(sample.year, sample.month, sample.day)
        assertEquals(sample, JalaliCalendar.gregorianToJalali(g.year, g.month, g.day))
    }

    @Test
    fun persianDigitsAndRepeatWork() {
        assertEquals("۱۴۰۵/۱۰/۰۴", JalaliDate(1405, 10, 4).formatNumeric(true))
        assertEquals("۰۸:۳۰", PersianFormat.formatTime(8, 30, true))

        val clamped = JalaliCalendar.addYears(JalaliDate(1403, 12, 30), 1)
        assertEquals(JalaliDate(1404, 12, 29), clamped)

        val nextMonth = RepeatCalculator.nextOccurrence(
            currentDate = JalaliDate(1405, 6, 31),
            hour = 9,
            minute = 0,
            rule = RepeatRule.MONTHLY_JALALI,
            nowMillis = 0L
        )
        assertEquals(JalaliDate(1405, 7, 30), nextMonth?.first)
    }
}
