package com.darooyad.util

/**
 * Small helpers for time-of-day buckets and 24h <-> Persian display.
 */
object TimeUtil {

    /** Returns the Persian bucket label for a given "HH:mm" string. */
    fun bucketLabel(time: String): String {
        val hour = time.substringBefore(':').toIntOrNull() ?: 8
        return when (hour) {
            in 5..10 -> "صبح"
            in 11..14 -> "ظهر"
            in 15..18 -> "عصر"
            else -> "شب"
        }
    }

    /** Returns the emoji icon for a given "HH:mm" string. */
    fun bucketIcon(time: String): String {
        val hour = time.substringBefore(':').toIntOrNull() ?: 8
        return when (hour) {
            in 5..10 -> "🌅"
            in 11..14 -> "☀️"
            in 15..18 -> "🌆"
            else -> "🌙"
        }
    }

    /** "08:05" -> "۸:۰۵ صبح" */
    fun toPersianClock(time: String): String {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val suffix = if (hour < 12) "صبح" else if (hour < 17) "بعدازظهر" else "شب"
        val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
        val persian = JalaliConverter.toPersianDigits(
            "$displayHour:${"%02d".format(minute)}"
        )
        return "$persian $suffix"
    }
}
