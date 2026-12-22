package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.data.local.LoggedSetEntity
import com.example.data.local.MesocycleEntity
import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.AutoregulationEngine
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.FeelingRating
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.PeriodizationPrescription
import com.example.domain.model.SetType
import com.example.domain.model.TrainingCyclePreset
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutDaySlot
import com.example.ui.screens.CoachScreen
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.viewmodel.ActiveExerciseBlock
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.CoachWalkthroughState
import com.example.ui.viewmodel.MainDashboardState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoachAndCycleTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Before
  fun resetCatalogBefore() {
    AnatomyCatalogSeed.setCustomExercises(emptyList())
  }

  @After
  fun resetCatalogAfter() {
    AnatomyCatalogSeed.setCustomExercises(emptyList())
  }

  private fun dpToPx(dp: Dp): Float = dp.value * composeTestRule.density.density

  @Test
  fun catalogIntegrity_70Main_70Variations_uniqueIds_andValidParents() {
    val all = AnatomyCatalogSeed.exercises
    val mainIds = AnatomyCatalogSeed.mainExercises().map { it.id }.toSet()

    assertEquals(140, all.size)
    assertEquals(140, all.map { it.id }.toSet().size)
    assertEquals(70, mainIds.size)
    assertEquals(70, AnatomyCatalogSeed.variations().size)

    AnatomyCatalogSeed.variations().forEach { variation ->
      assertNotNull(
        "Variation ${variation.id} must link to a valid parent exercise",
        variation.parentExerciseId,
      )
      assertTrue(
        "Parent '${variation.parentExerciseId}' for '${variation.id}' must exist in mainExercises",
        variation.parentExerciseId in mainIds,
      )
      assertFalse(variation.formCues.isEmpty())
      assertFalse(variation.primaryMuscles.isEmpty())
    }
  }

  @Test
  fun cycleSchedule_pdfPplDefault_mapsMonThroughSunCorrectly() {
    val prefs = EquipmentPreferences(cyclePreset = TrainingCyclePreset.PPL_2X_PDF)
    assertEquals(WorkoutDaySlot.PUSH_A, prefs.slotForDayOfWeek(1))
    assertEquals(WorkoutDaySlot.PULL_A, prefs.slotForDayOfWeek(2))
    assertEquals(WorkoutDaySlot.LEGS_A, prefs.slotForDayOfWeek(3))
    assertEquals(WorkoutDaySlot.PUSH_B, prefs.slotForDayOfWeek(4))
    assertEquals(WorkoutDaySlot.PULL_B, prefs.slotForDayOfWeek(5))
    assertEquals(WorkoutDaySlot.LEGS_B, prefs.slotForDayOfWeek(6))
    assertEquals(WorkoutDaySlot.REST, prefs.slotForDayOfWeek(7))
  }

  @Test
  fun cycleSchedule_broSplitDefault_hasTwoLegsArmsAndSixPietroAbs() {
    val prefs = EquipmentPreferences()
    assertEquals(TrainingCyclePreset.BRO_SPLIT_6DAY, prefs.cyclePreset)
    assertEquals(WorkoutDaySlot.CHEST_DAY, prefs.slotForDayOfWeek(1))
    assertEquals(WorkoutDaySlot.BACK_DAY, prefs.slotForDayOfWeek(2))
    assertEquals(WorkoutDaySlot.LEGS_A, prefs.slotForDayOfWeek(3))
    assertEquals(WorkoutDaySlot.SHOULDERS_DAY, prefs.slotForDayOfWeek(4))
    assertEquals(WorkoutDaySlot.ARMS_DAY, prefs.slotForDayOfWeek(5))
    assertEquals(WorkoutDaySlot.LEGS_B, prefs.slotForDayOfWeek(6))
    assertEquals(WorkoutDaySlot.ABS_DAY, prefs.slotForDayOfWeek(7))

    val legsCount =
      (1..7).count { dow ->
        val slot = prefs.slotForDayOfWeek(dow)
        slot == WorkoutDaySlot.LEGS_A || slot == WorkoutDaySlot.LEGS_B
      }
    assertEquals(2, legsCount)

    assertEquals(
      listOf(
        "ab_situps",
        "ab_lying_leg_raises",
        "ab_crunches",
        "ab_cable_twists",
        "ab_hanging_leg_raises",
        "ab_cable_crunches",
      ),
      WorkoutDaySlot.ABS_DAY.defaultExerciseIds,
    )
  }

  @Test
  fun cycleSchedule_pplAbs4Part_mapsFourWayRotationCorrectly() {
    val prefs = EquipmentPreferences(cyclePreset = TrainingCyclePreset.PPL_ABS_4DAY)
    assertEquals(WorkoutDaySlot.PUSH_A, prefs.slotForDayOfWeek(1))
    assertEquals(WorkoutDaySlot.PULL_A, prefs.slotForDayOfWeek(2))
    assertEquals(WorkoutDaySlot.LEGS_A, prefs.slotForDayOfWeek(3))
    assertEquals(WorkoutDaySlot.ABS_DAY, prefs.slotForDayOfWeek(4))
    assertEquals(WorkoutDaySlot.PUSH_B, prefs.slotForDayOfWeek(5))
    assertEquals(WorkoutDaySlot.PULL_B, prefs.slotForDayOfWeek(6))
    assertEquals(WorkoutDaySlot.REST, prefs.slotForDayOfWeek(7))
  }

  @Test
  fun autoregulationEngine_scalesWithFeeling_andAppliesUserRepDelta() {
    val inclinePress = AnatomyCatalogSeed.byId("ch_incline_db_press")!!

    val exhausted =
      AutoregulationEngine.computeRepPlanForExercise(
        exercise = inclinePress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        feeling = FeelingRating.EXHAUSTED,
        lastWeightKg = 30.0,
        lastAvgReps = 9.0,
        lastAvgRir = 2.0,
        lastBestE1RmKg = 39.0,
        unit = WeightUnit.KG,
      )

    val unstoppable =
      AutoregulationEngine.computeRepPlanForExercise(
        exercise = inclinePress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        feeling = FeelingRating.UNSTOPPABLE,
        lastWeightKg = 30.0,
        lastAvgReps = 9.0,
        lastAvgRir = 2.0,
        lastBestE1RmKg = 39.0,
        unit = WeightUnit.KG,
      )

    val bumped =
      AutoregulationEngine.computeRepPlanForExercise(
        exercise = inclinePress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        feeling = FeelingRating.STEADY,
        lastWeightKg = 30.0,
        lastAvgReps = 9.0,
        lastAvgRir = 2.0,
        lastBestE1RmKg = 39.0,
        unit = WeightUnit.KG,
        userRepDelta = 2,
      )

    assertTrue(exhausted.targetSets < unstoppable.targetSets)
    assertTrue(exhausted.targetRir > unstoppable.targetRir)
    assertTrue(unstoppable.setReps.first() > exhausted.setReps.first())
    assertEquals(11, bumped.setReps.first())
  }

  @Test
  fun autoDeloadAlert_triggersOnlyWhenTwoCompoundsDipAcrossTwoSessions() {
    val squatId = "lg_squats"
    val pressId = "ch_incline_db_press"
    val sessions =
      listOf(
        WorkoutSessionEntity(id = 1, muscleGroup = MuscleGroup.LEGS, startedAt = 100L, endedAt = 1000L, mesocycleId = 1, weekNumber = 1, isDeloadSession = false, totalTonnageKg = 1000.0, notes = ""),
        WorkoutSessionEntity(id = 2, muscleGroup = MuscleGroup.LEGS, startedAt = 200L, endedAt = 2000L, mesocycleId = 1, weekNumber = 2, isDeloadSession = false, totalTonnageKg = 900.0, notes = ""),
        WorkoutSessionEntity(id = 3, muscleGroup = MuscleGroup.LEGS, startedAt = 300L, endedAt = 3000L, mesocycleId = 1, weekNumber = 3, isDeloadSession = false, totalTonnageKg = 800.0, notes = ""),
      )
    val decliningSets =
      listOf(
        LoggedSetEntity(id = 1, sessionId = 1, exerciseId = squatId, setOrder = 1, setType = SetType.WORKING, weightKg = 120.0, reps = 8, rir = 2, tempo = "2-0-1-0", completed = true, estimated1RmKg = 152.0, isPr = true, loggedAt = 1000L),
        LoggedSetEntity(id = 2, sessionId = 2, exerciseId = squatId, setOrder = 1, setType = SetType.WORKING, weightKg = 115.0, reps = 7, rir = 2, tempo = "2-0-1-0", completed = true, estimated1RmKg = 141.0, isPr = false, loggedAt = 2000L),
        LoggedSetEntity(id = 3, sessionId = 3, exerciseId = squatId, setOrder = 1, setType = SetType.WORKING, weightKg = 110.0, reps = 6, rir = 2, tempo = "2-0-1-0", completed = true, estimated1RmKg = 132.0, isPr = false, loggedAt = 3000L),
        LoggedSetEntity(id = 4, sessionId = 1, exerciseId = pressId, setOrder = 1, setType = SetType.WORKING, weightKg = 40.0, reps = 10, rir = 2, tempo = "2-0-1-0", completed = true, estimated1RmKg = 53.3, isPr = true, loggedAt = 1000L),
        LoggedSetEntity(id = 5, sessionId = 2, exerciseId = pressId, setOrder = 1, setType = SetType.WORKING, weightKg = 37.5, reps = 9, rir = 2, tempo = "2-0-1-0", completed = true, estimated1RmKg = 48.7, isPr = false, loggedAt = 2000L),
        LoggedSetEntity(id = 6, sessionId = 3, exerciseId = pressId, setOrder = 1, setType = SetType.WORKING, weightKg = 35.0, reps = 8, rir = 2, tempo = "2-0-1-0", completed = true, estimated1RmKg = 44.3, isPr = false, loggedAt = 3000L),
      )

    val alert = AutoregulationEngine.detectAutoDeloadAlert(sessions, decliningSets)
    assertTrue(alert.triggered)
    assertTrue(alert.affectedExercises.size >= 2)
  }

  @Test
  fun coachScreen_320dp_matchesTodayHeroReadiness_andPeriodizationPlan() {
    val prefs = EquipmentPreferences()
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val startMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val pushAExercises =
      prefs.exerciseIdsForSlot(WorkoutDaySlot.PUSH_A).mapNotNull { AnatomyCatalogSeed.byId(it) }
    val plannedBlocks =
      pushAExercises.mapIndexed { idx, ex ->
        val presc =
          PeriodizationEngine.computePrescription(
            exercise = ex,
            model = PeriodizationModel.ACCUMULATING_WAVE,
            weekNumber = 1,
            totalWeeks = 6,
            manualDeloadActive = false,
            lastBestWeightKg = 30.0,
            lastAvgReps = 9.0,
            lastAvgRir = 2.0,
            unit = WeightUnit.KG,
          )
        ActiveExerciseBlock(
          exercise = ex,
          prescription = presc,
          lastSessionGhost = "Last: 30 kg × 9 @ 2 RIR",
          sets =
            (1..presc.targetSets).map { setNum ->
              ActiveSetDraft(
                localId = "plan_${ex.id}_$setNum",
                exerciseId = ex.id,
                setNumber = setNum,
                setType = SetType.WORKING,
                weightKg = presc.suggestedWeightKg ?: 30.0,
                reps = presc.suggestedReps ?: ex.repMin,
                rir = presc.targetRir,
                tempo = ex.defaultTempo,
                completed = false,
              )
            },
          exerciseOrderIndex = idx,
        )
      }

    composeTestRule.setContent {
      AnatomyFlowTheme {
        var todayReadiness by remember { mutableStateOf<ReadinessCheckInEntity?>(null) }

        val dashboard =
          MainDashboardState(
            mesocycle =
              MesocycleEntity(
                id = 1,
                name = "Hypertrophy Block",
                model = PeriodizationModel.ACCUMULATING_WAVE,
                totalWeeks = 6,
                currentWeek = 1,
                manualDeloadActive = false,
                startMondayEpochDay = startMonday,
              ),
            prefs = prefs,
            todayReadiness = todayReadiness,
            todayEpochDay = today,
            yesterdayEpochDay = today - 1L,
            startMondayEpochDay = startMonday,
            currentWeekMondayEpochDay = startMonday,
            inspectedWeekMondayEpochDay = startMonday,
          )

        Box(modifier = Modifier.width(320.dp).height(760.dp)) {
          CoachScreen(
            dashboard = dashboard,
            coach =
              CoachWalkthroughState(
                dayOfWeek = 1,
                selectedDayOfWeek = 1,
                selectedSlot = WorkoutDaySlot.PUSH_A,
                weekNumber = 1,
                totalWeeks = 6,
                plannedBlocks = plannedBlocks,
              ),
            activeWorkout = null,
            onSelectDay = {},
            onStartSlotWorkout = { _, _ -> },
            onSelectModel = {},
            onStepWeek = {},
            onSetWeekOffset = {},
            onJumpToCurrentWeek = {},
            onJumpToDate = {},
            onSetBlockStartWeeksAgo = {},
            onToggleManualDeload = {},
            onSubmitReadiness = { sleep, soreness, joint ->
              val eval = PeriodizationEngine.evaluateBiofeedback(sleep, soreness, joint)
              todayReadiness =
                ReadinessCheckInEntity(
                  sleepQuality = eval.sleepQuality,
                  muscleSoreness = eval.muscleSoreness,
                  jointFatigue = eval.jointFatigue,
                  readinessScore = eval.readinessScore,
                  recommendDeload = eval.recommendDeload,
                  checkInEpochDay = today,
                  evaluatedEpochDay = today - 1L,
                  mesocycleWeek = 1,
                )
            },
            onSwapSlotExercise = { _, _ -> },
            onOpenCyclePlanner = {},
            onOpenSessionDetail = {},
            onOpenGlossary = {},
            onOpenExerciseDetail = {},
            onOpenPlateCalculator = { _, _, _, _ -> },
            onOpenFullLogger = {},
            onUpdateSetWeightDisplay = { _, _, _ -> },
            onUpdateSetReps = { _, _, _ -> },
            onUpdateSetRir = { _, _, _ -> },
            onToggleSetComplete = { _, _ -> },
            onAddSet = { _, _ -> },
            onSwapActiveExercise = {},
            onFinishWorkout = {},
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    // Today-style Header, Guide, Mesocycle Hero & Readiness Check-In are immediately shown
    composeTestRule.onNodeWithTag("coach_guide_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("phase_pill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("toggle_readiness_btn"))
    composeTestRule.onNodeWithTag("toggle_readiness_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("save_readiness_btn"))
    composeTestRule.onNodeWithTag("save_readiness_btn").performClick()
    composeTestRule.waitForIdle()

    // Cycle card & Periodization-computed Planned Exercise Card render with >=48dp touch targets inside 320dp
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_cycle_start_btn"))
    val startBtnBounds = composeTestRule.onNodeWithTag("coach_cycle_start_btn").fetchSemanticsNode().boundsInRoot
    assertTrue(startBtnBounds.height >= dpToPx(48.dp) - 1.5f)
    assertTrue(startBtnBounds.right <= dpToPx(320.dp) + 2f)

    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_planned_card_ch_incline_db_press"))
    composeTestRule.onNodeWithTag("coach_planned_card_ch_incline_db_press").assertIsDisplayed()

    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_start_workout_btn"))
    composeTestRule.onNodeWithTag("coach_start_workout_btn").assertIsDisplayed()
  }

  @Test
  fun catalogMuscles_all140ExercisesMapToValidAnatomyRegions() {
    val validIds = com.example.ui.components.AnatomyMuscleCatalog.regions.map { it.id }.toSet()
    AnatomyCatalogSeed.exercises.forEach { ex ->
      assertTrue(
        "Exercise ${ex.id} primaryMuscles must not be empty",
        ex.primaryMuscles.isNotEmpty(),
      )
      ex.primaryMuscles.forEach { label ->
        val mapped = com.example.ui.components.AnatomyMuscleCatalog.mapLabelToRegionIds(label)
        assertTrue(
          "Exercise ${ex.id} primary muscle '$label' did not map to any region",
          mapped.isNotEmpty() && mapped.all { it in validIds },
        )
      }
      ex.secondaryMuscles.forEach { label ->
        val mapped = com.example.ui.components.AnatomyMuscleCatalog.mapLabelToRegionIds(label)
        assertTrue(
          "Exercise ${ex.id} secondary muscle '$label' did not map to any region",
          mapped.isNotEmpty() && mapped.all { it in validIds },
        )
      }
    }
  }

  @Test
  fun coachScreen_usesActiveExerciseCard_forAddingRemovingAndCompletingSets() {
    val prefs = EquipmentPreferences()
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val startMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val inclinePress = AnatomyCatalogSeed.byId("ch_incline_db_press")!!
    val presc =
      PeriodizationEngine.computePrescription(
        exercise = inclinePress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 1,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 30.0,
        lastAvgReps = 9.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    val plannedBlock =
      ActiveExerciseBlock(
        exercise = inclinePress,
        prescription = presc,
        lastSessionGhost = "Last: 30 kg × 9 @ 2 RIR",
        sets =
          (1..presc.targetSets).map { setNum ->
            ActiveSetDraft(
              localId = "plan_${inclinePress.id}_$setNum",
              exerciseId = inclinePress.id,
              setNumber = setNum,
              setType = SetType.WORKING,
              weightKg = presc.suggestedWeightKg ?: 30.0,
              reps = presc.suggestedReps ?: inclinePress.repMin,
              rir = presc.targetRir,
              tempo = inclinePress.defaultTempo,
              completed = false,
            )
          },
      )

    composeTestRule.setContent {
      AnatomyFlowTheme {
        var activeWorkout by remember { mutableStateOf<ActiveWorkoutState?>(null) }

        Box(modifier = Modifier.width(320.dp).height(760.dp)) {
          CoachScreen(
            dashboard =
              MainDashboardState(
                prefs = prefs,
                todayEpochDay = today,
                yesterdayEpochDay = today - 1L,
                startMondayEpochDay = startMonday,
                currentWeekMondayEpochDay = startMonday,
                inspectedWeekMondayEpochDay = startMonday,
              ),
            coach =
              CoachWalkthroughState(
                dayOfWeek = 1,
                selectedDayOfWeek = 1,
                selectedSlot = WorkoutDaySlot.CHEST_DAY,
                weekNumber = 1,
                totalWeeks = 6,
                plannedBlocks = listOf(plannedBlock),
              ),
            activeWorkout = activeWorkout,
            onSelectDay = {},
            onStartSlotWorkout = { _, _ ->
              activeWorkout =
                ActiveWorkoutState(
                  muscleGroup = MuscleGroup.CHEST,
                  startedAt = 1000L,
                  elapsedSeconds = 0L,
                  sessionTitle = "Chest Day",
                  slot = WorkoutDaySlot.CHEST_DAY,
                  blocks =
                    listOf(
                      ActiveExerciseBlock(
                        exercise = inclinePress,
                        prescription = presc.copy(targetSets = 2),
                        lastSessionGhost = "Last: 30 kg × 9 @ 2 RIR",
                        sets =
                          listOf(
                            ActiveSetDraft("s1", inclinePress.id, 1, SetType.WORKING, 30.0, 10, 2, "2-0-1-0", false),
                            ActiveSetDraft("s2", inclinePress.id, 2, SetType.WORKING, 30.0, 10, 2, "2-0-1-0", false),
                          ),
                      ),
                    ),
                )
            },
            onSelectModel = {},
            onStepWeek = {},
            onSetWeekOffset = {},
            onJumpToCurrentWeek = {},
            onJumpToDate = {},
            onSetBlockStartWeeksAgo = {},
            onToggleManualDeload = {},
            onSubmitReadiness = { _, _, _ -> },
            onSwapSlotExercise = { _, _ -> },
            onOpenCyclePlanner = {},
            onOpenSessionDetail = {},
            onOpenGlossary = {},
            onOpenExerciseDetail = {},
            onOpenPlateCalculator = { _, _, _, _ -> },
            onOpenFullLogger = {},
            onUpdateSetWeightDisplay = { _, _, _ -> },
            onUpdateSetReps = { _, _, _ -> },
            onUpdateSetRir = { _, _, _ -> },
            onToggleSetComplete = { _, localId ->
              val cur = activeWorkout ?: return@CoachScreen
              val block = cur.blocks.first()
              activeWorkout =
                cur.copy(
                  blocks =
                    listOf(
                      block.copy(sets = block.sets.map { if (it.localId == localId) it.copy(completed = !it.completed) else it }),
                    ),
                )
            },
            onAddSet = { _, _ ->
              val cur = activeWorkout ?: return@CoachScreen
              val block = cur.blocks.first()
              val nextNum = block.sets.size + 1
              activeWorkout =
                cur.copy(
                  blocks =
                    listOf(
                      block.copy(
                        sets =
                          block.sets +
                            ActiveSetDraft(
                              "s$nextNum",
                              inclinePress.id,
                              nextNum,
                              SetType.WORKING,
                              30.0,
                              10,
                              2,
                              "2-0-1-0",
                              false,
                            ),
                      ),
                    ),
                )
            },
            onRemoveSet = { _, localId ->
              val cur = activeWorkout ?: return@CoachScreen
              val block = cur.blocks.first()
              val remaining =
                block.sets.filterNot { it.localId == localId }.mapIndexed { idx, s ->
                  s.copy(setNumber = idx + 1)
                }
              activeWorkout = cur.copy(blocks = listOf(block.copy(sets = remaining)))
            },
            onSwapActiveExercise = {},
            onFinishWorkout = {},
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    // Planned card renders Today-style Periodization prescription before starting
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_planned_card_ch_incline_db_press"))
    composeTestRule.onNodeWithTag("coach_planned_card_ch_incline_db_press").assertIsDisplayed()

    // Start workout and verify Today's ActiveExerciseCard Add Set, Remove Set, and Complete Set controls work
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_start_workout_btn"))
    composeTestRule.onNodeWithTag("coach_start_workout_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("add_set_ch_incline_db_press"))
    composeTestRule.onNodeWithTag("add_set_ch_incline_db_press").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("complete_set_ch_incline_db_press_3").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("remove_set_ch_incline_db_press_2").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("complete_set_ch_incline_db_press_3").assertDoesNotExist()

    composeTestRule.onNodeWithTag("complete_set_ch_incline_db_press_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun customExerciseCreation_persistsInCatalogAndMapsToValidAnatomyRegions() {
    val custom =
      AnatomyCatalogSeed.createCustomExerciseDefinition(
        id = "custom_abs_dragon_flag",
        name = "Decline Dragon Flag",
        muscleGroup = MuscleGroup.ABS,
        equipment = "Bench",
        primaryMuscles = listOf("Rectus Abdominis", "External Oblique"),
        baseSets = 4,
        repMin = 8,
        repMax = 12,
        isBarbell = false,
      )
    assertTrue(custom.id.startsWith("custom_"))

    AnatomyCatalogSeed.setCustomExercises(listOf(custom))
    assertEquals(custom, AnatomyCatalogSeed.byId(custom.id))
    assertTrue(AnatomyCatalogSeed.customExercises().any { it.id == custom.id })
    assertTrue(AnatomyCatalogSeed.byGroup(MuscleGroup.ABS).any { it.id == custom.id })

    val validIds = com.example.ui.components.AnatomyMuscleCatalog.regions.map { it.id }.toSet()
    custom.primaryMuscles.forEach { label ->
      val mapped = com.example.ui.components.AnatomyMuscleCatalog.mapLabelToRegionIds(label)
      assertTrue(mapped.isNotEmpty() && mapped.all { it in validIds })
    }
  }

  @Test
  fun morningCheckInReadiness_syncsAccuratelyToCoachFeelingRating() {
    assertEquals(FeelingRating.EXHAUSTED, AutoregulationEngine.feelingFromReadinessScore(35))
    assertEquals(FeelingRating.SLUGGISH, AutoregulationEngine.feelingFromReadinessScore(52))
    assertEquals(FeelingRating.STEADY, AutoregulationEngine.feelingFromReadinessScore(70))
    assertEquals(FeelingRating.STRONG, AutoregulationEngine.feelingFromReadinessScore(82))
    assertEquals(FeelingRating.UNSTOPPABLE, AutoregulationEngine.feelingFromReadinessScore(95))
  }

  @Test
  fun customMixPerDay_and48hMuscleFatigueGuard_followExerciseAndMuscleGroup() {
    val prefs =
      EquipmentPreferences(
        cyclePreset = TrainingCyclePreset.CUSTOM,
        dailyExerciseOverrides =
          mapOf(
            1 to listOf("ch_incline_db_press", "ab_hanging_leg_raises"),
          ),
      )
    val mondayExercises = prefs.exerciseIdsForDay(1)
    assertEquals(listOf("ch_incline_db_press", "ab_hanging_leg_raises"), mondayExercises)

    val inclinePress = AnatomyCatalogSeed.byId("ch_incline_db_press")!!
    val hangingLegRaises = AnatomyCatalogSeed.byId("ab_hanging_leg_raises")!!

    val freshChest =
      AutoregulationEngine.computeRepPlanForExercise(
        exercise = inclinePress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        feeling = FeelingRating.STEADY,
        lastWeightKg = 32.5,
        lastAvgReps = 9.0,
        lastAvgRir = 2.0,
        lastBestE1RmKg = 42.0,
        unit = WeightUnit.KG,
        recentMuscleSets48h = 0,
      )
    val fatiguedChest =
      AutoregulationEngine.computeRepPlanForExercise(
        exercise = inclinePress,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        feeling = FeelingRating.STEADY,
        lastWeightKg = 32.5,
        lastAvgReps = 9.0,
        lastAvgRir = 2.0,
        lastBestE1RmKg = 42.0,
        unit = WeightUnit.KG,
        recentMuscleSets48h = 10,
      )
    val freshAbsSameDay =
      AutoregulationEngine.computeRepPlanForExercise(
        exercise = hangingLegRaises,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        feeling = FeelingRating.STEADY,
        lastWeightKg = 0.0,
        lastAvgReps = 12.0,
        lastAvgRir = 2.0,
        lastBestE1RmKg = 0.0,
        unit = WeightUnit.KG,
        recentMuscleSets48h = 0,
      )

    assertTrue(fatiguedChest.targetSets < freshChest.targetSets)
    assertTrue(fatiguedChest.targetRir > freshChest.targetRir)
    assertNotNull(fatiguedChest.muscleGroupNote)
    assertEquals(null, freshAbsSameDay.muscleGroupNote)
  }

  @Test
  fun apreNextSetAdjustment_scalesWeightUpOnSurplusAndDownOnDeficit() {
    val squats = AnatomyCatalogSeed.byId("lg_squats")!!
    val (bumpedWeight, resetRepsHigh) =
      AutoregulationEngine.computeApreNextSetAdjustment(
        exercise = squats,
        completedWeightKg = 100.0,
        completedReps = squats.repMax + 2,
        completedRir = 2,
        targetRir = 2,
        unit = WeightUnit.KG,
      )
    assertEquals(102.5, bumpedWeight, 0.01)
    assertEquals(squats.repMin, resetRepsHigh)

    val (trimmedWeight, resetRepsLow) =
      AutoregulationEngine.computeApreNextSetAdjustment(
        exercise = squats,
        completedWeightKg = 100.0,
        completedReps = squats.repMin - 2,
        completedRir = 0,
        targetRir = 2,
        unit = WeightUnit.KG,
      )
    assertEquals(97.5, trimmedWeight, 0.01)
    assertEquals(squats.repMin, resetRepsLow)
  }

  @Test
  fun coachScreen_320dp_daySwitcher_andActiveSaveFooterWorkCleanly() {
    val prefs = EquipmentPreferences()
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val startMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val squats = AnatomyCatalogSeed.byId("lg_squats")!!
    val presc =
      PeriodizationEngine.computePrescription(
        exercise = squats,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 1,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 100.0,
        lastAvgReps = 8.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    val block =
      ActiveExerciseBlock(
        exercise = squats,
        prescription = presc,
        lastSessionGhost = "Last: 100 kg × 8 @ 2 RIR",
        sets =
          (1..presc.targetSets).map { idx ->
            ActiveSetDraft(
              localId = "sw_$idx",
              exerciseId = squats.id,
              setNumber = idx,
              setType = SetType.WORKING,
              weightKg = presc.suggestedWeightKg ?: 100.0,
              reps = presc.suggestedReps ?: squats.repMin,
              rir = presc.targetRir,
              tempo = squats.defaultTempo,
              completed = false,
            )
          },
      )

    var savedCalled = false
    composeTestRule.setContent {
      AnatomyFlowTheme {
        var selectedDay by remember { mutableStateOf(3) }
        var activeWorkout by remember { mutableStateOf<ActiveWorkoutState?>(null) }

        Box(modifier = Modifier.width(320.dp).height(760.dp)) {
          CoachScreen(
            dashboard =
              MainDashboardState(
                prefs = prefs,
                todayEpochDay = today,
                yesterdayEpochDay = today - 1L,
                startMondayEpochDay = startMonday,
                currentWeekMondayEpochDay = startMonday,
                inspectedWeekMondayEpochDay = startMonday,
              ),
            coach =
              CoachWalkthroughState(
                dayOfWeek = 3,
                selectedDayOfWeek = selectedDay,
                selectedSlot = prefs.slotForDayOfWeek(selectedDay),
                weekNumber = 1,
                totalWeeks = 6,
                plannedBlocks = listOf(block),
              ),
            activeWorkout = activeWorkout,
            onSelectDay = { selectedDay = it },
            onStartSlotWorkout = { slot, day ->
              activeWorkout =
                ActiveWorkoutState(
                  muscleGroup = MuscleGroup.LEGS,
                  startedAt = 1000L,
                  elapsedSeconds = 12L,
                  sessionTitle = day?.let { prefs.dayDisplayTitle(it) } ?: slot.displayName,
                  slot = slot,
                  dayOfWeek = day,
                  blocks = listOf(block),
                )
            },
            onSelectModel = {},
            onStepWeek = {},
            onSetWeekOffset = {},
            onJumpToCurrentWeek = {},
            onJumpToDate = {},
            onSetBlockStartWeeksAgo = {},
            onToggleManualDeload = {},
            onSubmitReadiness = { _, _, _ -> },
            onSwapSlotExercise = { _, _ -> },
            onOpenCyclePlanner = {},
            onOpenSessionDetail = {},
            onOpenGlossary = {},
            onOpenExerciseDetail = {},
            onOpenPlateCalculator = { _, _, _, _ -> },
            onOpenFullLogger = {},
            onUpdateSetWeightDisplay = { _, _, _ -> },
            onUpdateSetReps = { _, _, _ -> },
            onUpdateSetRir = { _, _, _ -> },
            onToggleSetComplete = { _, localId ->
              val cur = activeWorkout ?: return@CoachScreen
              val b = cur.blocks.first()
              activeWorkout =
                cur.copy(
                  blocks =
                    listOf(
                      b.copy(sets = b.sets.map { if (it.localId == localId) it.copy(completed = !it.completed) else it }),
                    ),
                )
            },
            onAddSet = { _, _ -> },
            onSwapActiveExercise = {},
            onFinishWorkout = {
              savedCalled = true
              activeWorkout = null
            },
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    // Switch day chip and verify start button in 320dp
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_day_chip_1"))
    composeTestRule.onNodeWithTag("coach_day_chip_1").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("coach_cycle_start_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Active workout renders Today's exact ActiveExerciseCard + Complete & Save Workout footer
    composeTestRule.onNodeWithTag("complete_set_lg_squats_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("coach_lazy_column")
      .performScrollToNode(hasTestTag("coach_active_save_bottom_btn"))
    composeTestRule.onNodeWithTag("coach_active_save_bottom_btn").performClick()
    composeTestRule.waitForIdle()
    assertTrue(savedCalled)
    composeTestRule.onNodeWithTag("coach_cycle_card").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun customMix_orderedFocusCombine_preservesSelectionOrder() {
    val base = EquipmentPreferences(cyclePreset = TrainingCyclePreset.CUSTOM)
    val backThenAbs = base.combineExercisesForSlots(listOf(WorkoutDaySlot.BACK_DAY, WorkoutDaySlot.ABS_DAY))
    val absThenBack = base.combineExercisesForSlots(listOf(WorkoutDaySlot.ABS_DAY, WorkoutDaySlot.BACK_DAY))

    assertEquals(
      WorkoutDaySlot.BACK_DAY.defaultExerciseIds + WorkoutDaySlot.ABS_DAY.defaultExerciseIds,
      backThenAbs,
    )
    assertEquals(
      WorkoutDaySlot.ABS_DAY.defaultExerciseIds + WorkoutDaySlot.BACK_DAY.defaultExerciseIds,
      absThenBack,
    )

    val prefs =
      base.copy(
        weeklySchedule = mapOf(1 to WorkoutDaySlot.CUSTOM_MIX),
        dailySlotMixes = mapOf(1 to listOf(WorkoutDaySlot.BACK_DAY, WorkoutDaySlot.ABS_DAY)),
      )
    assertEquals("Custom: Back + Abs", prefs.dayDisplayTitle(1))
    assertEquals("Back+Abs", prefs.dayShortTag(1))
    assertEquals(backThenAbs, prefs.exerciseIdsForDay(1))
  }

  @Test
  fun cyclePlannerSheet_monCustom_allowsOrderedMultiSelectBackAndAbs() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        var prefs by remember { mutableStateOf(EquipmentPreferences()) }
        com.example.ui.components.ProvideAppModalSheetHost {
          com.example.ui.components.CyclePlannerSheet(
            prefs = prefs,
            initialDayOfWeek = 1,
            onSelectPreset = {},
            onSetDaySlot = { day, slot ->
              val updatedSchedule = prefs.weeklySchedule.toMutableMap().apply { put(day, slot) }
              val updatedMixes =
                if (slot != WorkoutDaySlot.CUSTOM_MIX) prefs.dailySlotMixes - day
                else prefs.dailySlotMixes
              val updatedDaily =
                if (slot != WorkoutDaySlot.CUSTOM_MIX) prefs.dailyExerciseOverrides - day
                else prefs.dailyExerciseOverrides
              prefs =
                prefs.copy(
                  cyclePreset = TrainingCyclePreset.CUSTOM,
                  weeklySchedule = updatedSchedule,
                  dailySlotMixes = updatedMixes,
                  dailyExerciseOverrides = updatedDaily,
                )
            },
            onToggleDayMixSlot = { day, slot ->
              val curMix = prefs.dailySlotMixes[day].orEmpty()
              val nextMix = if (slot in curMix) curMix.filterNot { it == slot } else curMix + slot
              val combined = prefs.combineExercisesForSlots(nextMix)
              val updatedSchedule =
                prefs.weeklySchedule.toMutableMap().apply { put(day, WorkoutDaySlot.CUSTOM_MIX) }
              val updatedMixes =
                if (nextMix.isEmpty()) prefs.dailySlotMixes - day
                else prefs.dailySlotMixes + (day to nextMix)
              val updatedDaily =
                if (combined.isEmpty()) prefs.dailyExerciseOverrides - day
                else prefs.dailyExerciseOverrides + (day to combined)
              prefs =
                prefs.copy(
                  cyclePreset = TrainingCyclePreset.CUSTOM,
                  weeklySchedule = updatedSchedule,
                  dailySlotMixes = updatedMixes,
                  dailyExerciseOverrides = updatedDaily,
                )
            },
            onOpenSwapInSlot = { _, _, _ -> },
            onRemoveExerciseFromSlot = { _, _, _ -> },
            onResetSlotExercises = { _, _ -> },
            onStartSlotWorkout = { _, _ -> },
            onDismiss = {},
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    // Tap Custom on Monday
    composeTestRule.onNodeWithTag("assign_slot_CUSTOM_MIX").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cycle_multi_mix_status").assertIsDisplayed()

    // Select Back first, then Abs second
    composeTestRule.onNodeWithTag("assign_slot_BACK_DAY").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("1 · Back").assertIsDisplayed()

    composeTestRule.onNodeWithTag("assign_slot_ABS_DAY").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("2 · Abs").assertIsDisplayed()
    composeTestRule.onNodeWithText("Order: 1. Back → 2. Abs • Tap chips to add/remove.").assertIsDisplayed()
    composeTestRule.onNodeWithText("Mon: Back+Abs").assertIsDisplayed()
  }
}
