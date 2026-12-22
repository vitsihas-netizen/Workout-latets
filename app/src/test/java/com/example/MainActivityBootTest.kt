package com.example

import android.Manifest
import android.app.Application
import android.content.Intent
import android.os.Bundle
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.core.app.RemoteInput
import androidx.test.core.app.ApplicationProvider
import com.example.notifications.LiveWorkoutCoordinator
import com.example.notifications.WorkoutLiveNotificationHelper
import com.example.notifications.WorkoutLiveNotificationService
import com.example.notifications.WorkoutNotificationActionReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityBootTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `main activity launches navigates to tools and logs sets directly from notification`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("coach_lazy_column").assertExists()
    val coachTabBounds = composeTestRule.onNodeWithTag("nav_coach").fetchSemanticsNode().boundsInRoot
    val todayTabBounds = composeTestRule.onNodeWithTag("nav_today").fetchSemanticsNode().boundsInRoot
    assertTrue(
      "Expected Coach tab (${coachTabBounds.left}) to sit first before Today tab (${todayTabBounds.left})",
      coachTabBounds.left < todayTabBounds.left,
    )

    composeTestRule.onNodeWithTag("nav_tools").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("live_notifications_switch"))
    composeTestRule.onNodeWithTag("live_notifications_switch").assertExists()

    composeTestRule.onNodeWithTag("nav_today").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("today_lazy_column")
      .performScrollToNode(hasTestTag("start_chest_btn"))
    composeTestRule.onNodeWithTag("start_chest_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.waitUntil(timeoutMillis = 10_000L) {
      val nodes =
        composeTestRule.onAllNodes(hasTestTag("toggle_live_notification_btn")).fetchSemanticsNodes()
      nodes.isNotEmpty() || LiveWorkoutCoordinator.snapshot.value.isWorkoutActive
    }

    val initialSnap = LiveWorkoutCoordinator.snapshot.value
    assertTrue("Expected active workout snapshot, got $initialSnap", initialSnap.isWorkoutActive)
    assertTrue("Expected shouldShowNotification=true, got $initialSnap", initialSnap.shouldShowNotification)
    assertEquals(0, initialSnap.completedSets)
    assertTrue(initialSnap.hasPendingSets)

    val receiver = WorkoutNotificationActionReceiver()

    // 1. Adjust Weight (+2.5 kg), Reps (+1), and Add Warm-up directly from the notification
    val beforeWeight = initialSnap.currentSetWeightDisplay
    val beforeReps = initialSnap.currentSetReps
    assertTrue("Expected upcomingSets preview to be populated", initialSnap.upcomingSets.isNotEmpty())

    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_WEIGHT_INC))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.currentSetWeightDisplay != beforeWeight
    }
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_REPS_INC))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.currentSetReps == beforeReps + 1
    }
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_ADD_WARMUP))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.hasWarmupSetsInExercise
    }
    assertEquals(com.example.domain.model.SetType.WARMUP, LiveWorkoutCoordinator.snapshot.value.currentSetType)

    // 2. Log Set 1 directly from the notification (without tapping UI checkmark)
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_LOG_NEXT_SET))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.completedSets == 1
    }
    val afterQuickLog = LiveWorkoutCoordinator.snapshot.value
    assertEquals(1, afterQuickLog.completedSets)
    assertTrue("Expected rest timer to auto-start after notification log", afterQuickLog.restIsActive)

    // 3. Log Set 2 with inline RemoteInput edit ("105x9") directly from the notification
    val inlineIntent = Intent(WorkoutNotificationActionReceiver.ACTION_INLINE_LOG_SET)
    val remoteInput =
      RemoteInput.Builder(WorkoutLiveNotificationHelper.KEY_INLINE_LOG_INPUT).build()
    val results =
      Bundle().apply {
        putCharSequence(WorkoutLiveNotificationHelper.KEY_INLINE_LOG_INPUT, "105x9")
      }
    RemoteInput.addResultsToIntent(arrayOf(remoteInput), inlineIntent, results)
    receiver.onReceive(app, inlineIntent)
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.completedSets == 2
    }
    val afterInlineLog = LiveWorkoutCoordinator.snapshot.value
    assertEquals(2, afterInlineLog.completedSets)
    assertTrue(afterInlineLog.hasPrevSet)
    assertTrue(
      "Expected first strip card to show the previously logged set",
      afterInlineLog.upcomingSets.firstOrNull()?.isCompleted == true,
    )
    assertTrue(
      "Expected updated tonnage from 105x9, got ${afterInlineLog.totalTonnageDisplay}",
      afterInlineLog.totalTonnageDisplay != "0 kg",
    )

    // 4. Step back to the past completed set directly from the notification, edit reps, save, and unlog
    val activePendingSetId = afterInlineLog.nextSetId
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_PREV_SET))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.currentSetIsCompleted
    }
    val pastSnap = LiveWorkoutCoordinator.snapshot.value
    assertTrue(pastSnap.currentSetIsCompleted)
    assertEquals(9, pastSnap.currentSetReps)

    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_REPS_INC))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.currentSetReps == 10
    }

    // Tapping SAVE (ACTION_LOG_NEXT_SET on a completed set) returns to active pending set cleanly
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_LOG_NEXT_SET))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      val s = LiveWorkoutCoordinator.snapshot.value
      !s.currentSetIsCompleted && s.nextSetId == activePendingSetId
    }

    // Step back again and unlog the completed set -> completedSets decrements from 2 to 1
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_PREV_SET))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.currentSetIsCompleted
    }
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_UNLOG_SET))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      val s = LiveWorkoutCoordinator.snapshot.value
      s.completedSets == 1 && !s.currentSetIsCompleted
    }

    // 5. Cycle to Next Exercise from the notification
    val prevExId = LiveWorkoutCoordinator.snapshot.value.currentExerciseId
    receiver.onReceive(app, Intent(WorkoutNotificationActionReceiver.ACTION_NEXT_EXERCISE))
    composeTestRule.waitUntil(timeoutMillis = 5_000L) {
      composeTestRule.waitForIdle()
      LiveWorkoutCoordinator.snapshot.value.currentExerciseId != prevExId
    }
    assertNotEquals(prevExId, LiveWorkoutCoordinator.snapshot.value.currentExerciseId)

    val serviceController =
      Robolectric.buildService(
        WorkoutLiveNotificationService::class.java,
        Intent(app, WorkoutLiveNotificationService::class.java),
      )
    serviceController.create().startCommand(0, 0)
    assertTrue(WorkoutLiveNotificationService.isServiceRunning)

    composeTestRule.onNodeWithTag("toggle_live_notification_btn").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3_000L) {
      !LiveWorkoutCoordinator.snapshot.value.shouldShowNotification
    }
    assertFalse(LiveWorkoutCoordinator.snapshot.value.shouldShowNotification)
  }
}
