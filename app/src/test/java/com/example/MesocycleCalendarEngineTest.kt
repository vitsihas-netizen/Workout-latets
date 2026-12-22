package com.example

import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.DayPerformanceStatus
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.model.MuscleGroup
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MesocycleCalendarEngineTest {

  private fun epochDayOf(year: Int, monthZeroBased: Int, day: Int): Long {
    val cal =
      Calendar.getInstance().apply {
        clear()
        set(year, monthZeroBased, day, 12, 0, 0)
      }
    return MesocycleCalendarEngine.epochDayFromMillis(cal.timeInMillis)
  }

  private fun millisOf(year: Int, monthZeroBased: Int, day: Int, hour: Int = 18): Long {
    val cal =
      Calendar.getInstance().apply {
        clear()
        set(year, monthZeroBased, day, hour, 0, 0)
      }
    return cal.timeInMillis
  }

  @Test
  fun `week advances strictly on Monday boundaries and yesterday keeps its exact week`() {
    val mondayWk1 = epochDayOf(2026, Calendar.NOVEMBER, 9) // Mon Nov 9
    val sundayWk1 = epochDayOf(2026, Calendar.NOVEMBER, 15) // Sun Nov 15
    val mondayWk2 = epochDayOf(2026, Calendar.NOVEMBER, 16) // Mon Nov 16

    assertEquals(mondayWk1, MesocycleCalendarEngine.mondayOfWeekEpochDay(sundayWk1))
    assertEquals(1, MesocycleCalendarEngine.computeWeekForDate(mondayWk1, mondayWk1, 6))
    assertEquals(1, MesocycleCalendarEngine.computeWeekForDate(sundayWk1, mondayWk1, 6))
    assertEquals(2, MesocycleCalendarEngine.computeWeekForDate(mondayWk2, mondayWk1, 6))

    // If Today is Mon Nov 16 (Week 2), Yesterday (Sun Nov 15) is strictly Week 1
    val yesterday = mondayWk2 - 1L
    assertEquals(sundayWk1, yesterday)
    assertEquals(1, MesocycleCalendarEngine.computeWeekForDate(yesterday, mondayWk1, 6))
  }

  @Test
  fun `week strip marks trained, fatigued, missed, today pending, and sunday rest accurately`() {
    val mondayWk1 = epochDayOf(2026, Calendar.NOVEMBER, 9)
    val thursdayToday = epochDayOf(2026, Calendar.NOVEMBER, 12) // Thu Nov 12 = Today

    val monSession =
      WorkoutSessionEntity(
        id = 1L,
        muscleGroup = MuscleGroup.CHEST,
        startedAt = millisOf(2026, Calendar.NOVEMBER, 9, 17),
        endedAt = millisOf(2026, Calendar.NOVEMBER, 9, 18),
        mesocycleId = 1L,
        weekNumber = 1,
        isDeloadSession = false,
        totalTonnageKg = 3500.0,
      )
    val tueSession =
      WorkoutSessionEntity(
        id = 2L,
        muscleGroup = MuscleGroup.BACK,
        startedAt = millisOf(2026, Calendar.NOVEMBER, 10, 17),
        endedAt = millisOf(2026, Calendar.NOVEMBER, 10, 18),
        mesocycleId = 1L,
        weekNumber = 1,
        isDeloadSession = false,
        totalTonnageKg = 4100.0,
      )
    val tueLowReadiness =
      ReadinessCheckInEntity(
        id = 1L,
        sleepQuality = 1,
        muscleSoreness = 5,
        jointFatigue = 4,
        readinessScore = 38,
        recommendDeload = true,
        checkInEpochDay = epochDayOf(2026, Calendar.NOVEMBER, 10),
        evaluatedEpochDay = epochDayOf(2026, Calendar.NOVEMBER, 9),
        mesocycleWeek = 1,
      )

    val strip =
      MesocycleCalendarEngine.buildWeekStripDays(
        startMondayEpochDay = mondayWk1,
        weekNumber = 1,
        todayEpochDay = thursdayToday,
        sessions = listOf(monSession, tueSession),
        readinessHistory = listOf(tueLowReadiness),
      )

    assertEquals(7, strip.size)
    assertEquals(DayPerformanceStatus.TRAINED_OPTIMAL, strip[0].status) // Mon
    assertEquals(DayPerformanceStatus.TRAINED_FATIGUED, strip[1].status) // Tue
    assertEquals(DayPerformanceStatus.MISSED, strip[2].status) // Wed
    assertEquals(DayPerformanceStatus.TODAY_PENDING, strip[3].status) // Thu (Today)
    assertTrue(strip[3].isToday)
    assertEquals(DayPerformanceStatus.UPCOMING, strip[4].status) // Fri
    assertEquals(DayPerformanceStatus.UPCOMING, strip[5].status) // Sat
    assertEquals(DayPerformanceStatus.REST_SUNDAY, strip[6].status) // Sun
    assertTrue(strip[6].isRestDay)
  }

  @Test
  fun `month grid aligns Monday-Sunday and cross-year jump calculates exact week offset`() {
    val nov2026Today = epochDayOf(2026, Calendar.NOVEMBER, 15)
    val startMonday = epochDayOf(2026, Calendar.NOVEMBER, 9)
    val cells =
      MesocycleCalendarEngine.buildMonthGridDays(
        year = 2026,
        monthZeroBased = Calendar.NOVEMBER,
        startMondayEpochDay = startMonday,
        todayEpochDay = nov2026Today,
        sessions = emptyList(),
        readinessHistory = emptyList(),
      )

    // Nov 1, 2026 is a Sunday -> 6 leading nulls (Mon..Sat), 30 days -> 36 -> padded to 42 (6 rows)
    assertEquals(42, cells.size)
    assertEquals(null, cells[0])
    assertEquals("1", cells[6]?.dayNumber)
    assertTrue(cells[6]?.isRestDay == true)

    val jan2025Day = epochDayOf(2025, Calendar.JANUARY, 15)
    val jan2025Monday = MesocycleCalendarEngine.mondayOfWeekEpochDay(jan2025Day)
    val offset = MesocycleCalendarEngine.weekOffsetBetween(startMonday, jan2025Monday)
    assertTrue(offset < -90)
    assertEquals(jan2025Monday, startMonday + offset.toLong() * 7L)
  }
}
