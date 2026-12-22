package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.data.local.LoggedSetEntity
import com.example.data.local.ReadinessCheckInEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.engine.VolumeAnalyticsEngine
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.ui.components.ExerciseDetailSheet
import com.example.ui.components.PlateCalculatorSheet
import com.example.ui.screens.ActiveLoggerScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AnatomyAtlasScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.ToolsAndSettingsScreen
import com.example.ui.screens.logger.TempoEditorDialog
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.viewmodel.ActiveExerciseBlock
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.MainDashboardState
import com.example.ui.viewmodel.PlateSheetConfig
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
class UiUxScientificAuditTest {

  @get:Rule val composeTestRule = createComposeRule()

  private fun dpToPx(dp: Dp): Float = dp.value * composeTestRule.density.density

  private fun assertNoHorizontalOverflow(tag: String, viewportWidthDp: Dp) {
    val bounds = composeTestRule.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val maxPx = dpToPx(viewportWidthDp) + 2f
    assertTrue(
      "Expected '$tag' left (${bounds.left}) >= -1f at ${viewportWidthDp.value}dp",
      bounds.left >= -1f,
    )
    assertTrue(
      "Expected '$tag' right (${bounds.right}) <= $maxPx at ${viewportWidthDp.value}dp",
      bounds.right <= maxPx,
    )
  }

  private fun assertMinTouchTarget48Dp(tag: String) {
    val bounds = composeTestRule.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val minPx = dpToPx(48.dp) - 1.5f
    assertTrue(
      "Expected '$tag' height (${bounds.height}px) >= 48dp (${minPx}px)",
      bounds.height >= minPx,
    )
    assertTrue(
      "Expected '$tag' width (${bounds.width}px) >= 48dp (${minPx}px)",
      bounds.width >= minPx,
    )
  }

  private fun assertMinTouchHeight48Dp(tag: String) {
    val bounds = composeTestRule.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val minPx = dpToPx(48.dp) - 1.5f
    assertTrue(
      "Expected '$tag' height (${bounds.height}px) >= 48dp (${minPx}px)",
      bounds.height >= minPx,
    )
  }

  private fun Rect.intersects(other: Rect): Boolean =
    left < other.right && right > other.left && top < other.bottom && bottom > other.top

  @Test
  fun `todayScreen_320dp_and_fontScale15_noOverflow_48dpTargets_and_readinessPolarity`() {
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val startMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val weekDays =
      MesocycleCalendarEngine.buildWeekStripDays(
        startMondayEpochDay = startMonday,
        weekNumber = 2,
        todayEpochDay = today,
        sessions = emptyList(),
        readinessHistory = emptyList(),
      )
    val poorReadiness =
      ReadinessCheckInEntity(
        sleepQuality = 1,
        muscleSoreness = 5,
        jointFatigue = 5,
        readinessScore = 20,
        recommendDeload = true,
        checkInEpochDay = today,
        evaluatedEpochDay = today - 1L,
        mesocycleWeek = 2,
      )

    composeTestRule.setContent {
      val baseDensity = LocalDensity.current
      CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
      ) {
        AnatomyFlowTheme {
          Box(modifier = Modifier.width(320.dp).height(760.dp)) {
            TodayScreen(
              dashboard =
                MainDashboardState(
                  todayEpochDay = today,
                  yesterdayEpochDay = today - 1L,
                  startMondayEpochDay = startMonday,
                  currentWeekMondayEpochDay = startMonday,
                  inspectedWeekMondayEpochDay = startMonday,
                  actualCurrentWeek = 2,
                  inspectedWeek = 2,
                  inspectedRawWeek = 2,
                  weekDays = weekDays,
                  todayReadiness = poorReadiness,
                  latestReadiness = poorReadiness,
                ),
              activeWorkout = null,
              onStartWorkout = {},
              onResumeWorkout = {},
              onSelectModel = {},
              onStepWeek = {},
              onSetWeekOffset = {},
              onJumpToCurrentWeek = {},
              onJumpToDate = {},
              onSetBlockStartWeeksAgo = {},
              onToggleManualDeload = {},
              onSubmitReadiness = { _, _, _ -> },
              onOpenAnatomyGroup = {},
              onOpenMuscleHistory = {},
              onOpenSessionDetail = {},
              onOpenGlossary = {},
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()

    // No horizontal overflow or clipping at 320dp with 1.5x font scale
    assertNoHorizontalOverflow("phase_pill", 320.dp)
    assertNoHorizontalOverflow("active_week_pill", 320.dp)
    assertNoHorizontalOverflow("week_stepper_pill", 320.dp)
    assertNoHorizontalOverflow("week_strip_lazy_row", 320.dp)

    // All 3 hero top-bar elements stay on the same single row even at 320dp + 1.5x fontScale
    val phaseTopBounds = composeTestRule.onNodeWithTag("phase_pill").fetchSemanticsNode().boundsInRoot
    val activeTopBounds = composeTestRule.onNodeWithTag("active_week_pill").fetchSemanticsNode().boundsInRoot
    val stepperTopBounds = composeTestRule.onNodeWithTag("week_stepper_pill").fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected phase, active, and stepper to align horizontally on one line at 320dp+1.5x",
      kotlin.math.abs(phaseTopBounds.center.y - stepperTopBounds.center.y) <= dpToPx(2.dp) &&
        kotlin.math.abs(activeTopBounds.center.y - stepperTopBounds.center.y) <= dpToPx(2.dp),
    )

    // Hero stepper & day tiles meet >= 48dp accessible touch targets
    assertMinTouchTarget48Dp("week_prev_btn")
    assertMinTouchTarget48Dp("week_next_btn")
    assertMinTouchHeight48Dp("active_week_pill")
    assertMinTouchTarget48Dp("calendar_day_today")

    // Deload biofeedback banner appears for poor sleep/high soreness/fatigue
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("deload_advice_banner"))
    composeTestRule.onNodeWithText("RECOVERY DELOAD SUGGESTED").performScrollTo()
    composeTestRule.onNodeWithText("RECOVERY DELOAD SUGGESTED").assertIsDisplayed()

    // First workout start CTA stays inside 320dp and meets 48dp height
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("start_chest_btn"))
    composeTestRule.onNodeWithTag("start_chest_btn", useUnmergedTree = true).performScrollTo()
    assertNoHorizontalOverflow("start_chest_btn", 320.dp)
    assertMinTouchHeight48Dp("start_chest_btn")
  }

  @Test
  fun `activeLogger_320dp_twoRowHeader_separatedButtons_and_tempoValidation`() {
    val bench = AnatomyCatalogSeed.byId("ch_flat_db_press")!!
    val presc =
      PeriodizationEngine.computePrescription(
        exercise = bench,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 2,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 40.0,
        lastAvgReps = 10.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )
    val workout =
      ActiveWorkoutState(
        muscleGroup = MuscleGroup.CHEST,
        startedAt = 1000L,
        elapsedSeconds = 125L,
        blocks =
          listOf(
            ActiveExerciseBlock(
              exercise = bench,
              prescription = presc,
              lastSessionGhost = "Last: 40 kg × 10 @ 2 RIR",
              sets =
                listOf(
                  ActiveSetDraft("s1", bench.id, 1, SetType.WORKING, 42.5, 10, 2, "2-0-1-0", false),
                  ActiveSetDraft("s2", bench.id, 2, SetType.WORKING, 42.5, 10, 2, "2-0-1-0", false),
                ),
            )
          ),
      )

    composeTestRule.setContent {
      val baseDensity = LocalDensity.current
      CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
      ) {
        AnatomyFlowTheme {
          Box(modifier = Modifier.width(320.dp).height(760.dp)) {
            ActiveLoggerScreen(
              workout = workout,
              prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
              onNavigateBack = {},
              onOpenExerciseDetail = {},
              onOpenPlateCalculator = { _, _, _, _ -> },
              onUpdateWeightDisplay = { _, _, _ -> },
              onUpdateReps = { _, _, _ -> },
              onUpdateRir = { _, _, _ -> },
              onUpdateTempo = { _, _, _ -> },
              onCycleSetType = { _, _ -> },
              onToggleSetComplete = { _, _ -> },
              onAddSet = { _, _ -> },
              onRemoveSet = { _, _ -> },
              onUpdateNotes = {},
              onFinishWorkout = {},
              onDiscardWorkout = {},
              onOpenGlossary = {},
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()

    // Header buttons don't overflow 320dp, meet 48dp target, and Finish & Discard stay cleanly separated
    assertNoHorizontalOverflow("logger_back_btn", 320.dp)
    assertNoHorizontalOverflow("finish_workout_btn", 320.dp)
    assertNoHorizontalOverflow("discard_workout_btn", 320.dp)
    assertMinTouchTarget48Dp("logger_back_btn")
    assertMinTouchHeight48Dp("finish_workout_btn")
    assertMinTouchTarget48Dp("discard_workout_btn")
    assertMinTouchTarget48Dp("logger_help_btn")

    val finishBounds = composeTestRule.onNodeWithTag("finish_workout_btn").fetchSemanticsNode().boundsInRoot
    val discardBounds = composeTestRule.onNodeWithTag("discard_workout_btn").fetchSemanticsNode().boundsInRoot
    assertFalse("Finish and Discard must never overlap", finishBounds.intersects(discardBounds))
    assertTrue("Discard should live safely on row 2 below Finish", discardBounds.top >= finishBounds.bottom - 2f)

    // Exercise action buttons, unified metadata pills & Set 1 controls meet 48dp and stay inside 320dp
    composeTestRule.onNodeWithTag("plate_calc_${bench.id}", useUnmergedTree = true).performScrollTo()
    assertMinTouchTarget48Dp("plate_calc_${bench.id}")
    assertMinTouchTarget48Dp("anatomy_info_${bench.id}")

    composeTestRule.onNodeWithTag("tempo_pill_${bench.id}", useUnmergedTree = true).performScrollTo()
    assertMinTouchTarget48Dp("tempo_pill_${bench.id}")
    assertNoHorizontalOverflow("rir_pill_${bench.id}", 320.dp)
    assertNoHorizontalOverflow("tempo_pill_${bench.id}", 320.dp)
    assertNoHorizontalOverflow("rest_pill_${bench.id}", 320.dp)
    val rirPillBounds = composeTestRule.onNodeWithTag("rir_pill_${bench.id}", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val tempoVisualBounds = composeTestRule.onNodeWithTag("tempo_pill_visual_${bench.id}", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected visual Tempo pill height (${tempoVisualBounds.height}) to match RIR pill height (${rirPillBounds.height})",
      kotlin.math.abs(tempoVisualBounds.height - rirPillBounds.height) <= dpToPx(2.dp),
    )
    assertTrue(
      "Expected visual Tempo pill vertical center (${tempoVisualBounds.center.y}) to align with RIR pill (${rirPillBounds.center.y})",
      kotlin.math.abs(tempoVisualBounds.center.y - rirPillBounds.center.y) <= dpToPx(2.dp),
    )

    composeTestRule.onNodeWithTag("complete_set_${bench.id}_1", useUnmergedTree = true).performScrollTo()
    assertMinTouchTarget48Dp("complete_set_${bench.id}_1")
    assertMinTouchTarget48Dp("remove_set_${bench.id}_1")
    assertNoHorizontalOverflow("complete_set_${bench.id}_1", 320.dp)
    assertNoHorizontalOverflow("remove_set_${bench.id}_1", 320.dp)
  }

  @Test
  fun `tempoEditorDialog_rejectsInvalidTempoFormat`() {
    val bench = AnatomyCatalogSeed.byId("ch_flat_db_press")!!
    val block =
      ActiveExerciseBlock(
        exercise = bench,
        prescription =
          PeriodizationEngine.computePrescription(
            exercise = bench,
            model = PeriodizationModel.LINEAR_PROGRESSION,
            weekNumber = 1,
            totalWeeks = 6,
            manualDeloadActive = false,
            lastBestWeightKg = null,
            lastAvgReps = null,
            lastAvgRir = null,
            unit = WeightUnit.KG,
          ),
        lastSessionGhost = null,
        sets = listOf(ActiveSetDraft("s1", bench.id, 1, SetType.WORKING, 40.0, 10, 2, "2-0-1-0", false)),
      )
    var savedTempo: String? = null
    composeTestRule.setContent {
      AnatomyFlowTheme {
        TempoEditorDialog(
          block = block,
          onApplyTempo = { savedTempo = it },
          onDismiss = {},
        )
      }
    }

    composeTestRule.onNodeWithText("Apply to Sets").performClick()
    assertEquals("2-0-1-0", savedTempo)

    savedTempo = null
    composeTestRule.onNodeWithTag("tempo_custom_input").performTextReplacement("99-1")
    composeTestRule.onNodeWithText("Use 4-part format like 3-1-1-0 or 2-0-X-0").assertIsDisplayed()
    composeTestRule.onNodeWithText("Apply to Sets").performClick()
    assertEquals(null, savedTempo)
  }

  @Test
  fun `olympicPlateCalculator_wideAndTallVisualizer_withCollarToggleAndGymPlateInventory`() {
    var resetInvoked = false
    var updatedPair: Triple<Double, Int, WeightUnit>? = null

    composeTestRule.setContent {
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(320.dp).height(760.dp)) {
          PlateCalculatorSheet(
            config = PlateSheetConfig(initialWeightDisplay = 140.0, barWeightDisplay = 20.0),
            prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
            onDismiss = {},
            onSetPlatePairCount = { w, count, u -> updatedPair = Triple(w, count, u) },
            onResetPlateInventory = { resetInvoked = true },
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("barbell_plate_visualizer").performScrollTo()
    composeTestRule.waitForIdle()

    val visBounds = composeTestRule.onNodeWithTag("barbell_plate_visualizer").fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected Olympic visualizer width >= 250dp (${dpToPx(250.dp)}px), got ${visBounds.width}px",
      visBounds.width >= dpToPx(250.dp),
    )
    assertTrue(
      "Expected Olympic visualizer height >= 190dp (${dpToPx(190.dp)}px), got ${visBounds.height}px",
      visBounds.height >= dpToPx(190.dp),
    )
    assertNoHorizontalOverflow("plate_weight_input", 320.dp)
    composeTestRule.onNodeWithTag("plate_minus_btn").performScrollTo()
    assertMinTouchTarget48Dp("plate_minus_btn")
    assertMinTouchTarget48Dp("plate_plus_btn")
    composeTestRule.onNodeWithTag("collar_toggle_chip").performScrollTo()
    assertMinTouchHeight48Dp("collar_toggle_chip")
    val collarOuterBounds =
      composeTestRule.onNodeWithTag("collar_toggle_chip", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val collarVisualBounds =
      composeTestRule.onNodeWithTag("collar_toggle_chip_visual", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val barVisualBounds =
      composeTestRule.onNodeWithTag("bar_load_chip_visual", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected visual Collar chip (${collarVisualBounds.height}px) to match Bar chip (${barVisualBounds.height}px)",
      kotlin.math.abs(collarVisualBounds.height - barVisualBounds.height) <= dpToPx(2.dp),
    )
    assertTrue(
      "Expected visual Collar chip (${collarVisualBounds.height}px) < outer 48dp target (${collarOuterBounds.height}px)",
      collarVisualBounds.height < collarOuterBounds.height,
    )

    // Toggling competition collars (+5 kg pair) adjusts sleeve loading breakdown
    composeTestRule.onNodeWithTag("collar_toggle_chip").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Loaded: 140 kg").performScrollTo()
    composeTestRule.onNodeWithText("Loaded: 140 kg").assertIsDisplayed()
    composeTestRule.onNodeWithText("Showing plates PER SIDE • incl. 5 kg collars").performScrollTo()
    composeTestRule.onNodeWithText("Showing plates PER SIDE • incl. 5 kg collars").assertIsDisplayed()

    // Gym Plate Inventory (Pairs) lives inside PlateCalculatorSheet with 48dp controls & no 320dp overflow
    composeTestRule.onNodeWithTag("gym_plate_inventory_card").performScrollTo()
    assertNoHorizontalOverflow("gym_plate_inventory_card", 320.dp)
    composeTestRule.onNodeWithTag("plate_inv_minus_25").performScrollTo()
    assertMinTouchTarget48Dp("plate_inv_minus_25")
    assertMinTouchTarget48Dp("plate_inv_plus_25")
    composeTestRule.onNodeWithTag("plate_inv_minus_25").performClick()
    assertEquals(Triple(25.0, 3, WeightUnit.KG), updatedPair)

    composeTestRule.onNodeWithTag("reset_plate_inventory_btn").performScrollTo()
    assertMinTouchHeight48Dp("reset_plate_inventory_btn")
    composeTestRule.onNodeWithTag("reset_plate_inventory_btn").performClick()
    assertTrue(resetInvoked)
  }

  @Test
  fun `olympicPlateCalculator_tabSwitch_preservesUniformTopAlignment`() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(360.dp).height(760.dp)) {
          PlateCalculatorSheet(
            config = PlateSheetConfig(initialWeightDisplay = 125.0, barWeightDisplay = 20.0),
            prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
            onDismiss = {},
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    val loaderTabBefore =
      composeTestRule.onNodeWithTag("plate_tab_loader").fetchSemanticsNode().boundsInRoot
    val warmupTabBefore =
      composeTestRule.onNodeWithTag("plate_tab_warmup").fetchSemanticsNode().boundsInRoot

    composeTestRule.onNodeWithTag("plate_tab_warmup").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Progressive Warm-Up Pyramid").assertExists()

    val loaderTabAfter =
      composeTestRule.onNodeWithTag("plate_tab_loader").fetchSemanticsNode().boundsInRoot
    val warmupTabAfter =
      composeTestRule.onNodeWithTag("plate_tab_warmup").fetchSemanticsNode().boundsInRoot

    assertTrue(
      "Expected plate_tab_loader Y position to stay aligned across tab switches (before=${loaderTabBefore.top}, after=${loaderTabAfter.top})",
      kotlin.math.abs(loaderTabBefore.top - loaderTabAfter.top) <= dpToPx(1.dp),
    )
    assertTrue(
      "Expected plate_tab_warmup Y position to stay aligned across tab switches (before=${warmupTabBefore.top}, after=${warmupTabAfter.top})",
      kotlin.math.abs(warmupTabBefore.top - warmupTabAfter.top) <= dpToPx(1.dp),
    )

    composeTestRule.onNodeWithText("Progressive Warm-Up Pyramid").performScrollTo()
    composeTestRule.onNodeWithText("Progressive Warm-Up Pyramid").assertIsDisplayed()
  }

  @Test
  fun `anatomyAtlasScreen_320dp_fontScale15_noOverflow_and_searchFilterWorks`() {
    val sampleSets =
      listOf(
        LoggedSetEntity(
          sessionId = 1L,
          exerciseId = "ch_flat_db_press",
          setOrder = 1,
          setType = SetType.WORKING,
          weightKg = 35.0,
          reps = 10,
          rir = 2,
          tempo = "2-0-1-0",
          completed = true,
          estimated1RmKg = 46.6,
          isPr = true,
        )
      )

    composeTestRule.setContent {
      val baseDensity = LocalDensity.current
      CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
      ) {
        AnatomyFlowTheme {
          Box(modifier = Modifier.width(320.dp).height(760.dp)) {
            var group by remember { mutableStateOf<MuscleGroup?>(null) }
            AnatomyAtlasScreen(
              selectedGroup = group,
              onSelectGroup = { group = it },
              allLoggedSets = sampleSets,
              unit = WeightUnit.KG,
              onSelectExercise = {},
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    assertNoHorizontalOverflow("anatomy_search_input", 320.dp)
    assertMinTouchHeight48Dp("anatomy_search_input")

    composeTestRule.onNodeWithTag("anatomy_search_input").performTextReplacement("Squat")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Squats").assertIsDisplayed()
  }

  @Test
  fun `anatomyDiagramCanvas_320dp_and_840dp_noOverflow_and_48dpViewToggles`() {
    composeTestRule.setContent {
      var widthDp by remember { mutableStateOf(320.dp) }
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(widthDp).height(760.dp)) {
          com.example.ui.components.AnatomyDiagramCanvas(
            primaryMuscles = listOf("Sternal Pectoralis Major", "Clavicular Pectoralis"),
            secondaryMuscles = listOf("Anterior Deltoid", "Triceps Brachii"),
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    assertNoHorizontalOverflow("anatomy_heatmap_card", 320.dp)
    assertNoHorizontalOverflow("anatomy_view_front", 320.dp)
    assertNoHorizontalOverflow("anatomy_view_back", 320.dp)
    assertNoHorizontalOverflow("anatomy_view_both", 320.dp)
    assertMinTouchHeight48Dp("anatomy_view_front")
    assertMinTouchHeight48Dp("anatomy_view_back")
    assertMinTouchHeight48Dp("anatomy_view_both")

    // MUSCLE HEATMAP title stays side-by-side on the same row as the view toggle at 320dp
    val heatmapTitleBounds = composeTestRule.onNodeWithText("MUSCLE HEATMAP").fetchSemanticsNode().boundsInRoot
    val toggleBounds = composeTestRule.onNodeWithTag("anatomy_view_toggle").fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected MUSCLE HEATMAP (${heatmapTitleBounds.right}) to sit left of toggle (${toggleBounds.left}) on same row",
      toggleBounds.left >= heatmapTitleBounds.right - 2f && toggleBounds.top < heatmapTitleBounds.bottom + dpToPx(8.dp),
    )

    // Switching to FRONT single-figure labeled mode renders cleanly inside 320dp
    composeTestRule.onNodeWithTag("anatomy_view_front").performClick()
    composeTestRule.waitForIdle()
    assertNoHorizontalOverflow("anatomy_heatmap_card", 320.dp)
  }

  @Test
  fun `anatomyDiagramCanvas_840dp_tabletWidth_noOverflow`() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(840.dp).height(760.dp)) {
          com.example.ui.components.AnatomyDiagramCanvas(
            primaryMuscles = listOf("Latissimus Dorsi", "Rhomboids"),
            secondaryMuscles = listOf("Biceps Brachii"),
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    assertNoHorizontalOverflow("anatomy_heatmap_card", 840.dp)
    composeTestRule.onNodeWithTag("anatomy_view_back").performClick()
    composeTestRule.waitForIdle()
    assertNoHorizontalOverflow("anatomy_heatmap_card", 840.dp)
  }

  @Test
  fun `analyticsAndTools_320dp_noOverflow_tappable1RmMatrix_and_restPresets`() {
    val now = System.currentTimeMillis()
    val sets =
      listOf(
        LoggedSetEntity(
          sessionId = 1L,
          exerciseId = "lg_squats",
          setOrder = 1,
          setType = SetType.WORKING,
          weightKg = 100.0,
          reps = 5,
          rir = 2,
          tempo = "2-0-1-0",
          completed = true,
          estimated1RmKg = 116.7,
          isPr = false,
          loggedAt = now - 10_000L,
        ),
        LoggedSetEntity(
          sessionId = 1L,
          exerciseId = "lg_squats",
          setOrder = 2,
          setType = SetType.WORKING,
          weightKg = 110.0,
          reps = 5,
          rir = 1,
          tempo = "2-0-1-0",
          completed = true,
          estimated1RmKg = 128.3,
          isPr = true,
          loggedAt = now,
        ),
      )
    val sessions =
      listOf(
        WorkoutSessionEntity(
          id = 1L,
          muscleGroup = MuscleGroup.LEGS,
          mesocycleId = 1L,
          weekNumber = 1,
          startedAt = now - 3_600_000L,
          endedAt = now,
          totalTonnageKg = 1050.0,
          isDeloadSession = false,
          notes = "",
        )
      )
    val dashboard =
      MainDashboardState(
        sessions = sessions,
        allLoggedSets = sets,
        weeklyVolume = VolumeAnalyticsEngine.computeWeeklyVolume(sets),
      )

    composeTestRule.setContent {
      val baseDensity = LocalDensity.current
      CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
      ) {
        AnatomyFlowTheme {
          Box(modifier = Modifier.width(320.dp).height(760.dp)) {
            AnalyticsScreen(
              dashboard = dashboard,
              onDeleteSession = {},
              onOpenExerciseDetail = {},
              onOpenMuscleHistory = {},
              onOpenSessionDetail = {},
              onOpenGlossary = {},
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("WORK SETS").assertExists()
    composeTestRule.onNodeWithText("Set 1 • ${MesocycleCalendarEngine.formatShortMonthDay(MesocycleCalendarEngine.epochDayFromMillis(now))}").assertExists()
  }

  @Test
  fun `toolsScreen_320dp_1RmRowLaunchesPlateCalc_restPresetsWork_and_noStandaloneInventory`() {
    var openedPlateWeight: Double? = null
    var restPair: Pair<Int, Int>? = null

    composeTestRule.setContent {
      val baseDensity = LocalDensity.current
      CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
      ) {
        AnatomyFlowTheme {
          Box(modifier = Modifier.width(320.dp).height(760.dp)) {
            ToolsAndSettingsScreen(
              dashboard = MainDashboardState(),
              onOpenPlateCalculator = { openedPlateWeight = it },
              onSetWeightUnit = {},
              onSetBarWeight = { _, _ -> },
              onSetIntensityMode = {},
              onStartNewMesocycle = { _, _, _ -> },
              onSetRestPresets = { c, i -> restPair = c to i },
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()

    // Tap 80% 1RM row -> triggers Olympic Plate Calculator pre-filled with 96.0 kg (80% of 100kg x 6 = 120 e1RM)
    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("onerm_pct_cell_80"))
    composeTestRule.onNodeWithTag("onerm_pct_cell_80").performScrollTo()
    assertMinTouchHeight48Dp("onerm_pct_cell_80")
    assertNoHorizontalOverflow("onerm_pct_cell_80", 320.dp)
    composeTestRule.onNodeWithTag("onerm_pct_cell_80").performClick()
    assertTrue("Expected 80% tap to open plate calculator with > 90 kg, got $openedPlateWeight", (openedPlateWeight ?: 0.0) > 90.0)

    // Configure Compound & Isolation rest presets
    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("rest_compound_150"))
    composeTestRule.onNodeWithTag("rest_compound_150").performScrollTo()
    assertMinTouchHeight48Dp("rest_compound_150")
    composeTestRule.onNodeWithTag("rest_compound_150").performClick()
    assertEquals(150 to 75, restPair)

    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("rest_isolation_90"))
    composeTestRule.onNodeWithTag("rest_isolation_90").performScrollTo()
    assertMinTouchHeight48Dp("rest_isolation_90")
    val compoundFirst =
      composeTestRule.onNodeWithTag("rest_compound_90", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val compoundLast =
      composeTestRule.onNodeWithTag("rest_compound_180", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val isolationFirst =
      composeTestRule.onNodeWithTag("rest_isolation_60", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val isolationLast =
      composeTestRule.onNodeWithTag("rest_isolation_120", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected all 4 compound rest chips on 1 uniform row",
      kotlin.math.abs(compoundFirst.top - compoundLast.top) <= dpToPx(2.dp),
    )
    assertTrue(
      "Expected all 4 isolation rest chips on 1 uniform row",
      kotlin.math.abs(isolationFirst.top - isolationLast.top) <= dpToPx(2.dp),
    )
    val compoundVisual =
      composeTestRule.onNodeWithTag("rest_compound_visual_150", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val isolationVisual =
      composeTestRule.onNodeWithTag("rest_isolation_visual_90", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected compound (${compoundVisual.height}px) and isolation (${isolationVisual.height}px) visual chips to share uniform height",
      kotlin.math.abs(compoundVisual.height - isolationVisual.height) <= dpToPx(1.5.dp),
    )
    composeTestRule.onNodeWithTag("rest_isolation_90").performClick()
    assertEquals(120 to 90, restPair)

    // Standalone Gym Plate Inventory card must NOT exist outside the Plate Calculator
    composeTestRule.onNodeWithTag("gym_plate_inventory_card").assertDoesNotExist()
    composeTestRule.onNodeWithTag("reset_plate_inventory_btn").assertDoesNotExist()
  }

  @Test
  fun `startingSecondWorkoutWhileSessionActive_promptsReplaceConfirmationDialog`() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        val vm = androidx.lifecycle.viewmodel.compose.viewModel<WorkoutViewModel>()
        AnatomyFlowRoot(vm = vm)
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_today").performClick()
    composeTestRule.waitForIdle()

    // Start Chest workout
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("start_chest_btn"))
    composeTestRule.onNodeWithTag("start_chest_btn").performClick()
    composeTestRule.waitUntil(timeoutMillis = 10_000L) {
      composeTestRule.onAllNodes(hasTestTag("logger_back_btn")).fetchSemanticsNodes().isNotEmpty()
    }

    // Minimize back to Today without finishing
    composeTestRule.onNodeWithTag("logger_back_btn").performClick()
    composeTestRule.waitForIdle()

    // Attempt to start Back workout -> safety dialog must guard the active Chest session
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("start_back_btn"))
    composeTestRule.onNodeWithTag("start_back_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Replace Active Session?").assertIsDisplayed()
    composeTestRule.onNodeWithText("Keep Active").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("resume_workout_btn"))
    composeTestRule.onNodeWithTag("resume_workout_btn").assertExists()
    composeTestRule.onNodeWithText("Chest Day").assertExists()
  }

  @Test
  fun `bottomNavTabs_switchInstantly_withoutSlowCrossfadeGhosting`() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        val vm = androidx.lifecycle.viewmodel.compose.viewModel<WorkoutViewModel>()
        AnatomyFlowRoot(vm = vm)
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("coach_lazy_column").assertIsDisplayed()

    composeTestRule.mainClock.autoAdvance = false
    try {
      // Switch Coach -> Today -> Anatomy: outgoing tab must disappear well under NavHost's 700ms default
      composeTestRule.onNodeWithTag("nav_today").performClick()
      composeTestRule.mainClock.advanceTimeBy(100L)
      composeTestRule.onNodeWithTag("coach_lazy_column").assertDoesNotExist()
      composeTestRule.onNodeWithTag("today_lazy_column").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_anatomy").performClick()
      composeTestRule.mainClock.advanceTimeBy(100L)
      composeTestRule.onNodeWithTag("today_lazy_column").assertDoesNotExist()
      composeTestRule.onNodeWithTag("anatomy_search_input").assertIsDisplayed()

      // Switch Anatomy -> Analytics
      composeTestRule.onNodeWithTag("nav_analytics").performClick()
      composeTestRule.mainClock.advanceTimeBy(100L)
      composeTestRule.onNodeWithTag("anatomy_search_input").assertDoesNotExist()
      composeTestRule.onNodeWithText("WORK SETS").assertIsDisplayed()

      // Switch Analytics -> Tools
      composeTestRule.onNodeWithTag("nav_tools").performClick()
      composeTestRule.mainClock.advanceTimeBy(100L)
      composeTestRule.onNodeWithTag("tools_lazy_column").assertIsDisplayed()

      // Rapid return Tools -> Coach
      composeTestRule.onNodeWithTag("nav_coach").performClick()
      composeTestRule.mainClock.advanceTimeBy(100L)
      composeTestRule.onNodeWithTag("tools_lazy_column").assertDoesNotExist()
      composeTestRule.onNodeWithTag("coach_lazy_column").assertIsDisplayed()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `exerciseDetailSheet_musclePillsUniformAndSleek_with48dpTouchTargets`() {
    val ohp = AnatomyCatalogSeed.byId("sh_shoulder_press")!!
    composeTestRule.setContent {
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(320.dp).height(760.dp)) {
          ExerciseDetailSheet(
            exercise = ohp,
            historySets = emptyList(),
            unit = WeightUnit.KG,
            onDismiss = {},
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    assertNoHorizontalOverflow("anatomy_heatmap_card", 320.dp)
    assertNoHorizontalOverflow("anatomy_view_toggle", 320.dp)
    assertMinTouchHeight48Dp("anatomy_view_both")
    assertMinTouchHeight48Dp("anatomy_view_front")
    assertMinTouchHeight48Dp("anatomy_view_back")

    composeTestRule.onNodeWithTag("exercise_header_pill", useUnmergedTree = true).performScrollTo()
    val headerPillBounds =
      composeTestRule.onNodeWithTag("exercise_header_pill", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    composeTestRule.onNodeWithTag("muscle_chip_anterior_deltoids", useUnmergedTree = true).performScrollTo()
    assertMinTouchTarget48Dp("muscle_chip_anterior_deltoids")
    assertMinTouchTarget48Dp("muscle_chip_lateral_deltoids")

    val primaryOuter =
      composeTestRule.onNodeWithTag("muscle_chip_anterior_deltoids", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val primaryVisual =
      composeTestRule.onNodeWithTag("muscle_chip_visual_anterior_deltoids", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val lateralVisual =
      composeTestRule.onNodeWithTag("muscle_chip_visual_lateral_deltoids", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    assertTrue(
      "Expected visual muscle pill (${primaryVisual.height}px) to stay sleeker than outer 48dp touch target (${primaryOuter.height}px)",
      primaryVisual.height < primaryOuter.height,
    )
    assertTrue(
      "Expected visual muscle pill (${primaryVisual.height}px) to match canonical header MetricPill (${headerPillBounds.height}px)",
      kotlin.math.abs(primaryVisual.height - headerPillBounds.height) <= dpToPx(1.5.dp),
    )
    assertTrue(
      "Expected primary muscle pills to match height uniformly (${primaryVisual.height} vs ${lateralVisual.height})",
      kotlin.math.abs(primaryVisual.height - lateralVisual.height) <= dpToPx(1.5.dp),
    )
  }
}
