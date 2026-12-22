package com.example.domain.engine

import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class DayPerformanceStatus {
  TRAINED_OPTIMAL,
  TRAINED_FATIGUED,
  TODAY_PENDING,
  MISSED,
  REST_SUNDAY,
  REST_SUNDAY_LOGGED,
  UPCOMING,
}

data class CalendarDayStatus(
  val epochDay: Long,
  val dayOfWeekShort: String,
  val dayNumber: String,
  val fullDateLabel: String,
  val isToday: Boolean,
  val isPast: Boolean,
  val isFuture: Boolean,
  val isRestDay: Boolean,
  val mesocycleWeek: Int,
  val mesocycleDayOfWeek: Int,
  val sessions: List<WorkoutSessionEntity>,
  val readinessCheckIn: ReadinessCheckInEntity?,
  val status: DayPerformanceStatus,
)

object MesocycleCalendarEngine {

  private const val MILLIS_PER_DAY = 86_400_000L

  private val threadLocalFormatters =
    ThreadLocal.withInitial { mutableMapOf<Pair<String, Locale>, SimpleDateFormat>() }

  private fun formatDatePattern(pattern: String, millis: Long): String {
    val locale = Locale.getDefault()
    val cache = threadLocalFormatters.get() ?: mutableMapOf<Pair<String, Locale>, SimpleDateFormat>().also {
      threadLocalFormatters.set(it)
    }
    val formatter = cache.getOrPut(pattern to locale) { SimpleDateFormat(pattern, locale) }
    return formatter.format(Date(millis))
  }

  fun epochDayFromMillis(millis: Long = System.currentTimeMillis()): Long {
    val local = Calendar.getInstance().apply { timeInMillis = millis }
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
          local.get(Calendar.YEAR),
          local.get(Calendar.MONTH),
          local.get(Calendar.DAY_OF_MONTH),
          0,
          0,
          0,
        )
        set(Calendar.MILLISECOND, 0)
      }
    return utc.timeInMillis / MILLIS_PER_DAY
  }

  fun epochDayOf(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
    val safeYear = year.coerceIn(1970, 2100)
    val safeMonth = monthZeroBased.coerceIn(0, 11)
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(safeYear, safeMonth, dayOfMonth.coerceIn(1, 31), 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return utc.timeInMillis / MILLIS_PER_DAY
  }

  fun startOfDayMillis(epochDay: Long): Long {
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
      }
    val local =
      Calendar.getInstance().apply {
        clear()
        set(
          utc.get(Calendar.YEAR),
          utc.get(Calendar.MONTH),
          utc.get(Calendar.DAY_OF_MONTH),
          0,
          0,
          0,
        )
        set(Calendar.MILLISECOND, 0)
      }
    return local.timeInMillis
  }

  fun endOfDayMillis(epochDay: Long): Long = startOfDayMillis(epochDay + 1L)

  /**
   * Returns the Monday epochDay of the ISO week containing [epochDay].
   * Calendar.MONDAY = 2 .. Calendar.SATURDAY = 7, Calendar.SUNDAY = 1.
   */
  fun mondayOfWeekEpochDay(epochDay: Long): Long {
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
      }
    val dow = utc.get(Calendar.DAY_OF_WEEK)
    val offsetFromMonday =
      when (dow) {
        Calendar.SUNDAY -> 6L
        else -> (dow - Calendar.MONDAY).toLong()
      }
    return epochDay - offsetFromMonday
  }

  fun mondayOfCurrentWeek(nowMillis: Long = System.currentTimeMillis()): Long =
    mondayOfWeekEpochDay(epochDayFromMillis(nowMillis))

  fun yearAndMonthOf(epochDay: Long): Pair<Int, Int> {
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
      }
    return utc.get(Calendar.YEAR) to utc.get(Calendar.MONTH)
  }

  fun weekOffsetBetween(fromMondayEpochDay: Long, toMondayEpochDay: Long): Int =
    Math.floorDiv(toMondayEpochDay - fromMondayEpochDay, 7L)
      .coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong())
      .toInt()

  /**
   * Deterministic mesocycle week rule:
   * Week 1 begins on [startMondayEpochDay] (Monday) and advances strictly every 7 calendar days.
   */
  fun computeRawWeekForDate(dateEpochDay: Long, startMondayEpochDay: Long): Int {
    val diff = dateEpochDay - startMondayEpochDay
    val weekOffset = Math.floorDiv(diff, 7L).toInt()
    return weekOffset + 1
  }

  fun computeWeekForDate(
    dateEpochDay: Long,
    startMondayEpochDay: Long,
    totalWeeks: Int,
  ): Int = computeRawWeekForDate(dateEpochDay, startMondayEpochDay).coerceIn(1, totalWeeks.coerceAtLeast(1))

  fun weekDateRange(startMondayEpochDay: Long, weekNumber: Int): Pair<Long, Long> {
    val weekStart = startMondayEpochDay + (weekNumber - 1).toLong() * 7L
    return weekStart to (weekStart + 6L)
  }

  fun buildWeekStripDays(
    startMondayEpochDay: Long,
    weekNumber: Int,
    todayEpochDay: Long,
    sessions: List<WorkoutSessionEntity>,
    readinessHistory: List<ReadinessCheckInEntity>,
    restDayOfWeekPredicate: (Int) -> Boolean = { it == 7 },
  ): List<CalendarDayStatus> {
    val (weekStart, _) = weekDateRange(startMondayEpochDay, weekNumber)
    return buildWeekStripDaysForMonday(
      weekMondayEpochDay = weekStart,
      startMondayEpochDay = startMondayEpochDay,
      todayEpochDay = todayEpochDay,
      sessions = sessions,
      readinessHistory = readinessHistory,
      restDayOfWeekPredicate = restDayOfWeekPredicate,
    )
  }

  fun buildWeekStripDaysForMonday(
    weekMondayEpochDay: Long,
    startMondayEpochDay: Long,
    todayEpochDay: Long,
    sessions: List<WorkoutSessionEntity>,
    readinessHistory: List<ReadinessCheckInEntity>,
    restDayOfWeekPredicate: (Int) -> Boolean = { it == 7 },
  ): List<CalendarDayStatus> {
    val shortNames = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    val sessionsByDay = sessions.groupBy { epochDayFromMillis(it.endedAt) }
    val readinessByCheckInDay = readinessHistory.associateBy { it.checkInEpochDay }
    val rawWeek = computeRawWeekForDate(weekMondayEpochDay, startMondayEpochDay)

    return (0 until 7).map { idx ->
      val dayEpoch = weekMondayEpochDay + idx
      val dow = idx + 1
      buildDayStatus(
        dayEpoch = dayEpoch,
        dayOfWeekShort = shortNames[idx],
        isRestDay = restDayOfWeekPredicate(dow),
        mesoWeek = rawWeek,
        mesoDayOfWeek = dow,
        todayEpochDay = todayEpochDay,
        sessionsByDay = sessionsByDay,
        readinessByCheckInDay = readinessByCheckInDay,
      )
    }
  }

  fun buildMonthGridDays(
    year: Int,
    monthZeroBased: Int,
    startMondayEpochDay: Long,
    todayEpochDay: Long,
    sessions: List<WorkoutSessionEntity>,
    readinessHistory: List<ReadinessCheckInEntity>,
    restDayOfWeekPredicate: (Int) -> Boolean = { it == 7 },
  ): List<CalendarDayStatus?> {
    val safeYear = year.coerceIn(1970, 2100)
    val safeMonth = monthZeroBased.coerceIn(0, 11)
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(safeYear, safeMonth, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDow = cal.get(Calendar.DAY_OF_WEEK)
    val leadingNulls = if (firstDow == Calendar.SUNDAY) 6 else firstDow - Calendar.MONDAY

    val shortNames = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    val sessionsByDay = sessions.groupBy { epochDayFromMillis(it.endedAt) }
    val readinessByCheckInDay = readinessHistory.associateBy { it.checkInEpochDay }

    val cells = mutableListOf<CalendarDayStatus?>()
    repeat(leadingNulls) { cells.add(null) }

    val firstEpoch = epochDayOf(year, monthZeroBased, 1)
    for (dayOffset in 0 until daysInMonth) {
      val dayEpoch = firstEpoch + dayOffset
      val dowIndex = (leadingNulls + dayOffset) % 7
      val dow = dowIndex + 1
      val rawWeek = computeRawWeekForDate(dayEpoch, startMondayEpochDay)
      cells.add(
        buildDayStatus(
          dayEpoch = dayEpoch,
          dayOfWeekShort = shortNames[dowIndex],
          isRestDay = restDayOfWeekPredicate(dow),
          mesoWeek = rawWeek,
          mesoDayOfWeek = dow,
          todayEpochDay = todayEpochDay,
          sessionsByDay = sessionsByDay,
          readinessByCheckInDay = readinessByCheckInDay,
        )
      )
    }

    while (cells.size % 7 != 0) {
      cells.add(null)
    }
    return cells
  }

  private fun buildDayStatus(
    dayEpoch: Long,
    dayOfWeekShort: String,
    isRestDay: Boolean,
    mesoWeek: Int,
    mesoDayOfWeek: Int,
    todayEpochDay: Long,
    sessionsByDay: Map<Long, List<WorkoutSessionEntity>>,
    readinessByCheckInDay: Map<Long, ReadinessCheckInEntity>,
  ): CalendarDayStatus {
    val isToday = dayEpoch == todayEpochDay
    val isPast = dayEpoch < todayEpochDay
    val isFuture = dayEpoch > todayEpochDay
    val daySessions = sessionsByDay[dayEpoch].orEmpty()
    val dayReadiness = readinessByCheckInDay[dayEpoch]
    val hasWorkout = daySessions.isNotEmpty()
    val lowReadiness =
      dayReadiness?.recommendDeload == true || (dayReadiness?.readinessScore ?: 100) < 48

    val status =
      when {
        isRestDay && hasWorkout -> DayPerformanceStatus.REST_SUNDAY_LOGGED
        isRestDay -> DayPerformanceStatus.REST_SUNDAY
        hasWorkout && lowReadiness -> DayPerformanceStatus.TRAINED_FATIGUED
        hasWorkout -> DayPerformanceStatus.TRAINED_OPTIMAL
        isToday -> DayPerformanceStatus.TODAY_PENDING
        isPast -> DayPerformanceStatus.MISSED
        else -> DayPerformanceStatus.UPCOMING
      }

    return CalendarDayStatus(
      epochDay = dayEpoch,
      dayOfWeekShort = dayOfWeekShort,
      dayNumber = formatDayNumber(dayEpoch),
      fullDateLabel = formatDayWithDate(dayEpoch),
      isToday = isToday,
      isPast = isPast,
      isFuture = isFuture,
      isRestDay = isRestDay,
      mesocycleWeek = mesoWeek,
      mesocycleDayOfWeek = mesoDayOfWeek,
      sessions = daySessions,
      readinessCheckIn = dayReadiness,
      status = status,
    )
  }

  fun formatDayNumber(epochDay: Long): String =
    formatDatePattern("d", middayMillis(epochDay))

  fun formatDayWithDate(epochDay: Long): String =
    formatDatePattern("EEE, MMM d", middayMillis(epochDay))

  fun formatShortMonthDay(epochDay: Long): String =
    formatDatePattern("MMM d", middayMillis(epochDay))

  fun formatMonthYear(epochDay: Long): String =
    formatDatePattern("MMM yyyy", middayMillis(epochDay))

  fun formatFullMonthYear(year: Int, monthZeroBased: Int): String =
    formatDatePattern("MMMM yyyy", middayMillis(epochDayOf(year, monthZeroBased, 1)))

  fun formatMonthName(monthZeroBased: Int): String =
    formatDatePattern("MMMM", middayMillis(epochDayOf(2026, monthZeroBased, 1)))

  fun formatWeekSpan(startEpochDay: Long, endEpochDay: Long): String {
    val startYear = yearAndMonthOf(startEpochDay).first
    val endYear = yearAndMonthOf(endEpochDay).first
    return if (startYear != endYear) {
      "${formatDatePattern("MMM d, yyyy", middayMillis(startEpochDay))} – ${formatDatePattern("MMM d, yyyy", middayMillis(endEpochDay))}"
    } else {
      "${formatDatePattern("MMM d", middayMillis(startEpochDay))} – ${formatDatePattern("MMM d", middayMillis(endEpochDay))}"
    }
  }

  private fun middayMillis(epochDay: Long): Long = startOfDayMillis(epochDay) + 12L * 60L * 60L * 1000L
}
