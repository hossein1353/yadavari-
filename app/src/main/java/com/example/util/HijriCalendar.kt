package com.example.util

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

data class HijriDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<HijriDate> {

    override fun compareTo(other: HijriDate): Int {
        if (year != other.year) return year - other.year
        if (month != other.month) return month - other.month
        return day - other.day
    }

    val monthName: String
        get() = HijriCalendar.MONTH_NAMES.getOrElse(month - 1) { "" }

    fun formatNumeric(usePersianDigits: Boolean = true): String {
        val raw = "%04d/%02d/%02d".format(year, month, day)
        return if (usePersianDigits) PersianFormat.toPersianDigits(raw) else raw
    }

    fun formatLong(usePersianDigits: Boolean = true): String {
        val d = PersianFormat.formatNumber(day, usePersianDigits)
        val y = PersianFormat.formatNumber(year, usePersianDigits)
        return "$d $monthName $y"
    }
}

/**
 * Exact integer/astronomical conversion between Gregorian, Solar Hijri (Jalali),
 * and Islamic Lunar Hijri (Qamari) calendars using the widely adopted Kuwaiti
 * tabular Islamic algorithm (aligning closely with Iranian official calendar dates
 * for 1404–1406 SH / 1446–1449 AH).
 * Works identically on API 24+ with zero external dependencies.
 */
object HijriCalendar {

    val MONTH_NAMES = listOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی",
        "جمادی‌الاول", "جمادی‌الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذیقعده", "ذیحجه"
    )

    val GREGORIAN_MONTH_NAMES_FA = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل",
        "مه", "ژوئن", "ژوئیه", "اوت",
        "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    private const val ISLAMIC_EPOCH = 1948439.5 // Julian Day of 1 Muharram 1 AH

    fun isGregorianLeap(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun gregorianMonthLength(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeap(year)) 29 else 28
        else -> 30
    }

    fun isHijriLeap(year: Int): Boolean {
        return ((11 * year + 14) % 30) < 11
    }

    fun hijriMonthLength(year: Int, month: Int): Int = when {
        month % 2 == 1 -> 30 // Muharram, Rabi I, Jumada I, Rajab, Ramadan, Dhu al-Qi'dah
        month == 12 && isHijriLeap(year) -> 30
        else -> 29
    }

    fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() +
            (153L * m + 2) / 5 +
            365L * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Long): GregorianDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = (e - (153 * m + 2) / 5 + 1).toInt()
        val month = (m + 3 - 12 * (m / 10)).toInt()
        val year = (100 * b + d - 4800 + (m / 10)).toInt()
        return GregorianDate(year, month, day)
    }

    fun hijriToJdn(year: Int, month: Int, day: Int): Long {
        return day.toLong() +
            ceilDiv295(month - 1) +
            (year - 1).toLong() * 354L +
            (3L + 11L * year) / 30L +
            1948439L
    }

    private fun ceilDiv295(monthsElapsed: Int): Long {
        return ((monthsElapsed * 59L) + 1L) / 2L
    }

    fun jdnToHijri(jdn: Long): HijriDate {
        val jd = jdn.toDouble()
        var year = floor((30.0 * (jd - ISLAMIC_EPOCH) + 10646.0) / 10631.0).toInt()
        while (jdn < hijriToJdn(year, 1, 1)) year--
        while (jdn >= hijriToJdn(year + 1, 1, 1)) year++

        val firstOfYear = hijriToJdn(year, 1, 1)
        var adjMonth = minOf(
            12,
            floor((jdn - firstOfYear).toDouble() / 29.5).toInt().coerceAtLeast(0) + 1
        )
        while (adjMonth > 1 && jdn < hijriToJdn(year, adjMonth, 1)) adjMonth--
        while (adjMonth < 12 && jdn >= hijriToJdn(year, adjMonth + 1, 1)) adjMonth++

        val startOfMonth = hijriToJdn(year, adjMonth, 1)
        val day = (jdn - startOfMonth + 1).toInt().coerceIn(1, hijriMonthLength(year, adjMonth))
        return HijriDate(year, adjMonth, day)
    }

    fun gregorianToHijri(gy: Int, gm: Int, gd: Int): HijriDate {
        return jdnToHijri(gregorianToJdn(gy, gm, gd))
    }

    fun hijriToGregorian(hy: Int, hm: Int, hd: Int): GregorianDate {
        return jdnToGregorian(hijriToJdn(hy, hm, hd))
    }

    fun jalaliToHijri(date: JalaliDate): HijriDate {
        val g = JalaliCalendar.jalaliToGregorian(date.year, date.month, date.day)
        return gregorianToHijri(g.year, g.month, g.day)
    }

    fun hijriToJalali(date: HijriDate): JalaliDate {
        val g = hijriToGregorian(date.year, date.month, date.day)
        return JalaliCalendar.gregorianToJalali(g.year, g.month, g.day)
    }

    fun todayHijri(timeZone: TimeZone = TimeZone.getDefault()): HijriDate {
        val cal = Calendar.getInstance(timeZone)
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun gregorianMonthNameFa(month: Int): String {
        return GREGORIAN_MONTH_NAMES_FA.getOrElse(month - 1) { "" }
    }

    fun formatGregorianNumeric(g: GregorianDate, usePersianDigits: Boolean = true): String {
        val raw = "%04d/%02d/%02d".format(g.year, g.month, g.day)
        return if (usePersianDigits) PersianFormat.toPersianDigits(raw) else raw
    }

    fun formatGregorianLongFa(g: GregorianDate, usePersianDigits: Boolean = true): String {
        val d = PersianFormat.formatNumber(g.day, usePersianDigits)
        val y = PersianFormat.formatNumber(g.year, usePersianDigits)
        return "$d ${gregorianMonthNameFa(g.month)} $y"
    }

    /** Returns formatted span of the two Hijri (Qamari) months covered by a Shamsi month. */
    fun hijriSpanForJalaliMonth(jy: Int, jm: Int, usePersianDigits: Boolean = true): String {
        val first = jalaliToHijri(JalaliDate(jy, jm, 1))
        val last = jalaliToHijri(JalaliDate(jy, jm, JalaliCalendar.monthLength(jy, jm)))
        return if (first.year == last.year) {
            val y = PersianFormat.formatNumber(first.year, usePersianDigits)
            if (first.month == last.month) "${first.monthName} $y"
            else "${first.monthName} - ${last.monthName} $y"
        } else {
            val y1 = PersianFormat.formatNumber(first.year, usePersianDigits)
            val y2 = PersianFormat.formatNumber(last.year, usePersianDigits)
            "${first.monthName} $y1 - ${last.monthName} $y2"
        }
    }

    /** Returns formatted span of the two Gregorian (Miladi) months covered by a Shamsi month. */
    fun gregorianSpanForJalaliMonth(jy: Int, jm: Int, usePersianDigits: Boolean = true): String {
        val first = JalaliCalendar.jalaliToGregorian(jy, jm, 1)
        val last = JalaliCalendar.jalaliToGregorian(jy, jm, JalaliCalendar.monthLength(jy, jm))
        val m1 = gregorianMonthNameFa(first.month)
        val m2 = gregorianMonthNameFa(last.month)
        return if (first.year == last.year) {
            val y = PersianFormat.formatNumber(first.year, usePersianDigits)
            if (first.month == last.month) "$m1 $y" else "$m1 - $m2 $y"
        } else {
            val y1 = PersianFormat.formatNumber(first.year, usePersianDigits)
            val y2 = PersianFormat.formatNumber(last.year, usePersianDigits)
            "$m1 $y1 - $m2 $y2"
        }
    }
}
