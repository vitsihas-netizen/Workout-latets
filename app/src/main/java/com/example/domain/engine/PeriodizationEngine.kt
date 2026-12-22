package com.example.domain.engine

import com.example.domain.model.BiofeedbackSummary
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.PeriodizationPrescription
import com.example.domain.model.WeightUnit
import kotlin.math.max
import kotlin.math.roundToInt

object PeriodizationEngine {

  fun computePrescription(
    exercise: ExerciseDefinition,
    model: PeriodizationModel,
    weekNumber: Int,
    totalWeeks: Int,
    manualDeloadActive: Boolean,
    lastBestWeightKg: Double?,
    lastAvgReps: Double?,
    lastAvgRir: Double?,
    unit: WeightUnit,
  ): PeriodizationPrescription {
    val isAutoWaveDeload =
      model == PeriodizationModel.ACCUMULATING_WAVE && weekNumber >= totalWeeks && totalWeeks >= 4
    val isDeload = manualDeloadActive || isAutoWaveDeload

    val stepDisplay =
      if (exercise.isBarbellExercise) {
        if (unit == WeightUnit.KG) 2.5 else 5.0
      } else {
        if (unit == WeightUnit.KG) 1.25 else 2.5
      }
    val stepKg = PlateAndWarmupCalculator.displayToKg(stepDisplay, unit)

    if (isDeload) {
      val deloadSets = max(2, (exercise.baseSets * 0.5).roundToInt())
      val deloadKg =
        if (lastBestWeightKg != null && lastBestWeightKg > 0.0) {
          val deloadDisplay =
            PlateAndWarmupCalculator.roundToIncrement(
              PlateAndWarmupCalculator.kgToDisplay(lastBestWeightKg * 0.85, unit),
              stepDisplay,
            )
          PlateAndWarmupCalculator.displayToKg(deloadDisplay, unit)
        } else {
          null
        }
      val loadHint =
        if (deloadKg != null) {
          "Deload: ~${PlateAndWarmupCalculator.formatWeightFromKg(deloadKg, unit)} (85% load, 50% sets)"
        } else {
          "Deload: cut sets by 50%, stop 3–4 reps before failure"
        }
      return PeriodizationPrescription(
        targetSets = deloadSets,
        targetRir = 4,
        targetRpe = 6.0,
        rirLabel = "3–4 RIR",
        isDeload = true,
        loadGuidance = loadHint,
        suggestedWeightKg = deloadKg,
        suggestedReps = exercise.repMin,
        progressionSummary = "Wk $weekNumber Deload (85% load)",
      )
    }

    return when (model) {
      PeriodizationModel.ACCUMULATING_WAVE -> {
        val effectiveWeeks = max(3, totalWeeks - 1)
        val clampedWeek = weekNumber.coerceIn(1, effectiveWeeks)
        val progressRatio =
          if (effectiveWeeks == 1) 1f else (clampedWeek - 1).toFloat() / (effectiveWeeks - 1)
        val targetRir =
          when {
            clampedWeek == 1 -> 3
            progressRatio < 0.45f -> 2
            progressRatio < 0.85f -> 1
            else -> 0
          }
        val targetRpe = 10.0 - targetRir
        val setDelta =
          when {
            clampedWeek == 1 -> -1
            clampedWeek >= effectiveWeeks -> 1
            else -> 0
          }
        val targetSets = max(2, exercise.baseSets + setDelta)
        val rirText = if (targetRir == 0) "0 RIR • Fail" else "$targetRir RIR"
        val (suggestedKg, suggestedReps, progSummary) =
          if (lastBestWeightKg != null && lastBestWeightKg > 0.0) {
            if (clampedWeek == 1) {
              Triple(lastBestWeightKg, exercise.repMin, "Wk 1/$totalWeeks MEV Intro")
            } else if ((lastAvgReps ?: 0.0) >= exercise.repMax) {
              val nextKg = lastBestWeightKg + stepKg
              Triple(
                nextKg,
                exercise.repMin,
                "Wk $weekNumber/$totalWeeks Wave (+${PlateAndWarmupCalculator.formatNumber(stepDisplay)} ${unit.symbol})",
              )
            } else {
              val nextReps =
                ((lastAvgReps?.roundToInt() ?: exercise.repMin) + 1)
                  .coerceIn(exercise.repMin, exercise.repMax)
              Triple(lastBestWeightKg, nextReps, "Wk $weekNumber/$totalWeeks Wave (+1 rep target)")
            }
          } else {
            Triple(null, exercise.repMin, "Wk $weekNumber/$totalWeeks Wave (baseline)")
          }
        val guidance =
          when (clampedWeek) {
            1 -> "Week 1 MEV Intro: Dial in cues, leave 3 reps in reserve"
            effectiveWeeks -> "Peak MRV Overreach: Push final sets to $rirText"
            else -> "MAV Ramp (Wk $clampedWeek): Add +1 rep or micro-load at $rirText"
          }
        PeriodizationPrescription(
          targetSets = targetSets,
          targetRir = targetRir,
          targetRpe = targetRpe,
          rirLabel = rirText,
          isDeload = false,
          loadGuidance = guidance,
          suggestedWeightKg = suggestedKg,
          suggestedReps = suggestedReps,
          progressionSummary = progSummary,
        )
      }

      PeriodizationModel.DOUBLE_PROGRESSION -> {
        val targetRir = 2
        val (suggestedKg, suggestedReps, progSummary) =
          if (lastBestWeightKg != null && lastBestWeightKg > 0.0 && lastAvgReps != null) {
            if (lastAvgReps >= exercise.repMax && (lastAvgRir ?: 2.0) <= targetRir) {
              val nextKg = lastBestWeightKg + stepKg
              Triple(
                nextKg,
                exercise.repMin,
                "Wk $weekNumber Double Prog (+${PlateAndWarmupCalculator.formatNumber(stepDisplay)} ${unit.symbol})",
              )
            } else {
              val nextReps = (lastAvgReps.roundToInt() + 1).coerceIn(exercise.repMin, exercise.repMax)
              Triple(lastBestWeightKg, nextReps, "Wk $weekNumber Double Prog (+1 rep)")
            }
          } else {
            Triple(lastBestWeightKg, exercise.repMin, "Wk $weekNumber Double Prog")
          }
        val guidance =
          if (lastBestWeightKg != null && lastBestWeightKg > 0.0 && lastAvgReps != null) {
            if (lastAvgReps >= exercise.repMax && (lastAvgRir ?: 2.0) <= targetRir) {
              val nextKg = lastBestWeightKg + stepKg
              "Ready to bump! Target ${PlateAndWarmupCalculator.formatWeightFromKg(nextKg, unit)} × ${exercise.repMin}"
            } else {
              "Hold ${PlateAndWarmupCalculator.formatWeightFromKg(lastBestWeightKg, unit)} — aim for +1 rep (cap ${exercise.repMax})"
            }
          } else {
            "Work ${exercise.repMin}–${exercise.repMax} reps @ 2 RIR; add load at top of range"
          }
        PeriodizationPrescription(
          targetSets = exercise.baseSets,
          targetRir = targetRir,
          targetRpe = 8.0,
          rirLabel = "1–2 RIR",
          isDeload = false,
          loadGuidance = guidance,
          suggestedWeightKg = suggestedKg,
          suggestedReps = suggestedReps,
          progressionSummary = progSummary,
        )
      }

      PeriodizationModel.LINEAR_PROGRESSION -> {
        val targetRir = 1
        val (suggestedKg, progSummary) =
          if (lastBestWeightKg != null && lastBestWeightKg > 0.0) {
            val nextKg = lastBestWeightKg + stepKg
            nextKg to
              "Wk $weekNumber Linear (+${PlateAndWarmupCalculator.formatNumber(stepDisplay)} ${unit.symbol})"
          } else {
            null to "Wk $weekNumber Linear (baseline)"
          }
        val guidance =
          if (lastBestWeightKg != null && lastBestWeightKg > 0.0) {
            val nextKg = lastBestWeightKg + stepKg
            "Linear target: ${PlateAndWarmupCalculator.formatWeightFromKg(nextKg, unit)} (+${PlateAndWarmupCalculator.formatWeightFromKg(stepKg, unit)})"
          } else {
            "Establish working baseline @ 1–2 RIR, then add +${PlateAndWarmupCalculator.formatWeightFromKg(stepKg, unit)} weekly"
          }
        PeriodizationPrescription(
          targetSets = exercise.baseSets,
          targetRir = targetRir,
          targetRpe = 9.0,
          rirLabel = "1 RIR",
          isDeload = false,
          loadGuidance = guidance,
          suggestedWeightKg = suggestedKg,
          suggestedReps = exercise.repMin,
          progressionSummary = progSummary,
        )
      }
    }
  }

  fun evaluateBiofeedback(
    sleepQuality: Int,
    muscleSoreness: Int,
    jointFatigue: Int,
  ): BiofeedbackSummary {
    val clampedSleep = sleepQuality.coerceIn(1, 5)
    val clampedSoreness = muscleSoreness.coerceIn(1, 5)
    val clampedJoint = jointFatigue.coerceIn(1, 5)
    val sleepScore = clampedSleep * 8 // max 40
    val sorenessPenalty = (clampedSoreness - 1) * 7 // max 28
    val jointPenalty = (clampedJoint - 1) * 8 // max 32
    val readiness = (60 + sleepScore - sorenessPenalty - jointPenalty).coerceIn(10, 100)
    val recommendDeload = readiness < 48 || clampedJoint >= 4

    val advice =
      when {
        recommendDeload ->
          "Systemic or joint fatigue is elevated (Readiness $readiness%). Consider activating a Deload Week (50% volume, 3–4 RIR) to trigger supercompensation."
        readiness >= 80 ->
          "Recovery is primed ($readiness%). Green light to push top working sets and progressive overload."
        else ->
          "Moderate fatigue ($readiness%). Stay strict with your target RIR and don't overshoot into unplanned failure."
      }

    return BiofeedbackSummary(
      sleepQuality = clampedSleep,
      muscleSoreness = clampedSoreness,
      jointFatigue = clampedJoint,
      readinessScore = readiness,
      recommendDeload = recommendDeload,
      advice = advice,
    )
  }
}
