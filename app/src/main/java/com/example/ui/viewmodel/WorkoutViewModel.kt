package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.AnatomyFlowDatabase
import com.example.data.local.EquipmentPreferences
import com.example.data.local.EquipmentPreferencesStore
import com.example.data.local.LoggedSetEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.repository.WorkoutRepository
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.AutoregulationEngine
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.engine.VolumeAnalyticsEngine
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.FeelingRating
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.PeriodizationPrescription
import com.example.domain.model.SetType
import com.example.domain.model.TrainingCyclePreset
import com.example.domain.model.WarmupRecommendation
import com.example.domain.model.WarmupStep
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutDaySlot
import com.example.notifications.LiveNotificationAction
import com.example.notifications.LiveWorkoutCoordinator
import com.example.notifications.WorkoutLiveNotificationHelper
import com.example.ui.components.GlossaryTopic
import java.util.UUID
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class CoachStrengthTuple(
  val lastWeightKg: Double?,
  val lastAvgReps: Double?,
  val lastAvgRir: Double?,
  val bestE1RmKg: Double?,
)

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

  private val _currentEpochDay = MutableStateFlow(MesocycleCalendarEngine.epochDayFromMillis())
  private val _inspectedWeekOffset = MutableStateFlow(0)
  private val _liveNotificationDismissed = MutableStateFlow(false)
  val liveNotificationDismissed: StateFlow<Boolean> = _liveNotificationDismissed
  private val _focusedExerciseId = MutableStateFlow<String?>(null)
  private val _focusedSetLocalId = MutableStateFlow<String?>(null)
  private var lastActiveExerciseId: String? = null

  private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
  val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout

  private val _restTimer = MutableStateFlow(RestTimerState())
  val restTimer: StateFlow<RestTimerState> = _restTimer

  private val _plateSheet = MutableStateFlow<PlateSheetConfig?>(null)
  val plateSheet: StateFlow<PlateSheetConfig?> = _plateSheet

  private val _exerciseDetail = MutableStateFlow<ExerciseDefinition?>(null)
  val exerciseDetail: StateFlow<ExerciseDefinition?> = _exerciseDetail

  private val _finishSummary = MutableStateFlow<FinishWorkoutSummary?>(null)
  val finishSummary: StateFlow<FinishWorkoutSummary?> = _finishSummary

  private val _selectedMuscleHistory = MutableStateFlow<MuscleGroup?>(null)
  val selectedMuscleHistory: StateFlow<MuscleGroup?> = _selectedMuscleHistory

  private val _selectedSessionDetail = MutableStateFlow<WorkoutSessionEntity?>(null)
  val selectedSessionDetail: StateFlow<WorkoutSessionEntity?> = _selectedSessionDetail

  private val _glossaryTopic = MutableStateFlow<GlossaryTopic?>(null)
  val glossaryTopic: StateFlow<GlossaryTopic?> = _glossaryTopic

  private val _cyclePlannerOpen = MutableStateFlow(false)
  val cyclePlannerOpen: StateFlow<Boolean> = _cyclePlannerOpen

  private val _exerciseSwapTarget = MutableStateFlow<ExerciseSwapTarget?>(null)
  val exerciseSwapTarget: StateFlow<ExerciseSwapTarget?> = _exerciseSwapTarget

  private val _selectedCoachDayOverride = MutableStateFlow<Int?>(null)
  private val _selectedCoachSlotOverride = MutableStateFlow<WorkoutDaySlot?>(null)
  private val _coachSessionSlotOverrides = MutableStateFlow<Map<WorkoutDaySlot, List<String>>>(emptyMap())

  private var startWorkoutJob: Job? = null
  private var sessionClockJob: Job? = null
  private var restTimerJob: Job? = null
  @Volatile private var isFinishingWorkout: Boolean = false

  private val repository: WorkoutRepository =
    WorkoutRepository(
      dao = AnatomyFlowDatabase.getInstance(application).workoutDao(),
      prefsStore = EquipmentPreferencesStore(application),
    )

  private fun startMidnightClockObserver() {
    viewModelScope.launch {
      while (true) {
        val today = MesocycleCalendarEngine.epochDayFromMillis()
        _currentEpochDay.value = today
        val nextMidnightMs = MesocycleCalendarEngine.endOfDayMillis(today)
        val waitMs = (nextMidnightMs - System.currentTimeMillis() + 250L).coerceIn(1_000L, 86_400_500L)
        delay(waitMs)
      }
    }
  }

  fun refreshClockIfDayChanged() {
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    if (_currentEpochDay.value != today) {
      _currentEpochDay.value = today
    }
  }

  val dashboardState: StateFlow<MainDashboardState> =
    combine(
        repository.activeMesocycleFlow,
        repository.equipmentPreferencesFlow,
        repository.allSessionsFlow,
        repository.allLoggedSetsFlow,
        repository.recentReadinessFlow,
      ) { meso, prefs, sessions, allSets, recentReadiness ->
        Triple(meso, prefs, Triple(sessions, allSets, recentReadiness))
      }
      .combine(combine(_inspectedWeekOffset, _currentEpochDay) { offset, day -> offset to day }) {
        (meso, prefs, dataTriple),
        (weekOffset, todayEpoch) ->
        val (sessions, allSets, recentReadiness) = dataTriple
        val yesterdayEpoch = todayEpoch - 1L
        val totalWeeks = meso?.totalWeeks ?: 6
        val currentWeekMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(todayEpoch)
        val startMonday =
          if (meso != null && meso.startMondayEpochDay > 0L) meso.startMondayEpochDay
          else currentWeekMonday

        val actualWeek =
          MesocycleCalendarEngine.computeWeekForDate(
            dateEpochDay = todayEpoch,
            startMondayEpochDay = startMonday,
            totalWeeks = totalWeeks,
          )
        val clampedOffset = weekOffset.coerceIn(-260, 260)
        val inspectedWeekMonday = currentWeekMonday + clampedOffset.toLong() * 7L
        val inspectedRawWeek =
          MesocycleCalendarEngine.computeRawWeekForDate(inspectedWeekMonday, startMonday)
        val inspectedWeek = inspectedRawWeek.coerceIn(1, totalWeeks)

        val (actualStartDay, actualEndDay) =
          MesocycleCalendarEngine.weekDateRange(startMonday, actualWeek)
        val actualWeekStartMs = MesocycleCalendarEngine.startOfDayMillis(actualStartDay)
        val actualWeekEndMs = MesocycleCalendarEngine.endOfDayMillis(actualEndDay)

        val inspStartMs = MesocycleCalendarEngine.startOfDayMillis(inspectedWeekMonday)
        val inspEndMs = MesocycleCalendarEngine.endOfDayMillis(inspectedWeekMonday + 6L)

        // Filter sets strictly by session membership within the week window to prevent leakage.
        val actualWeekSessionIds =
          sessions.filter { it.endedAt in actualWeekStartMs until actualWeekEndMs }.map { it.id }.toSet()
        val actualWeekSets = allSets.filter { it.sessionId in actualWeekSessionIds }

        val inspWeekSessionIds =
          sessions.filter { it.endedAt in inspStartMs until inspEndMs }.map { it.id }.toSet()
        val inspWeekSets = allSets.filter { it.sessionId in inspWeekSessionIds }

        val weekDays =
          MesocycleCalendarEngine.buildWeekStripDaysForMonday(
            weekMondayEpochDay = inspectedWeekMonday,
            startMondayEpochDay = startMonday,
            todayEpochDay = todayEpoch,
            sessions = sessions,
            readinessHistory = recentReadiness,
            restDayOfWeekPredicate = { dow -> prefs.slotForDayOfWeek(dow).isRestDay },
          )

        val todayCheckIn = recentReadiness.firstOrNull { it.checkInEpochDay == todayEpoch }
        val latestCheckIn = recentReadiness.firstOrNull()
        val yesterdaySessions =
          sessions.filter { MesocycleCalendarEngine.epochDayFromMillis(it.endedAt) == yesterdayEpoch }

        MainDashboardState(
          mesocycle = meso?.copy(currentWeek = actualWeek),
          prefs = prefs,
          weeklyVolume = VolumeAnalyticsEngine.computeWeeklyVolume(actualWeekSets),
          inspectedWeekVolume = VolumeAnalyticsEngine.computeWeeklyVolume(inspWeekSets),
          sessions = sessions,
          allLoggedSets = allSets,
          latestReadiness = latestCheckIn,
          todayReadiness = todayCheckIn,
          recentReadiness = recentReadiness,
          todayEpochDay = todayEpoch,
          yesterdayEpochDay = yesterdayEpoch,
          startMondayEpochDay = startMonday,
          currentWeekMondayEpochDay = currentWeekMonday,
          inspectedWeekMondayEpochDay = inspectedWeekMonday,
          inspectedWeekOffset = clampedOffset,
          actualCurrentWeek = actualWeek,
          inspectedWeek = inspectedWeek,
          inspectedRawWeek = inspectedRawWeek,
          weekDays = weekDays,
          yesterdaySessions = yesterdaySessions,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainDashboardState(),
      )

  val coachState: StateFlow<CoachWalkthroughState> =
    combine(
        dashboardState,
        _selectedCoachDayOverride,
        _selectedCoachSlotOverride,
        _coachSessionSlotOverrides,
      ) { dash, dayOverride, slotOverride, sessionSlotOverrides ->
        val todayDow =
          ((dash.todayEpochDay - dash.currentWeekMondayEpochDay).toInt() + 1).coerceIn(1, 7)
        val selectedDay = (dayOverride ?: todayDow).coerceIn(1, 7)
        val scheduledSlot = dash.prefs.slotForDayOfWeek(selectedDay)
        val activeSlot = slotOverride ?: scheduledSlot
        val meso = dash.mesocycle
        val week = dash.actualCurrentWeek
        val totalWeeks = meso?.totalWeeks ?: 6
        val model = meso?.model ?: PeriodizationModel.ACCUMULATING_WAVE
        val manualDeload = meso?.manualDeloadActive ?: false
        val isWaveDeload =
          model == PeriodizationModel.ACCUMULATING_WAVE && week >= totalWeeks && totalWeeks >= 4
        val isDeload = manualDeload || isWaveDeload

        val slotIds =
          sessionSlotOverrides[activeSlot]
            ?: if (slotOverride == null) dash.prefs.exerciseIdsForDay(selectedDay)
            else dash.prefs.exerciseIdsForSlot(activeSlot)
        val exercises = slotIds.mapNotNull { AnatomyCatalogSeed.byId(it) }
        val readiness = dash.todayReadiness ?: dash.latestReadiness

        val plannedBlocks =
          exercises.mapIndexed { exIdx, ex ->
            val (lastW, lastReps, lastRir, _) =
              computeStrengthContextFromLogs(ex.id, dash.allLoggedSets, dash.sessions)
            buildExerciseBlockFromSummary(
              ex = ex,
              exIdx = exIdx,
              lastWeight = lastW,
              lastReps = lastReps,
              lastRir = lastRir,
              model = model,
              week = week,
              totalWeeks = totalWeeks,
              manualDeload = manualDeload,
              prefs = dash.prefs,
              readinessScore = readiness?.readinessScore,
              jointFatigue = readiness?.jointFatigue,
              deterministicIds = true,
            )
          }

        val autoDeload =
          AutoregulationEngine.detectAutoDeloadAlert(
            sessions = dash.sessions,
            allSets = dash.allLoggedSets,
          )

        CoachWalkthroughState(
          dayOfWeek = todayDow,
          selectedDayOfWeek = selectedDay,
          selectedSlot = activeSlot,
          slotManuallySelected = dayOverride != null || slotOverride != null,
          weekNumber = week,
          totalWeeks = totalWeeks,
          isDeloadWeek = isDeload,
          plannedBlocks = plannedBlocks,
          autoDeloadAlert = autoDeload,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CoachWalkthroughState(),
      )

  init {
    viewModelScope.launch { repository.ensureStarterMesocycle() }
    startMidnightClockObserver()
    observeLiveNotificationState()
    observeLiveNotificationActions()
  }

  private fun observeLiveNotificationState() {
    viewModelScope.launch {
      combine(
          combine(_activeWorkout, _restTimer, repository.equipmentPreferencesFlow) { workout, rest, prefs ->
            Triple(workout, rest, prefs)
          },
          combine(_liveNotificationDismissed, _focusedExerciseId, _focusedSetLocalId) { dismissed, exId, setId ->
            Triple(dismissed, exId, setId)
          },
        ) { (workout, rest, prefs), (dismissed, focusedExId, focusedSetId) ->
          LiveNotificationSnapshotBuilder.build(
            workout = workout,
            rest = rest,
            prefs = prefs,
            dismissed = dismissed,
            focusedExerciseId = focusedExId,
            focusedSetLocalId = focusedSetId,
          )
        }
        .distinctUntilChanged()
        .collect { snapshot ->
          LiveWorkoutCoordinator.publishSnapshot(snapshot)
          WorkoutLiveNotificationHelper.syncLiveNotification(getApplication(), snapshot)
        }
    }
  }

  private fun observeLiveNotificationActions() {
    viewModelScope.launch {
      LiveWorkoutCoordinator.actions.collect { action ->
        when (action) {
          is LiveNotificationAction.AdjustRest -> adjustRestTimer(action.deltaSeconds)
          LiveNotificationAction.SkipRest -> skipRestTimer()
          LiveNotificationAction.DismissForSession -> _liveNotificationDismissed.value = true
          is LiveNotificationAction.LogNextSet ->
            logNextSetFromNotification(
              weightDisplayOverride = action.weightDisplayOverride,
              repsOverride = action.repsOverride,
              rirOverride = action.rirOverride,
            )
          is LiveNotificationAction.AdjustWeight -> adjustFocusedSetWeightFromNotification(action.deltaSign)
          is LiveNotificationAction.AdjustReps -> adjustFocusedSetRepsFromNotification(action.delta)
          LiveNotificationAction.CycleRir -> cycleFocusedSetRirFromNotification()
          LiveNotificationAction.CycleSetType -> cycleFocusedSetTypeFromNotification()
          LiveNotificationAction.AddWarmupSet -> addWarmupFromNotification()
          is LiveNotificationAction.FocusSet -> {
            rememberActiveExerciseBeforePastEdit()
            _focusedExerciseId.value = action.exerciseId
            _focusedSetLocalId.value = action.setLocalId
          }
          LiveNotificationAction.PrevSet -> focusPreviousSetFromNotification()
          LiveNotificationAction.NextSet -> focusNextSetFromNotification()
          LiveNotificationAction.UnlogFocusedSet -> unlogFocusedSetFromNotification()
          LiveNotificationAction.CyclePrevExercise -> cycleFocusedExerciseFromNotification(-1)
          LiveNotificationAction.CycleNextExercise -> cycleFocusedExerciseFromNotification(1)
          LiveNotificationAction.FinishWorkout -> finishActiveWorkout(postSavedNotification = true)
          LiveNotificationAction.RefreshNotification -> syncLiveNotificationWithPermission()
          LiveNotificationAction.RestTimerFinished -> {
            val current = _restTimer.value
            if (current.isVisible && current.isRunning) {
              LiveWorkoutCoordinator.tryClaimRestAlert(current.restEndWallMs)
              restTimerJob?.cancel()
              _restTimer.update { it.copy(remainingSeconds = 0, isRunning = false) }
              scheduleRestBannerAutoHide()
            }
          }
        }
      }
    }
  }

  private fun rememberActiveExerciseBeforePastEdit() {
    val workout = _activeWorkout.value ?: return
    val (block, set) =
      LiveNotificationSnapshotBuilder.resolveFocusedBlockAndSet(
        workout = workout,
        focusedExerciseId = _focusedExerciseId.value,
        focusedSetLocalId = _focusedSetLocalId.value,
      )
    if (block != null && set != null && !set.completed) {
      lastActiveExerciseId = block.exercise.id
    }
  }

  private fun currentFocusedPair(workout: ActiveWorkoutState): Pair<ActiveExerciseBlock?, ActiveSetDraft?> =
    LiveNotificationSnapshotBuilder.resolveFocusedBlockAndSet(
      workout = workout,
      focusedExerciseId = _focusedExerciseId.value,
      focusedSetLocalId = _focusedSetLocalId.value,
    )

  private fun adjustFocusedSetWeightFromNotification(deltaSign: Int) {
    val workout = _activeWorkout.value ?: return
    val prefs = dashboardState.value.prefs
    val (block, set) = currentFocusedPair(workout)
    if (block == null || set == null) return
    val step =
      if (prefs.weightUnit == WeightUnit.KG) prefs.notificationWeightStepKg
      else prefs.notificationWeightStepLb
    val currentDisplay =
      if (set.isWeightBlank || set.weightKg <= 0.01) 0.0
      else PlateAndWarmupCalculator.roundToIncrement(
        PlateAndWarmupCalculator.kgToDisplay(set.weightKg, prefs.weightUnit),
        0.5,
      )
    val nextDisplay = (currentDisplay + deltaSign * step).coerceAtLeast(0.0)
    val rounded = PlateAndWarmupCalculator.roundToIncrement(nextDisplay, 0.25)
    updateSetWeightDisplay(block.exercise.id, set.localId, rounded)
  }

  private fun adjustFocusedSetRepsFromNotification(delta: Int) {
    val workout = _activeWorkout.value ?: return
    val (block, set) = currentFocusedPair(workout)
    if (block == null || set == null) return
    val nextReps = (set.reps + delta).coerceIn(1, 200)
    updateSetReps(block.exercise.id, set.localId, nextReps)
  }

  private fun cycleFocusedSetRirFromNotification() {
    val workout = _activeWorkout.value ?: return
    val (block, set) = currentFocusedPair(workout)
    if (block == null || set == null) return
    val nextRir = (set.rir + 4) % 5 // 2 -> 1 -> 0 -> 4 -> 3 -> 2
    updateSetRir(block.exercise.id, set.localId, nextRir)
  }

  private fun cycleFocusedSetTypeFromNotification() {
    val workout = _activeWorkout.value ?: return
    val (block, set) = currentFocusedPair(workout)
    if (block == null || set == null) return
    val nextType = if (set.setType == SetType.WARMUP) SetType.WORKING else SetType.WARMUP
    mutateBlockSets(block.exercise.id) { sets ->
      val updated = sets.map { if (it.localId == set.localId) it.copy(setType = nextType) else it }
      orderAndRenumberSets(updated)
    }
  }

  private fun addWarmupFromNotification() {
    val workout = _activeWorkout.value ?: return
    val (block, _) = currentFocusedPair(workout)
    if (block == null) return
    val hasWarmups = block.sets.any { it.setType == SetType.WARMUP }
    val recSteps = block.warmupRecommendation?.steps.orEmpty()
    if (!hasWarmups && recSteps.isNotEmpty()) {
      insertWarmupStepsIntoExercise(block.exercise.id, recSteps)
    } else {
      addSetToExercise(block.exercise.id, SetType.WARMUP)
    }
    val updatedBlock =
      _activeWorkout.value?.blocks?.firstOrNull { it.exercise.id == block.exercise.id }
    val firstPendingWarmup =
      updatedBlock?.sets?.firstOrNull { it.setType == SetType.WARMUP && !it.completed }
    if (firstPendingWarmup != null) {
      _focusedExerciseId.value = block.exercise.id
      _focusedSetLocalId.value = firstPendingWarmup.localId
    }
  }

  private fun logNextSetFromNotification(
    weightDisplayOverride: Double? = null,
    repsOverride: Int? = null,
    rirOverride: Int? = null,
  ) {
    val workout = _activeWorkout.value ?: return
    val prefs = dashboardState.value.prefs
    val (targetBlock, targetSet) = currentFocusedPair(workout)
    if (targetBlock == null || targetSet == null) return
    val wasAlreadyCompleted = targetSet.completed

    val updatedWeightKg =
      if (weightDisplayOverride != null) {
        PlateAndWarmupCalculator.displayToKg(weightDisplayOverride.coerceAtLeast(0.0), prefs.weightUnit)
      } else {
        targetSet.weightKg
      }
    val fallbackReps =
      if (repsOverride == null && (targetSet.isRepsBlank || targetSet.reps <= 0)) {
        targetBlock.exercise.repMin
      } else {
        targetSet.reps
      }
    val updatedReps = (repsOverride ?: fallbackReps).coerceIn(1, 200)
    val updatedRir = (rirOverride ?: targetSet.rir).coerceIn(0, 5)
    val isWeightBlank = if (weightDisplayOverride != null) false else targetSet.isWeightBlank
    val isRepsBlank = false

    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != targetBlock.exercise.id) {
            block
          } else {
            val nextSets =
              block.sets.map { s ->
                if (s.localId == targetSet.localId) {
                  s.copy(
                    weightKg = updatedWeightKg,
                    reps = updatedReps,
                    rir = updatedRir,
                    isWeightBlank = isWeightBlank,
                    isRepsBlank = isRepsBlank,
                    completed = true,
                  )
                } else {
                  s
                }
              }
            block.copy(sets = nextSets)
          }
        }
      state.copy(blocks = updatedBlocks)
    }

    _focusedSetLocalId.value = null
    val updatedBlocks = _activeWorkout.value?.blocks.orEmpty()
    val updatedTargetStillIncomplete =
      updatedBlocks.firstOrNull { it.exercise.id == targetBlock.exercise.id }?.sets?.any { !it.completed } == true
    val hasAnyRemainingSet = updatedBlocks.any { block -> block.sets.any { !it.completed } }

    if (wasAlreadyCompleted) {
      if (!updatedTargetStillIncomplete) {
        val returnEx =
          lastActiveExerciseId?.takeIf { id ->
            updatedBlocks.firstOrNull { it.exercise.id == id }?.sets?.any { !it.completed } == true
          }
        _focusedExerciseId.value = returnEx
      }
    } else {
      if (!updatedTargetStillIncomplete) {
        _focusedExerciseId.value = null
      }
      if (hasAnyRemainingSet) {
        startRestTimer(resolvedRestSeconds(targetBlock.exercise, prefs), targetBlock.exercise.name)
      }
    }
  }

  private fun focusPreviousSetFromNotification() {
    val workout = _activeWorkout.value ?: return
    val flat = workout.blocks.flatMap { block -> block.sets.map { block to it } }
    if (flat.isEmpty()) return
    rememberActiveExerciseBeforePastEdit()
    val (_, currentSet) = currentFocusedPair(workout)
    val target =
      if (currentSet == null) {
        flat.last()
      } else {
        val idx = flat.indexOfFirst { it.second.localId == currentSet.localId }
        if (idx > 0) flat[idx - 1] else return
      }
    _focusedExerciseId.value = target.first.exercise.id
    _focusedSetLocalId.value = target.second.localId
  }

  private fun focusNextSetFromNotification() {
    val workout = _activeWorkout.value ?: return
    val flat = workout.blocks.flatMap { block -> block.sets.map { block to it } }
    if (flat.isEmpty()) return
    rememberActiveExerciseBeforePastEdit()
    val (_, currentSet) = currentFocusedPair(workout)
    if (currentSet == null) return
    val idx = flat.indexOfFirst { it.second.localId == currentSet.localId }
    if (idx in 0 until flat.lastIndex) {
      val target = flat[idx + 1]
      _focusedExerciseId.value = target.first.exercise.id
      _focusedSetLocalId.value = target.second.localId
    } else if (idx == flat.lastIndex && flat.all { it.second.completed }) {
      _focusedSetLocalId.value = null
    }
  }

  private fun unlogFocusedSetFromNotification() {
    val workout = _activeWorkout.value ?: return
    val (block, set) = currentFocusedPair(workout)
    if (block == null || set == null || !set.completed) return
    mutateSet(block.exercise.id, set.localId) { it.copy(completed = false) }
    _focusedExerciseId.value = block.exercise.id
    _focusedSetLocalId.value = set.localId
    lastActiveExerciseId = block.exercise.id
  }

  private fun cycleFocusedExerciseFromNotification(direction: Int = 1) {
    val workout = _activeWorkout.value ?: return
    if (workout.blocks.size <= 1) return
    rememberActiveExerciseBeforePastEdit()
    val (currentBlock, _) = currentFocusedPair(workout)
    val activeExId = _focusedExerciseId.value ?: currentBlock?.exercise?.id
    val currentIdx = workout.blocks.indexOfFirst { it.exercise.id == activeExId }.coerceAtLeast(0)
    val nextIdx = (currentIdx + direction + workout.blocks.size) % workout.blocks.size
    val targetBlock = workout.blocks[nextIdx]
    _focusedExerciseId.value = targetBlock.exercise.id
    if (targetBlock.sets.any { !it.completed }) {
      _focusedSetLocalId.value = null
      lastActiveExerciseId = targetBlock.exercise.id
    } else {
      _focusedSetLocalId.value = targetBlock.sets.lastOrNull()?.localId
    }
  }

  fun startWorkout(muscleGroup: MuscleGroup) {
    startWorkoutJob?.cancel()
    _liveNotificationDismissed.value = false
    _focusedExerciseId.value = null
    _focusedSetLocalId.value = null
    lastActiveExerciseId = null
    startWorkoutJob =
      viewModelScope.launch {
        repository.ensureStarterMesocycle()
        val state = dashboardState.value
        val meso = state.mesocycle ?: repository.activeMesocycleFlow.first()
        val prefs = state.prefs
        val week = state.actualCurrentWeek
        val totalWeeks = meso?.totalWeeks ?: 6
        val model = meso?.model ?: PeriodizationModel.ACCUMULATING_WAVE
        val manualDeload = meso?.manualDeloadActive ?: false
        val exercises = AnatomyCatalogSeed.byGroup(muscleGroup)
        val readiness = state.todayReadiness ?: state.latestReadiness
        val blocks =
          exercises.mapIndexed { exIdx, ex ->
            buildActiveExerciseBlock(
              ex = ex,
              exIdx = exIdx,
              model = model,
              week = week,
              totalWeeks = totalWeeks,
              manualDeload = manualDeload,
              prefs = prefs,
              readinessScore = readiness?.readinessScore,
              jointFatigue = readiness?.jointFatigue,
            )
          }

        _activeWorkout.value =
          ActiveWorkoutState(
            muscleGroup = muscleGroup,
            startedAt = System.currentTimeMillis(),
            elapsedSeconds = 0L,
            blocks = blocks,
          )
        startSessionClock()
      }
  }

  fun startSlotWorkout(slot: WorkoutDaySlot, dayOfWeek: Int? = null) {
    if (slot.isRestDay && (dayOfWeek == null || dashboardState.value.prefs.exerciseIdsForDay(dayOfWeek).isEmpty())) {
      return
    }
    startWorkoutJob?.cancel()
    _liveNotificationDismissed.value = false
    _focusedExerciseId.value = null
    _focusedSetLocalId.value = null
    lastActiveExerciseId = null
    startWorkoutJob =
      viewModelScope.launch {
        repository.ensureStarterMesocycle()
        val state = dashboardState.value
        val meso = state.mesocycle ?: repository.activeMesocycleFlow.first()
        val prefs = state.prefs
        val week = state.actualCurrentWeek
        val totalWeeks = meso?.totalWeeks ?: 6
        val model = meso?.model ?: PeriodizationModel.ACCUMULATING_WAVE
        val manualDeload = meso?.manualDeloadActive ?: false
        val slotIds =
          _coachSessionSlotOverrides.value[slot]
            ?: if (dayOfWeek != null) prefs.exerciseIdsForDay(dayOfWeek)
            else prefs.exerciseIdsForSlot(slot)
        val exercises =
          slotIds.mapNotNull { AnatomyCatalogSeed.byId(it) }.ifEmpty {
            AnatomyCatalogSeed.byGroup(slot.primaryMuscleGroup).take(5)
          }
        val readiness = state.todayReadiness ?: state.latestReadiness
        val blocks =
          exercises.mapIndexed { exIdx, ex ->
            buildActiveExerciseBlock(
              ex = ex,
              exIdx = exIdx,
              model = model,
              week = week,
              totalWeeks = totalWeeks,
              manualDeload = manualDeload,
              prefs = prefs,
              readinessScore = readiness?.readinessScore,
              jointFatigue = readiness?.jointFatigue,
            )
          }
        val dominantGroup = dominantMuscleGroupForBlocks(blocks, slot.primaryMuscleGroup)
        val resolvedTitle =
          if (dayOfWeek != null) prefs.dayDisplayTitle(dayOfWeek)
          else slot.displayName
        _activeWorkout.value =
          ActiveWorkoutState(
            muscleGroup = dominantGroup,
            startedAt = System.currentTimeMillis(),
            elapsedSeconds = 0L,
            blocks = blocks,
            sessionTitle = resolvedTitle,
            slot = slot,
            dayOfWeek = dayOfWeek,
          )
        startSessionClock()
      }
  }

  private fun dominantMuscleGroupForBlocks(
    blocks: List<ActiveExerciseBlock>,
    fallback: MuscleGroup,
  ): MuscleGroup =
    blocks
      .groupingBy { it.exercise.muscleGroup }
      .eachCount()
      .maxByOrNull { it.value }
      ?.key
      ?: fallback

  private suspend fun buildActiveExerciseBlock(
    ex: ExerciseDefinition,
    exIdx: Int,
    model: PeriodizationModel,
    week: Int,
    totalWeeks: Int,
    manualDeload: Boolean,
    prefs: EquipmentPreferences,
    readinessScore: Int?,
    jointFatigue: Int?,
  ): ActiveExerciseBlock {
    val (lastWeight, lastReps, lastRir) = repository.getLastWorkingSummary(ex.id)
    return buildExerciseBlockFromSummary(
      ex = ex,
      exIdx = exIdx,
      lastWeight = lastWeight,
      lastReps = lastReps,
      lastRir = lastRir,
      model = model,
      week = week,
      totalWeeks = totalWeeks,
      manualDeload = manualDeload,
      prefs = prefs,
      readinessScore = readinessScore,
      jointFatigue = jointFatigue,
      deterministicIds = false,
    )
  }

  private fun buildExerciseBlockFromSummary(
    ex: ExerciseDefinition,
    exIdx: Int,
    lastWeight: Double?,
    lastReps: Double?,
    lastRir: Double?,
    model: PeriodizationModel,
    week: Int,
    totalWeeks: Int,
    manualDeload: Boolean,
    prefs: EquipmentPreferences,
    readinessScore: Int?,
    jointFatigue: Int?,
    deterministicIds: Boolean = false,
  ): ActiveExerciseBlock {
    val prescription =
      PeriodizationEngine.computePrescription(
        exercise = ex,
        model = model,
        weekNumber = week,
        totalWeeks = totalWeeks,
        manualDeloadActive = manualDeload,
        lastBestWeightKg = lastWeight,
        lastAvgReps = lastReps,
        lastAvgRir = lastRir,
        unit = prefs.weightUnit,
      )
    val ghost =
      if (lastWeight != null && lastReps != null) {
        val wText = PlateAndWarmupCalculator.formatWeightFromKg(lastWeight, prefs.weightUnit)
        val rirTxt = lastRir?.toInt()?.let { " @ $it RIR" } ?: ""
        "Last: $wText × ${lastReps.toInt()}$rirTxt"
      } else {
        null
      }
    val defaultBarKg = configuredBarWeightKg(prefs)
    val deloadStepDisplay =
      if (ex.isBarbellExercise) {
        if (prefs.weightUnit == WeightUnit.KG) 2.5 else 5.0
      } else {
        if (prefs.weightUnit == WeightUnit.KG) 1.25 else 2.5
      }
    val defaultWeightKg =
      when {
        prescription.suggestedWeightKg != null && prescription.suggestedWeightKg > 0.0 ->
          prescription.suggestedWeightKg
        lastWeight != null && lastWeight > 0.0 ->
          if (prescription.isDeload) {
            val deloadDisplay =
              PlateAndWarmupCalculator.roundToIncrement(
                PlateAndWarmupCalculator.kgToDisplay(lastWeight * 0.85, prefs.weightUnit),
                deloadStepDisplay,
              )
            PlateAndWarmupCalculator.displayToKg(deloadDisplay, prefs.weightUnit)
          } else {
            lastWeight
          }
        ex.isBarbellExercise -> defaultBarKg
        else -> 0.0
      }
    val defaultReps = prescription.suggestedReps ?: ex.repMin
    val resolvedRir = prescription.targetRir
    val setCount = prescription.targetSets
    val drafts =
      (1..setCount).map { idx ->
        ActiveSetDraft(
          localId = if (deterministicIds) "plan_${ex.id}_$idx" else UUID.randomUUID().toString(),
          exerciseId = ex.id,
          setNumber = idx,
          setType = SetType.WORKING,
          weightKg = defaultWeightKg,
          reps = defaultReps,
          rir = resolvedRir,
          tempo = ex.defaultTempo,
          completed = false,
        )
      }
    val warmupRec =
      computeWarmupRecommendationForBlock(
        exercise = ex,
        exerciseOrderIndex = exIdx,
        workingWeightKg = defaultWeightKg,
        prescription = prescription,
        weekNumber = week,
        totalWeeks = totalWeeks,
        lastBestWeightKg = lastWeight,
        readinessScore = readinessScore,
        jointFatigue = jointFatigue,
        prefs = prefs,
      )
    return ActiveExerciseBlock(
      exercise = ex,
      prescription = prescription.copy(targetSets = setCount, targetRir = resolvedRir),
      lastSessionGhost = ghost,
      sets = drafts,
      exerciseOrderIndex = exIdx,
      lastBestWeightKg = lastWeight,
      warmupRecommendation = warmupRec,
      warmupsDismissed = false,
    )
  }

  private fun configuredBarWeightKg(prefs: EquipmentPreferences): Double =
    if (prefs.weightUnit == WeightUnit.LB) {
      PlateAndWarmupCalculator.displayToKg(prefs.barWeightLb, WeightUnit.LB)
    } else {
      prefs.barWeightKg
    }

  private fun startSessionClock() {
    sessionClockJob?.cancel()
    sessionClockJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val nowMs = System.currentTimeMillis()
          _activeWorkout.update { current ->
            current?.copy(
              elapsedSeconds = ((nowMs - current.startedAt) / 1000L).coerceAtLeast(0L)
            )
          }
        }
      }
  }

  fun updateSetWeightDisplay(exerciseId: String, localId: String, newDisplayWeight: Double?) {
    val state = dashboardState.value
    val prefs = state.prefs
    val isBlank = newDisplayWeight == null
    val weightKg =
      if (newDisplayWeight == null || !newDisplayWeight.isFinite()) 0.0
      else PlateAndWarmupCalculator.displayToKg(newDisplayWeight.coerceIn(0.0, 2000.0), prefs.weightUnit)

    _activeWorkout.update { workout ->
      if (workout == null) return@update null
      val readiness = state.todayReadiness ?: state.latestReadiness
      val totalWeeks = state.mesocycle?.totalWeeks ?: 6
      val updatedBlocks =
        workout.blocks.map { block ->
          if (block.exercise.id != exerciseId) {
            block
          } else {
            val nextSets =
              cascadeFieldEdit(block.sets, localId) {
                it.copy(weightKg = weightKg, isWeightBlank = isBlank)
              }
            val firstWorkingSet = nextSets.firstOrNull { it.setType != SetType.WARMUP } ?: nextSets.firstOrNull()
            val firstWorkingKg =
              if (firstWorkingSet == null || firstWorkingSet.isWeightBlank) 0.0 else firstWorkingSet.weightKg
            val nextRec =
              computeWarmupRecommendationForBlock(
                exercise = block.exercise,
                exerciseOrderIndex = block.exerciseOrderIndex,
                workingWeightKg = firstWorkingKg,
                prescription = block.prescription,
                weekNumber = state.actualCurrentWeek,
                totalWeeks = totalWeeks,
                lastBestWeightKg = block.lastBestWeightKg,
                readinessScore = readiness?.readinessScore,
                jointFatigue = readiness?.jointFatigue,
                prefs = prefs,
              )

            val editedSet = block.sets.find { it.localId == localId }
            val syncedSets =
              if (editedSet != null && !editedSet.completed && editedSet.setType != SetType.WARMUP) {
                syncUncompletedWarmupSets(block, nextSets, firstWorkingKg, nextRec, prefs)
              } else {
                nextSets
              }

            block.copy(
              sets = syncedSets,
              warmupRecommendation = nextRec,
            )
          }
        }
      workout.copy(blocks = updatedBlocks)
    }
  }

  private fun syncUncompletedWarmupSets(
    block: ActiveExerciseBlock,
    sets: List<ActiveSetDraft>,
    firstWorkingKg: Double,
    recommendation: WarmupRecommendation,
    prefs: EquipmentPreferences,
  ): List<ActiveSetDraft> {
    val existingWarmups = sets.filter { it.setType == SetType.WARMUP }
    if (existingWarmups.none { !it.completed }) return sets
    if (firstWorkingKg <= 0.01) {
      return sets.map { s ->
        if (s.setType == SetType.WARMUP && !s.completed) {
          s.copy(weightKg = 0.0, isWeightBlank = true)
        } else {
          s
        }
      }
    }
    val unit = prefs.weightUnit
    val fallbackRamp =
      buildWarmupRampDisplaySteps(block.exercise, firstWorkingKg, prefs, recommendation.steps)
    var uncompletedIdx = 0
    return sets.map { s ->
      if (s.setType == SetType.WARMUP && !s.completed) {
        val step = fallbackRamp.getOrElse(uncompletedIdx) { fallbackRamp.lastOrNull() }
        uncompletedIdx++
        if (step != null) {
          s.copy(
            weightKg = PlateAndWarmupCalculator.displayToKg(step.first, unit),
            reps = step.second,
            isWeightBlank = false,
          )
        } else {
          s
        }
      } else {
        s
      }
    }
  }

  fun updateSetReps(exerciseId: String, localId: String, reps: Int?) {
    val isBlank = reps == null
    val safeReps = (reps ?: 0).coerceIn(0, 200)
    mutateBlockSets(exerciseId) { sets ->
      cascadeFieldEdit(sets, localId) { it.copy(reps = safeReps, isRepsBlank = isBlank) }
    }
  }

  fun updateSetRir(exerciseId: String, localId: String, rir: Int) {
    val safeRir = rir.coerceIn(0, 5)
    mutateBlockSets(exerciseId) { sets ->
      cascadeFieldEdit(sets, localId) { it.copy(rir = safeRir) }
    }
  }

  fun updateSetTempo(exerciseId: String, localId: String, tempo: String) {
    mutateSet(exerciseId, localId) { it.copy(tempo = tempo.take(16)) }
  }

  fun cycleSetType(exerciseId: String, localId: String) {
    val order = listOf(SetType.WORKING, SetType.WARMUP, SetType.DROP, SetType.FAILURE)
    mutateBlockSets(exerciseId) { sets ->
      val updated =
        sets.map { set ->
          if (set.localId == localId) {
            val next = order[(order.indexOf(set.setType) + 1) % order.size]
            set.copy(setType = next)
          } else {
            set
          }
        }
      orderAndRenumberSets(updated)
    }
  }

  fun toggleSetCompleted(exerciseId: String, localId: String) {
    val prefs = dashboardState.value.prefs
    var justCompleted = false
    var exName = ""
    var restSeconds = 90
    var hasRemainingPending = false

    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != exerciseId) {
            block
          } else {
            exName = block.exercise.name
            restSeconds = resolvedRestSeconds(block.exercise, prefs)
            var completedSetDraft: ActiveSetDraft? = null
            val toggledSets =
              block.sets.map { s ->
                if (s.localId == localId) {
                  val nextDone = !s.completed
                  if (nextDone) justCompleted = true
                  val nextDraft =
                    if (nextDone && (s.isRepsBlank || s.reps <= 0)) {
                      s.copy(
                        reps = block.exercise.repMin,
                        isRepsBlank = false,
                        completed = true,
                      )
                    } else {
                      s.copy(completed = nextDone)
                    }
                  if (nextDone) completedSetDraft = nextDraft
                  nextDraft
                } else {
                  s
                }
              }
            // Mann APRE (2010) & Zourdos/Helms RIR: auto-adjust remaining uncompleted working sets
            // immediately after completing a working set inside this session.
            val finalSets =
              if (completedSetDraft != null && completedSetDraft!!.setType == SetType.WORKING) {
                val done = completedSetDraft!!
                val (nextW, nextRepOverride) =
                  AutoregulationEngine.computeApreNextSetAdjustment(
                    exercise = block.exercise,
                    completedWeightKg = done.weightKg,
                    completedReps = done.reps,
                    completedRir = done.rir,
                    targetRir = block.prescription.targetRir,
                    unit = prefs.weightUnit,
                  )
                toggledSets.map { s ->
                  if (!s.completed && s.setType == SetType.WORKING && s.setNumber > done.setNumber) {
                    s.copy(
                      weightKg = nextW,
                      isWeightBlank = nextW <= 0.0 && s.isWeightBlank,
                      reps = nextRepOverride ?: s.reps,
                    )
                  } else {
                    s
                  }
                }
              } else {
                toggledSets
              }
            block.copy(sets = finalSets)
          }
        }
      hasRemainingPending = updatedBlocks.any { b -> b.sets.any { !it.completed } }
      state.copy(blocks = updatedBlocks)
    }

    if (_focusedSetLocalId.value == localId) {
      _focusedSetLocalId.value = null
    }
    if (justCompleted && hasRemainingPending) {
      startRestTimer(restSeconds, exName)
    }
  }

  fun addSetToExercise(exerciseId: String, setType: SetType = SetType.WORKING) {
    val prefs = dashboardState.value.prefs
    val defaultBarKg = configuredBarWeightKg(prefs)
    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != exerciseId) {
            block
          } else if (setType == SetType.WARMUP) {
            val existingWarmups = block.sets.filter { it.setType == SetType.WARMUP }
            val nonWarmups = block.sets.filter { it.setType != SetType.WARMUP }
            val firstWorking = nonWarmups.firstOrNull()
            val firstWorkingKg =
              if (firstWorking == null || firstWorking.isWeightBlank) 0.0 else firstWorking.weightKg
            val unit = prefs.weightUnit
            val recSteps = block.warmupRecommendation?.steps.orEmpty()
            val rampSteps = buildWarmupRampDisplaySteps(block.exercise, firstWorkingKg, prefs, recSteps)
            val existingDisplayWeights =
              existingWarmups.map {
                PlateAndWarmupCalculator.roundToIncrement(
                  PlateAndWarmupCalculator.kgToDisplay(it.weightKg, unit),
                  0.5,
                )
              }
            val workingDisplay = PlateAndWarmupCalculator.kgToDisplay(firstWorkingKg, unit)
            val nextDistinct =
              rampSteps.firstOrNull { (w, _) ->
                existingDisplayWeights.none { abs(it - w) < 0.2 }
              } ?: run {
                val highestExisting = existingDisplayWeights.maxOrNull() ?: 0.0
                val stepInc = PlateAndWarmupCalculator.subWorkingIncrement(workingDisplay.coerceAtLeast(1.0), unit)
                val extra =
                  if (workingDisplay > highestExisting + stepInc) {
                    PlateAndWarmupCalculator.roundToIncrement(
                      (highestExisting + workingDisplay) / 2.0,
                      stepInc,
                    ).coerceAtMost(workingDisplay - stepInc).coerceAtLeast(0.0)
                  } else {
                    rampSteps.lastOrNull()?.first ?: 0.0
                  }
                extra to 3
              }
            val warmupWeightKg = PlateAndWarmupCalculator.displayToKg(nextDistinct.first, unit)
            val warmupReps = nextDistinct.second
            val newWarmup =
              ActiveSetDraft(
                localId = UUID.randomUUID().toString(),
                exerciseId = exerciseId,
                setNumber = existingWarmups.size + 1,
                setType = SetType.WARMUP,
                weightKg = warmupWeightKg,
                reps = warmupReps,
                rir = 4,
                tempo = block.exercise.defaultTempo,
                completed = false,
              )
            val sortedWarmups = (existingWarmups + newWarmup).sortedBy { it.weightKg }
            block.copy(sets = orderAndRenumberSets(sortedWarmups + nonWarmups))
          } else {
            val lastWorking =
              block.sets.lastOrNull { it.setType != SetType.WARMUP } ?: block.sets.lastOrNull()
            val fallbackWeight =
              lastWorking?.weightKg ?: if (block.exercise.isBarbellExercise) defaultBarKg else 0.0
            val newSet =
              ActiveSetDraft(
                localId = UUID.randomUUID().toString(),
                exerciseId = exerciseId,
                setNumber = block.sets.count { it.setType != SetType.WARMUP } + 1,
                setType = setType,
                weightKg = fallbackWeight,
                reps = lastWorking?.reps ?: block.exercise.repMin,
                rir = lastWorking?.rir ?: block.prescription.targetRir,
                tempo = lastWorking?.tempo ?: block.exercise.defaultTempo,
                completed = false,
                isWeightBlank = lastWorking?.isWeightBlank ?: false,
                isRepsBlank = lastWorking?.isRepsBlank ?: false,
              )
            block.copy(sets = orderAndRenumberSets(block.sets + newSet))
          }
        }
      state.copy(blocks = updatedBlocks)
    }
  }

  fun applyRecommendedWarmups(exerciseId: String) {
    val block = _activeWorkout.value?.blocks?.find { it.exercise.id == exerciseId } ?: return
    val steps = block.warmupRecommendation?.steps.orEmpty()
    if (steps.isEmpty()) return
    insertWarmupStepsIntoExercise(exerciseId, steps)
  }

  fun dismissWarmupSuggestion(exerciseId: String) {
    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != exerciseId) block else block.copy(warmupsDismissed = true)
        }
      state.copy(blocks = updatedBlocks)
    }
  }

  fun removeSetFromExercise(exerciseId: String, localId: String) {
    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != exerciseId || block.sets.size <= 1) {
            block
          } else {
            val filtered = orderAndRenumberSets(block.sets.filterNot { it.localId == localId })
            block.copy(sets = filtered)
          }
        }
      state.copy(blocks = updatedBlocks)
    }
  }

  fun insertWarmupStepsIntoExercise(exerciseId: String, steps: List<WarmupStep>) {
    val unit = dashboardState.value.prefs.weightUnit
    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != exerciseId) {
            block
          } else {
            val completedWarmups = block.sets.filter { it.setType == SetType.WARMUP && it.completed }
            val nonWarmups = block.sets.filter { it.setType != SetType.WARMUP }
            val completedDisplayWeights =
              completedWarmups.map {
                PlateAndWarmupCalculator.roundToIncrement(
                  PlateAndWarmupCalculator.kgToDisplay(it.weightKg, unit),
                  0.5,
                )
              }
            val newWarmupDrafts =
              steps
                .filter { step ->
                  completedDisplayWeights.none { abs(it - step.targetWeight) < 0.2 }
                }
                .mapIndexed { idx, step ->
                  ActiveSetDraft(
                    localId = UUID.randomUUID().toString(),
                    exerciseId = exerciseId,
                    setNumber = idx + 1,
                    setType = SetType.WARMUP,
                    weightKg = PlateAndWarmupCalculator.displayToKg(step.targetWeight, unit),
                    reps = step.reps,
                    rir = 4,
                    tempo = block.exercise.defaultTempo,
                    completed = false,
                  )
                }
            val mergedWarmups = (completedWarmups + newWarmupDrafts).sortedBy { it.weightKg }
            val merged = orderAndRenumberSets(mergedWarmups + nonWarmups)
            block.copy(sets = merged, warmupsDismissed = false)
          }
        }
      state.copy(blocks = updatedBlocks)
    }
    closePlateSheet()
  }

  fun updateSessionNotes(notes: String) {
    _activeWorkout.update { it?.copy(notes = notes.take(1000)) }
  }

  fun discardActiveWorkout() {
    startWorkoutJob?.cancel()
    sessionClockJob?.cancel()
    _focusedExerciseId.value = null
    _focusedSetLocalId.value = null
    lastActiveExerciseId = null
    _activeWorkout.value = null
    skipRestTimer()
  }

  fun finishActiveWorkout(postSavedNotification: Boolean = false) {
    if (isFinishingWorkout) return
    val workout = _activeWorkout.value ?: return
    isFinishingWorkout = true
    val state = dashboardState.value
    val meso = state.mesocycle
    val allDrafts = workout.blocks.flatMap { it.sets }
    val completedCount = allDrafts.count { it.completed }
    val actualWeek = state.actualCurrentWeek
    val isDeload =
      (meso?.manualDeloadActive == true) ||
        (meso?.model == PeriodizationModel.ACCUMULATING_WAVE &&
          actualWeek >= meso.totalWeeks)

    val resolvedMuscleGroup = dominantMuscleGroupForBlocks(workout.blocks, workout.muscleGroup)

    viewModelScope.launch {
      try {
        val mesocycleId = meso?.id ?: repository.ensureAndGetActiveMesocycleId()
        val (_, prCount) =
          repository.saveCompletedWorkout(
            muscleGroup = resolvedMuscleGroup,
            startedAt = workout.startedAt,
            mesocycleId = mesocycleId,
            weekNumber = actualWeek,
            isDeloadSession = isDeload,
            notes = workout.notes,
            drafts = allDrafts,
          )
        val tonnage =
          allDrafts
            .filter { it.completed && it.setType != SetType.WARMUP }
            .sumOf { it.weightKg * it.reps }

        _finishSummary.value =
          FinishWorkoutSummary(
            muscleGroup = resolvedMuscleGroup,
            durationSeconds = workout.elapsedSeconds,
            totalSets = completedCount,
            totalTonnageKg = tonnage,
            prCount = prCount,
            sessionTitle = workout.sessionTitle,
          )
        sessionClockJob?.cancel()
        _focusedExerciseId.value = null
        _focusedSetLocalId.value = null
        lastActiveExerciseId = null
        _coachSessionSlotOverrides.value = emptyMap()
        _activeWorkout.value = null
        skipRestTimer()
        if (postSavedNotification && state.prefs.liveNotificationsEnabled) {
          val tonnageDisplay =
            PlateAndWarmupCalculator.formatWeightFromKg(tonnage, state.prefs.weightUnit)
          WorkoutLiveNotificationHelper.postWorkoutSavedConfirmation(
            context = getApplication(),
            muscleLabel = workout.sessionTitle ?: resolvedMuscleGroup.displayName,
            completedSets = completedCount,
            tonnageDisplay = tonnageDisplay,
            prCount = prCount,
          )
        }
      } finally {
        isFinishingWorkout = false
      }
    }
  }

  fun dismissFinishSummary() {
    _finishSummary.value = null
  }

  fun startRestTimer(seconds: Int, exerciseName: String) {
    restTimerJob?.cancel()
    WorkoutLiveNotificationHelper.cancelRestCompleteAlert(getApplication())
    val safeSec = seconds.coerceIn(10, 600)
    val endWallMs = System.currentTimeMillis() + safeSec * 1000L
    _restTimer.value =
      RestTimerState(
        isVisible = true,
        isRunning = true,
        totalSeconds = safeSec,
        remainingSeconds = safeSec,
        exerciseName = exerciseName,
        restEndWallMs = endWallMs,
      )
    launchRestCountdownJob(endWallMs)
  }

  fun adjustRestTimer(deltaSeconds: Int) {
    var updatedEndMs = 0L
    _restTimer.update { current ->
      if (!current.isVisible) return@update current
      val currentRem =
        if (current.restEndWallMs > 0L) {
          ((current.restEndWallMs - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
        } else {
          current.remainingSeconds
        }
      val next = (currentRem + deltaSeconds).coerceIn(5, 600)
      val nextTotal = maxOf(current.totalSeconds, next)
      updatedEndMs = System.currentTimeMillis() + next * 1000L
      current.copy(
        isRunning = true,
        remainingSeconds = next,
        totalSeconds = nextTotal,
        restEndWallMs = updatedEndMs,
      )
    }
    if (updatedEndMs > 0L) {
      restTimerJob?.cancel()
      launchRestCountdownJob(updatedEndMs)
    }
  }

  private fun launchRestCountdownJob(targetEndWallMs: Long) {
    restTimerJob =
      viewModelScope.launch {
        while (true) {
          val remainingMs = targetEndWallMs - System.currentTimeMillis()
          val remainingSec =
            if (remainingMs <= 0L) 0 else ((remainingMs + 999L) / 1000L).toInt()
          _restTimer.update { current ->
            if (!current.isVisible) current
            else current.copy(remainingSeconds = remainingSec, isRunning = remainingSec > 0)
          }
          if (remainingSec <= 0) break
          delay(500L)
        }
        val stateAfter = _restTimer.value
        if (stateAfter.isVisible && stateAfter.remainingSeconds == 0) {
          if (LiveWorkoutCoordinator.tryClaimRestAlert(targetEndWallMs)) {
            triggerTimerDoneHaptic()
            val snapshot = LiveWorkoutCoordinator.snapshot.value
            if (snapshot.shouldShowNotification) {
              WorkoutLiveNotificationHelper.postRestCompleteAlert(
                getApplication(),
                stateAfter.exerciseName,
              )
            }
          }
          delay(2500L)
          _restTimer.update {
            if (it.remainingSeconds == 0) it.copy(isVisible = false) else it
          }
        }
      }
  }

  private fun scheduleRestBannerAutoHide() {
    restTimerJob =
      viewModelScope.launch {
        delay(2500L)
        _restTimer.update {
          if (it.remainingSeconds == 0) it.copy(isVisible = false) else it
        }
      }
  }

  fun skipRestTimer() {
    restTimerJob?.cancel()
    WorkoutLiveNotificationHelper.cancelRestCompleteAlert(getApplication())
    _restTimer.value = RestTimerState(isVisible = false)
  }

  fun openPlateSheet(
    initialWeightDisplay: Double,
    barWeightDisplay: Double? = null,
    exerciseId: String? = null,
    exerciseName: String? = null,
  ) {
    val prefs = dashboardState.value.prefs
    val defaultBar =
      if (prefs.weightUnit == WeightUnit.KG) prefs.barWeightKg else prefs.barWeightLb
    val resolvedBar = barWeightDisplay ?: defaultBar
    _plateSheet.value =
      PlateSheetConfig(
        initialWeightDisplay = initialWeightDisplay.coerceAtLeast(resolvedBar),
        barWeightDisplay = resolvedBar,
        targetExerciseId = exerciseId,
        targetExerciseName = exerciseName,
      )
  }

  fun closePlateSheet() {
    _plateSheet.value = null
  }

  fun openExerciseDetail(exercise: ExerciseDefinition) {
    _exerciseDetail.value = exercise
  }

  fun closeExerciseDetail() {
    _exerciseDetail.value = null
  }

  fun openMuscleHistory(group: MuscleGroup) {
    _selectedMuscleHistory.value = group
  }

  fun closeMuscleHistory() {
    _selectedMuscleHistory.value = null
  }

  fun openSessionDetail(session: WorkoutSessionEntity) {
    _selectedSessionDetail.value = session
  }

  fun closeSessionDetail() {
    _selectedSessionDetail.value = null
  }

  fun openGlossary(topic: GlossaryTopic = GlossaryTopic.ALL) {
    _glossaryTopic.value = topic
  }

  fun closeGlossary() {
    _glossaryTopic.value = null
  }

  fun openCyclePlanner() {
    _cyclePlannerOpen.value = true
  }

  fun closeCyclePlanner() {
    _cyclePlannerOpen.value = false
  }

  fun openExerciseSwap(target: ExerciseSwapTarget) {
    _exerciseSwapTarget.value = target
  }

  fun closeExerciseSwap() {
    _exerciseSwapTarget.value = null
  }

  fun selectCoachDay(dayOfWeek: Int) {
    _selectedCoachDayOverride.value = dayOfWeek.coerceIn(1, 7)
    _selectedCoachSlotOverride.value = null
  }

  fun selectCoachSlot(slot: WorkoutDaySlot) {
    val prefs = dashboardState.value.prefs
    val matchingDay = (1..7).firstOrNull { prefs.slotForDayOfWeek(it) == slot }
    if (matchingDay != null) {
      _selectedCoachDayOverride.value = matchingDay
      _selectedCoachSlotOverride.value = null
    } else {
      _selectedCoachSlotOverride.value = slot
    }
  }

  fun createCustomExercise(
    name: String,
    muscleGroup: MuscleGroup,
    equipment: String,
    primaryMuscles: List<String>,
    baseSets: Int,
    repMin: Int,
    repMax: Int,
    isBarbell: Boolean,
  ): ExerciseDefinition {
    val id = "custom_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
    val def =
      AnatomyCatalogSeed.createCustomExerciseDefinition(
        id = id,
        name = name,
        muscleGroup = muscleGroup,
        equipment = equipment,
        primaryMuscles = primaryMuscles,
        baseSets = baseSets,
        repMin = repMin,
        repMax = repMax,
        isBarbell = isBarbell,
      )
    val updated = AnatomyCatalogSeed.customExercises() + def
    AnatomyCatalogSeed.setCustomExercises(updated)
    viewModelScope.launch { repository.addCustomExercise(def) }
    return def
  }

  fun deleteCustomExercise(exerciseId: String) {
    val updated = AnatomyCatalogSeed.customExercises().filterNot { it.id == exerciseId }
    AnatomyCatalogSeed.setCustomExercises(updated)
    _coachSessionSlotOverrides.update { overrides ->
      overrides.mapValues { (_, ids) -> ids.filterNot { it == exerciseId } }.filterValues { it.isNotEmpty() }
    }
    viewModelScope.launch { repository.deleteCustomExercise(exerciseId) }
  }

  fun setCyclePreset(preset: TrainingCyclePreset) {
    _selectedCoachDayOverride.value = null
    _selectedCoachSlotOverride.value = null
    viewModelScope.launch { repository.setCyclePreset(preset) }
  }

  fun setScheduleDaySlot(dayOfWeek: Int, slot: WorkoutDaySlot) {
    _selectedCoachDayOverride.value = null
    _selectedCoachSlotOverride.value = null
    viewModelScope.launch { repository.setDaySlot(dayOfWeek, slot) }
  }

  fun toggleScheduleDayMixSlot(dayOfWeek: Int, slot: WorkoutDaySlot) {
    _selectedCoachDayOverride.value = null
    _selectedCoachSlotOverride.value = null
    viewModelScope.launch { repository.toggleDaySlotInMix(dayOfWeek, slot) }
  }

  fun swapExerciseInSlot(
    slot: WorkoutDaySlot,
    oldExerciseId: String?,
    newExerciseId: String,
    saveToCyclePlan: Boolean,
    dayOfWeek: Int? = null,
  ) {
    val prefs = dashboardState.value.prefs
    val baseIds =
      _coachSessionSlotOverrides.value[slot]
        ?: if (dayOfWeek != null) prefs.exerciseIdsForDay(dayOfWeek)
        else prefs.exerciseIdsForSlot(slot)
    val currentIds = baseIds.toMutableList()
    if (oldExerciseId != null) {
      val idx = currentIds.indexOf(oldExerciseId)
      if (idx >= 0) {
        if (currentIds.contains(newExerciseId) && currentIds[idx] != newExerciseId) {
          currentIds.remove(newExerciseId)
        }
        val safeIdx = idx.coerceAtMost(currentIds.size)
        if (safeIdx < currentIds.size) currentIds[safeIdx] = newExerciseId else currentIds.add(newExerciseId)
      } else if (!currentIds.contains(newExerciseId)) {
        currentIds.add(newExerciseId)
      }
    } else if (!currentIds.contains(newExerciseId)) {
      currentIds.add(newExerciseId)
    }
    val finalIds = currentIds.distinct()

    if (saveToCyclePlan) {
      _coachSessionSlotOverrides.update { it - slot }
      viewModelScope.launch {
        if (dayOfWeek != null) {
          repository.setDayExercises(dayOfWeek, finalIds)
        } else {
          repository.setSlotExercises(slot, finalIds)
        }
      }
    } else {
      _coachSessionSlotOverrides.update { it + (slot to finalIds) }
    }
  }

  fun removeExerciseFromSlot(slot: WorkoutDaySlot, exerciseId: String, dayOfWeek: Int? = null) {
    val prefs = dashboardState.value.prefs
    val currentIds =
      if (dayOfWeek != null) prefs.exerciseIdsForDay(dayOfWeek)
      else prefs.exerciseIdsForSlot(slot)
    if (currentIds.size <= 1) return
    val nextIds = currentIds.filterNot { it == exerciseId }
    viewModelScope.launch {
      if (dayOfWeek != null) repository.setDayExercises(dayOfWeek, nextIds)
      else repository.setSlotExercises(slot, nextIds)
    }
  }

  fun resetSlotExercises(slot: WorkoutDaySlot, dayOfWeek: Int? = null) {
    _coachSessionSlotOverrides.update { it - slot }
    viewModelScope.launch {
      if (dayOfWeek != null) repository.resetDayExercises(dayOfWeek)
      else repository.resetSlotExercises(slot)
    }
  }

  fun swapExerciseInActiveWorkout(
    oldExerciseId: String?,
    newExerciseId: String,
    saveToCyclePlan: Boolean,
  ) {
    val newEx = AnatomyCatalogSeed.byId(newExerciseId) ?: return
    val workout = _activeWorkout.value ?: return
    val state = dashboardState.value
    val meso = state.mesocycle
    val prefs = state.prefs
    val week = state.actualCurrentWeek
    val totalWeeks = meso?.totalWeeks ?: 6
    val model = meso?.model ?: PeriodizationModel.ACCUMULATING_WAVE
    val manualDeload = meso?.manualDeloadActive ?: false
    val readiness = state.todayReadiness ?: state.latestReadiness

    viewModelScope.launch {
      val oldIdx =
        if (oldExerciseId != null) workout.blocks.indexOfFirst { it.exercise.id == oldExerciseId }
        else -1
      val newBlock =
        buildActiveExerciseBlock(
          ex = newEx,
          exIdx = if (oldIdx >= 0) oldIdx else workout.blocks.size,
          model = model,
          week = week,
          totalWeeks = totalWeeks,
          manualDeload = manualDeload,
          prefs = prefs,
          readinessScore = readiness?.readinessScore,
          jointFatigue = readiness?.jointFatigue,
        )

      _activeWorkout.update { current ->
        if (current == null) return@update null
        val updatedBlocks =
          if (oldExerciseId != null && current.blocks.any { it.exercise.id == oldExerciseId }) {
            current.blocks
              .filterNot { it.exercise.id == newExerciseId && it.exercise.id != oldExerciseId }
              .map { block -> if (block.exercise.id == oldExerciseId) newBlock else block }
          } else if (current.blocks.any { it.exercise.id == newExerciseId }) {
            current.blocks
          } else {
            current.blocks + newBlock
          }
        current.copy(blocks = updatedBlocks.mapIndexed { i, b -> b.copy(exerciseOrderIndex = i) })
      }

      if (saveToCyclePlan && workout.slot != null) {
        val nextIds = _activeWorkout.value?.blocks?.map { it.exercise.id }.orEmpty()
        if (nextIds.isNotEmpty()) {
          if (workout.dayOfWeek != null &&
            (workout.slot == WorkoutDaySlot.CUSTOM_MIX || prefs.dailyExerciseOverrides.containsKey(workout.dayOfWeek))
          ) {
            repository.setDayExercises(workout.dayOfWeek, nextIds)
          } else {
            repository.setSlotExercises(workout.slot, nextIds)
          }
        }
      }
    }
  }

  private fun computeStrengthContextFromLogs(
    exerciseId: String,
    allSets: List<LoggedSetEntity>,
    sessions: List<WorkoutSessionEntity>,
  ): CoachStrengthTuple {
    val completed =
      allSets.filter { it.exerciseId == exerciseId && it.completed && it.setType != SetType.WARMUP }
    if (completed.isEmpty()) return CoachStrengthTuple(null, null, null, null)
    val sessionTimes = sessions.associate { it.id to it.endedAt }
    val bySession =
      completed.groupBy { it.sessionId }.maxByOrNull { (sessId, list) ->
        sessionTimes[sessId] ?: list.maxOfOrNull { it.loggedAt } ?: 0L
      }?.value.orEmpty()
    val preferred = bySession.filter { it.setType == SetType.WORKING }.ifEmpty { bySession }
    val lastW = preferred.maxOfOrNull { it.weightKg }
    val avgReps = preferred.takeIf { it.isNotEmpty() }?.map { it.reps.toDouble() }?.average()
    val avgRir = preferred.takeIf { it.isNotEmpty() }?.map { it.rir.toDouble() }?.average()
    val bestE1Rm = completed.maxOfOrNull { it.estimated1RmKg }
    return CoachStrengthTuple(lastW, avgReps, avgRir, bestE1Rm)
  }

  fun updatePeriodizationModel(model: PeriodizationModel) {
    viewModelScope.launch { repository.updateMesocycleStrategy(model = model) }
  }

  fun stepMesocycleWeek(delta: Int) {
    _inspectedWeekOffset.update { (it + delta).coerceIn(-260, 260) }
  }

  fun setInspectedWeekOffset(offset: Int) {
    _inspectedWeekOffset.value = offset.coerceIn(-260, 260)
  }

  fun jumpToCurrentWeek() {
    _inspectedWeekOffset.value = 0
  }

  fun jumpToDate(epochDay: Long) {
    val targetMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(epochDay)
    val currentMonday = dashboardState.value.currentWeekMondayEpochDay
    val offset = MesocycleCalendarEngine.weekOffsetBetween(currentMonday, targetMonday)
    _inspectedWeekOffset.value = offset.coerceIn(-260, 260)
  }

  fun setBlockStartWeeksAgo(weeksAgo: Int) {
    _inspectedWeekOffset.value = 0
    viewModelScope.launch { repository.setMesocycleStartWeeksAgo(weeksAgo) }
  }

  fun toggleManualDeload() {
    val meso = dashboardState.value.mesocycle ?: return
    viewModelScope.launch {
      repository.updateMesocycleStrategy(manualDeload = !meso.manualDeloadActive)
    }
  }

  fun startNewMesocycle(name: String, model: PeriodizationModel, totalWeeks: Int) {
    _inspectedWeekOffset.value = 0
    viewModelScope.launch { repository.startNewMesocycle(name, model, totalWeeks) }
  }

  fun submitReadiness(sleep: Int, soreness: Int, jointFatigue: Int) {
    val todayEpoch = dashboardState.value.todayEpochDay
    val summary = PeriodizationEngine.evaluateBiofeedback(sleep, soreness, jointFatigue)
    val syncedFeeling = AutoregulationEngine.feelingFromReadinessScore(summary.readinessScore)
    viewModelScope.launch {
      repository.saveReadinessCheckIn(sleep, soreness, jointFatigue, todayEpoch)
      repository.setLastFeelingScore(syncedFeeling.score)
    }
  }

  fun deleteSession(sessionId: Long) {
    viewModelScope.launch { repository.deleteSession(sessionId) }
  }

  fun setWeightUnit(unit: WeightUnit) {
    viewModelScope.launch { repository.setWeightUnit(unit) }
  }

  fun setBarWeight(weight: Double, unit: WeightUnit) {
    viewModelScope.launch { repository.setBarWeight(weight, unit) }
  }

  fun setPlatePairCount(plateWeight: Double, pairs: Int, unit: WeightUnit) {
    viewModelScope.launch { repository.setPlatePairCount(plateWeight, pairs, unit) }
  }

  fun resetPlateInventory(unit: WeightUnit) {
    viewModelScope.launch { repository.resetPlateInventory(unit) }
  }

  fun setRestPresets(compoundSec: Int, isolationSec: Int) {
    viewModelScope.launch { repository.setRestPresets(compoundSec, isolationSec) }
  }

  private fun resolvedRestSeconds(
    exercise: com.example.domain.model.ExerciseDefinition,
    prefs: EquipmentPreferences,
  ): Int =
    if (exercise.defaultRestSeconds >= 120) prefs.defaultCompoundRestSec
    else prefs.defaultIsolationRestSec

  fun setIntensityMode(mode: IntensityDisplayMode) {
    viewModelScope.launch { repository.setIntensityMode(mode) }
  }

  fun setThemeMode(mode: com.example.domain.model.AppThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setLiveNotificationsEnabled(enabled: Boolean) {
    if (enabled) {
      _liveNotificationDismissed.value = false
    }
    viewModelScope.launch { repository.setLiveNotificationsEnabled(enabled) }
  }

  fun setNotificationTheme(theme: NotificationThemeStyle) {
    viewModelScope.launch { repository.setNotificationTheme(theme) }
  }

  fun setNotificationWeightStep(step: Double, unit: WeightUnit) {
    viewModelScope.launch { repository.setNotificationWeightStep(step, unit) }
  }

  fun setNotificationShowNextSets(show: Boolean) {
    viewModelScope.launch { repository.setNotificationShowNextSets(show) }
  }

  fun setNotificationShowMuscleIcon(show: Boolean) {
    viewModelScope.launch { repository.setNotificationShowMuscleIcon(show) }
  }

  fun setNotificationUseCompactLiveChip(compact: Boolean) {
    viewModelScope.launch { repository.setNotificationUseCompactLiveChip(compact) }
  }

  fun toggleLiveNotificationForSession() {
    val snapshot = LiveWorkoutCoordinator.snapshot.value
    if (snapshot.shouldShowNotification &&
      WorkoutLiveNotificationHelper.hasPostNotificationsPermission(getApplication())
    ) {
      _liveNotificationDismissed.value = true
    } else {
      _liveNotificationDismissed.value = false
      viewModelScope.launch { repository.setLiveNotificationsEnabled(true) }
      syncLiveNotificationWithPermission()
    }
  }

  fun syncLiveNotificationWithPermission() {
    val snapshot =
      LiveNotificationSnapshotBuilder.build(
        workout = _activeWorkout.value,
        rest = _restTimer.value,
        prefs = dashboardState.value.prefs,
        dismissed = _liveNotificationDismissed.value,
        focusedExerciseId = _focusedExerciseId.value,
        focusedSetLocalId = _focusedSetLocalId.value,
      )
    LiveWorkoutCoordinator.publishSnapshot(snapshot)
    WorkoutLiveNotificationHelper.syncLiveNotification(getApplication(), snapshot)
  }

  private fun mutateBlockSets(
    exerciseId: String,
    transform: (List<ActiveSetDraft>) -> List<ActiveSetDraft>,
  ) {
    _activeWorkout.update { state ->
      if (state == null) return@update null
      val updatedBlocks =
        state.blocks.map { block ->
          if (block.exercise.id != exerciseId) block else block.copy(sets = transform(block.sets))
        }
      state.copy(blocks = updatedBlocks)
    }
  }

  private fun mutateSet(
    exerciseId: String,
    localId: String,
    transform: (ActiveSetDraft) -> ActiveSetDraft,
  ) {
    mutateBlockSets(exerciseId) { sets ->
      sets.map { if (it.localId == localId) transform(it) else it }
    }
  }

  private fun computeWarmupRecommendationForBlock(
    exercise: ExerciseDefinition,
    exerciseOrderIndex: Int,
    workingWeightKg: Double,
    prescription: PeriodizationPrescription,
    weekNumber: Int,
    totalWeeks: Int,
    lastBestWeightKg: Double?,
    readinessScore: Int?,
    jointFatigue: Int?,
    prefs: EquipmentPreferences,
  ): WarmupRecommendation {
    val unit = prefs.weightUnit
    val barDisplay =
      if (exercise.isBarbellExercise) {
        if (unit == WeightUnit.KG) prefs.barWeightKg else prefs.barWeightLb
      } else {
        0.0
      }
    val inventory = if (unit == WeightUnit.KG) prefs.kgPlateInventory else prefs.lbPlateInventory
    return PlateAndWarmupCalculator.recommendWarmups(
      exercise = exercise,
      exerciseOrderIndex = exerciseOrderIndex,
      workingWeightKg = workingWeightKg,
      barWeightDisplay = barDisplay,
      prescription = prescription,
      weekNumber = weekNumber,
      totalWeeks = totalWeeks,
      lastBestWeightKg = lastBestWeightKg,
      readinessScore = readinessScore,
      jointFatigue = jointFatigue,
      unit = unit,
      availablePairs = inventory,
    )
  }

  companion object {
    fun factory(application: Application): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val resolvedApp =
          this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] ?: application
        WorkoutViewModel(resolvedApp)
      }
    }

    /**
     * Propagates an edit from a non-warmup set to all subsequent uncompleted non-warmup sets,
     * including clearing a field to blank (`isWeightBlank` / `isRepsBlank`).
     * Warm-up sets are edited independently and never overwrite working sets.
     */
    internal fun cascadeFieldEdit(
      sets: List<ActiveSetDraft>,
      localId: String,
      transform: (ActiveSetDraft) -> ActiveSetDraft,
    ): List<ActiveSetDraft> {
      val editedIdx = sets.indexOfFirst { it.localId == localId }
      if (editedIdx == -1) return sets
      val original = sets[editedIdx]
      val updated = transform(original)
      val weightChanged =
        updated.weightKg != original.weightKg || updated.isWeightBlank != original.isWeightBlank
      val repsChanged =
        updated.reps != original.reps || updated.isRepsBlank != original.isRepsBlank
      val rirChanged = updated.rir != original.rir
      val shouldCascade =
        !original.completed &&
          original.setType != SetType.WARMUP &&
          (weightChanged || repsChanged || rirChanged)

      return sets.mapIndexed { idx, s ->
        when {
          idx == editedIdx -> updated
          shouldCascade && idx > editedIdx && !s.completed && s.setType != SetType.WARMUP -> {
            s.copy(
              weightKg = if (weightChanged) updated.weightKg else s.weightKg,
              isWeightBlank = if (weightChanged) updated.isWeightBlank else s.isWeightBlank,
              reps = if (repsChanged) updated.reps else s.reps,
              isRepsBlank = if (repsChanged) updated.isRepsBlank else s.isRepsBlank,
              rir = if (rirChanged) updated.rir else s.rir,
            )
          }
          else -> s
        }
      }
    }

    /**
     * Keeps all WARMUP sets grouped at the top (numbered 1..W) before working sets (numbered 1..N).
     */
    internal fun orderAndRenumberSets(sets: List<ActiveSetDraft>): List<ActiveSetDraft> {
      val warmups = sets.filter { it.setType == SetType.WARMUP }.mapIndexed { idx, s ->
        s.copy(setNumber = idx + 1)
      }
      val workings = sets.filter { it.setType != SetType.WARMUP }.mapIndexed { idx, s ->
        s.copy(setNumber = idx + 1)
      }
      return warmups + workings
    }

    /**
     * Returns ordered (displayWeight, reps) warm-up steps calculated from workingWeightKg
     * for both live recalculation and manual `+ Warm-up` clicks.
     * Every step is strictly lighter than workingDisplay whenever workingDisplay > 0.
     */
    internal fun buildWarmupRampDisplaySteps(
      exercise: ExerciseDefinition,
      workingWeightKg: Double,
      prefs: EquipmentPreferences,
      recommendedSteps: List<WarmupStep> = emptyList(),
    ): List<Pair<Double, Int>> {
      val unit = prefs.weightUnit
      val rawDisplay = PlateAndWarmupCalculator.kgToDisplay(workingWeightKg, unit)
      if (rawDisplay <= 0.01) {
        return listOf(0.0 to 8)
      }

      val barInc = if (unit == WeightUnit.KG) 2.5 else 5.0
      val barDisplay = if (unit == WeightUnit.KG) prefs.barWeightKg else prefs.barWeightLb
      val workingDisplay =
        PlateAndWarmupCalculator.roundToIncrement(
          rawDisplay,
          if (rawDisplay <= 12.0) 0.5 else if (exercise.isBarbellExercise) barInc else 1.25,
        )

      val result = mutableListOf<Pair<Double, Int>>()
      val seen = mutableSetOf<Double>()

      recommendedSteps
        .filter { it.targetWeight < workingDisplay - 0.01 }
        .forEach { step ->
          if (seen.add(step.targetWeight)) {
            result.add(step.targetWeight to step.reps)
          }
        }

      if (exercise.isBarbellExercise && workingDisplay > barDisplay + 0.01) {
        val delta = workingDisplay - barDisplay
        val candidates =
          listOf(
            barDisplay to 10,
            PlateAndWarmupCalculator.roundToIncrement(barDisplay + delta * 0.45, barInc) to 5,
            PlateAndWarmupCalculator.roundToIncrement(barDisplay + delta * 0.75, barInc) to 2,
          )
        candidates.forEach { (w, reps) ->
          val clamped = w.coerceAtLeast(barDisplay)
          if (clamped < workingDisplay - 0.01 && seen.add(clamped)) {
            result.add(clamped to reps)
          }
        }
        if (result.isEmpty()) {
          result.add(barDisplay to 8)
        }
      } else {
        val subInc = PlateAndWarmupCalculator.subWorkingIncrement(workingDisplay, unit)
        val candidates = listOf(0.50 to 8, 0.75 to 5, 0.88 to 3)
        candidates.forEach { (pct, reps) ->
          var w = PlateAndWarmupCalculator.roundToIncrement(workingDisplay * pct, subInc)
          if (w >= workingDisplay) {
            w = (workingDisplay - subInc).coerceAtLeast(0.0)
          }
          if (w < workingDisplay - 0.01 && seen.add(w)) {
            result.add(w to reps)
          }
        }
        if (result.isEmpty()) {
          val fallback = (workingDisplay - subInc).coerceAtLeast(0.0)
          result.add(fallback to 8)
        }
      }

      return result.sortedBy { it.first }
    }
  }

  private fun triggerTimerDoneHaptic() {
    val ctx = getApplication<Application>()
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator?.vibrate(
          VibrationEffect.createWaveform(longArrayOf(0, 140, 90, 180), -1)
        )
      } else {
        @Suppress("DEPRECATION")
        val vib = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vib?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 140, 90, 180), -1))
        }
      }
    }
  }
}
