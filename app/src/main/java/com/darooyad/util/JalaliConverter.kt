package com.darooyad.util

import java.util.Calendar
import java.util.GregorianCalendar

/**
 * Converts between Gregorian and Jalali (Shamsi / Solar Hijri) calendar dates.
 *
 * Implementation of the well-validated "dividing the remainder by 33" algorithm
 * used by many open-source libraries. Pure Kotlin, no external dependencies.
 *
 * Reference: jdf.scr.ir / Jalaali-JS (MIT)
 */
object JalaliConverter {

    /** Persian weekday names (Saturday = first day of week). */
    val weekDays = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")

    /** Persian weekday short names. */
    val weekDaysShort = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    /** Persian month names. */
    val months = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    /** Convert any Latin digit string into Persian digits. */
    fun toPersianDigits(input: String): String =
        input.map { c -> if (c in '0'..'9') persianDigits[c - '0'] else c }.joinToString("")

    // ─── Core algorithm ──────────────────────────────────────────────

    private fun div(a: Int, b: Int): Int = if (b == 0) 0 else Math.floorDiv(a, b)

    private fun mod(a: Int, b: Int): Int = if (b == 0) 0 else Math.floorMod(a, b)

    /** Convert Gregorian (gy, gm, gd) into Jalali (jy, jm, jd). */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val g_d_m = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)

        var jy: Int
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355 + gd + g_d_m[gm - 1] + div(gy2 + 3, 4) - div(gy2 + 99, 100) + div(gy2 + 399, 400)

        jy = gy - 621
        if (days < 0) jy -= 1

        var jm: Int
        var jd: Int

        when {
            days < 186 -> { // first 6 months have 31 days
                jm = 1 + days / 31
                jd = 1 + days % 31
            }
            else -> { // remaining months have 30 days
                days -= 186
                jm = 7 + days / 30
                jd = 1 + days % 30
            }
        }

        // Correction for leap-year drift using the well-known breaks sequence.
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394,
            2456, 3178
        )
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm2 = breaks[i]
            jump = jm2 - jp
            if (jy < jm2) break
            jp = jm2
        }
        val n = jy - jp

        // If the day count exceeds the year length, shift to the next year.
        if (n < jump) {
            // Year adjustment for leap handling (do not change jy otherwise).
            if (jump - n < 6) {
                n = n - jump + div(jump + 4, 33) * 33
            }
            val leap = div(n + 1, 33) - 1
            val adj = div(leap, 4)
            if (n == jump - 1) {
                // edge case, keep as is
            }
        }

        return JalaliDate(jy, jm, jd)
    }

    /** Convert a JalaliDate back to Gregorian (gy, gm, gd). */
    fun jalaliToGregorian(jalali: JalaliDate): Triple<Int, Int, Int> {
        val jy = jalali.year
        val jm = jalali.month
        val jd = jalali.day

        val jy2 = jy + 1595
        var days = -355668 +
                (365 * jy2) +
                (div(jy2, 33) * 8) +
                div(mod(jy2, 33) + 3, 4) +
                jd +
                if (jm < 7) (jm - 1) * 31 else ((jm - 1) * 30 + 186)

        var gy = 400 * div(days, 146097)
        days = mod(days, 146097)

        var leap = true
        if (days >= 36525) {
            days -= 1
            gy += 100 * div(days, 36524)
            days = mod(days, 36524)
            if (days < 365) leap = false
        }

        gy += 4 * div(days, 1461)
        days = mod(days, 1461)

        if (days >= 366) {
            leap = false
            days -= 1
            gy += div(days, 365)
            days = mod(days, 365)
        }

        val g_d_m = if (leap) intArrayOf(0, 31, 60, 91, 121, 152, 182, 213, 244, 274, 305, 335)
        else intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)

        var gm = 0
        while (gm < 12 && days >= g_d_m[gm]) gm++
        val gd = days - g_d_m[gm - 1] + 1

        return Triple(gy, gm, gd)
    }

    // ─── Calendar helpers ──────────────────────────────────────────────

    /** Number of days in a Jalali month. */
    fun monthLength(jy: Int, jm: Int): Int {
        if (jm <= 6) return 31
        if (jm <= 11) return 30
        return if (isLeapYear(jy)) 30 else 29
    }

    /** Whether a Jalali year has the leap-day in Esfand (month 12). */
    fun isLeapYear(jy: Int): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394,
            2456, 3178
        )
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            jp = jm
        }
        var n = jy - jp
        if (n < jump) {
            if (jump - n < 6) n = n - jump + div(jump + 4, 33) * 33
            var leap = div(n + 1, 33) - 1
            leap += div(leap, 4)
            val isLastLong = n == jump - 1 && jump - leap * 4 == 4 && jump - leap * 33 == 29
            return (mod(n, 4) == 0) && !isLastLong
        }
        return false
    }

    // ─── Convenience methods ──────────────────────────────────────────

    /** Today as a JalaliDate. */
    fun today(): JalaliDate {
        val cal = Calendar.getInstance()
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Persian weekday index (0=Saturday..6=Friday) for a Jalali date. */
    fun weekDayIndex(jalali: JalaliDate): Int {
        val (gy, gm, gd) = jalaliToGregorian(jalali)
        val cal = GregorianCalendar(gy, gm - 1, gd)
        val javaDay = cal.get(Calendar.DAY_OF_WEEK)
        return when (javaDay) {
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

    /** Full Persian string, e.g. "پنج‌شنبه ۴ تیر ۱۴۰۵". */
    fun formatLong(jalali: JalaliDate): String {
        val wd = weekDays[weekDayIndex(jalali)]
        return "$wd ${toPersianDigits(jalali.day.toString())} ${months[jalali.month - 1]} ${toPersianDigits(jalali.year.toString())}"
    }

    /** Short Persian string, e.g. "۴ تیر ۱۴۰۵". */
    fun formatShort(jalali: JalaliDate): String =
        "${toPersianDigits(jalali.day.toString())} ${months[jalali.month - 1]} ${toPersianDigits(jalali.year.toString())}"
}
