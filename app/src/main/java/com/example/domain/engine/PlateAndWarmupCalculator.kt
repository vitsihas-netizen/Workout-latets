package com.example.domain.engine

import com.example.domain.model.PlateCount
import com.example.domain.model.PlateLoadResult
import com.example.domain.model.WarmupStep
import com.example.domain.model.WeightUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object PlateAndWarmupCalculator {

  private const val KG_TO_LB = 2.20462262

  val defaultKgPlateInventory: Map<Double, Int> =
    linkedMapOf(
      25.0 to 4,
      20.0 to 4,
      15.0 to 2,
      10.0 to 4,
      5.0 to 4,
      2.5 to 2,
      1.25 to 2,
    )

  val defaultLbPlateInventory: Map<Double, Int> =
    linkedMapOf(
      45.0 to 4,
      35.0 to 2,
      25.0 to 2,
      10.0 to 4,
      5.0 to 4,
      2.5 to 2,
    )

  fun kgToDisplay(kg: Double, unit: WeightUnit): Double =
    when (unit) {
      WeightUnit.KG -> kg
      WeightUnit.LB -> kg * KG_TO_LB
    }

  fun displayToKg(displayWeight: Double, unit: WeightUnit): Double =
    when (unit) {
      WeightUnit.KG -> displayWeight
      WeightUnit.LB -> displayWeight / KG_TO_LB
    }

  fun roundToIncrement(value: Double, step: Double): Double {
    if (!value.isFinite()) return 0.0
    if (!step.isFinite() || step <= 0.0) return value
    return (value / step).roundToInt() * step
  }

  fun formatNumber(value: Double): String {
    if (!value.isFinite()) return "0"
    val rounded = (value * 100.0).roundToInt() / 100.0
    return if (abs(rounded - rounded.roundToInt()) < 0.01) {
      rounded.roundToInt().toString()
    } else if (abs(rounded * 10 - (rounded * 10).roundToInt()) < 0.05) {
      String.format(Locale.US, "%.1f", rounded)
    } else {
      String.format(Locale.US, "%.2f", rounded)
    }
  }

  fun formatWeightFromKg(weightKg: Double, unit: WeightUnit): String {
    if (!weightKg.isFinite()) return "0 ${unit.symbol}"
    val display =
      when (unit) {
        WeightUnit.KG -> weightKg
        WeightUnit.LB -> roundToIncrement(kgToDisplay(weightKg, WeightUnit.LB), 0.5)
      }
    return "${formatNumber(display)} ${unit.symbol}"
  }

  fun calculatePlates(
    targetTotalWeight: Double,
    barWeight: Double,
    unit: WeightUnit,
    availablePairs: Map<Double, Int> =
      if (unit == WeightUnit.KG) defaultKgPlateInventory else defaultLbPlateInventory,
  ): PlateLoadResult {
    val safeBar = if (barWeight.isFinite() && barWeight > 0.0) barWeight else 0.0
    val safeTarget =
      if (targetTotalWeight.isFinite() && targetTotalWeight > 0.0) targetTotalWeight else 0.0
    if (safeTarget <= safeBar) {
      return PlateLoadResult(
        targetTotalWeight = safeTarget,
        barWeight = safeBar,
        achievedTotalWeight = safeBar,
        perSidePlates = emptyList(),
        remainderPerSide = 0.0,
        unit = unit,
      )
    }

    var remainingPerSide = (safeTarget - safeBar) / 2.0
    val sortedPlates = availablePairs.keys.filter { it.isFinite() && it > 0.0 }.sortedDescending()
    val chosen = mutableListOf<PlateCount>()

    for (plate in sortedPlates) {
      val maxPairs = (availablePairs[plate] ?: 0).coerceAtLeast(0)
      if (maxPairs <= 0) continue
      var count = 0
      while (remainingPerSide + 0.001 >= plate && count < maxPairs) {
        remainingPerSide -= plate
        count++
      }
      if (count > 0) {
        chosen.add(PlateCount(weight = plate, count = count))
      }
    }

    val loadedPerSide = chosen.sumOf { it.weight * it.count }
    val achieved = safeBar + (loadedPerSide * 2.0)
    val remainder = if (remainingPerSide < 0.01) 0.0 else remainingPerSide

    return PlateLoadResult(
      targetTotalWeight = safeTarget,
      barWeight = safeBar,
      achievedTotalWeight = achieved,
      perSidePlates = chosen,
      remainderPerSide = remainder,
      unit = unit,
    )
  }

  fun generateWarmupRamp(
    workingWeight: Double,
    barWeight: Double,
    unit: WeightUnit,
    availablePairs: Map<Double, Int> =
      if (unit == WeightUnit.KG) defaultKgPlateInventory else defaultLbPlateInventory,
  ): List<WarmupStep> {
    if (!workingWeight.isFinite() || workingWeight <= 0.0) return emptyList()
    val safeBar = if (barWeight.isFinite() && barWeight > 0.0) barWeight else 0.0
    val increment = if (unit == WeightUnit.KG) 2.5 else 5.0
    if (workingWeight <= safeBar + increment) {
      val primerWeight =
        if (workingWeight > safeBar) safeBar else roundToIncrement(workingWeight * 0.5, 0.5).coerceAtLeast(0.0)
      return listOf(
        WarmupStep(
          label = "Primer",
          percentage = if (primerWeight >= workingWeight) 100 else ((primerWeight / workingWeight) * 100.0).roundToInt(),
          targetWeight = primerWeight,
          reps = 10,
          perSideSummary = if (primerWeight == safeBar && safeBar > 0.0) "Empty bar" else "Light opener",
        )
      )
    }

    val rawSteps =
      listOf(
        Triple("Bar Primer", 0, 10),
        Triple("Light Groove", 50, 6),
        Triple("CNS Potentiation", 70, 4),
        Triple("Heavy Opener", 85, 2),
      )

    val seenWeights = mutableSetOf<Double>()
    val result = mutableListOf<WarmupStep>()

    for ((label, pct, reps) in rawSteps) {
      val rawTarget =
        if (pct == 0) barWeight else roundToIncrement(workingWeight * (pct / 100.0), increment)
      val clampedTarget = rawTarget.coerceAtLeast(barWeight)
      if (clampedTarget >= workingWeight && pct > 0) continue
      if (seenWeights.add(clampedTarget)) {
        val plates = calculatePlates(clampedTarget, barWeight, unit, availablePairs)
        val summary =
          if (plates.perSidePlates.isEmpty()) {
            "Empty bar"
          } else {
            plates.perSidePlates.joinToString(" + ") {
              "${it.count}×${formatNumber(it.weight)}"
            } + " /side"
          }
        result.add(
          WarmupStep(
            label = label,
            percentage = if (pct == 0) ((barWeight / workingWeight) * 100).roundToInt() else pct,
            targetWeight = plates.achievedTotalWeight,
            reps = reps,
            perSideSummary = summary,
          )
        )
      }
    }
    return result
  }

  fun subWorkingIncrement(workingDisplay: Double, unit: WeightUnit): Double =
    if (unit == WeightUnit.KG) {
      when {
        workingDisplay <= 12.0 -> 0.5
        else -> 2.5
      }
    } else {
      when {
        workingDisplay <= 10.0 -> 1.0
        workingDisplay <= 25.0 -> 2.5
        else -> 5.0
      }
    }

  /**
   * Auto-calculates whether warm-ups are needed, how many warm-up sets to perform,
   * and the exact progressive warm-up steps based on exercise history, mesocycle week,
   * periodization progression, exercise order in session, and available gym plates.
   * All generated warm-up weights are guaranteed strictly less than workingDisplay.
   */
  fun recommendWarmups(
    exercise: com.example.domain.model.ExerciseDefinition,
    exerciseOrderIndex: Int,
    workingWeightKg: Double,
    barWeightDisplay: Double,
    prescription: com.example.domain.model.PeriodizationPrescription,
    weekNumber: Int,
    totalWeeks: Int,
    lastBestWeightKg: Double?,
    readinessScore: Int? = null,
    jointFatigue: Int? = null,
    unit: WeightUnit,
    availablePairs: Map<Double, Int> =
      if (unit == WeightUnit.KG) defaultKgPlateInventory else defaultLbPlateInventory,
  ): com.example.domain.model.WarmupRecommendation {
    val barInc = if (unit == WeightUnit.KG) 2.5 else 5.0
    val rawDisplay = kgToDisplay(workingWeightKg, unit)
    val workingDisplay =
      if (rawDisplay <= 0.01) 0.0
      else roundToIncrement(rawDisplay, if (rawDisplay <= 12.0) 0.5 else if (exercise.isBarbellExercise) barInc else 1.25)

    val contextParts = mutableListOf<String>()
    if (prescription.progressionSummary.isNotBlank()) {
      contextParts += prescription.progressionSummary
    } else {
      contextParts += "Wk $weekNumber/$totalWeeks"
    }
    if (lastBestWeightKg != null && lastBestWeightKg > 0.0) {
      contextParts += "Last ${formatWeightFromKg(lastBestWeightKg, unit)}"
    }
    if (workingDisplay > 0.0) {
      contextParts += "Target ${formatNumber(workingDisplay)} ${unit.symbol}"
    }
    val contextStr = contextParts.joinToString(" • ")

    val isBodyweight =
      exercise.equipment.contains("Bodyweight", ignoreCase = true) ||
        exercise.equipment.contains("Pull-up", ignoreCase = true) ||
        exercise.equipment.contains("Floor", ignoreCase = true) ||
        exercise.equipment.contains("Dip", ignoreCase = true) ||
        exercise.equipment.contains("Ab Wheel", ignoreCase = true)

    if (isBodyweight && workingWeightKg <= 0.01) {
      return com.example.domain.model.WarmupRecommendation(
        isNeeded = false,
        recommendedCount = 0,
        steps = emptyList(),
        reason = "Bodyweight movement — warm up joints with controlled tempo on Set 1.",
        progressionContext = contextStr,
      )
    }

    if (workingWeightKg <= 0.01) {
      return com.example.domain.model.WarmupRecommendation(
        isNeeded = false,
        recommendedCount = 0,
        steps = emptyList(),
        reason = "Enter Set 1 weight (${exercise.equipment}) to auto-calculate warm-up sets.",
        progressionContext = contextStr,
      )
    }

    val elevatedJointStress = (jointFatigue != null && jointFatigue >= 4) || (readinessScore != null && readinessScore < 50)

    if (exercise.isBarbellExercise && workingDisplay > barWeightDisplay + 0.01) {
      val ratio = workingDisplay / barWeightDisplay.coerceAtLeast(1.0)
      var count =
        when {
          workingDisplay - barWeightDisplay <= barInc * 2.5 -> 1
          ratio < 2.2 -> 2
          ratio < 3.5 -> 3
          else -> 4
        }

      if (exerciseOrderIndex == 1 || prescription.isDeload) {
        count = (count - 1).coerceAtLeast(if (ratio >= 2.5) 2 else 1)
      } else if (exerciseOrderIndex >= 2) {
        count = if (ratio >= 2.5 && !prescription.isDeload) 2 else 1
      }
      if (elevatedJointStress && count < 4) {
        count = (count + 1).coerceAtMost(4)
      }

      val deltaAboveBar = (workingDisplay - barWeightDisplay).coerceAtLeast(0.0)
      val stepSpecs: List<Triple<String, Double, Int>> =
        when (count) {
          1 -> listOf(Triple("Bar Primer", barWeightDisplay, 8))
          2 ->
            listOf(
              Triple("Bar Primer", barWeightDisplay, 8),
              Triple("Groove Ramp", barWeightDisplay + deltaAboveBar * 0.50, 4),
            )
          3 ->
            listOf(
              Triple("Bar Primer", barWeightDisplay, 10),
              Triple("Light Groove", barWeightDisplay + deltaAboveBar * 0.42, 5),
              Triple("Heavy Opener", barWeightDisplay + deltaAboveBar * 0.72, 2),
            )
          else ->
            listOf(
              Triple("Bar Primer", barWeightDisplay, 10),
              Triple("Light Groove", barWeightDisplay + deltaAboveBar * 0.35, 6),
              Triple("CNS Potentiation", barWeightDisplay + deltaAboveBar * 0.60, 4),
              Triple("Heavy Opener", barWeightDisplay + deltaAboveBar * 0.80, 2),
            )
        }

      val seen = mutableSetOf<Double>()
      val steps = mutableListOf<WarmupStep>()
      for ((idx, spec) in stepSpecs.withIndex()) {
        val (label, rawTarget, reps) = spec
        val rounded =
          if (idx == 0) barWeightDisplay
          else roundToIncrement(rawTarget, barInc).coerceAtLeast(barWeightDisplay)
        if (rounded >= workingDisplay) continue
        val plates = calculatePlates(rounded, barWeightDisplay, unit, availablePairs)
        val achieved = plates.achievedTotalWeight
        if (achieved >= workingDisplay) continue
        if (seen.add(achieved)) {
          val summary =
            if (plates.perSidePlates.isEmpty()) "Empty bar"
            else plates.perSidePlates.joinToString(" + ") { "${it.count}×${formatNumber(it.weight)}" } + " /side"
          val pct = ((achieved / workingDisplay) * 100.0).roundToInt().coerceIn(1, 99)
          steps.add(
            WarmupStep(
              label = label,
              percentage = pct,
              targetWeight = achieved,
              reps = reps,
              perSideSummary = summary,
            )
          )
        }
      }

      if (steps.isNotEmpty()) {
        val reason =
          buildString {
            append("${steps.size} warm-up${if (steps.size > 1) "s" else ""} calculated")
            if (exerciseOrderIndex == 0) append(" • Primary opener")
            else append(" • Adapted for exercise #${exerciseOrderIndex + 1}")
            if (elevatedJointStress) append(" • Extra joint prep")
          }

        return com.example.domain.model.WarmupRecommendation(
          isNeeded = true,
          recommendedCount = steps.size,
          steps = steps,
          reason = reason,
          progressionContext = contextStr,
        )
      }
    }

    // Sub-barbell weights (e.g. 6 kg or 20 kg on Shoulder Press) OR Dumbbells / Cables / Machines:
    // Always generate progressive warm-ups STRICTLY less than workingDisplay.
    val subInc = subWorkingIncrement(workingDisplay, unit)
    val count =
      when {
        workingDisplay >= 28.0 && exerciseOrderIndex == 0 -> 2
        workingDisplay >= 20.0 && exerciseOrderIndex == 0 -> 2
        elevatedJointStress && workingDisplay >= 12.0 -> 2
        else -> 1
      }

    val templates =
      if (count == 1) {
        listOf(Triple("Light Primer", 50, 8))
      } else {
        listOf(Triple("Light Groove", 50, 8), Triple("Potentiation", 75, 5))
      }

    val seen = mutableSetOf<Double>()
    val steps = mutableListOf<WarmupStep>()
    for ((label, pct, reps) in templates) {
      var target = roundToIncrement(workingDisplay * (pct / 100.0), subInc)
      if (target >= workingDisplay) {
        target = (workingDisplay - subInc).coerceAtLeast(0.0)
      }
      if (target <= 0.0 && workingDisplay > 0.5) {
        target = (workingDisplay * 0.5).let { roundToIncrement(it, 0.5) }.coerceAtMost(workingDisplay - 0.5).coerceAtLeast(0.0)
      }
      if (target < workingDisplay && seen.add(target)) {
        steps.add(
          WarmupStep(
            label = label,
            percentage = pct,
            targetWeight = target,
            reps = reps,
            perSideSummary = exercise.equipment,
          )
        )
      }
    }

    if (steps.isEmpty()) {
      return com.example.domain.model.WarmupRecommendation(
        isNeeded = false,
        recommendedCount = 0,
        steps = emptyList(),
        reason = "Working weight is minimal — use Set 1 with controlled tempo.",
        progressionContext = contextStr,
      )
    }

    val reason =
      buildString {
        append("${steps.size} warm-up${if (steps.size > 1) "s" else ""} calculated (< ${formatNumber(workingDisplay)} ${unit.symbol})")
        if (exerciseOrderIndex > 0) append(" • Exercise #${exerciseOrderIndex + 1}")
        if (elevatedJointStress) append(" • Extra joint prep")
      }

    return com.example.domain.model.WarmupRecommendation(
      isNeeded = true,
      recommendedCount = steps.size,
      steps = steps,
      reason = reason,
      progressionContext = contextStr,
    )
  }

  /** Epley formula for estimated 1RM. Guards non-finite loads and extreme rep counts. */
  fun estimate1RM(weight: Double, reps: Int): Double {
    if (!weight.isFinite() || weight <= 0.0 || reps <= 0) return 0.0
    val clampedReps = reps.coerceIn(1, 100)
    if (clampedReps == 1) return weight
    return weight * (1.0 + clampedReps / 30.0)
  }

  /** Percentage table from 95% down to 60% of 1RM. */
  fun percentageMatrix(e1rm: Double, unit: WeightUnit): List<Pair<Int, Double>> {
    if (!e1rm.isFinite() || e1rm <= 0.0) {
      return listOf(95, 90, 85, 80, 75, 70, 65, 60).map { it to 0.0 }
    }
    val inc = if (unit == WeightUnit.KG) 1.25 else 2.5
    return listOf(95, 90, 85, 80, 75, 70, 65, 60).map { pct ->
      pct to roundToIncrement(e1rm * (pct / 100.0), inc)
    }
  }
}
