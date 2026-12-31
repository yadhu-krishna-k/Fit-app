package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

interface ClockProvider {
  fun nowMillis(): Long
  fun timeZone(): TimeZone
}

object SystemClockProvider : ClockProvider {
  override fun nowMillis(): Long = System.currentTimeMillis()
  override fun timeZone(): TimeZone = TimeZone.getDefault()
}

/**
 * Local calendar date helper compatible with Android API 24+ without desugaring.
 * Stores dates as "yyyy-MM-dd" strings in the device's local timezone.
 */
object DateHelper {
  private const val KEY_PATTERN = "yyyy-MM-dd"
  private const val MIDNIGHT_BUFFER_MS = 150L

  fun dateKeyFor(
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val calendar = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMillis
    }
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
  }

  fun parseDateKey(
    dateKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Calendar {
    val parts = dateKey.split("-")
    val calendar = Calendar.getInstance(timeZone)
    calendar.clear()
    if (parts.size == 3) {
      val year = parts[0].toIntOrNull()
      val month = parts[1].toIntOrNull()
      val day = parts[2].toIntOrNull()
      if (year != null && month != null && day != null) {
        calendar.set(year, month - 1, day, 12, 0, 0)
        return calendar
      }
    }
    return calendar
  }

  /**
   * Returns 7 ordered local calendar date keys ending on [todayKey] (oldest first).
   */
  fun lastSevenDayKeys(
    todayKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): List<String> {
    val base = parseDateKey(todayKey, timeZone)
    return (CampusFitConstants.WEEK_DAYS_COUNT - 1 downTo 0).map { daysAgo ->
      val cal = base.clone() as Calendar
      cal.add(Calendar.DAY_OF_MONTH, -daysAgo)
      val year = cal.get(Calendar.YEAR)
      val month = cal.get(Calendar.MONTH) + 1
      val day = cal.get(Calendar.DAY_OF_MONTH)
      String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }
  }

  fun millisUntilNextMidnight(
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Long {
    val nextMidnight = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.DAY_OF_MONTH, 1)
    }
    return (nextMidnight.timeInMillis - nowMillis + MIDNIGHT_BUFFER_MS).coerceAtLeast(1_000L)
  }

  fun formatFullDate(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatPattern(dateKey, "EEEE, MMM d", locale, timeZone)

  fun formatMediumDate(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatPattern(dateKey, "EEE, MMM d", locale, timeZone)

  fun formatShortDayName(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatPattern(dateKey, "EEE", locale, timeZone)

  fun formatDayNumber(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatPattern(dateKey, "d", locale, timeZone)

  fun formatDateRange(
    startKey: String,
    endKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val start = formatPattern(startKey, "MMM d", locale, timeZone)
    val end = formatPattern(endKey, "MMM d", locale, timeZone)
    return "$start – $end"
  }

  private fun formatPattern(
    dateKey: String,
    pattern: String,
    locale: Locale,
    timeZone: TimeZone,
  ): String {
    val cal = parseDateKey(dateKey, timeZone)
    val formatter = SimpleDateFormat(pattern, locale).apply {
      this.timeZone = timeZone
    }
    return formatter.format(Date(cal.timeInMillis))
  }
}
