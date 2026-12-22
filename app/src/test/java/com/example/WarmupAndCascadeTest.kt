package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.data.local.EquipmentPreferences
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.ui.screens.ActiveLoggerScreen
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.viewmodel.ActiveExerciseBlock
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.WorkoutViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WarmupAndCascadeTest {

  @get:Rule val composeTestRule = createComposeRule()

  private fun workingDraft(
    id: String,
    setNumber: Int,
    weightKg: Double = 20.0,
    reps: Int = 6,
    rir: Int = 3,
    completed: Boolean = false,
    setType: SetType = SetType.WORKING,
  ) =
    ActiveSetDraft(
      localId = id,
      exerciseId = "sh_shoulder_press",
      setNumber = setNumber,
      setType = setType,
      weightKg = weightKg,
      reps = reps,
      rir = rir,
      tempo = "2-0-1-0",
      completed = completed,
    )

  @Test
  fun `cascadeFieldEdit updates all subsequent sets from set 1 and later from set 2`() {
    val initial =
      listOf(
        workingDraft("w1", 1, weightKg = 10.0, reps = 8, rir = 4, setType = SetType.WARMUP),
        workingDraft("s1", 1, weightKg = 20.0, reps = 6, rir = 3),
        workingDraft("s2", 2, weightKg = 20.0, reps = 6, rir = 3),
        workingDraft("s3", 3, weightKg = 20.0, reps = 6, rir = 3),
        workingDraft("s4", 4, weightKg = 20.0, reps = 6, rir = 3),
        workingDraft("s5", 5, weightKg = 20.0, reps = 6, rir = 3),
      )

    // 1. Change set 1 weight to 25 kg -> sets 2..5 become 25 kg, warmup stays 10 kg
    val afterSet1Weight =
      WorkoutViewModel.cascadeFieldEdit(initial, "s1") { it.copy(weightKg = 25.0) }
    assertEquals(10.0, afterSet1Weight[0].weightKg, 0.01)
    assertTrue(afterSet1Weight.drop(1).all { it.weightKg == 25.0 })

    // 2. Change set 1 reps to 5 -> sets 2..5 become 5 reps
    val afterSet1Reps =
      WorkoutViewModel.cascadeFieldEdit(afterSet1Weight, "s1") { it.copy(reps = 5) }
    assertEquals(8, afterSet1Reps[0].reps)
    assertTrue(afterSet1Reps.drop(1).all { it.reps == 5 })

    // 3. Complete set 1, then change set 2 weight to 30 kg -> set 1 stays 25 kg, sets 3..5 become 30 kg
    val set1Done = afterSet1Reps.map { if (it.localId == "s1") it.copy(completed = true) else it }
    val afterSet2Weight =
      WorkoutViewModel.cascadeFieldEdit(set1Done, "s2") { it.copy(weightKg = 30.0) }
    assertEquals(25.0, afterSet2Weight[1].weightKg, 0.01)
    assertEquals(30.0, afterSet2Weight[2].weightKg, 0.01)
    assertEquals(30.0, afterSet2Weight[3].weightKg, 0.01)
    assertEquals(30.0, afterSet2Weight[4].weightKg, 0.01)
    assertEquals(30.0, afterSet2Weight[5].weightKg, 0.01)
  }

  @Test
  fun `orderAndRenumberSets keeps warmups at top before working set 1`() {
    val mixed =
      listOf(
        workingDraft("s1", 1, weightKg = 40.0),
        workingDraft("s2", 2, weightKg = 40.0),
        workingDraft("w1", 3, weightKg = 20.0, setType = SetType.WARMUP),
        workingDraft("s3", 4, weightKg = 40.0),
      )
    val ordered = WorkoutViewModel.orderAndRenumberSets(mixed)
    assertEquals(SetType.WARMUP, ordered[0].setType)
    assertEquals(1, ordered[0].setNumber)
    assertEquals(SetType.WORKING, ordered[1].setType)
    assertEquals(1, ordered[1].setNumber)
    assertEquals(2, ordered[2].setNumber)
    assertEquals(3, ordered[3].setNumber)
  }

  @Test
  fun `recommendWarmups evaluates history, week progression, and always stays strictly below working weight`() {
    val shoulderPress = AnatomyCatalogSeed.byId("sh_shoulder_press")!!
    val uprightRows = AnatomyCatalogSeed.byId("sh_upright_rows")!!
    val lateralRaises = AnatomyCatalogSeed.byId("sh_lateral_raises")!!

    val emptyBarPresc =
      PeriodizationEngine.computePrescription(
        exercise = shoulderPress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 1,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = null,
        lastAvgReps = null,
        lastAvgRir = null,
        unit = WeightUnit.KG,
      )

    // 20 kg on Shoulder Press MUST NOT generate 20 kg warm-up; it calculates sub-20 kg steps (10 kg, 15 kg)
    val twentyKgBarRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = shoulderPress,
        exerciseOrderIndex = 0,
        workingWeightKg = 20.0,
        barWeightDisplay = 20.0,
        prescription = emptyBarPresc,
        weekNumber = 1,
        totalWeeks = 6,
        lastBestWeightKg = null,
        unit = WeightUnit.KG,
      )
    assertTrue(twentyKgBarRec.isNeeded)
    assertTrue(twentyKgBarRec.steps.isNotEmpty())
    assertTrue(twentyKgBarRec.steps.all { it.targetWeight < 20.0 })
    assertEquals(listOf(10.0, 15.0), twentyKgBarRec.steps.map { it.targetWeight })

    // 6 kg on Shoulder Press MUST calculate strictly < 6 kg (3 kg), NEVER 20 kg!
    val sixKgRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = shoulderPress,
        exerciseOrderIndex = 0,
        workingWeightKg = 6.0,
        barWeightDisplay = 20.0,
        prescription = emptyBarPresc,
        weekNumber = 1,
        totalWeeks = 6,
        lastBestWeightKg = null,
        unit = WeightUnit.KG,
      )
    assertTrue(sixKgRec.isNeeded)
    assertEquals(listOf(3.0), sixKgRec.steps.map { it.targetWeight })
    val sixKgManualRamp =
      WorkoutViewModel.buildWarmupRampDisplaySteps(
        exercise = shoulderPress,
        workingWeightKg = 6.0,
        prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
        recommendedSteps = sixKgRec.steps,
      )
    assertTrue(sixKgManualRamp.all { it.first < 6.0 })
    assertEquals(listOf(3.0, 4.5, 5.5), sixKgManualRamp.map { it.first })

    val linearProgPresc =
      PeriodizationEngine.computePrescription(
        exercise = shoulderPress,
        model = PeriodizationModel.LINEAR_PROGRESSION,
        weekNumber = 3,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 57.5,
        lastAvgReps = 8.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    assertEquals(60.0, linearProgPresc.suggestedWeightKg ?: 0.0, 0.01)

    // 60 kg opener on Shoulder Press produces 3 progressive steps < 60 kg
    val heavyOpenerRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = shoulderPress,
        exerciseOrderIndex = 0,
        workingWeightKg = linearProgPresc.suggestedWeightKg!!,
        barWeightDisplay = 20.0,
        prescription = linearProgPresc,
        weekNumber = 3,
        totalWeeks = 6,
        lastBestWeightKg = 57.5,
        unit = WeightUnit.KG,
      )
    assertTrue(heavyOpenerRec.isNeeded)
    assertEquals(3, heavyOpenerRec.recommendedCount)
    assertTrue(heavyOpenerRec.steps.all { it.targetWeight < 60.0 })

    // 60 kg on later exercise (Upright Rows, orderIndex = 2) still produces 2 distinct progressive steps
    val upright60Rec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = uprightRows,
        exerciseOrderIndex = 2,
        workingWeightKg = 60.0,
        barWeightDisplay = 20.0,
        prescription = emptyBarPresc,
        weekNumber = 1,
        totalWeeks = 6,
        lastBestWeightKg = null,
        unit = WeightUnit.KG,
      )
    assertTrue(upright60Rec.isNeeded)
    assertEquals(2, upright60Rec.recommendedCount)
    assertEquals(listOf(20.0, 40.0), upright60Rec.steps.map { it.targetWeight })

    // 12.5 kg lateral raises still gets a light primer (< 12.5 kg)
    val lateralRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = lateralRaises,
        exerciseOrderIndex = 3,
        workingWeightKg = 12.5,
        barWeightDisplay = 0.0,
        prescription = linearProgPresc,
        weekNumber = 3,
        totalWeeks = 6,
        lastBestWeightKg = 12.5,
        unit = WeightUnit.KG,
      )
    assertTrue(lateralRec.isNeeded)
    assertTrue(lateralRec.steps.all { it.targetWeight < 12.5 })

    // Unloaded dumbbell (0 kg) should prompt for Set 1 weight instead of calling it bodyweight
    val unloadedDumbbellRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = lateralRaises,
        exerciseOrderIndex = 0,
        workingWeightKg = 0.0,
        barWeightDisplay = 0.0,
        prescription = emptyBarPresc,
        weekNumber = 1,
        totalWeeks = 6,
        lastBestWeightKg = null,
        unit = WeightUnit.KG,
      )
    assertFalse(unloadedDumbbellRec.isNeeded)
    assertTrue(unloadedDumbbellRec.reason.contains("Enter Set 1 weight"))

    // 30 kg barbell working weight on 20 kg bar produces 2 distinct steps (20 kg & 25 kg)
    val thirtyKgRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = shoulderPress,
        exerciseOrderIndex = 0,
        workingWeightKg = 30.0,
        barWeightDisplay = 20.0,
        prescription = emptyBarPresc,
        weekNumber = 1,
        totalWeeks = 6,
        lastBestWeightKg = 30.0,
        unit = WeightUnit.KG,
      )
    assertTrue(thirtyKgRec.isNeeded)
    assertEquals(listOf(20.0, 25.0), thirtyKgRec.steps.map { it.targetWeight })

    // 25 kg barbell working weight on 20 kg bar produces 1 step (20 kg)
    val twentyFiveKgRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = shoulderPress,
        exerciseOrderIndex = 0,
        workingWeightKg = 25.0,
        barWeightDisplay = 20.0,
        prescription = emptyBarPresc,
        weekNumber = 1,
        totalWeeks = 6,
        lastBestWeightKg = 25.0,
        unit = WeightUnit.KG,
      )
    assertTrue(twentyFiveKgRec.isNeeded)
    assertEquals(listOf(20.0), twentyFiveKgRec.steps.map { it.targetWeight })

    // Manual + Warm-up ramp builder for 30 kg gives distinct progressive steps
    val manualRamp30 =
      WorkoutViewModel.buildWarmupRampDisplaySteps(
        exercise = shoulderPress,
        workingWeightKg = 30.0,
        prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
        recommendedSteps = thirtyKgRec.steps,
      )
    assertEquals(listOf(20.0, 25.0, 27.5), manualRamp30.map { it.first })
  }

  @Test
  fun `active logger places warmup above set 1, keeps suggestion after partial add, and cascades blank clearing`() {
    val shoulderPress = AnatomyCatalogSeed.byId("sh_shoulder_press")!!
    val prescription =
      PeriodizationEngine.computePrescription(
        exercise = shoulderPress,
        model = PeriodizationModel.LINEAR_PROGRESSION,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 57.5,
        lastAvgReps = 8.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    val initialRec =
      PlateAndWarmupCalculator.recommendWarmups(
        exercise = shoulderPress,
        exerciseOrderIndex = 0,
        workingWeightKg = 60.0,
        barWeightDisplay = 20.0,
        prescription = prescription,
        weekNumber = 2,
        totalWeeks = 6,
        lastBestWeightKg = 57.5,
        unit = WeightUnit.KG,
      )

    var workoutState by
      mutableStateOf(
        ActiveWorkoutState(
          muscleGroup = MuscleGroup.SHOULDERS,
          startedAt = 1000L,
          elapsedSeconds = 0L,
          blocks =
            listOf(
              ActiveExerciseBlock(
                exercise = shoulderPress,
                prescription = prescription,
                lastSessionGhost = "Last: 57.5 kg × 8 @ 2 RIR",
                sets =
                  (1..4).map { idx ->
                    workingDraft("s$idx", idx, weightKg = 60.0, reps = 6, rir = 1)
                  },
                exerciseOrderIndex = 0,
                lastBestWeightKg = 57.5,
                warmupRecommendation = initialRec,
                warmupsDismissed = false,
              )
            ),
        )
      )

    composeTestRule.setContent {
      AnatomyFlowTheme {
        ActiveLoggerScreen(
          workout = workoutState,
          prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
          onNavigateBack = {},
          onOpenExerciseDetail = {},
          onOpenPlateCalculator = { _, _, _, _ -> },
          onUpdateWeightDisplay = { exId, localId, newWeight ->
            val isBlank = newWeight == null
            val kg = newWeight ?: 0.0
            workoutState =
              workoutState.copy(
                blocks =
                  workoutState.blocks.map { block ->
                    if (block.exercise.id != exId) block
                    else {
                      val nextSets =
                        WorkoutViewModel.cascadeFieldEdit(block.sets, localId) {
                          it.copy(weightKg = kg, isWeightBlank = isBlank)
                        }
                      val firstWorking = nextSets.firstOrNull { it.setType != SetType.WARMUP }
                      val firstKg = if (firstWorking == null || firstWorking.isWeightBlank) 0.0 else firstWorking.weightKg
                      val nextRec =
                        PlateAndWarmupCalculator.recommendWarmups(
                          exercise = block.exercise,
                          exerciseOrderIndex = 0,
                          workingWeightKg = firstKg,
                          barWeightDisplay = 20.0,
                          prescription = block.prescription,
                          weekNumber = 2,
                          totalWeeks = 6,
                          lastBestWeightKg = 57.5,
                          unit = WeightUnit.KG,
                        )
                      block.copy(sets = nextSets, warmupRecommendation = nextRec)
                    }
                  }
              )
          },
          onUpdateReps = { exId, localId, newReps ->
            val isBlank = newReps == null
            val safeReps = newReps ?: 0
            workoutState =
              workoutState.copy(
                blocks =
                  workoutState.blocks.map { block ->
                    if (block.exercise.id != exId) block
                    else
                      block.copy(
                        sets =
                          WorkoutViewModel.cascadeFieldEdit(block.sets, localId) {
                            it.copy(reps = safeReps, isRepsBlank = isBlank)
                          }
                      )
                  }
              )
          },
          onUpdateRir = { _, _, _ -> },
          onUpdateTempo = { _, _, _ -> },
          onCycleSetType = { _, _ -> },
          onToggleSetComplete = { _, _ -> },
          onAddSet = { exId, setType ->
            workoutState =
              workoutState.copy(
                blocks =
                  workoutState.blocks.map { block ->
                    if (block.exercise.id != exId) block
                    else if (setType == SetType.WARMUP) {
                      val existingWarmups = block.sets.filter { it.setType == SetType.WARMUP }
                      val nonWarmups = block.sets.filter { it.setType != SetType.WARMUP }
                      val firstWorking = nonWarmups.firstOrNull()
                      val firstKg = if (firstWorking == null || firstWorking.isWeightBlank) 0.0 else firstWorking.weightKg
                      val ramp =
                        WorkoutViewModel.buildWarmupRampDisplaySteps(
                          exercise = block.exercise,
                          workingWeightKg = firstKg,
                          prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
                          recommendedSteps = block.warmupRecommendation?.steps.orEmpty(),
                        )
                      val nextStep = ramp.getOrElse(existingWarmups.size) { ramp.last() }
                      val newWarmup =
                        workingDraft(
                          "w_new_${existingWarmups.size}",
                          existingWarmups.size + 1,
                          weightKg = nextStep.first,
                          reps = nextStep.second,
                          setType = SetType.WARMUP,
                        )
                      block.copy(
                        sets = WorkoutViewModel.orderAndRenumberSets((existingWarmups + newWarmup).sortedBy { it.weightKg } + nonWarmups)
                      )
                    } else block
                  }
              )
          },
          onRemoveSet = { _, _ -> },
          onApplyWarmupSuggestion = { exId ->
            workoutState =
              workoutState.copy(
                blocks =
                  workoutState.blocks.map { block ->
                    if (block.exercise.id != exId) block
                    else {
                      val steps = block.warmupRecommendation?.steps.orEmpty()
                      val warmups =
                        steps.mapIndexed { idx, step ->
                          workingDraft("w_$idx", idx + 1, weightKg = step.targetWeight, reps = step.reps, setType = SetType.WARMUP)
                        }
                      val nonWarmups = block.sets.filter { it.setType != SetType.WARMUP }
                      block.copy(sets = WorkoutViewModel.orderAndRenumberSets(warmups + nonWarmups))
                    }
                  }
              )
          },
          onDismissWarmupSuggestion = { exId ->
            workoutState =
              workoutState.copy(
                blocks =
                  workoutState.blocks.map { block ->
                    if (block.exercise.id != exId) block else block.copy(warmupsDismissed = true)
                  }
              )
          },
          onUpdateNotes = {},
          onFinishWorkout = {},
          onDiscardWorkout = {},
          onOpenGlossary = {},
        )
      }
    }

    composeTestRule.waitForIdle()

    // 1. Clicking + Warm-up at the bottom adds W1 at top AND keeps the suggestion banner visible (1/3 added)
    composeTestRule.onNodeWithTag("add_warmup_sh_shoulder_press").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("warmup_suggestion_sh_shoulder_press").assertExists()
    composeTestRule.onNodeWithTag("apply_warmup_sh_shoulder_press").assertExists()

    // 2. Clicking the suggestion banner completes the full plan at the top (above Set 1)
    composeTestRule.onNodeWithTag("apply_warmup_sh_shoulder_press").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("warmup_active_sh_shoulder_press").assertExists()

    val warmupTop =
      composeTestRule.onNodeWithTag("weight_input_sh_shoulder_press_w1").fetchSemanticsNode().boundsInRoot.top
    val set1Top =
      composeTestRule.onNodeWithTag("weight_input_sh_shoulder_press_1").fetchSemanticsNode().boundsInRoot.top
    assertTrue("Expected W1 ($warmupTop) to be above Set 1 ($set1Top)", warmupTop < set1Top)

    // 3. Typing 25 into Set 1 cascades 25 to Sets 2, 3, 4
    composeTestRule.onNodeWithTag("weight_input_sh_shoulder_press_1").performScrollTo().performTextReplacement("25")
    composeTestRule.waitForIdle()
    assertEquals(25.0, workoutState.blocks.first().sets.first { it.localId == "s2" }.weightKg, 0.01)
    assertEquals(25.0, workoutState.blocks.first().sets.first { it.localId == "s3" }.weightKg, 0.01)
    assertEquals(25.0, workoutState.blocks.first().sets.first { it.localId == "s4" }.weightKg, 0.01)

    // 4. Clearing Set 1 weight completely ("") cascades blank to Sets 2, 3, 4 as well
    composeTestRule.onNodeWithTag("weight_input_sh_shoulder_press_1").performScrollTo().performTextReplacement("")
    composeTestRule.waitForIdle()
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s1" }.isWeightBlank)
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s2" }.isWeightBlank)
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s3" }.isWeightBlank)
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s4" }.isWeightBlank)

    // 5. Clearing Set 1 reps completely ("") cascades blank reps to Sets 2, 3, 4 as well
    composeTestRule.onNodeWithTag("reps_input_sh_shoulder_press_1").performScrollTo().performTextReplacement("")
    composeTestRule.waitForIdle()
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s1" }.isRepsBlank)
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s2" }.isRepsBlank)
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s3" }.isRepsBlank)
    assertTrue(workoutState.blocks.first().sets.first { it.localId == "s4" }.isRepsBlank)
  }
}
