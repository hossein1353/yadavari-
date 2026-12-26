package com.example.util

import java.util.Calendar

object PersianFormat {
    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            if (c in '0'..'9') {
                sb.append(PERSIAN_DIGITS[c - '0'])
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, usePersianDigits: Boolean = true): String {
        val str = value.toString()
        return if (usePersianDigits) toPersianDigits(str) else str
    }

    fun formatTime(hour: Int, minute: Int, usePersianDigits: Boolean = true): String {
        val raw = "%02d:%02d".format(hour, minute)
        return if (usePersianDigits) toPersianDigits(raw) else raw
    }

    fun formatTimeFromMillis(epochMillis: Long, usePersianDigits: Boolean = true): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMillis
        return formatTime(
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            usePersianDigits
        )
    }

    fun relativeDayLabel(target: JalaliDate, today: JalaliDate = JalaliCalendar.today()): String {
        return when (JalaliCalendar.daysBetween(today, target)) {
            -1 -> "دیروز"
            0 -> "امروز"
            1 -> "فردا"
            2 -> "پس‌فردا"
            else -> target.formatDayMonth()
        }
    }

    fun greetingForHour(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String {
        return when (hour) {
            in 5..11 -> "صبح بخیر"
            in 12..16 -> "ظهر بخیر"
            in 17..20 -> "عصر بخیر"
            else -> "شب بخیر"
        }
    }

    /** Formats remaining millis into readable Persian countdown text (e.g., "۲ روز و ۵ ساعت و ۱۲ دقیقه مانده"). */
    fun formatCountdownReadable(
        targetMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        usePersianDigits: Boolean = true
    ): String {
        val diffMs = targetMillis - nowMillis
        if (diffMs <= 0L) return "زمان موعود گذشته است"

        val totalSeconds = diffMs / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L

        val parts = mutableListOf<String>()
        if (days > 0) parts.add("${formatNumber(days.toInt(), usePersianDigits)} روز")
        if (hours > 0) parts.add("${formatNumber(hours.toInt(), usePersianDigits)} ساعت")
        if (minutes > 0) parts.add("${formatNumber(minutes.toInt(), usePersianDigits)} دقیقه")
        if (days == 0L && (hours == 0L || seconds > 0L && minutes < 10L)) {
            parts.add("${formatNumber(seconds.toInt(), usePersianDigits)} ثانیه")
        }
        return if (parts.isEmpty()) "هم‌اکنون" else "${parts.joinToString(" و ")} مانده"
    }

    /** Formats compact live clock countdown (e.g., "۰۲:۱۵:۳۰" or "۳ روز • ۰۵:۲۰"). */
    fun formatCountdownCompact(
        targetMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        usePersianDigits: Boolean = true
    ): String {
        val diffMs = targetMillis - nowMillis
        if (diffMs <= 0L) return "سررسید گذشته"

        val totalSeconds = diffMs / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L

        val raw = if (days > 0) {
            "%d روز و %02d:%02d".format(days, hours, minutes)
        } else {
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        }
        return if (usePersianDigits) toPersianDigits(raw) else raw
    }
}
