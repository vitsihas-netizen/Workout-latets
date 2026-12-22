package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.CalendarDayStatus
import com.example.domain.engine.DayPerformanceStatus
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface

private data class QuickJumpOption(
  val label: String,
  val targetYear: Int,
  val targetMonthZero: Int,
  val isTodayJump: Boolean = false,
)

@Composable
fun CalendarJumperSheet(
  initialFocusedEpochDay: Long,
  todayEpochDay: Long,
  startMondayEpochDay: Long,
  totalWeeks: Int,
  sessions: List<WorkoutSessionEntity>,
  readinessHistory: List<ReadinessCheckInEntity>,
  onSelectDate: (Long) -> Unit,
  onJumpToToday: () -> Unit,
  onDismiss: () -> Unit,
  restDayOfWeekPredicate: (Int) -> Boolean = { it == 7 },
) {
  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = AlabasterBackground,
  ) {
    CalendarJumperContent(
      initialFocusedEpochDay = initialFocusedEpochDay,
      todayEpochDay = todayEpochDay,
      startMondayEpochDay = startMondayEpochDay,
      totalWeeks = totalWeeks,
      sessions = sessions,
      readinessHistory = readinessHistory,
      onSelectDate = onSelectDate,
      onJumpToToday = onJumpToToday,
      restDayOfWeekPredicate = restDayOfWeekPredicate,
    )
  }
}

@Composable
internal fun CalendarJumperContent(
  initialFocusedEpochDay: Long,
  todayEpochDay: Long,
  startMondayEpochDay: Long,
  totalWeeks: Int,
  sessions: List<WorkoutSessionEntity>,
  readinessHistory: List<ReadinessCheckInEntity>,
  onSelectDate: (Long) -> Unit,
  onJumpToToday: () -> Unit,
  restDayOfWeekPredicate: (Int) -> Boolean = { it == 7 },
) {
  val (initYear, initMonth) =
    remember(initialFocusedEpochDay) {
      MesocycleCalendarEngine.yearAndMonthOf(initialFocusedEpochDay)
    }
  val (todayYear, todayMonth) =
    remember(todayEpochDay) { MesocycleCalendarEngine.yearAndMonthOf(todayEpochDay) }
  val (blockStartYear, blockStartMonth) =
    remember(startMondayEpochDay) { MesocycleCalendarEngine.yearAndMonthOf(startMondayEpochDay) }
  val (deloadYear, deloadMonth) =
    remember(startMondayEpochDay, totalWeeks) {
      val (deloadStart, _) = MesocycleCalendarEngine.weekDateRange(startMondayEpochDay, totalWeeks)
      MesocycleCalendarEngine.yearAndMonthOf(deloadStart)
    }

  var displayYear by remember(initialFocusedEpochDay) { mutableIntStateOf(initYear) }
  var displayMonth by remember(initialFocusedEpochDay) { mutableIntStateOf(initMonth) }

  val monthCells =
    remember(displayYear, displayMonth, startMondayEpochDay, todayEpochDay, sessions, readinessHistory, restDayOfWeekPredicate) {
      MesocycleCalendarEngine.buildMonthGridDays(
        year = displayYear,
        monthZeroBased = displayMonth,
        startMondayEpochDay = startMondayEpochDay,
        todayEpochDay = todayEpochDay,
        sessions = sessions,
        readinessHistory = readinessHistory,
        restDayOfWeekPredicate = restDayOfWeekPredicate,
      )
    }

  val monthWorkouts = remember(monthCells) { monthCells.filterNotNull().sumOf { it.sessions.size } }
  val monthCheckIns =
    remember(monthCells) { monthCells.filterNotNull().count { it.readinessCheckIn != null } }

  fun shiftMonth(delta: Int) {
    val totalMonths = displayYear * 12 + displayMonth + delta
    val nextYear = Math.floorDiv(totalMonths, 12).coerceIn(2020, 2035)
    val nextMonth = ((totalMonths % 12) + 12) % 12
    displayYear = nextYear
    displayMonth = nextMonth
  }

  val quickJumps =
    remember(todayYear, todayMonth, blockStartYear, blockStartMonth, deloadYear, deloadMonth, totalWeeks) {
      fun offsetMonth(baseY: Int, baseM: Int, delta: Int): Pair<Int, Int> {
        val total = baseY * 12 + baseM + delta
        return Math.floorDiv(total, 12).coerceIn(2020, 2035) to (((total % 12) + 12) % 12)
      }
      val (m1Y, m1M) = offsetMonth(todayYear, todayMonth, -1)
      val (m6Y, m6M) = offsetMonth(todayYear, todayMonth, -6)
      val (y1Y, y1M) = offsetMonth(todayYear, todayMonth, -12)
      val (p1Y, p1M) = offsetMonth(todayYear, todayMonth, 1)
      listOf(
        QuickJumpOption("Today", todayYear, todayMonth, isTodayJump = true),
        QuickJumpOption("-1 Mo", m1Y, m1M),
        QuickJumpOption("-6 Mos", m6Y, m6M),
        QuickJumpOption("-1 Yr", y1Y, y1M),
        QuickJumpOption("+1 Mo", p1Y, p1M),
        QuickJumpOption("Block Wk 1", blockStartYear, blockStartMonth),
        QuickJumpOption("Wk $totalWeeks Deload", deloadYear, deloadMonth),
      )
    }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AppSheetHeader(
      eyebrow = "FULL CALENDAR NAVIGATION",
      title = "Jump to Any Date",
      trailing = {
        AppHeaderActionButton(
          label = "Today",
          icon = Icons.Default.Today,
          onClick = onJumpToToday,
          containerColor = CobaltPrimary,
          contentColor = OnAccentLight,
          borderColor = CobaltPrimary,
          modifier = Modifier.testTag("sheet_jump_today_btn"),
        )
      },
    )

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(end = 4.dp),
    ) {
      items(quickJumps) { opt ->
        val isCurrentMonthShown =
          displayYear == opt.targetYear && displayMonth == opt.targetMonthZero
        AppChoiceChip(
          label = opt.label,
          selected = opt.isTodayJump || isCurrentMonthShown,
          onClick = {
            if (opt.isTodayJump) {
              onJumpToToday()
            } else {
              displayYear = opt.targetYear
              displayMonth = opt.targetMonthZero
            }
          },
          containerColor = PureCardSurface,
          selectedContainerColor = if (opt.isTodayJump) CobaltContainer else ObsidianSurface,
          contentColor = SlatePrimaryText,
          selectedContentColor = if (opt.isTodayJump) CobaltPrimary else OnAccentLight,
          selectedBorderColor = if (opt.isTodayJump) CobaltPrimary else ObsidianSurface,
        )
      }
    }

    // Year + Month Stepper Bar with full 48x48dp IconButtons
    BorderedTableBox(cornerRadius = AppDesignTokens.InsetCardCornerRadius) {
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = { displayYear = (displayYear - 1).coerceAtLeast(2020) },
            enabled = displayYear > 2020,
            modifier = Modifier.size(48.dp).testTag("cal_prev_year_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = "Previous year",
              tint = SlatePrimaryText,
            )
          }
          Text(
            text = displayYear.toString(),
            style = NumericTabularMedium.copy(fontSize = 15.sp),
            color = SlatePrimaryText,
            maxLines = 1,
          )
          IconButton(
            onClick = { displayYear = (displayYear + 1).coerceAtMost(2035) },
            enabled = displayYear < 2035,
            modifier = Modifier.size(48.dp).testTag("cal_next_year_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Next year",
              tint = SlatePrimaryText,
            )
          }
        }
        VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
        Row(
          modifier = Modifier.weight(1.25f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = { shiftMonth(-1) },
            modifier = Modifier.size(48.dp).testTag("cal_prev_month_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = "Previous month",
              tint = SlatePrimaryText,
            )
          }
          Text(
            text = MesocycleCalendarEngine.formatMonthName(displayMonth),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = CobaltPrimary,
            maxLines = 1,
          )
          IconButton(
            onClick = { shiftMonth(1) },
            modifier = Modifier.size(48.dp).testTag("cal_next_month_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Next month",
              tint = SlatePrimaryText,
            )
          }
        }
      }
    }

    BorderedTableBox(cornerRadius = AppDesignTokens.CardCornerRadius) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(TableHeaderSurface)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = MesocycleCalendarEngine.formatFullMonthYear(displayYear, displayMonth),
          style = MaterialTheme.typography.titleSmall,
          color = SlatePrimaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Text(
          text = "$monthWorkouts workouts • $monthCheckIns check-ins",
          style = MaterialTheme.typography.labelSmall,
          color = SlateSecondaryText,
          maxLines = 1,
          softWrap = false,
        )
      }
      HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      ) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { idx, letter ->
          Text(
            text = letter,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (idx == 6) CrimsonAnatomy else SlateSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
          )
        }
      }

      val rows = monthCells.chunked(7)
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rows.forEach { weekRow ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            weekRow.forEach { cell ->
              if (cell == null) {
                Spacer(modifier = Modifier.weight(1f).height(48.dp))
              } else {
                MonthGridCell(
                  day = cell,
                  onClick = { onSelectDate(cell.epochDay) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }

    // Visual legend explaining calendar colors in a uniform 2x2 grid
    val legendItems =
      listOf(
        EmeraldDeepText to "Trained Optimal",
        AmberDeepText to "Trained Fatigued",
        CobaltPrimary to "Today",
        CrimsonAnatomy to "Sunday Rest",
      )
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      legendItems.chunked(2).forEach { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          pair.forEach { (color, label) ->
            CalendarLegendChip(color = color, label = label)
          }
        }
      }
    }

    Text(
      text = "Tap any date to jump the dashboard strip to that week and inspect its logs.",
      style = MaterialTheme.typography.bodySmall,
      color = SlateSecondaryText,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    )
  }
}

@Composable
private fun CalendarLegendChip(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = SlateSecondaryText,
    )
  }
}

@Composable
private fun MonthGridCell(
  day: CalendarDayStatus,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg =
    when (day.status) {
      DayPerformanceStatus.TRAINED_OPTIMAL -> EmeraldContainer
      DayPerformanceStatus.TRAINED_FATIGUED -> AmberContainer
      DayPerformanceStatus.REST_SUNDAY,
      DayPerformanceStatus.REST_SUNDAY_LOGGED -> CrimsonContainer.copy(alpha = 0.6f)
      DayPerformanceStatus.TODAY_PENDING -> CobaltContainer
      else -> PureCardSurface
    }
  val borderColor =
    when {
      day.isToday -> CobaltPrimary
      day.status == DayPerformanceStatus.TRAINED_OPTIMAL -> EmeraldSuccess.copy(alpha = 0.55f)
      day.status == DayPerformanceStatus.TRAINED_FATIGUED -> AmberWarning.copy(alpha = 0.55f)
      day.isRestDay -> CrimsonAnatomy.copy(alpha = 0.35f)
      else -> TableGridLine
    }
  val dotColor =
    when (day.status) {
      DayPerformanceStatus.TRAINED_OPTIMAL -> EmeraldSuccess
      DayPerformanceStatus.TRAINED_FATIGUED -> AmberWarning
      DayPerformanceStatus.TODAY_PENDING -> CobaltPrimary
      DayPerformanceStatus.MISSED -> CrimsonAnatomy.copy(alpha = 0.45f)
      DayPerformanceStatus.REST_SUNDAY -> CrimsonAnatomy
      DayPerformanceStatus.REST_SUNDAY_LOGGED -> EmeraldSuccess
      DayPerformanceStatus.UPCOMING -> null
    }

  Surface(
    modifier =
      modifier
        .defaultMinSize(minHeight = 48.dp)
        .clip(AppDesignTokens.ControlShape)
        .clickable(onClick = onClick),
    shape = AppDesignTokens.ControlShape,
    color = bg,
    border = BorderStroke(if (day.isToday) 1.5.dp else 0.75.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = day.dayNumber,
        style =
          NumericTabularSmall.copy(
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 12.sp,
          ),
        color =
          when {
            day.isToday -> CobaltPrimary
            day.isRestDay -> CrimsonAnatomy
            day.isFuture -> SlateSecondaryText
            else -> SlatePrimaryText
          },
      )
      if (dotColor != null) {
        Box(
          modifier = Modifier.size(5.dp).clip(CircleShape).background(dotColor),
        )
      } else {
        Spacer(modifier = Modifier.size(5.dp))
      }
    }
  }
}
