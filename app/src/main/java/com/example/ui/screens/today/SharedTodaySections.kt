package com.example.ui.screens.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.CalendarDayStatus
import com.example.domain.engine.DayPerformanceStatus
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.model.PeriodizationModel
import com.example.ui.components.AppHeaderActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppProgressBar
import com.example.ui.components.AppScreenHeader
import com.example.ui.components.BentoCard
import com.example.ui.components.CalendarJumperSheet
import com.example.ui.components.GlossaryTopic
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import java.util.Locale
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.MainDashboardState
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val SHARED_DAY_HORIZON_EACH_SIDE = 1825 // +/-5 years
private const val SHARED_TOTAL_SCROLLABLE_DAYS = SHARED_DAY_HORIZON_EACH_SIDE * 2 + 1
private const val SHARED_TODAY_SCROLL_INDEX = SHARED_DAY_HORIZON_EACH_SIDE

@Stable
class MesocycleCalendarController(
  val dashboard: MainDashboardState,
  val daysListState: LazyListState,
  private val scrollScope: CoroutineScope,
  private val onStepWeek: (Int) -> Unit,
  private val onSetWeekOffset: (Int) -> Unit,
  private val onJumpToCurrentWeek: () -> Unit,
  private val onJumpToDate: (Long) -> Unit,
) {
  val totalWeeks: Int
    get() = dashboard.mesocycle?.totalWeeks ?: 6

  val activeModel: PeriodizationModel
    get() = dashboard.mesocycle?.model ?: PeriodizationModel.ACCUMULATING_WAVE

  val todayLabel: String = MesocycleCalendarEngine.formatDayWithDate(dashboard.todayEpochDay)
  val todayShort: String = MesocycleCalendarEngine.formatShortMonthDay(dashboard.todayEpochDay)
  val yesterdayLabel: String = MesocycleCalendarEngine.formatDayWithDate(dashboard.yesterdayEpochDay)
  val yesterdayShort: String = MesocycleCalendarEngine.formatShortMonthDay(dashboard.yesterdayEpochDay)
  val yesterdayWeek: Int =
    MesocycleCalendarEngine.computeWeekForDate(
      dateEpochDay = dashboard.yesterdayEpochDay,
      startMondayEpochDay = dashboard.startMondayEpochDay,
      totalWeeks = totalWeeks,
    )

  private val sessionsByEpochDay: Map<Long, List<WorkoutSessionEntity>> =
    dashboard.sessions.groupBy { MesocycleCalendarEngine.epochDayFromMillis(it.endedAt) }

  private val readinessByEpochDay: Map<Long, ReadinessCheckInEntity> =
    dashboard.recentReadiness.associateBy { it.checkInEpochDay }

  val visibleCenterEpochDay: Long by derivedStateOf {
    val visible = daysListState.layoutInfo.visibleItemsInfo
    if (visible.isEmpty()) {
      dashboard.todayEpochDay
    } else {
      val midItem = visible[visible.size / 2]
      dashboard.todayEpochDay + (midItem.index - SHARED_TODAY_SCROLL_INDEX).toLong()
    }
  }

  val visibleWeekMonday: Long
    get() = MesocycleCalendarEngine.mondayOfWeekEpochDay(visibleCenterEpochDay)

  val visibleWeekEnd: Long
    get() = visibleWeekMonday + 6L

  val visibleRawWeek: Int
    get() = MesocycleCalendarEngine.computeRawWeekForDate(visibleWeekMonday, dashboard.startMondayEpochDay)

  val visibleInsideBlock: Boolean
    get() = visibleRawWeek in 1..totalWeeks

  val isWaveAutoDeload: Boolean
    get() = activeModel == PeriodizationModel.ACCUMULATING_WAVE && visibleInsideBlock && visibleRawWeek >= totalWeeks

  val isDeload: Boolean
    get() = (dashboard.mesocycle?.manualDeloadActive == true) || isWaveAutoDeload

  val weekSpanText: String
    get() = MesocycleCalendarEngine.formatWeekSpan(visibleWeekMonday, visibleWeekEnd)

  val monthYearLabel: String
    get() = MesocycleCalendarEngine.formatMonthYear(visibleCenterEpochDay)

  val todayCheckIn: ReadinessCheckInEntity?
    get() = dashboard.todayReadiness

  var showPlanOptions by mutableStateOf(false)
  var showReadinessEditor by mutableStateOf(false)
  var showCalendarJumper by mutableStateOf(false)
  var selectedDayEpoch by mutableStateOf<Long?>(null)

  private val referenceReadiness: ReadinessCheckInEntity?
    get() = todayCheckIn ?: dashboard.latestReadiness

  var sleepInput by mutableIntStateOf(referenceReadiness?.sleepQuality ?: 4)
  var sorenessInput by mutableIntStateOf(referenceReadiness?.muscleSoreness ?: 2)
  var jointInput by mutableIntStateOf(referenceReadiness?.jointFatigue ?: 2)

  fun syncReadinessDefaults(ref: ReadinessCheckInEntity?) {
    sleepInput = ref?.sleepQuality ?: 4
    sorenessInput = ref?.muscleSoreness ?: 2
    jointInput = ref?.jointFatigue ?: 2
  }

  val isAwayFromToday: Boolean by derivedStateOf {
    val visible = daysListState.layoutInfo.visibleItemsInfo
    val todayVisible = visible.any { it.index == SHARED_TODAY_SCROLL_INDEX }
    !todayVisible || (selectedDayEpoch != null && selectedDayEpoch != dashboard.todayEpochDay)
  }

  val inspectedDirectTotal: Double
    get() = dashboard.inspectedWeekVolume.sumOf { it.directSets }

  val inspectedWeekSessionsCount: Int
    get() = dashboard.weekDays.sumOf { it.sessions.size }

  val activeAnchorWeeksAgo: Int
    get() {
      val currentMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(dashboard.todayEpochDay)
      return ((currentMonday - dashboard.startMondayEpochDay) / 7L).toInt().coerceAtLeast(0)
    }

  fun scrollToEpochDay(targetEpochDay: Long) {
    val targetIdx =
      (SHARED_TODAY_SCROLL_INDEX + (targetEpochDay - dashboard.todayEpochDay).toInt() - 2)
        .coerceIn(0, SHARED_TOTAL_SCROLLABLE_DAYS - 1)
    scrollScope.launch {
      if (abs(daysListState.firstVisibleItemIndex - targetIdx) <= 21) {
        daysListState.animateScrollToItem(targetIdx)
      } else {
        daysListState.scrollToItem(targetIdx)
      }
    }
  }

  fun jumpBackToToday() {
    selectedDayEpoch = null
    onJumpToCurrentWeek()
    scrollToEpochDay(dashboard.todayEpochDay)
  }

  fun stepVisibleWeek(deltaWeeks: Int) {
    selectedDayEpoch = null
    val targetDay = visibleCenterEpochDay + deltaWeeks.toLong() * 7L
    scrollToEpochDay(targetDay)
    onStepWeek(deltaWeeks)
  }

  fun selectDateFromJumper(chosenEpochDay: Long) {
    selectedDayEpoch = chosenEpochDay
    onJumpToDate(chosenEpochDay)
    scrollToEpochDay(chosenEpochDay)
    showCalendarJumper = false
  }

  fun buildDayStatusForEpoch(dayEpoch: Long): CalendarDayStatus {
    val shortNames = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    val weekMon = MesocycleCalendarEngine.mondayOfWeekEpochDay(dayEpoch)
    val dow = (dayEpoch - weekMon).toInt().coerceIn(0, 6) + 1
    val dowIdx = dow - 1
    val isRestDay = dashboard.prefs.slotForDayOfWeek(dow).isRestDay
    val rawWeek = MesocycleCalendarEngine.computeRawWeekForDate(dayEpoch, dashboard.startMondayEpochDay)
    val isToday = dayEpoch == dashboard.todayEpochDay
    val isPast = dayEpoch < dashboard.todayEpochDay
    val isFuture = dayEpoch > dashboard.todayEpochDay
    val daySessions = sessionsByEpochDay[dayEpoch].orEmpty()
    val dayReadiness = readinessByEpochDay[dayEpoch]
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
      dayOfWeekShort = shortNames[dowIdx],
      dayNumber = MesocycleCalendarEngine.formatDayNumber(dayEpoch),
      fullDateLabel = MesocycleCalendarEngine.formatDayWithDate(dayEpoch),
      isToday = isToday,
      isPast = isPast,
      isFuture = isFuture,
      isRestDay = isRestDay,
      mesocycleWeek = rawWeek,
      mesocycleDayOfWeek = dowIdx + 1,
      sessions = daySessions,
      readinessCheckIn = dayReadiness,
      status = status,
    )
  }
}

@Composable
fun rememberMesocycleCalendarController(
  dashboard: MainDashboardState,
  onStepWeek: (Int) -> Unit,
  onSetWeekOffset: (Int) -> Unit,
  onJumpToCurrentWeek: () -> Unit,
  onJumpToDate: (Long) -> Unit,
): MesocycleCalendarController {
  val initialDayIndex =
    remember { (SHARED_TODAY_SCROLL_INDEX - 2).coerceIn(0, SHARED_TOTAL_SCROLLABLE_DAYS - 1) }
  val daysListState = rememberLazyListState(initialFirstVisibleItemIndex = initialDayIndex)
  val scrollScope = rememberCoroutineScope()

  val controller =
    remember(
      dashboard,
      daysListState,
      scrollScope,
      onStepWeek,
      onSetWeekOffset,
      onJumpToCurrentWeek,
      onJumpToDate,
    ) {
      MesocycleCalendarController(
        dashboard = dashboard,
        daysListState = daysListState,
        scrollScope = scrollScope,
        onStepWeek = onStepWeek,
        onSetWeekOffset = onSetWeekOffset,
        onJumpToCurrentWeek = onJumpToCurrentWeek,
        onJumpToDate = onJumpToDate,
      )
    }

  val referenceReadiness = dashboard.todayReadiness ?: dashboard.latestReadiness
  LaunchedEffect(referenceReadiness) {
    controller.syncReadinessDefaults(referenceReadiness)
  }

  LaunchedEffect(daysListState, dashboard.currentWeekMondayEpochDay) {
    snapshotFlow { daysListState.isScrollInProgress to controller.visibleWeekMonday }
      .collect { (isScrolling, weekMonday) ->
        if (!isScrolling) {
          val offset =
            MesocycleCalendarEngine.weekOffsetBetween(
              dashboard.currentWeekMondayEpochDay,
              weekMonday,
            )
          if (offset != dashboard.inspectedWeekOffset) {
            onSetWeekOffset(offset)
          }
        }
      }
  }

  return controller
}

@Composable
fun TodaySectionHeader(
  eyebrow: String,
  title: String,
  guideButtonTag: String,
  onOpenGuide: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AppScreenHeader(
    eyebrow = eyebrow,
    title = title,
    modifier = modifier.padding(top = 4.dp),
    trailing = {
      AppHeaderActionButton(
        label = "Guide",
        icon = Icons.AutoMirrored.Filled.HelpOutline,
        onClick = onOpenGuide,
        modifier = Modifier.testTag(guideButtonTag),
      )
    },
  )
}

@Composable
fun ActiveWorkoutBannerCard(
  activeWorkout: ActiveWorkoutState,
  onResumeWorkout: () -> Unit,
  resumeLabel: String = "Resume",
  resumeButtonTag: String = "resume_workout_btn",
) {
  val doneCount = activeWorkout.blocks.sumOf { b -> b.sets.count { it.completed } }
  val totalCount = activeWorkout.blocks.sumOf { b -> b.sets.size }
  val remainingSets = (totalCount - doneCount).coerceAtLeast(0)
  val progressPct = if (totalCount > 0) (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
  val mins = activeWorkout.elapsedSeconds / 60
  val secs = activeWorkout.elapsedSeconds % 60
  val elapsedText = String.format(Locale.US, "%02d:%02d", mins, secs)
  val estLeftMin = ((remainingSets * 2.2) + 0.5).toInt().coerceAtLeast(0)

  BentoCard(
    containerColor = CobaltPrimary,
    borderColor = CobaltPrimary,
    shadowElevation = 4.dp,
    onClick = onResumeWorkout,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(
          text = "IN PROGRESS • $elapsedText",
          style = MaterialTheme.typography.labelMedium,
          color = OnAccentLight.copy(alpha = 0.85f),
        )
        Text(
          text = activeWorkout.sessionTitle ?: "${activeWorkout.muscleGroup.displayName} Day",
          style = MaterialTheme.typography.titleLarge,
          color = OnAccentLight,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            if (remainingSets == 0) "All $totalCount sets done — ready to save!"
            else "$doneCount/$totalCount sets • ~$estLeftMin min left",
          style = MaterialTheme.typography.bodySmall,
          color = OnAccentLight.copy(alpha = 0.92f),
        )
      }
      AppPrimaryButton(
        onClick = onResumeWorkout,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = PureCardSurface,
            contentColor = CobaltPrimary,
          ),
        modifier = Modifier.testTag(resumeButtonTag),
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null)
        Spacer(modifier = Modifier.width(4.dp))
        Text(resumeLabel, maxLines = 1)
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    AppProgressBar(
      progress = progressPct,
      color = if (remainingSets == 0) EmeraldBright else PureCardSurface,
      trackColor = OnAccentLight.copy(alpha = 0.25f),
      height = 5.dp,
    )
  }
}

fun LazyListScope.todayMesocycleAndReadinessItems(
  controller: MesocycleCalendarController,
  onSelectModel: (PeriodizationModel) -> Unit,
  onSetBlockStartWeeksAgo: (Int) -> Unit,
  onToggleManualDeload: () -> Unit,
  onSubmitReadiness: (Int, Int, Int) -> Unit,
  onOpenSessionDetail: (WorkoutSessionEntity) -> Unit,
  onOpenGlossary: (GlossaryTopic) -> Unit,
) {
  item(key = "shared_mesocycle_hero") {
    MesocycleHeroSection(
      dashboard = controller.dashboard,
      daysListState = controller.daysListState,
      totalScrollableDays = SHARED_TOTAL_SCROLLABLE_DAYS,
      todayScrollIndex = SHARED_TODAY_SCROLL_INDEX,
      visibleRawWeek = controller.visibleRawWeek,
      visibleInsideBlock = controller.visibleInsideBlock,
      isDeload = controller.isDeload,
      isWaveAutoDeload = controller.isWaveAutoDeload,
      totalWeeks = controller.totalWeeks,
      activeModel = controller.activeModel,
      weekSpanText = controller.weekSpanText,
      monthYearLabel = controller.monthYearLabel,
      isAwayFromToday = controller.isAwayFromToday,
      selectedDayEpoch = controller.selectedDayEpoch,
      activeAnchorWeeksAgo = controller.activeAnchorWeeksAgo,
      showPlanOptions = controller.showPlanOptions,
      buildDayStatusForEpoch = controller::buildDayStatusForEpoch,
      onSelectDayEpoch = { controller.selectedDayEpoch = it },
      onJumpBackToToday = controller::jumpBackToToday,
      onStepVisibleWeek = controller::stepVisibleWeek,
      onOpenCalendarJumper = { controller.showCalendarJumper = true },
      onTogglePlanOptions = { controller.showPlanOptions = !controller.showPlanOptions },
      onOpenGlossary = onOpenGlossary,
      onSelectModel = onSelectModel,
      onSetBlockStartWeeksAgo = onSetBlockStartWeeksAgo,
      onToggleManualDeload = onToggleManualDeload,
      onOpenSessionDetail = onOpenSessionDetail,
    )
  }

  item(key = "shared_readiness_section") {
    Column(modifier = Modifier.fillMaxWidth()) {
      ReadinessSummaryTable(
        todayCheckIn = controller.todayCheckIn,
        visibleRawWeek = controller.visibleRawWeek,
        visibleInsideBlock = controller.visibleInsideBlock,
        inspectedDirectTotal = controller.inspectedDirectTotal,
        inspectedWeekSessionsCount = controller.inspectedWeekSessionsCount,
        yesterdayShort = controller.yesterdayShort,
        showReadinessEditor = controller.showReadinessEditor,
        onToggleReadinessEditor = {
          controller.showReadinessEditor = !controller.showReadinessEditor
        },
      )
      AnimatedVisibility(
        visible = controller.showReadinessEditor,
        modifier = Modifier.fillMaxWidth(),
        enter =
          fadeIn(animationSpec = tween(durationMillis = 150)) +
            expandVertically(
              expandFrom = Alignment.Top,
              animationSpec = tween(durationMillis = 180),
            ),
        exit =
          fadeOut(animationSpec = tween(durationMillis = 120)) +
            shrinkVertically(
              shrinkTowards = Alignment.Top,
              animationSpec = tween(durationMillis = 150),
            ),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Spacer(modifier = Modifier.height(14.dp))
          ReadinessEditorCard(
            dashboard = controller.dashboard,
            todayCheckIn = controller.todayCheckIn,
            todayShort = controller.todayShort,
            yesterdayShort = controller.yesterdayShort,
            yesterdayLabel = controller.yesterdayLabel,
            yesterdayWeek = controller.yesterdayWeek,
            sleepInput = controller.sleepInput,
            sorenessInput = controller.sorenessInput,
            jointInput = controller.jointInput,
            onSelectSleep = { controller.sleepInput = it },
            onSelectSoreness = { controller.sorenessInput = it },
            onSelectJoint = { controller.jointInput = it },
            onSaveCheckIn = {
              onSubmitReadiness(
                controller.sleepInput,
                controller.sorenessInput,
                controller.jointInput,
              )
              controller.showReadinessEditor = false
            },
          )
        }
      }
    }
  }

  val checkIn = controller.todayCheckIn
  if (!controller.showReadinessEditor && checkIn != null) {
    val summary =
      PeriodizationEngine.evaluateBiofeedback(
        checkIn.sleepQuality,
        checkIn.muscleSoreness,
        checkIn.jointFatigue,
      )
    if (summary.recommendDeload && !controller.isDeload) {
      item(key = "shared_deload_advice_banner") {
        DeloadAdviceBannerCard(
          advice = summary.advice,
          onActivateDeload = onToggleManualDeload,
        )
      }
    }
  }
}

@Composable
fun MesocycleCalendarJumperHost(controller: MesocycleCalendarController) {
  if (controller.showCalendarJumper) {
    val dashboard = controller.dashboard
    CalendarJumperSheet(
      initialFocusedEpochDay = controller.selectedDayEpoch ?: controller.visibleCenterEpochDay,
      todayEpochDay = dashboard.todayEpochDay,
      startMondayEpochDay = dashboard.startMondayEpochDay,
      totalWeeks = controller.totalWeeks,
      sessions = dashboard.sessions,
      readinessHistory = dashboard.recentReadiness,
      restDayOfWeekPredicate = { dow -> dashboard.prefs.slotForDayOfWeek(dow).isRestDay },
      onSelectDate = controller::selectDateFromJumper,
      onJumpToToday = {
        controller.showCalendarJumper = false
        controller.jumpBackToToday()
      },
      onDismiss = { controller.showCalendarJumper = false },
    )
  }
}
