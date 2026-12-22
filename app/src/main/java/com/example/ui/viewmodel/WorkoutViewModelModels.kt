package com.example.ui.viewmodel

import com.example.data.local.EquipmentPreferences
import com.example.data.local.LoggedSetEntity
import com.example.data.local.MesocycleEntity
import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.CalendarDayStatus
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.AutoDeloadAlert
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.ExerciseRepPlan
import com.example.domain.model.FeelingRating
import com.example.domain.model.MuscleGroup
import com.example.domain.model.MuscleVolumeStatus
import com.example.domain.model.PeriodizationPrescription
import com.example.domain.model.WarmupRecommendation
import com.example.domain.model.WorkoutDaySlot

data class ActiveExerciseBlock(
  val exercise: ExerciseDefinition,
  val prescription: PeriodizationPrescription,
  val lastSessionGhost: String?,
  val sets: List<ActiveSetDraft>,
  val exerciseOrderIndex: Int = 0,
  val lastBestWeightKg: Double? = null,
  val warmupRecommendation: WarmupRecommendation? = null,
  val warmupsDismissed: Boolean = false,
)

data class ActiveWorkoutState(
  val muscleGroup: MuscleGroup,
  val startedAt: Long,
  val elapsedSeconds: Long,
  val blocks: List<ActiveExerciseBlock>,
  val notes: String = "",
  val sessionTitle: String? = null,
  val slot: WorkoutDaySlot? = null,
  val dayOfWeek: Int? = null,
)

data class RestTimerState(
  val isVisible: Boolean = false,
  val isRunning: Boolean = false,
  val totalSeconds: Int = 90,
  val remainingSeconds: Int = 90,
  val exerciseName: String = "",
  val restEndWallMs: Long = 0L,
)

data class PlateSheetConfig(
  val initialWeightDisplay: Double,
  val barWeightDisplay: Double,
  val targetExerciseId: String? = null,
  val targetExerciseName: String? = null,
)

data class FinishWorkoutSummary(
  val muscleGroup: MuscleGroup,
  val durationSeconds: Long,
  val totalSets: Int,
  val totalTonnageKg: Double,
  val prCount: Int,
  val sessionTitle: String? = null,
)

data class CoachWalkthroughState(
  val dayOfWeek: Int = 1,
  val selectedDayOfWeek: Int = 1,
  val selectedSlot: WorkoutDaySlot = WorkoutDaySlot.CHEST_DAY,
  val slotManuallySelected: Boolean = false,
  val weekNumber: Int = 1,
  val totalWeeks: Int = 6,
  val isDeloadWeek: Boolean = false,
  val plannedBlocks: List<ActiveExerciseBlock> = emptyList(),
  val autoDeloadAlert: AutoDeloadAlert = AutoDeloadAlert(false, emptyList(), ""),
)

sealed class ExerciseSwapTarget {
  data class SlotPlan(
    val slot: WorkoutDaySlot,
    val oldExerciseId: String?,
    val dayOfWeek: Int? = null,
  ) : ExerciseSwapTarget()

  data class ActiveSession(val oldExerciseId: String?) : ExerciseSwapTarget()
}

data class MainDashboardState(
  val mesocycle: MesocycleEntity? = null,
  val prefs: EquipmentPreferences = EquipmentPreferences(),
  val weeklyVolume: List<MuscleVolumeStatus> = emptyList(),
  val inspectedWeekVolume: List<MuscleVolumeStatus> = emptyList(),
  val sessions: List<WorkoutSessionEntity> = emptyList(),
  val allLoggedSets: List<LoggedSetEntity> = emptyList(),
  val latestReadiness: ReadinessCheckInEntity? = null,
  val todayReadiness: ReadinessCheckInEntity? = null,
  val recentReadiness: List<ReadinessCheckInEntity> = emptyList(),
  val todayEpochDay: Long = MesocycleCalendarEngine.epochDayFromMillis(),
  val yesterdayEpochDay: Long = MesocycleCalendarEngine.epochDayFromMillis() - 1L,
  val startMondayEpochDay: Long = MesocycleCalendarEngine.mondayOfCurrentWeek(),
  val currentWeekMondayEpochDay: Long = MesocycleCalendarEngine.mondayOfCurrentWeek(),
  val inspectedWeekMondayEpochDay: Long = MesocycleCalendarEngine.mondayOfCurrentWeek(),
  val inspectedWeekOffset: Int = 0,
  val actualCurrentWeek: Int = 1,
  val inspectedWeek: Int = 1,
  val inspectedRawWeek: Int = 1,
  val weekDays: List<CalendarDayStatus> = emptyList(),
  val yesterdaySessions: List<WorkoutSessionEntity> = emptyList(),
)
