package com.darooyad.util

/**
 * Represents a single Jalali (Shamsi) date.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,   // 1..12
    val day: Int      // 1..31
) : Comparable<JalaliDate> {

    /** Returns "1405/04/04" zero-padded style key used for DB lookups. */
    fun toKey(): String =
        "%04d/%02d/%02d".format(year, month, day)

    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year - other.year
        if (month != other.month) return month - other.month
        return day - other.day
    }

    override fun toString(): String = toKey()
}
