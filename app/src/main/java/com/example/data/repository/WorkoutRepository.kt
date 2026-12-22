package com.example.data.repository

import com.example.data.local.EquipmentPreferences
import com.example.data.local.EquipmentPreferencesStore
import com.example.data.local.LoggedSetEntity
import com.example.data.local.MesocycleEntity
import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutDao
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
  private val dao: WorkoutDao,
  private val prefsStore: EquipmentPreferencesStore,
) {

  val activeMesocycleFlow: Flow<MesocycleEntity?> = dao.observeActiveMesocycle()
  val allSessionsFlow: Flow<List<WorkoutSessionEntity>> = dao.observeAllSessions()
  val allLoggedSetsFlow: Flow<List<LoggedSetEntity>> = dao.observeAllLoggedSets()
  val latestReadinessFlow: Flow<ReadinessCheckInEntity?> = dao.observeLatestReadiness()
  val recentReadinessFlow: Flow<List<ReadinessCheckInEntity>> = dao.observeRecentReadiness()
  val equipmentPreferencesFlow: Flow<EquipmentPreferences> = prefsStore.preferencesFlow

  fun observeExerciseHistory(exerciseId: String): Flow<List<LoggedSetEntity>> =
    dao.observeSetsForExercise(exerciseId)

  suspend fun ensureStarterMesocycle(): Long {
    val currentMonday = MesocycleCalendarEngine.mondayOfCurrentWeek()
    val existing = dao.getActiveMesocycleOnce()
    if (existing == null) {
      return dao.insertMesocycle(
        MesocycleEntity(
          name = "Anatomy Hypertrophy Block",
          model = PeriodizationModel.ACCUMULATING_WAVE,
          totalWeeks = 6,
          currentWeek = 1,
          manualDeloadActive = false,
          startMondayEpochDay = currentMonday,
        )
      )
    } else if (existing.startMondayEpochDay <= 0L) {
      val derivedStart = currentMonday - (existing.currentWeek - 1).coerceAtLeast(0).toLong() * 7L
      dao.updateMesocycle(existing.copy(startMondayEpochDay = derivedStart))
    }
    return existing.id
  }

  suspend fun ensureAndGetActiveMesocycleId(): Long =
    dao.getActiveMesocycleOnce()?.id ?: ensureStarterMesocycle()

  suspend fun updateMesocycleStrategy(
    model: PeriodizationModel? = null,
    currentWeek: Int? = null,
    totalWeeks: Int? = null,
    manualDeload: Boolean? = null,
  ) {
    val existing = dao.getActiveMesocycleOnce() ?: return
    val nextTotal = (totalWeeks ?: existing.totalWeeks).coerceIn(4, 8)
    val nextWeek = (currentWeek ?: existing.currentWeek).coerceIn(1, nextTotal)
    dao.updateMesocycle(
      existing.copy(
        model = model ?: existing.model,
        totalWeeks = nextTotal,
        currentWeek = nextWeek,
        manualDeloadActive = manualDeload ?: existing.manualDeloadActive,
      )
    )
  }

  suspend fun setMesocycleStartWeeksAgo(weeksAgo: Int) {
    val existing = dao.getActiveMesocycleOnce() ?: return
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val currentMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val clampedAgo = weeksAgo.coerceIn(0, existing.totalWeeks - 1)
    val nextStartMonday = currentMonday - clampedAgo.toLong() * 7L
    val computedWeek =
      MesocycleCalendarEngine.computeWeekForDate(today, nextStartMonday, existing.totalWeeks)
    dao.updateMesocycle(
      existing.copy(
        startMondayEpochDay = nextStartMonday,
        currentWeek = computedWeek,
      )
    )
  }

  suspend fun startNewMesocycle(
    name: String,
    model: PeriodizationModel,
    totalWeeks: Int,
  ) {
    val currentMonday = MesocycleCalendarEngine.mondayOfCurrentWeek()
    val sanitizedName = name.trim().take(48).ifBlank { "Hypertrophy Mesocycle" }
    dao.insertMesocycle(
      MesocycleEntity(
        name = sanitizedName,
        model = model,
        totalWeeks = totalWeeks.coerceIn(4, 8),
        currentWeek = 1,
        manualDeloadActive = false,
        startMondayEpochDay = currentMonday,
      )
    )
  }

  suspend fun saveReadinessCheckIn(
    sleep: Int,
    soreness: Int,
    jointFatigue: Int,
    checkInEpochDay: Long = MesocycleCalendarEngine.epochDayFromMillis(),
  ) {
    val summary = PeriodizationEngine.evaluateBiofeedback(sleep, soreness, jointFatigue)
    val evaluatedEpochDay = checkInEpochDay - 1L
    val meso = dao.getActiveMesocycleOnce()
    val startMonday =
      if (meso != null && meso.startMondayEpochDay > 0L) meso.startMondayEpochDay
      else MesocycleCalendarEngine.mondayOfWeekEpochDay(checkInEpochDay)
    val mesoWeek =
      MesocycleCalendarEngine.computeWeekForDate(
        dateEpochDay = evaluatedEpochDay,
        startMondayEpochDay = startMonday,
        totalWeeks = meso?.totalWeeks ?: 6,
      )

    val existingForDay = dao.getReadinessForDayOnce(checkInEpochDay)
    if (existingForDay != null) {
      dao.updateReadinessCheckIn(
        existingForDay.copy(
          sleepQuality = summary.sleepQuality,
          muscleSoreness = summary.muscleSoreness,
          jointFatigue = summary.jointFatigue,
          readinessScore = summary.readinessScore,
          recommendDeload = summary.recommendDeload,
          evaluatedEpochDay = evaluatedEpochDay,
          mesocycleWeek = mesoWeek,
          recordedAt = System.currentTimeMillis(),
        )
      )
    } else {
      dao.insertReadinessCheckIn(
        ReadinessCheckInEntity(
          sleepQuality = summary.sleepQuality,
          muscleSoreness = summary.muscleSoreness,
          jointFatigue = summary.jointFatigue,
          readinessScore = summary.readinessScore,
          recommendDeload = summary.recommendDeload,
          checkInEpochDay = checkInEpochDay,
          evaluatedEpochDay = evaluatedEpochDay,
          mesocycleWeek = mesoWeek,
        )
      )
    }
  }

  suspend fun getLastWorkingSummary(exerciseId: String): Triple<Double?, Double?, Double?> {
    val recent =
      dao.getRecentSetsForExerciseOnce(exerciseId)
        .filter { it.completed && it.setType != SetType.WARMUP }
    if (recent.isEmpty()) return Triple(null, null, null)

    val latestSessionId = recent.first().sessionId
    val sessionSets = recent.filter { it.sessionId == latestSessionId }
    // Prefer standard WORKING sets over fatigue-biased DROP sets when computing baseline targets.
    val preferredSets =
      sessionSets.filter { it.setType == SetType.WORKING }.ifEmpty { sessionSets }

    val bestWeight = preferredSets.maxOfOrNull { it.weightKg }
    val avgReps = preferredSets.map { it.reps.toDouble() }.average()
    val avgRir = preferredSets.map { it.rir.toDouble() }.average()
    return Triple(bestWeight, avgReps, avgRir)
  }

  suspend fun getExerciseStrengthContext(exerciseId: String): ExerciseStrengthContext {
    val (lastW, lastReps, lastRir) = getLastWorkingSummary(exerciseId)
    val bestE1Rm = dao.getBestE1RmForExercise(exerciseId)
    return ExerciseStrengthContext(
      lastWeightKg = lastW,
      lastAvgReps = lastReps,
      lastAvgRir = lastRir,
      bestE1RmKg = bestE1Rm,
    )
  }

  suspend fun saveCompletedWorkout(
    muscleGroup: MuscleGroup,
    startedAt: Long,
    mesocycleId: Long?,
    weekNumber: Int,
    isDeloadSession: Boolean,
    notes: String,
    drafts: List<ActiveSetDraft>,
  ): Pair<Long, Int> {
    val resolvedMesocycleId = mesocycleId?.takeIf { it > 0L } ?: ensureAndGetActiveMesocycleId()
    val completedSets = drafts.filter { it.completed }
    val bestE1RmCache = mutableMapOf<String, Double>()
    var prCount = 0

    val entities =
      completedSets.mapIndexed { idx, draft ->
        val safeWeightKg = if (draft.weightKg.isFinite() && draft.weightKg >= 0.0) draft.weightKg else 0.0
        val safeReps = draft.reps.coerceIn(0, 200)
        val safeRir = draft.rir.coerceIn(0, 5)
        val e1rm =
          if (draft.setType == SetType.WARMUP) 0.0
          else PlateAndWarmupCalculator.estimate1RM(safeWeightKg, safeReps)
        val prevBest =
          bestE1RmCache.getOrPut(draft.exerciseId) {
            dao.getBestE1RmForExercise(draft.exerciseId) ?: 0.0
          }
        val isPr = e1rm > 0.0 && e1rm > prevBest
        if (isPr) {
          bestE1RmCache[draft.exerciseId] = e1rm
          prCount++
        }
        LoggedSetEntity(
          sessionId = 0,
          exerciseId = draft.exerciseId,
          setOrder = idx + 1,
          setType = draft.setType,
          weightKg = safeWeightKg,
          reps = safeReps,
          rir = safeRir,
          tempo = draft.tempo.trim().take(24).ifBlank { "2-0-1-0" },
          completed = true,
          estimated1RmKg = e1rm,
          isPr = isPr,
        )
      }

    val totalTonnage =
      entities
        .filter { it.setType != SetType.WARMUP }
        .sumOf { it.weightKg * it.reps }

    val sessionId =
      dao.saveSessionWithSets(
        session =
          WorkoutSessionEntity(
            muscleGroup = muscleGroup,
            startedAt = startedAt,
            endedAt = System.currentTimeMillis(),
            mesocycleId = resolvedMesocycleId,
            weekNumber = weekNumber.coerceAtLeast(1),
            isDeloadSession = isDeloadSession,
            totalTonnageKg = totalTonnage,
            notes = notes.trim().take(1000),
          ),
        sets = entities,
      )
    return sessionId to prCount
  }

  suspend fun deleteSession(sessionId: Long) {
    dao.deleteSessionAndSets(sessionId)
  }

  suspend fun setWeightUnit(unit: WeightUnit) = prefsStore.setWeightUnit(unit)

  suspend fun setBarWeight(weight: Double, unit: WeightUnit) = prefsStore.setBarWeight(weight, unit)

  suspend fun setPlatePairCount(plateWeight: Double, pairs: Int, unit: WeightUnit) =
    prefsStore.setPlatePairCount(plateWeight, pairs, unit)

  suspend fun resetPlateInventory(unit: WeightUnit) = prefsStore.resetPlateInventory(unit)

  suspend fun setIntensityMode(mode: IntensityDisplayMode) = prefsStore.setIntensityMode(mode)

  suspend fun setThemeMode(mode: com.example.domain.model.AppThemeMode) = prefsStore.setThemeMode(mode)

  suspend fun setRestPresets(compoundSec: Int, isolationSec: Int) =
    prefsStore.setRestPresets(compoundSec, isolationSec)

  suspend fun setLiveNotificationsEnabled(enabled: Boolean) =
    prefsStore.setLiveNotificationsEnabled(enabled)

  suspend fun setNotificationTheme(theme: NotificationThemeStyle) =
    prefsStore.setNotificationTheme(theme)

  suspend fun setNotificationWeightStep(step: Double, unit: WeightUnit) =
    prefsStore.setNotificationWeightStep(step, unit)

  suspend fun setNotificationShowNextSets(show: Boolean) =
    prefsStore.setNotificationShowNextSets(show)

  suspend fun setNotificationShowMuscleIcon(show: Boolean) =
    prefsStore.setNotificationShowMuscleIcon(show)

  suspend fun setNotificationUseCompactLiveChip(compact: Boolean) =
    prefsStore.setNotificationUseCompactLiveChip(compact)

  suspend fun setCyclePreset(preset: com.example.domain.model.TrainingCyclePreset) =
    prefsStore.setCyclePreset(preset)

  suspend fun setDaySlot(dayOfWeek: Int, slot: com.example.domain.model.WorkoutDaySlot) =
    prefsStore.setDaySlot(dayOfWeek, slot)

  suspend fun toggleDaySlotInMix(dayOfWeek: Int, slot: com.example.domain.model.WorkoutDaySlot) =
    prefsStore.toggleDaySlotInMix(dayOfWeek, slot)

  suspend fun setSlotExercises(slot: com.example.domain.model.WorkoutDaySlot, exerciseIds: List<String>) =
    prefsStore.setSlotExercises(slot, exerciseIds)

  suspend fun resetSlotExercises(slot: com.example.domain.model.WorkoutDaySlot) =
    prefsStore.resetSlotExercises(slot)

  suspend fun setDayExercises(dayOfWeek: Int, exerciseIds: List<String>) =
    prefsStore.setDayExercises(dayOfWeek, exerciseIds)

  suspend fun resetDayExercises(dayOfWeek: Int) =
    prefsStore.resetDayExercises(dayOfWeek)

  suspend fun setLastFeelingScore(score: Int) = prefsStore.setLastFeelingScore(score)

  suspend fun addCustomExercise(exercise: com.example.domain.model.ExerciseDefinition) =
    prefsStore.addCustomExercise(exercise)

  suspend fun deleteCustomExercise(exerciseId: String) =
    prefsStore.deleteCustomExercise(exerciseId)
}

data class ExerciseStrengthContext(
  val lastWeightKg: Double?,
  val lastAvgReps: Double?,
  val lastAvgRir: Double?,
  val bestE1RmKg: Double?,
)
