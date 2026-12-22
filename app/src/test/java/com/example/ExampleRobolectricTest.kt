package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.ui.components.TrainingGlossaryContent
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.viewmodel.MainDashboardState
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Workout Logger", appName)
  }

  @Test
  fun `glossary row badges align with right column titles`() {
    composeTestRule.setContent {
      AnatomyFlowTheme { TrainingGlossaryContent() }
    }

    val pairs =
      listOf(
        "2-0-1-0" to "Rep Tempo (Seconds)",
        "e1RM" to "Estimated 1-Rep Max",
        "DELOAD" to "Planned Recovery Week",
      )
    val density = composeTestRule.density.density
    val tolerancePx = 3f * density

    pairs.forEach { (badge, title) ->
      val badgeBounds = composeTestRule.onNodeWithText(badge).fetchSemanticsNode().boundsInRoot
      val titleBounds = composeTestRule.onNodeWithText(title).fetchSemanticsNode().boundsInRoot
      val badgeCenterY = (badgeBounds.top + badgeBounds.bottom) / 2f
      val titleCenterY = (titleBounds.top + titleBounds.bottom) / 2f
      assertTrue(
        "Expected $badge centerY ($badgeCenterY) to align with $title centerY ($titleCenterY)",
        abs(badgeCenterY - titleCenterY) <= tolerancePx,
      )
    }
  }

  @Test
  fun `today screen renders 7-day strip with Sunday rest and expands previous-day check-in`() {
    val today = MesocycleCalendarEngine.epochDayFromMillis()
    val yesterday = today - 1L
    val startMonday = MesocycleCalendarEngine.mondayOfWeekEpochDay(today)
    val weekDays =
      MesocycleCalendarEngine.buildWeekStripDays(
        startMondayEpochDay = startMonday,
        weekNumber = 1,
        todayEpochDay = today,
        sessions = emptyList(),
        readinessHistory = emptyList(),
      )
    val yesterdayLabel = MesocycleCalendarEngine.formatDayWithDate(yesterday)

    composeTestRule.setContent {
      AnatomyFlowTheme {
        TodayScreen(
          dashboard =
            MainDashboardState(
              todayEpochDay = today,
              yesterdayEpochDay = yesterday,
              startMondayEpochDay = startMonday,
              currentWeekMondayEpochDay = startMonday,
              inspectedWeekMondayEpochDay = startMonday,
              inspectedWeekOffset = 0,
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

    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("week_strip_lazy_row").assertExists()
    composeTestRule.onNodeWithTag("open_calendar_jumper_btn").assertExists()
    composeTestRule.onNodeWithTag("jump_to_today_btn").assertExists()
    composeTestRule.onNodeWithTag("calendar_day_today").assertExists()
    composeTestRule.onNodeWithText("ACTIVE • WK 1").assertExists()

    // Verify all 3 top-row pills maintain uniform height and stay vertically aligned on 1 row
    val density = composeTestRule.density.density
    val phaseBounds = composeTestRule.onNodeWithTag("phase_pill").fetchSemanticsNode().boundsInRoot
    val activeBounds = composeTestRule.onNodeWithTag("active_week_pill").fetchSemanticsNode().boundsInRoot
    val stepperBounds = composeTestRule.onNodeWithTag("week_stepper_pill").fetchSemanticsNode().boundsInRoot
    val heightTolerancePx = 1.5f * density
    assertTrue(
      "Expected uniform top pill heights (phase=${phaseBounds.height}, active=${activeBounds.height}, stepper=${stepperBounds.height})",
      abs(phaseBounds.height - activeBounds.height) <= heightTolerancePx &&
        abs(activeBounds.height - stepperBounds.height) <= heightTolerancePx,
    )

    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("toggle_readiness_btn"))
    composeTestRule.onNodeWithTag("toggle_readiness_btn").performClick()
    composeTestRule.waitForIdle()
    val expectedPrompt = "How did $yesterdayLabel leave you feeling?"
    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasText(expectedPrompt))
    composeTestRule.onNodeWithText(expectedPrompt).assertExists()
  }

  @Test
  fun `mesocycleHeroTopBar_staysOnSingleUniformLine_acrossWeek1_Week2_Deload_and_PlanChips`() {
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

    val dashboardState =
      MainDashboardState(
        todayEpochDay = today,
        yesterdayEpochDay = today - 1L,
        startMondayEpochDay = startMonday,
        currentWeekMondayEpochDay = startMonday,
        inspectedWeekMondayEpochDay = startMonday,
        inspectedWeekOffset = 0,
        actualCurrentWeek = 1,
        inspectedWeek = 1,
        inspectedRawWeek = 1,
        weekDays = weekDays,
      )

    composeTestRule.setContent {
      AnatomyFlowTheme {
        Box(modifier = Modifier.width(360.dp).height(800.dp)) {
          TodayScreen(
            dashboard = dashboardState,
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

    val density = composeTestRule.density.density
    val rowTolerancePx = 2f * density

    fun assertTopRowUniform(weekNumber: Int, expectedActiveLabel: String) {
      composeTestRule.onNodeWithText(expectedActiveLabel).assertExists()
      val phaseBounds = composeTestRule.onNodeWithTag("phase_pill").fetchSemanticsNode().boundsInRoot
      val activeBounds = composeTestRule.onNodeWithTag("active_week_pill").fetchSemanticsNode().boundsInRoot
      val stepperBounds = composeTestRule.onNodeWithTag("week_stepper_pill").fetchSemanticsNode().boundsInRoot

      val phaseCenterY = (phaseBounds.top + phaseBounds.bottom) / 2f
      val activeCenterY = (activeBounds.top + activeBounds.bottom) / 2f
      val stepperCenterY = (stepperBounds.top + stepperBounds.bottom) / 2f

      assertTrue(
        "Week $weekNumber: phase ($phaseCenterY), active ($activeCenterY), stepper ($stepperCenterY) must sit on ONE horizontal line",
        abs(phaseCenterY - activeCenterY) <= rowTolerancePx &&
          abs(activeCenterY - stepperCenterY) <= rowTolerancePx,
      )
      assertTrue(
        "Week $weekNumber: stepper (${stepperBounds.left}) must sit to the right of active pill (${activeBounds.right})",
        stepperBounds.left >= activeBounds.right - 2f,
      )
    }

    composeTestRule.waitForIdle()
    assertTopRowUniform(weekNumber = 1, expectedActiveLabel = "ACTIVE • WK 1")

    composeTestRule.onNodeWithTag("week_next_btn").performClick()
    composeTestRule.waitForIdle()
    assertTopRowUniform(weekNumber = 2, expectedActiveLabel = "VIEW • WK 2")

    repeat(4) {
      composeTestRule.onNodeWithTag("week_next_btn").performClick()
      composeTestRule.waitForIdle()
    }
    composeTestRule.onNodeWithText("DELOAD").assertExists()
    assertTopRowUniform(weekNumber = 6, expectedActiveLabel = "VIEW • WK 6")

    // Expand Adjust Plan & Deload -> 3 periodization model chips stay in one uniform row
    composeTestRule.onNodeWithTag("adjust_plan_btn").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule
        .onAllNodes(hasTestTag("plan_model_chip_accumulating_wave"), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty()
    }
    composeTestRule.waitForIdle()
    val waveBounds = composeTestRule.onNodeWithTag("plan_model_chip_accumulating_wave", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val doubleBounds = composeTestRule.onNodeWithTag("plan_model_chip_double_progression", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    val linearBounds = composeTestRule.onNodeWithTag("plan_model_chip_linear_progression", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected all 3 model chips on same row (${waveBounds.top}, ${doubleBounds.top}, ${linearBounds.top})",
      abs(waveBounds.top - doubleBounds.top) <= rowTolerancePx &&
        abs(doubleBounds.top - linearBounds.top) <= rowTolerancePx,
    )
  }
}
