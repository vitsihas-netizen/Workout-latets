package com.example

import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun anatomyCatalog_contains140ExercisesWith70MainAnd70Variations() {
    AnatomyCatalogSeed.setCustomExercises(emptyList())
    assertEquals(140, AnatomyCatalogSeed.builtInExercises.size)
    assertEquals(140, AnatomyCatalogSeed.exercises.size)
    assertEquals(70, AnatomyCatalogSeed.mainExercises().size)
    assertEquals(70, AnatomyCatalogSeed.variations().size)
    assertEquals(40, AnatomyCatalogSeed.baseMainExercises.size)
    MuscleGroup.entries.forEach { group ->
      assertTrue(
        "Expected >= 10 exercises in ${group.displayName}",
        AnatomyCatalogSeed.byGroup(group).size >= 10,
      )
    }
  }

  @Test
  fun plateCalculator_matchesStandardKgBarbellLoad() {
    val result =
      PlateAndWarmupCalculator.calculatePlates(
        targetTotalWeight = 100.0,
        barWeight = 20.0,
        unit = WeightUnit.KG,
      )
    assertEquals(100.0, result.achievedTotalWeight, 0.01)
    assertEquals(0.0, result.remainderPerSide, 0.01)
    assertEquals(listOf(25.0, 15.0), result.perSidePlates.map { it.weight })
    assertEquals(listOf(1, 1), result.perSidePlates.map { it.count })
  }

  @Test
  fun warmupRamp_generatesProgressiveSubmaximalSteps() {
    val ramp =
      PlateAndWarmupCalculator.generateWarmupRamp(
        workingWeight = 120.0,
        barWeight = 20.0,
        unit = WeightUnit.KG,
      )
    assertTrue(ramp.size >= 3)
    assertEquals(20.0, ramp.first().targetWeight, 0.01)
    assertTrue(ramp.all { it.targetWeight < 120.0 })
  }

  @Test
  fun periodizationEngine_waveAutoDeloadCutsVolumeAtWeek6() {
    val squats = AnatomyCatalogSeed.byId("lg_squats")!!
    val week1 =
      PeriodizationEngine.computePrescription(
        exercise = squats,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 1,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 100.0,
        lastAvgReps = 10.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    val week6 =
      PeriodizationEngine.computePrescription(
        exercise = squats,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 6,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 100.0,
        lastAvgReps = 10.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    assertFalse(week1.isDeload)
    assertEquals(3, week1.targetRir)
    assertTrue(week6.isDeload)
    assertTrue(week6.targetSets < squats.baseSets)
    assertEquals(4, week6.targetRir)
  }

  @Test
  fun biofeedbackReadiness_recommendsDeloadOnHighJointFatigue() {
    val fatigued = PeriodizationEngine.evaluateBiofeedback(sleepQuality = 2, muscleSoreness = 4, jointFatigue = 5)
    assertTrue(fatigued.recommendDeload)
    val fresh = PeriodizationEngine.evaluateBiofeedback(sleepQuality = 5, muscleSoreness = 1, jointFatigue = 1)
    assertFalse(fresh.recommendDeload)
  }
}
