package com.example.domain.engine

import com.example.data.local.LoggedSetEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.AutoDeloadAlert
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.ExerciseRepPlan
import com.example.domain.model.FeelingRating
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import kotlin.math.max
import kotlin.math.roundToInt

object AutoregulationEngine {

  /**
   * Computes a feeling-adjusted, double-progression rep chart and weight target for [exercise].
   * Combines the Mesocycle Week Prescription (PDF Week 1 Calibration, Weeks 2-5 Accumulation,
   * Week 6 Active Deload) with the user's daily "How are you feeling?" rating (1..5) and any
   * manual +/- rep adjustments made on the chart.
   */
  fun computeRepPlanForExercise(
    exercise: ExerciseDefinition,
    model: PeriodizationModel,
    weekNumber: Int,
    totalWeeks: Int,
    manualDeloadActive: Boolean,
    feeling: FeelingRating,
    lastWeightKg: Double?,
    lastAvgReps: Double?,
    lastAvgRir: Double?,
    lastBestE1RmKg: Double?,
    unit: WeightUnit,
    defaultBarKg: Double = 20.0,
    userRepDelta: Int = 0,
    targetSetsOverride: Int? = null,
    perSetRepsOverride: Map<Int, Int> = emptyMap(),
    userWeightDeltaKg: Double = 0.0,
    perSetWeightsKgOverride: Map<Int, Double> = emptyMap(),
    recentMuscleSets48h: Int = 0,
  ): ExerciseRepPlan {
    val basePresc =
      PeriodizationEngine.computePrescription(
        exercise = exercise,
        model = model,
        weekNumber = weekNumber,
        totalWeeks = totalWeeks,
        manualDeloadActive = manualDeloadActive,
        lastBestWeightKg = lastWeightKg,
        lastAvgReps = lastAvgReps,
        lastAvgRir = lastAvgRir,
        unit = unit,
      )

    val stepDisplay =
      if (exercise.isBarbellExercise) {
        if (unit == WeightUnit.KG) 2.5 else 5.0
      } else {
        if (unit == WeightUnit.KG) 1.25 else 2.5
      }
    val stepKg = PlateAndWarmupCalculator.displayToKg(stepDisplay, unit)

    val isDeload = basePresc.isDeload
    val hasLocalFatigue = !isDeload && recentMuscleSets48h >= 8
    val baseComputedSets =
      when {
        isDeload -> basePresc.targetSets
        feeling == FeelingRating.EXHAUSTED -> max(2, (basePresc.targetSets * 0.65).roundToInt())
        hasLocalFatigue -> max(2, basePresc.targetSets - 1)
        else -> basePresc.targetSets
      }
    val targetSets = (targetSetsOverride ?: baseComputedSets).coerceIn(1, 10)

    val baseTargetRir =
      when {
        isDeload -> 4
        feeling == FeelingRating.EXHAUSTED -> 3
        feeling == FeelingRating.SLUGGISH -> (basePresc.targetRir + 1).coerceAtMost(4)
        feeling == FeelingRating.UNSTOPPABLE -> (basePresc.targetRir - 1).coerceAtLeast(0)
        else -> basePresc.targetRir
      }
    val targetRir = if (hasLocalFatigue) (baseTargetRir + 1).coerceAtMost(4) else baseTargetRir

    val fallbackWeightKg =
      when {
        basePresc.suggestedWeightKg != null && basePresc.suggestedWeightKg > 0.0 ->
          basePresc.suggestedWeightKg
        lastWeightKg != null && lastWeightKg > 0.0 -> lastWeightKg
        exercise.isBarbellExercise -> defaultBarKg
        else -> 0.0
      }

    val prevReps = lastAvgReps?.roundToInt()
    val midRep = ((exercise.repMin + exercise.repMax) / 2.0).roundToInt()

    var adjustedWeightKg = fallbackWeightKg
    // Zourdos & Helms RIR-based RPE Autoregulation:
    // If saved session had >= 2 extra RIR above target while feeling Steady+, nudge load up.
    if (!isDeload && lastWeightKg != null && lastWeightKg > 0.0 && lastAvgRir != null) {
      if (lastAvgRir >= targetRir + 2.0 && feeling.score >= FeelingRating.STEADY.score &&
        adjustedWeightKg <= lastWeightKg + 0.01
      ) {
        adjustedWeightKg = lastWeightKg + stepKg
      } else if (lastAvgRir < targetRir - 1.0 && feeling.score <= FeelingRating.SLUGGISH.score &&
        adjustedWeightKg >= lastWeightKg - 0.01
      ) {
        adjustedWeightKg = max(0.0, lastWeightKg - stepKg)
      }
    }

    val baseAnchorRep =
      when {
        isDeload -> exercise.repMin
        feeling == FeelingRating.EXHAUSTED -> exercise.repMin
        feeling == FeelingRating.SLUGGISH ->
          if (prevReps != null) max(exercise.repMin, prevReps - 1).coerceAtMost(exercise.repMax)
          else exercise.repMin
        feeling == FeelingRating.STEADY ->
          if (prevReps != null) prevReps.coerceIn(exercise.repMin, exercise.repMax)
          else midRep
        feeling == FeelingRating.STRONG ->
          if (prevReps != null) (prevReps + 1).coerceIn(exercise.repMin, exercise.repMax)
          else ((midRep + exercise.repMax) / 2.0).roundToInt().coerceIn(exercise.repMin, exercise.repMax)
        feeling == FeelingRating.UNSTOPPABLE -> {
          if (prevReps != null && prevReps >= exercise.repMax && lastWeightKg != null && lastWeightKg > 0.0) {
            if (basePresc.suggestedWeightKg == null || basePresc.suggestedWeightKg <= lastWeightKg + 0.01) {
              adjustedWeightKg = lastWeightKg + stepKg
            }
            (exercise.repMin + 1).coerceAtMost(exercise.repMax)
          } else if (prevReps != null) {
            (prevReps + 2).coerceIn(exercise.repMin, exercise.repMax)
          } else {
            exercise.repMax
          }
        }
        else -> exercise.repMin
      }

    val finalExerciseWeightKg = max(0.0, adjustedWeightKg + userWeightDeltaKg)
    val setWeightsKg =
      (0 until targetSets).map { idx ->
        (perSetWeightsKgOverride[idx] ?: finalExerciseWeightKg).coerceAtLeast(0.0)
      }

    // Build realistic set-by-set rep chart (respecting individual per-set overrides first)
    val setReps =
      (0 until targetSets).map { idx ->
        val individual = perSetRepsOverride[idx]
        if (individual != null) {
          individual.coerceIn(1, 50)
        } else {
          val fatigueOffset =
            when {
              isDeload || feeling == FeelingRating.EXHAUSTED -> 0
              idx >= 2 && baseAnchorRep > exercise.repMin && exercise.repMax - exercise.repMin >= 2 -> -1
              else -> 0
            }
          (baseAnchorRep + fatigueOffset + userRepDelta).coerceIn(1, 50)
        }
      }

    val muscleNote =
      if (hasLocalFatigue) {
        "${exercise.muscleGroup.displayName} trained <48h ago ($recentMuscleSets48h hard sets) · +1 RIR fatigue guard"
      } else {
        null
      }

    val goalNote =
      when {
        isDeload -> "Active Deload: 50% volume @ 3–4 RIR to clear fatigue"
        feeling == FeelingRating.EXHAUSTED -> "Low Readiness Guard: Trimmed volume & stopped 3 RIR short"
        feeling == FeelingRating.SLUGGISH -> "Steady Recovery: Hold weight, keep 2–3 RIR in tank"
        feeling == FeelingRating.UNSTOPPABLE && finalExerciseWeightKg > (lastWeightKg ?: 0.0) + 0.05 && lastWeightKg != null ->
          "Peak Readiness Bump: +${PlateAndWarmupCalculator.formatNumber(stepDisplay)} ${unit.symbol} load jump"
        lastWeightKg != null && lastWeightKg > 0.0 && finalExerciseWeightKg > lastWeightKg + 0.05 ->
          "RIR Double Prog Jump: +${PlateAndWarmupCalculator.formatNumber(stepDisplay)} ${unit.symbol} from last saved session"
        exercise.progressionRule.isNotBlank() -> exercise.progressionRule
        else -> basePresc.loadGuidance
      }

    return ExerciseRepPlan(
      exercise = exercise,
      targetSets = targetSets,
      setReps = setReps,
      suggestedWeightKg = finalExerciseWeightKg,
      targetRir = targetRir,
      lastWeightKg = lastWeightKg,
      lastAvgReps = lastAvgReps,
      lastBestE1RmKg = lastBestE1RmKg,
      goalNote = goalNote,
      setWeightsKg = setWeightsKg,
      lastAvgRir = lastAvgRir,
      muscleGroupNote = muscleNote,
    )
  }

  /**
   * Maps Morning Check-In Readiness score (0-100%) to Laurent et al. PRS / Coach Feeling (1-5).
   */
  fun feelingFromReadinessScore(score: Int): FeelingRating =
    when {
      score < 45 -> FeelingRating.EXHAUSTED
      score < 60 -> FeelingRating.SLUGGISH
      score < 77 -> FeelingRating.STEADY
      score < 90 -> FeelingRating.STRONG
      else -> FeelingRating.UNSTOPPABLE
    }

  /**
   * Mann et al. (2010) APRE & Zourdos/Helms RIR intra-session autoregulation:
   * Computes adjusted (weightKg, reps) for upcoming uncompleted working sets in the same exercise
   * right after a set is completed.
   */
  fun computeApreNextSetAdjustment(
    exercise: ExerciseDefinition,
    completedWeightKg: Double,
    completedReps: Int,
    completedRir: Int,
    targetRir: Int,
    unit: WeightUnit,
  ): Pair<Double, Int?> {
    val stepDisplay =
      if (exercise.isBarbellExercise) {
        if (unit == WeightUnit.KG) 2.5 else 5.0
      } else {
        if (unit == WeightUnit.KG) 1.25 else 2.5
      }
    val stepKg = PlateAndWarmupCalculator.displayToKg(stepDisplay, unit)
    val surplusReps = completedReps - exercise.repMax
    val deficitReps = exercise.repMin - completedReps

    return when {
      // Crushed rep ceiling by +2 reps or had >=2 extra RIR in reserve -> bump upcoming set weight
      (surplusReps >= 2 || (completedReps >= exercise.repMax && completedRir >= targetRir + 2)) &&
        completedWeightKg > 0.0 ->
        (completedWeightKg + stepKg) to exercise.repMin.coerceAtLeast(1)
      // Undershot rep floor by >=2 reps or hit unexpected failure below repMin -> trim load cleanly
      (deficitReps >= 2 || (completedRir == 0 && completedReps < exercise.repMin)) &&
        completedWeightKg > stepKg ->
        max(0.0, completedWeightKg - stepKg) to exercise.repMin.coerceAtLeast(1)
      // Otherwise propagate the lifter's chosen working weight forward without changing target reps
      else -> completedWeightKg to null
    }
  }

  /**
   * PDF Reactive Auto-Deload Trigger Rule:
   * If logged reps or e1RM drop across 2 consecutive sessions on 2+ compound lifts,
   * prompt an immediate 5–7 day active volume deload.
   */
  fun detectAutoDeloadAlert(
    sessions: List<WorkoutSessionEntity>,
    allSets: List<LoggedSetEntity>,
  ): AutoDeloadAlert {
    if (sessions.size < 3 || allSets.isEmpty()) {
      return AutoDeloadAlert(
        triggered = false,
        affectedExercises = emptyList(),
        message = "",
      )
    }

    val sessionTimeMap = sessions.associate { it.id to it.endedAt }
    val workingSetsByExercise =
      allSets
        .filter { it.completed && it.setType != SetType.WARMUP && it.weightKg > 0.0 && it.reps > 0 }
        .groupBy { it.exerciseId }

    val decliningCompounds = mutableListOf<String>()

    for ((exerciseId, sets) in workingSetsByExercise) {
      val ex = AnatomyCatalogSeed.byId(exerciseId) ?: continue
      val isPrimaryCompound = ex.isBarbellExercise || ex.defaultRestSeconds >= 120
      if (!isPrimaryCompound) continue

      val bySessionDesc =
        sets
          .groupBy { it.sessionId }
          .entries
          .sortedByDescending { sessionTimeMap[it.key] ?: it.value.maxOf { s -> s.loggedAt } }

      if (bySessionDesc.size < 3) continue

      val latestBest = bySessionDesc[0].value.maxOf { it.estimated1RmKg }
      val prevBest = bySessionDesc[1].value.maxOf { it.estimated1RmKg }
      val olderBest = bySessionDesc[2].value.maxOf { it.estimated1RmKg }

      if (olderBest > 0.0 && prevBest < olderBest * 0.985 && latestBest < prevBest * 0.985) {
        decliningCompounds.add(ex.name)
      }
    }

    val triggered = decliningCompounds.size >= 2
    val message =
      if (triggered) {
        "Reactive Auto-Deload Triggered: Output dipped across 2 consecutive sessions on ${
          decliningCompounds.take(2).joinToString(" & ")
        }. Cut sets by 40–50% at 3–4 RIR for 5–7 days."
      } else {
        ""
      }

    return AutoDeloadAlert(
      triggered = triggered,
      affectedExercises = decliningCompounds,
      message = message,
    )
  }
}
