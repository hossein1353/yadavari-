package com.example.util

import java.util.Calendar
import java.util.TimeZone

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<JalaliDate> {

    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year - other.year
        if (month != other.month) return month - other.month
        return day - other.day
    }

    val monthName: String
        get() = JalaliCalendar.MONTH_NAMES.getOrElse(month - 1) { "" }

    val seasonName: String
        get() = when (month) {
            in 1..3 -> "بهار"
            in 4..6 -> "تابستان"
            in 7..9 -> "پاییز"
            else -> "زمستان"
        }

    fun toStorageKey(): Int = year * 10000 + month * 100 + day

    fun toIsoString(): String = "%04d/%02d/%02d".format(year, month, day)

    fun formatNumeric(usePersianDigits: Boolean = true): String {
        val raw = "%04d/%02d/%02d".format(year, month, day)
        return if (usePersianDigits) PersianFormat.toPersianDigits(raw) else raw
    }

    fun formatLong(usePersianDigits: Boolean = true): String {
        val d = if (usePersianDigits) PersianFormat.toPersianDigits(day.toString()) else day.toString()
        val y = if (usePersianDigits) PersianFormat.toPersianDigits(year.toString()) else year.toString()
        return "$d $monthName $y"
    }

    fun formatDayMonth(usePersianDigits: Boolean = true): String {
        val d = if (usePersianDigits) PersianFormat.toPersianDigits(day.toString()) else day.toString()
        return "$d $monthName"
    }

    fun dayOfWeekIndex(): Int = JalaliCalendar.dayOfWeekIndex(this)

    fun dayOfWeekName(): String = JalaliCalendar.WEEKDAY_NAMES[dayOfWeekIndex()]

    fun formatFull(usePersianDigits: Boolean = true): String {
        return "${dayOfWeekName()}، ${formatLong(usePersianDigits)}"
    }

    companion object {
        fun fromStorageKey(key: Int): JalaliDate {
            val year = key / 10000
            val month = (key % 10000) / 100
            val day = key % 100
            return JalaliDate(year, month, day)
        }
    }
}

data class GregorianDate(val year: Int, val month: Int, val day: Int)

/**
 * Exact Solar Hijri (Jalali / Iranian) calendar conversion using the
 * Borkowski / Jalaali astronomical break-year table.
 * Week starts on Saturday (index 0 = شنبه, ..., index 6 = جمعه).
 */
object JalaliCalendar {

    val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    val WEEKDAY_NAMES = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
    )

    val WEEKDAY_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int): JalCalResult {
        val gy = jy + 621
        var leapJ = -14
        var jp = BREAKS[0]
        var jump = 0
        for (i in 1 until BREAKS.size) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) {
            leapJ += 1
        }
        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) {
            n = n - jump + ((jump + 4) / 33) * 33
        }
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return JalCalResult(leap, gy, march)
    }

    fun isLeapYear(jy: Int): Boolean = jalCal(jy).leap == 0

    fun monthLength(jy: Int, jm: Int): Int = when {
        jm <= 6 -> 31
        jm <= 11 -> 30
        isLeapYear(jy) -> 30
        else -> 29
    }

    private fun g2d(gy: Int, gm: Int, gd: Int): Int {
        var d = (1461 * (gy + 4800 + (gm - 14) / 12)) / 4 +
            (367 * (gm - 2 - 12 * ((gm - 14) / 12))) / 12 -
            (3 * ((gy + 4900 + (gm - 14) / 12) / 100)) / 4 +
            gd - 32075
        return d
    }

    private fun d2g(jdn: Int): GregorianDate {
        var j = 4 * jdn + 139361631
        j += ((4 * jdn + 183187720) / 146097) * 3 / 4 * 4 - 3908
        val i = ((j % 1461) / 4) * 5 + 308
        val gd = (i % 153) / 5 + 1
        val gm = ((i / 153) % 12) + 1
        val gy = j / 1461 - 100100 + (8 - gm) / 6
        return GregorianDate(gy, gm, gd)
    }

    private fun j2d(jy: Int, jm: Int, jd: Int): Int {
        val r = jalCal(jy)
        return g2d(r.gy, 3, r.march) + (jm - 1) * 31 - (jm / 7) * (jm - 7) + jd - 1
    }

    private fun d2j(jdn: Int): JalaliDate {
        val g = d2g(jdn)
        var jy = g.year - 621
        val r = jalCal(jy)
        val jdn1f = g2d(g.year, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) {
                val jm = 1 + k / 31
                val jd = (k % 31) + 1
                return JalaliDate(jy, jm, jd)
            } else {
                k -= 186
            }
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        val jm = 7 + k / 30
        val jd = (k % 30) + 1
        return JalaliDate(jy, jm, jd)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        return d2j(g2d(gy, gm, gd))
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): GregorianDate {
        return d2g(j2d(jy, jm, jd))
    }

    fun today(timeZone: TimeZone = TimeZone.getDefault()): JalaliDate {
        val cal = Calendar.getInstance(timeZone)
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fromMillis(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): JalaliDate {
        val cal = Calendar.getInstance(timeZone)
        cal.timeInMillis = epochMillis
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun toMillis(
        date: JalaliDate,
        hour: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val g = jalaliToGregorian(date.year, date.month, date.day)
        val cal = Calendar.getInstance(timeZone)
        cal.set(Calendar.YEAR, g.year)
        cal.set(Calendar.MONTH, g.month - 1)
        cal.set(Calendar.DAY_OF_MONTH, g.day)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Returns 0 for Saturday (شنبه) ... 6 for Friday (جمعه). */
    fun dayOfWeekIndex(date: JalaliDate): Int {
        val g = jalaliToGregorian(date.year, date.month, date.day)
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, g.year)
        cal.set(Calendar.MONTH, g.month - 1)
        cal.set(Calendar.DAY_OF_MONTH, g.day)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun addDays(date: JalaliDate, days: Int): JalaliDate {
        return d2j(j2d(date.year, date.month, date.day) + days)
    }

    fun addMonths(date: JalaliDate, months: Int): JalaliDate {
        val totalMonths = (date.year * 12 + (date.month - 1)) + months
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        val maxDay = monthLength(newYear, newMonth)
        return JalaliDate(newYear, newMonth, date.day.coerceAtMost(maxDay))
    }

    fun addYears(date: JalaliDate, years: Int): JalaliDate {
        val newYear = date.year + years
        val maxDay = monthLength(newYear, date.month)
        return JalaliDate(newYear, date.month, date.day.coerceAtMost(maxDay))
    }

    fun daysBetween(start: JalaliDate, end: JalaliDate): Int {
        return j2d(end.year, end.month, end.day) - j2d(start.year, start.month, start.day)
    }
}
