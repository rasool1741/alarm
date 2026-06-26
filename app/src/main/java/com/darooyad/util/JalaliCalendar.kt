package com.darooyad.util

/**
 * Generates the grid data needed to render a Shamsi month view.
 *
 * Each cell is either a real day of the month or null (padding before day 1
 * or trailing empty space).
 */
data class CalendarCell(
    val date: JalaliDate,
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean
)

object JalaliCalendar {

    /** Returns a flat list (size up to 42) representing one month view. */
    fun monthGrid(year: Int, month: Int, today: JalaliDate = JalaliConverter.today()): List<CalendarCell?> {
        val cells = mutableListOf<CalendarCell?>()

        // 1) Padding: number of leading empty cells equals weekday index of day 1.
        val firstWeekday = JalaliConverter.weekDayIndex(JalaliDate(year, month, 1))
        for (i in 0 until firstWeekday) cells.add(null)

        // 2) Real days
        val monthLen = JalaliConverter.monthLength(year, month)
        for (d in 1..monthLen) {
            val date = JalaliDate(year, month, d)
            cells.add(
                CalendarCell(
                    date = date,
                    day = d,
                    isCurrentMonth = true,
                    isToday = date == today
                )
            )
        }

        // 3) Pad to full weeks
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }

    /** Move forward/back one month, wrapping the year. */
    fun addMonths(jalali: JalaliDate, delta: Int): JalaliDate {
        var m = jalali.month + delta
        var y = jalali.year
        while (m > 12) { m -= 12; y += 1 }
        while (m < 1) { m += 12; y -= 1 }
        val maxDay = JalaliConverter.monthLength(y, m)
        val d = minOf(jalali.day, maxDay)
        return JalaliDate(y, m, d)
    }
}
