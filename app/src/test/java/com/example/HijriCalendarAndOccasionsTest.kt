package com.example

import com.example.data.IranianOccasions
import com.example.data.OccasionCalendarType
import com.example.util.GregorianDate
import com.example.util.HijriCalendar
import com.example.util.HijriDate
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HijriCalendarAndOccasionsTest {

    @Test
    fun hijriGregorianRoundTripAcross1404To1406() {
        val start = JalaliDate(1404, 1, 1)
        for (offset in 0..1095) {
            val j = JalaliCalendar.addDays(start, offset)
            val g = JalaliCalendar.jalaliToGregorian(j.year, j.month, j.day)
            val h = HijriCalendar.gregorianToHijri(g.year, g.month, g.day)
            val gBack = HijriCalendar.hijriToGregorian(h.year, h.month, h.day)
            assertEquals("Gregorian round-trip failed for $j -> $g -> $h", g, gBack)
            val jBack = HijriCalendar.hijriToJalali(h)
            assertEquals("Jalali round-trip failed for $j -> $h -> $jBack", j, jBack)
        }
    }

    @Test
    fun hijriEpochAndKnownDates() {
        // 1 Muharram 1 AH is July 19, 622 (proleptic Gregorian)
        val epoch = HijriCalendar.hijriToGregorian(1, 1, 1)
        assertEquals(GregorianDate(622, 7, 19), epoch)
        assertEquals(HijriDate(1, 1, 1), HijriCalendar.gregorianToHijri(622, 7, 19))

        // Check year 1404/1405/1406 SH alignment
        val nowruz1405 = JalaliDate(1405, 1, 1) // 2026-03-21
        assertEquals(GregorianDate(2026, 3, 21), JalaliCalendar.jalaliToGregorian(1405, 1, 1))
        val hijriNowruz1405 = HijriCalendar.jalaliToHijri(nowruz1405)
        assertEquals(1447, hijriNowruz1405.year)
        assertEquals(10, hijriNowruz1405.month) // Shawwal 1447

        // 2026-12-26 = 1405/10/05 -> Rajab 1448
        val todayG = GregorianDate(2026, 12, 26)
        assertEquals(JalaliDate(1405, 10, 5), JalaliCalendar.gregorianToJalali(todayG.year, todayG.month, todayG.day))
        val todayH = HijriCalendar.gregorianToHijri(todayG.year, todayG.month, todayG.day)
        assertEquals(1448, todayH.year)
        assertEquals(7, todayH.month) // Rajab
        assertTrue(todayH.day in 15..17)
    }

    @Test
    fun monthSpansShowTwoMonthsProperly() {
        val hijriSpan = HijriCalendar.hijriSpanForJalaliMonth(1405, 1, usePersianDigits = true)
        assertTrue("Expected two-month span separator in '$hijriSpan'", hijriSpan.contains("-"))

        val gregSpan = HijriCalendar.gregorianSpanForJalaliMonth(1405, 1, usePersianDigits = true)
        assertTrue("Expected مارس in '$gregSpan'", gregSpan.contains("مارس"))
        assertTrue("Expected آوریل in '$gregSpan'", gregSpan.contains("آوریل"))
    }

    @Test
    fun monthOccasionsFilteringAndGrouping() {
        val all = IranianOccasions.monthOccasionsByDay(1405, 1, OccasionCalendarType.ALL)
        val shamsi = IranianOccasions.monthOccasionsByDay(1405, 1, OccasionCalendarType.SHAMSI)
        val qamari = IranianOccasions.monthOccasionsByDay(1405, 1, OccasionCalendarType.QAMARI)
        val miladi = IranianOccasions.monthOccasionsByDay(1405, 1, OccasionCalendarType.MILADI)

        assertTrue(all.isNotEmpty())
        assertTrue(shamsi.isNotEmpty())
        assertTrue(qamari.isNotEmpty())
        assertTrue(miladi.isNotEmpty())

        // Each day appears at most once (grouped in one row)
        assertEquals(all.size, all.map { it.jalaliDate }.distinct().size)

        // Filter purity
        assertTrue(shamsi.flatMap { it.occasions }.all { it.type == OccasionCalendarType.SHAMSI })
        assertTrue(qamari.flatMap { it.occasions }.all { it.type == OccasionCalendarType.QAMARI })
        assertTrue(miladi.flatMap { it.occasions }.all { it.type == OccasionCalendarType.MILADI })

        // Nowruz 1405/01/01 is a holiday and has both Shamsi and Miladi occasions in one row
        val firstDay = all.first { it.jalaliDate == JalaliDate(1405, 1, 1) }
        assertTrue(firstDay.isOfficialHoliday)
        assertTrue(firstDay.occasions.any { it.type == OccasionCalendarType.SHAMSI })
        assertTrue(firstDay.occasions.any { it.type == OccasionCalendarType.MILADI })

        // Official holiday check helper
        assertTrue(IranianOccasions.isHoliday(JalaliDate(1405, 1, 1)))
        assertTrue(IranianOccasions.isHoliday(JalaliDate(1405, 1, 13)))
        assertFalse(IranianOccasions.isHoliday(JalaliDate(1405, 1, 16))) // Monday, non-holiday
    }

    @Test
    fun safar30MapsCorrectlyOn29DaySafarYears() {
        val safar29Year = (1445..1455).first { HijriCalendar.hijriMonthLength(it, 2) == 29 }
        val lastSafarJalali = HijriCalendar.hijriToJalali(HijriDate(safar29Year, 2, 29))
        val occs = IranianOccasions.occasionsForDate(lastSafarJalali, OccasionCalendarType.QAMARI)
        assertTrue(
            "Expected شهادت امام رضا (ع) on 29 Safar $safar29Year",
            occs.any { it.title.contains("امام رضا") }
        )
    }

    @Test
    fun countdownFormattingPersianDigits() {
        val base = 1_000_000_000L
        assertEquals("زمان موعود گذشته است", PersianFormat.formatCountdownReadable(base - 1000, base))
        assertEquals("سررسید گذشته", PersianFormat.formatCountdownCompact(base - 1000, base))

        val fortyFiveSec = PersianFormat.formatCountdownReadable(base + 45_000L, base, true)
        assertTrue(fortyFiveSec.contains("۴۵ ثانیه"))
        assertEquals("۰۰:۰۰:۴۵", PersianFormat.formatCountdownCompact(base + 45_000L, base, true))

        val twoHoursTen = PersianFormat.formatCountdownReadable(base + (2 * 3600 + 10 * 60) * 1000L, base, true)
        assertTrue(twoHoursTen.contains("۲ ساعت"))
        assertTrue(twoHoursTen.contains("۱۰ دقیقه"))
        assertEquals("۰۲:۱۰:۰۰", PersianFormat.formatCountdownCompact(base + (2 * 3600 + 10 * 60) * 1000L, base, true))

        val threeDays = PersianFormat.formatCountdownReadable(base + (3 * 86400 + 4 * 3600) * 1000L, base, true)
        assertTrue(threeDays.contains("۳ روز"))
        assertTrue(threeDays.contains("۴ ساعت"))
        assertEquals("۳ روز و ۰۴:۰۰", PersianFormat.formatCountdownCompact(base + (3 * 86400 + 4 * 3600) * 1000L, base, true))
    }
}
