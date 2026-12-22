package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.WorkoutDaySlot
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppTextButton
import com.example.ui.components.BentoCard
import com.example.ui.components.GlossaryTopic
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.screens.today.ActiveWorkoutBannerCard
import com.example.ui.screens.today.MesocycleCalendarJumperHost
import com.example.ui.screens.today.MuscleGroupSplitCard
import com.example.ui.screens.today.RecentSessionSummaryCard
import com.example.ui.screens.today.TodaySectionHeader
import com.example.ui.screens.today.rememberMesocycleCalendarController
import com.example.ui.screens.today.todayMesocycleAndReadinessItems
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.MainDashboardState

@Composable
fun TodayScreen(
  dashboard: MainDashboardState,
  activeWorkout: ActiveWorkoutState?,
  onStartWorkout: (MuscleGroup) -> Unit,
  onResumeWorkout: () -> Unit,
  onSelectModel: (PeriodizationModel) -> Unit,
  onStepWeek: (Int) -> Unit,
  onSetWeekOffset: (Int) -> Unit,
  onJumpToCurrentWeek: () -> Unit,
  onJumpToDate: (Long) -> Unit,
  onSetBlockStartWeeksAgo: (Int) -> Unit,
  onToggleManualDeload: () -> Unit,
  onSubmitReadiness: (Int, Int, Int) -> Unit,
  onOpenAnatomyGroup: (MuscleGroup) -> Unit,
  onOpenMuscleHistory: (MuscleGroup) -> Unit,
  onOpenSessionDetail: (WorkoutSessionEntity) -> Unit,
  onOpenGlossary: (GlossaryTopic) -> Unit,
  modifier: Modifier = Modifier,
  bottomContentPadding: Dp = 16.dp,
  onOpenCyclePlanner: () -> Unit = {},
  onOpenCoach: () -> Unit = {},
) {
  val controller =
    rememberMesocycleCalendarController(
      dashboard = dashboard,
      onStepWeek = onStepWeek,
      onSetWeekOffset = onSetWeekOffset,
      onJumpToCurrentWeek = onJumpToCurrentWeek,
      onJumpToDate = onJumpToDate,
    )

  val lastSessionByGroup =
    remember(dashboard.sessions) {
      dashboard.sessions.groupBy { it.muscleGroup }.mapValues { (_, list) -> list.maxByOrNull { it.endedAt } }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("today_lazy_column"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      TodaySectionHeader(
        eyebrow = "${controller.todayLabel.uppercase()} • HYPERTROPHY STUDIO",
        title = "Today",
        guideButtonTag = "today_guide_btn",
        onOpenGuide = { onOpenGlossary(GlossaryTopic.ALL) },
      )
    }

    if (activeWorkout != null) {
      item {
        ActiveWorkoutBannerCard(
          activeWorkout = activeWorkout,
          onResumeWorkout = onResumeWorkout,
          resumeLabel = "Resume",
          resumeButtonTag = "resume_workout_btn",
        )
      }
    }

    todayMesocycleAndReadinessItems(
      controller = controller,
      onSelectModel = onSelectModel,
      onSetBlockStartWeeksAgo = onSetBlockStartWeeksAgo,
      onToggleManualDeload = onToggleManualDeload,
      onSubmitReadiness = onSubmitReadiness,
      onOpenSessionDetail = onOpenSessionDetail,
      onOpenGlossary = onOpenGlossary,
    )

    val todayDow =
      ((dashboard.todayEpochDay - dashboard.currentWeekMondayEpochDay).toInt() + 1).coerceIn(1, 7)
    val todaySlot = dashboard.prefs.slotForDayOfWeek(todayDow)
    val todayExerciseCount = dashboard.prefs.exerciseIdsForDay(todayDow).size
    val estMinutes = (todayExerciseCount * 8).coerceIn(0, 120)

    item {
      BentoCard(modifier = Modifier.testTag("today_cycle_card")) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            MetricPill(
              text =
                buildString {
                  append("${dashboard.prefs.cyclePreset.shortLabel} • ${WorkoutDaySlot.dayNameFull(todayDow)}")
                  if (!todaySlot.isRestDay && estMinutes > 0) append(" • ~$estMinutes min")
                },
              containerColor = CobaltContainer,
              contentColor = CobaltPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = todaySlot.displayName,
              style = MaterialTheme.typography.titleMedium,
              color = SlatePrimaryText,
            )
            Text(
              text = todaySlot.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AppOutlinedActionButton(
            onClick = onOpenCyclePlanner,
            modifier = Modifier.weight(1f).testTag("today_edit_cycle_btn"),
          ) {
            Text("Edit Cycle", maxLines = 1)
          }
          AppPrimaryButton(
            onClick = onOpenCoach,
            modifier = Modifier.weight(1f).testTag("today_open_coach_btn"),
          ) {
            Text("Guided Coach", maxLines = 1)
          }
        }
      }
    }

    item {
      SectionHeader(
        title = "Muscle Anatomy Split",
        subtitle = "Tap any muscle for history & form • Tap Start to train",
        trailing = {
          AppTextButton(
            onClick = { onOpenAnatomyGroup(MuscleGroup.SHOULDERS) },
            contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
          ) {
            Text("Atlas ›", style = MaterialTheme.typography.labelLarge, color = CobaltPrimary)
          }
        },
      )
    }

    if (dashboard.sessions.isEmpty()) {
      item {
        BentoCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Start your first session",
                style = MaterialTheme.typography.titleSmall,
                color = SlatePrimaryText,
              )
              Text(
                text = "Pick today's highlighted muscle below to log sets.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateSecondaryText,
              )
            }
            AppTextButton(
              onClick = { onOpenGlossary(GlossaryTopic.ALL) },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = "Basics ›",
                style = MaterialTheme.typography.labelLarge,
                color = CobaltPrimary,
              )
            }
          }
        }
      }
    }

    items(MuscleGroup.entries, key = { it.name }) { group ->
      val exercises =
        remember(group, dashboard.prefs.customExercises) { AnatomyCatalogSeed.byGroup(group) }
      val volStatus = dashboard.inspectedWeekVolume.find { it.muscleGroup == group }
      MuscleGroupSplitCard(
        group = group,
        movementCount = exercises.size,
        volumeStatus = volStatus,
        lastSession = lastSessionByGroup[group],
        isRecommendedToday = !todaySlot.isRestDay && group == todaySlot.primaryMuscleGroup,
        onStartWorkout = { onStartWorkout(group) },
        onOpenMuscleHistory = { onOpenMuscleHistory(group) },
      )
    }

    if (dashboard.sessions.isNotEmpty()) {
      item {
        SectionHeader(
          title = "Recent Sessions",
          subtitle = "Tap any workout to inspect exercises & sets",
        )
      }
      items(dashboard.sessions.take(3), key = { it.id }) { session ->
        val setCount =
          remember(dashboard.allLoggedSets, session.id) {
            dashboard.allLoggedSets.count { it.sessionId == session.id && it.completed }
          }
        RecentSessionSummaryCard(
          session = session,
          setCount = setCount,
          unit = dashboard.prefs.weightUnit,
          onOpenSessionDetail = { onOpenSessionDetail(session) },
        )
      }
    }
  }

  MesocycleCalendarJumperHost(controller = controller)
}
