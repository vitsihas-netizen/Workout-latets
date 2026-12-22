package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WarmupRecommendation
import com.example.domain.model.WarmupStep
import com.example.domain.model.WeightUnit
import com.example.ui.components.AnatomyDiagramCanvas
import com.example.ui.components.PlateCalculatorSheet
import com.example.ui.components.RestTimerBanner
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.logger.ActiveExerciseCard
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.viewmodel.ActiveExerciseBlock
import com.example.ui.viewmodel.MainDashboardState
import com.example.ui.viewmodel.PlateSheetConfig
import com.example.ui.viewmodel.RestTimerState
import com.example.ui.viewmodel.WorkoutViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * End-to-end Motion Design, Choreography & Temporal Pacing verification across every animated
 * surface in the app:
 * 1. Bottom Navigation peer tabs (Today / Anatomy / Analytics / Tools) — rapid bursts & <100ms cut
 * 2. Active Workout Logger overlay — crisp open & minimize under 200ms
 * 3. Mesocycle Hero drawers — calendar day inspector & plan options under 200ms
 * 4. Readiness Check-In drawer — expand & collapse under 220ms
 * 5. ActiveExerciseCard — exercise collapse/expand & warm-up banner dismiss under 200ms
 * 6. RestTimerBanner — slide-up entry & dismissal under 200ms
 * 7. AnatomyDiagramCanvas — selected muscle inspector & Front/Back view toggles under 200ms
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-420dpi")
class MotionChoreographyTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `bottomNavigation_rapidMultiTabBurst_zeroGhostingAndInstantStateSync`() {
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
      // Rapid tap burst simulating quick bottom-bar scanning: Coach -> Today -> Anatomy -> Analytics -> Tools -> Coach
      composeTestRule.onNodeWithTag("nav_today").performClick()
      composeTestRule.mainClock.advanceTimeBy(64L)
      composeTestRule.onNodeWithTag("coach_lazy_column").assertDoesNotExist()
      composeTestRule.onNodeWithTag("today_lazy_column").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_anatomy").performClick()
      composeTestRule.mainClock.advanceTimeBy(64L)
      composeTestRule.onNodeWithTag("today_lazy_column").assertDoesNotExist()
      composeTestRule.onNodeWithTag("anatomy_search_input").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_analytics").performClick()
      composeTestRule.mainClock.advanceTimeBy(64L)
      composeTestRule.onNodeWithTag("anatomy_search_input").assertDoesNotExist()
      composeTestRule.onNodeWithText("WORK SETS").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_tools").performClick()
      composeTestRule.mainClock.advanceTimeBy(64L)
      composeTestRule.onNodeWithTag("tools_lazy_column").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_analytics").performClick()
      composeTestRule.mainClock.advanceTimeBy(64L)
      composeTestRule.onNodeWithTag("tools_lazy_column").assertDoesNotExist()
      composeTestRule.onNodeWithText("WORK SETS").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_coach").performClick()
      composeTestRule.mainClock.advanceTimeBy(64L)
      composeTestRule.onNodeWithTag("coach_lazy_column").assertIsDisplayed()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `activeLoggerOverlay_opensAndMinimizesWithin200ms`() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        val vm = androidx.lifecycle.viewmodel.compose.viewModel<WorkoutViewModel>()
        AnatomyFlowRoot(vm = vm)
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_today").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("start_chest_btn"))
    composeTestRule.onNodeWithTag("start_chest_btn").performClick()
    composeTestRule.waitUntil(timeoutMillis = 10_000L) {
      composeTestRule.onAllNodes(hasTestTag("logger_back_btn")).fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.waitForIdle()

    // Minimize once so Resume card is ready on Today, then strictly measure overlay open/close timing
    composeTestRule.onNodeWithTag("logger_back_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("resume_workout_btn"))

    composeTestRule.mainClock.autoAdvance = false
    try {
      composeTestRule.onNodeWithTag("resume_workout_btn").performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      composeTestRule.onNodeWithTag("logger_back_btn").assertIsDisplayed()
      composeTestRule.onNodeWithTag("finish_workout_btn").assertIsDisplayed()

      // Minimize back to Today -> overlay must exit within 180ms
      composeTestRule.onNodeWithTag("logger_back_btn").performClick()
      composeTestRule.mainClock.advanceTimeBy(180L)
      composeTestRule.onNodeWithTag("logger_back_btn").assertDoesNotExist()
      composeTestRule.onNodeWithTag("today_lazy_column").assertIsDisplayed()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `mesocycleHeroAndReadinessDrawers_openAndCloseWithin220ms`() {
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val startMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val weekDays =
      MesocycleCalendarEngine.buildWeekStripDays(
        startMondayEpochDay = startMonday,
        weekNumber = 1,
        todayEpochDay = today,
        sessions = emptyList(),
        readinessHistory = emptyList(),
      )

    composeTestRule.setContent {
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(360.dp).height(760.dp)) {
          TodayScreen(
            dashboard =
              MainDashboardState(
                todayEpochDay = today,
                yesterdayEpochDay = today - 1L,
                startMondayEpochDay = startMonday,
                currentWeekMondayEpochDay = startMonday,
                inspectedWeekMondayEpochDay = startMonday,
                actualCurrentWeek = 1,
                inspectedWeek = 1,
                inspectedRawWeek = 1,
                weekDays = weekDays,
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

    composeTestRule.waitForIdle()
    composeTestRule.mainClock.autoAdvance = false
    try {
      // 1. Calendar Day Inspector open/close <= 200ms
      composeTestRule.onNodeWithTag("calendar_day_today").performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      composeTestRule.onNodeWithTag("day_detail_inspector").assertIsDisplayed()

      composeTestRule.onNodeWithText("Close").performClick()
      composeTestRule.mainClock.advanceTimeBy(180L)
      composeTestRule.onNodeWithTag("day_detail_inspector").assertDoesNotExist()

      // 2. Plan & Deload Drawer open/close <= 200ms
      composeTestRule.onNodeWithTag("adjust_plan_btn").performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      composeTestRule.onNodeWithTag("manual_deload_switch").assertIsDisplayed()

      composeTestRule.onNodeWithTag("adjust_plan_btn").performClick()
      composeTestRule.mainClock.advanceTimeBy(180L)
      composeTestRule.onNodeWithTag("manual_deload_switch").assertDoesNotExist()

      // 3. Morning Readiness Editor Drawer open/close <= 220ms (align Readiness item to top of LazyColumn)
      composeTestRule.mainClock.autoAdvance = true
      composeTestRule.onNodeWithTag("today_lazy_column")
        .performScrollToIndex(2)
      composeTestRule.waitForIdle()
      composeTestRule.mainClock.autoAdvance = false

      composeTestRule.onNodeWithTag("toggle_readiness_btn").performClick()
      composeTestRule.mainClock.advanceTimeBy(220L)
      composeTestRule.onNodeWithTag("save_readiness_btn").assertIsDisplayed()

      composeTestRule.onNodeWithTag("toggle_readiness_btn").performClick()
      composeTestRule.mainClock.advanceTimeBy(190L)
      composeTestRule.onNodeWithTag("save_readiness_btn").assertDoesNotExist()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `activeExerciseCard_collapseAndWarmupDismiss_settleWithin200ms`() {
    val bench = AnatomyCatalogSeed.byId("ch_flat_db_press")!!
    val presc =
      PeriodizationEngine.computePrescription(
        exercise = bench,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 1,
        totalWeeks = 6,
        manualDeloadActive = false,
        lastBestWeightKg = 40.0,
        lastAvgReps = 10.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.KG,
      )

    composeTestRule.setContent {
      var dismissed by remember { mutableStateOf(false) }
      val block =
        ActiveExerciseBlock(
          exercise = bench,
          prescription = presc,
          lastSessionGhost = "Last: 40 kg × 10",
          sets = listOf(ActiveSetDraft("s1", bench.id, 1, SetType.WORKING, 40.0, 10, 2, "2-0-1-0", false)),
          warmupRecommendation =
            WarmupRecommendation(
              isNeeded = true,
              recommendedCount = 1,
              steps = listOf(WarmupStep("Ramp 1", 50, 20.0, 8, "20 kg")),
              reason = "Joint prep before top sets",
              progressionContext = "Working weight 40 kg",
            ),
          warmupsDismissed = dismissed,
        )
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(360.dp).height(760.dp)) {
          ActiveExerciseCard(
            block = block,
            prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
            onOpenDetail = {},
            onOpenPlateSheet = {},
            onOpenTempoPicker = {},
            onUpdateWeightDisplay = { _, _ -> },
            onUpdateReps = { _, _ -> },
            onUpdateRir = { _, _ -> },
            onCycleSetType = {},
            onToggleComplete = {},
            onAddSet = {},
            onRemoveSet = {},
            onApplyWarmupSuggestion = {},
            onDismissWarmupSuggestion = { dismissed = true },
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.mainClock.autoAdvance = false
    try {
      // Dismiss warmup suggestion settles cleanly under 190ms
      composeTestRule.onNodeWithTag("warmup_suggestion_${bench.id}").assertIsDisplayed()
      composeTestRule.onNodeWithTag("dismiss_warmup_${bench.id}").performClick()
      composeTestRule.mainClock.advanceTimeBy(190L)
      composeTestRule.onNodeWithTag("warmup_suggestion_${bench.id}").assertDoesNotExist()

      // Collapse and re-expand exercise card settles under 190ms
      composeTestRule.onNodeWithTag("collapse_exercise_${bench.id}").performClick()
      composeTestRule.mainClock.advanceTimeBy(190L)
      composeTestRule.onNodeWithTag("complete_set_${bench.id}_1").assertDoesNotExist()

      composeTestRule.onNodeWithTag("collapse_exercise_${bench.id}").performClick()
      composeTestRule.mainClock.advanceTimeBy(190L)
      composeTestRule.onNodeWithTag("complete_set_${bench.id}_1").assertIsDisplayed()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `restTimerBanner_and_anatomyInspector_enterAndExitWithin200ms`() {
    composeTestRule.setContent {
      var showTimer by remember { mutableStateOf(false) }
      var selectedRegion by remember { mutableStateOf<String?>(null) }
      AnatomyFlowTheme {
        androidx.compose.foundation.layout.Column(
          modifier = Modifier.width(360.dp).height(900.dp)
        ) {
          androidx.compose.material3.Button(
            onClick = { showTimer = true },
            modifier = Modifier.testTag("test_show_timer"),
          ) {
            androidx.compose.material3.Text("Show Timer")
          }
          androidx.compose.material3.Button(
            onClick = { selectedRegion = if (selectedRegion == null) "delt_anterior" else null },
            modifier = Modifier.testTag("test_toggle_region"),
          ) {
            androidx.compose.material3.Text("Toggle Muscle")
          }
          RestTimerBanner(
            state =
              RestTimerState(
                isVisible = showTimer,
                isRunning = showTimer,
                totalSeconds = 90,
                remainingSeconds = 75,
                exerciseName = "Incline Press",
              ),
            onAdjustSeconds = {},
            onSkip = { showTimer = false },
          )
          AnatomyDiagramCanvas(
            primaryMuscles = listOf("Anterior Deltoid"),
            secondaryMuscles = emptyList(),
            selectedRegionId = selectedRegion,
            onSelectRegion = { selectedRegion = it },
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.mainClock.autoAdvance = false
    try {
      // 1. RestTimerBanner enter <= 200ms, dismiss <= 170ms
      composeTestRule.onNodeWithTag("test_show_timer").performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      composeTestRule.onNodeWithTag("rest_skip_button").assertIsDisplayed()

      composeTestRule.onNodeWithTag("rest_skip_button").performClick()
      composeTestRule.mainClock.advanceTimeBy(170L)
      composeTestRule.onNodeWithTag("rest_skip_button").assertDoesNotExist()

      // 2. Anatomy muscle inspector enter <= 200ms, exit <= 170ms
      composeTestRule.onNodeWithTag("test_toggle_region").performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      composeTestRule.onNodeWithTag("selected_muscle_inspector").assertIsDisplayed()

      composeTestRule.onNodeWithTag("test_toggle_region").performClick()
      composeTestRule.mainClock.advanceTimeBy(170L)
      composeTestRule.onNodeWithTag("selected_muscle_inspector").assertDoesNotExist()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `plateCalculatorSheet_opensWithin180ms_andDismissesWithin160ms`() {
    composeTestRule.setContent {
      var showSheet by remember { mutableStateOf(false) }
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(360.dp).height(760.dp)) {
          androidx.compose.material3.Button(
            onClick = { showSheet = true },
            modifier = Modifier.testTag("test_open_plate_sheet"),
          ) {
            androidx.compose.material3.Text("Open Plate Sheet")
          }
          if (showSheet) {
            PlateCalculatorSheet(
              config = PlateSheetConfig(initialWeightDisplay = 125.0, barWeightDisplay = 20.0),
              prefs = EquipmentPreferences(weightUnit = WeightUnit.KG),
              onDismiss = { showSheet = false },
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.mainClock.autoAdvance = false
    try {
      // Open PlateCalculatorSheet -> settles cleanly within 80ms
      composeTestRule.onNodeWithTag("test_open_plate_sheet").performClick()
      composeTestRule.mainClock.advanceTimeBy(80L)
      composeTestRule.onNodeWithTag("plate_tab_loader").assertIsDisplayed()
      composeTestRule.onNodeWithTag("plate_tab_warmup").assertIsDisplayed()

      // Switch to Warm-Up tab instantaneously & swipe drag handle down to dismiss within 80ms
      composeTestRule.onNodeWithTag("plate_tab_warmup").performClick()
      composeTestRule.mainClock.advanceTimeBy(80L)
      composeTestRule.onNodeWithText("Progressive Warm-Up Pyramid").assertExists()

      composeTestRule.onNodeWithTag("modal_sheet_drag_handle").performTouchInput {
        swipeDown(startY = centerY, endY = centerY + 350f, durationMillis = 20L)
      }
      composeTestRule.mainClock.advanceTimeBy(80L)
      composeTestRule.onNodeWithTag("plate_tab_loader").assertDoesNotExist()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }
}
