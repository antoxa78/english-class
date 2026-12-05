package com.anton.englishclass.util

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeUtils {
    private val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(zone: ZoneId = ZoneId.systemDefault()): String = LocalDate.now(zone).format(isoDate)

    fun dateKey(date: LocalDate): String = date.format(isoDate)

    fun lastNDates(days: Int, zone: ZoneId = ZoneId.systemDefault()): List<LocalDate> {
        val today = LocalDate.now(zone)
        return (days - 1 downTo 0).map { offset -> today.minusDays(offset.toLong()) }
    }

    fun formattedDate(epochMillis: Long, locale: Locale = Locale.getDefault()): String {
        val date = java.time.Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return date.format(DateTimeFormatter.ofPattern("d MMMM", locale))
    }

    /** Difference in whole days, used by spaced repetition copy. */
    fun daysUntil(epochMillis: Long, now: Long = System.currentTimeMillis()): Long {
        val diff = epochMillis - now
        return if (diff <= 0) 0 else (diff + 24 * 60 * 60 * 1000L - 1) / (24 * 60 * 60 * 1000L)
    }
}
