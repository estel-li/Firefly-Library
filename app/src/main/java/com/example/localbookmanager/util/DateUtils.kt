package com.example.localbookmanager.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateUtils {
    private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun addDays(epochDay: Long, days: Int): Long = LocalDate.ofEpochDay(epochDay).plusDays(days.toLong()).toEpochDay()

    fun overdueDays(dueDateEpochDay: Long, todayEpochDay: Long): Long =
        if (dueDateEpochDay < todayEpochDay) todayEpochDay - dueDateEpochDay else 0

    fun formatEpochDay(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(formatter)
}
