package com.example.localbookmanager.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DateUtilsTest {
    @Test
    fun addDaysAddsExpectedNumberOfDays() {
        val start = LocalDate.of(2026, 6, 14).toEpochDay()

        val result = DateUtils.addDays(start, 30)

        assertEquals(LocalDate.of(2026, 7, 14).toEpochDay(), result)
    }

    @Test
    fun overdueDaysReturnsZeroWhenDueDateIsTodayOrFuture() {
        val today = LocalDate.of(2026, 6, 14).toEpochDay()

        assertEquals(0, DateUtils.overdueDays(today, today))
        assertEquals(0, DateUtils.overdueDays(today + 1, today))
    }

    @Test
    fun overdueDaysReturnsDifferenceWhenDueDateIsBeforeToday() {
        val today = LocalDate.of(2026, 6, 14).toEpochDay()

        assertEquals(3, DateUtils.overdueDays(today - 3, today))
    }

    @Test
    fun formatEpochDayUsesIsoDate() {
        val day = LocalDate.of(2026, 6, 14).toEpochDay()

        assertEquals("2026-06-14", DateUtils.formatEpochDay(day))
    }
}
