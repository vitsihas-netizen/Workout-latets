package com.example

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.core.app.RemoteInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EquipmentPreferences
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.SetType
import com.example.notifications.InlineSetInputParser
import com.example.notifications.LiveNotificationAction
import com.example.notifications.LiveNotificationSnapshot
import com.example.notifications.LiveWorkoutCoordinator
import com.example.notifications.NotificationSetPreview
import com.example.notifications.ParsedInlineSetInput
import com.example.notifications.WorkoutLiveNotificationHelper
import com.example.notifications.WorkoutNotificationActionReceiver
import com.example.ui.screens.ToolsAndSettingsScreen
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.viewmodel.MainDashboardState
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LiveNotificationTest {

  @get:Rule val composeTestRule = createComposeRule()

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    LiveWorkoutCoordinator.resetForTests()
  }

  @Test
  fun `notification channels meet live update importance rules`() {
    WorkoutLiveNotificationHelper.ensureChannels(context)
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val liveChannel = nm.getNotificationChannel(WorkoutLiveNotificationHelper.CHANNEL_LIVE_WORKOUT)
    val restChannel = nm.getNotificationChannel(WorkoutLiveNotificationHelper.CHANNEL_REST_COMPLETE)

    assertNotEquals(NotificationManager.IMPORTANCE_MIN, liveChannel.importance)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, restChannel.importance)
  }

  @Test
  fun `inline set input parser handles weight reps rir and shorthand formats`() {
    assertEquals(
      ParsedInlineSetInput(weightDisplay = 102.5, reps = 9, rir = null),
      InlineSetInputParser.parse("102.5x9"),
    )
    assertEquals(
      ParsedInlineSetInput(weightDisplay = 100.0, reps = 8, rir = 1),
      InlineSetInputParser.parse("100 kg × 8 @ 1"),
    )
    assertEquals(
      ParsedInlineSetInput(weightDisplay = 85.0, reps = 10, rir = 2),
      InlineSetInputParser.parse("85 10 2"),
    )
    assertEquals(
      ParsedInlineSetInput(weightDisplay = null, reps = 12, rir = null),
      InlineSetInputParser.parse("12"),
    )
    assertEquals(
      ParsedInlineSetInput(weightDisplay = 95.5, reps = null, rir = null),
      InlineSetInputParser.parse("95.5kg"),
    )
    assertEquals(
      ParsedInlineSetInput(weightDisplay = null, reps = 11, rir = 1),
      InlineSetInputParser.parse("11@1"),
    )
    assertNull(InlineSetInputParser.parse("   "))
    assertNull(InlineSetInputParser.parse("bench press"))
  }

  @Test
  fun `live notification builds interactive custom console with next 3 sets and theme colors`() {
    val now = System.currentTimeMillis()
    val liftingSnapshot =
      LiveNotificationSnapshot(
        isWorkoutActive = true,
        liveNotificationsEnabled = true,
        muscleGroup = MuscleGroup.CHEST,
        workoutStartedAtMs = now - 60_000L,
        completedSets = 3,
        totalSets = 12,
        totalTonnageDisplay = "1,240 kg",
        currentExerciseId = "incline_db_press",
        currentExerciseName = "Incline Dumbbell Press",
        currentExerciseSetNumber = 2,
        currentExerciseTotalSets = 4,
        nextSetId = "set_2",
        nextSetLabel = "32.5 kg × 10 @ 2 RIR",
        nextSetQuickLogActionLabel = "✓ Log 32.5×10",
        nextSetQuickChoices = listOf("32.5×10", "32.5×11", "32.5×9", "35×10"),
        hasPendingSets = true,
        hasMultipleIncompleteExercises = true,
        restIsActive = false,
        currentSetType = SetType.WORKING,
        currentSetWeightDisplay = "32.5",
        currentSetUnitSymbol = "kg",
        currentSetReps = 10,
        currentSetRir = 2,
        upcomingSets =
          listOf(
            NotificationSetPreview(
              "incline_db_press",
              "Incline Dumbbell Press",
              "set_3",
              SetType.WORKING,
              "S3",
              "32.5 kg × 10 @ 2 RIR",
              isSameExercise = true,
              compactHeader = "2 RIR",
              compactLoadReps = "32.5 kg × 10",
            ),
            NotificationSetPreview(
              "incline_db_press",
              "Incline Dumbbell Press",
              "set_4",
              SetType.WORKING,
              "S4",
              "32.5 kg × 10 @ 2 RIR",
              isSameExercise = true,
              compactHeader = "2 RIR",
              compactLoadReps = "32.5 kg × 10",
            ),
            NotificationSetPreview(
              "cable_fly",
              "Cable Fly",
              "fly_1",
              SetType.WORKING,
              "S1",
              "Cable Fly • 15 kg × 12 @ 2 RIR",
              isSameExercise = false,
              compactHeader = "Cable Fly",
              compactLoadReps = "15 kg × 12",
            ),
          ),
        notificationTheme = NotificationThemeStyle.CRIMSON_IRON,
      )

    val liftingNotif = WorkoutLiveNotificationHelper.buildLiveNotification(context, liftingSnapshot)
    assertTrue((liftingNotif.flags and Notification.FLAG_ONGOING_EVENT) != 0)
    assertEquals(
      "Incline Dumbbell Press • Set 2/4",
      liftingNotif.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
    )
    assertNotNull("Expected collapsed custom RemoteViews", liftingNotif.contentView)
    assertNotNull("Expected expanded custom RemoteViews", liftingNotif.bigContentView)
    assertNull("DecoratedCustomViewStyle omits system largeIcon to prevent narrow horizontal squeeze", liftingNotif.getLargeIcon())
    assertEquals(1, liftingNotif.actions?.size ?: 0)
    assertEquals("Edit & Log", liftingNotif.actions[0].title.toString())
    assertNotNull(liftingNotif.actions[0].remoteInputs)
    assertTrue(
      "Do not emit redundant quick-choice boxes below the custom stepper console",
      liftingNotif.actions[0].remoteInputs!![0].choices.isNullOrEmpty(),
    )

    // Verify expanded RemoteViews inflates cleanly with custom text & 3-card Up Next strip
    val inflated = liftingNotif.bigContentView.apply(context, android.widget.FrameLayout(context))
    assertEquals(
      "32.5 kg",
      inflated.findViewById<android.widget.TextView>(R.id.notif_weight_value_txt).text.toString(),
    )
    assertEquals(
      "10 reps",
      inflated.findViewById<android.widget.TextView>(R.id.notif_reps_value_txt).text.toString(),
    )
    assertEquals(
      "WORK",
      inflated.findViewById<android.widget.TextView>(R.id.notif_btn_set_type_txt).text.toString(),
    )
    assertEquals(
      "LOG",
      inflated.findViewById<android.widget.TextView>(R.id.notif_btn_log_set_txt).text.toString(),
    )
    assertEquals(
      "Cable Fly",
      inflated.findViewById<android.widget.TextView>(R.id.notif_upcoming_sub_2).text.toString(),
    )
    assertEquals(
      "15 kg × 12",
      inflated.findViewById<android.widget.TextView>(R.id.notif_upcoming_text_2).text.toString(),
    )

    val restSnapshot =
      liftingSnapshot.copy(
        restIsActive = true,
        restExerciseName = "Incline Dumbbell Press",
        restTotalSeconds = 90,
        restEndWallMs = now + 75_000L,
      )

    val restNotif = WorkoutLiveNotificationHelper.buildLiveNotification(context, restSnapshot)
    assertTrue((restNotif.flags and Notification.FLAG_ONGOING_EVENT) != 0)
    assertEquals(
      "Rest • Incline Dumbbell Press",
      restNotif.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
    )
    val restInflated = restNotif.bigContentView.apply(context, android.widget.FrameLayout(context))
    assertEquals(
      android.view.View.VISIBLE,
      restInflated.findViewById<android.view.View>(R.id.notif_rest_banner).visibility,
    )
    assertEquals(1, restNotif.actions?.size ?: 0)
    assertEquals("Edit & Log", restNotif.actions[0].title.toString())
    assertNotNull(restNotif.actions[0].remoteInputs)

    val pastEditSnapshot =
      liftingSnapshot.copy(
        currentExerciseSetNumber = 1,
        nextSetId = "set_1",
        currentSetIsCompleted = true,
        hasPrevSet = true,
        hasNextSet = true,
        upcomingSets =
          listOf(
            NotificationSetPreview(
              "incline_db_press",
              "Incline Dumbbell Press",
              "set_0",
              SetType.WARMUP,
              "✓W1",
              "20 kg × 8 @ 4 RIR",
              isSameExercise = true,
              compactHeader = "Logged",
              compactLoadReps = "20 kg × 8",
              isCompleted = true,
            ),
            liftingSnapshot.upcomingSets[0],
            liftingSnapshot.upcomingSets[1],
          ),
      )
    val pastEditNotif = WorkoutLiveNotificationHelper.buildLiveNotification(context, pastEditSnapshot)
    assertEquals(
      "✓ Incline Dumbbell Press • Set 1/4",
      pastEditNotif.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
    )
    val pastInflated = pastEditNotif.bigContentView.apply(context, android.widget.FrameLayout(context))
    assertEquals(
      android.view.View.VISIBLE,
      pastInflated.findViewById<android.view.View>(R.id.notif_btn_unlog).visibility,
    )
    assertEquals(
      android.view.View.GONE,
      pastInflated.findViewById<android.view.View>(R.id.notif_btn_add_warmup).visibility,
    )
    assertEquals(
      "SAVE",
      pastInflated.findViewById<android.widget.TextView>(R.id.notif_btn_log_set_txt).text.toString(),
    )
    assertEquals(
      android.view.View.VISIBLE,
      pastInflated.findViewById<android.view.View>(R.id.notif_btn_prev_set).visibility,
    )
    assertEquals(
      android.view.View.VISIBLE,
      pastInflated.findViewById<android.view.View>(R.id.notif_btn_next_set).visibility,
    )
    assertEquals(
      "✓W1",
      pastInflated.findViewById<android.widget.TextView>(R.id.notif_upcoming_badge_0).text.toString(),
    )
    assertEquals(
      "Logged",
      pastInflated.findViewById<android.widget.TextView>(R.id.notif_upcoming_sub_0).text.toString(),
    )

    val doneSnapshot =
      liftingSnapshot.copy(
        completedSets = 12,
        totalSets = 12,
        hasPendingSets = false,
        currentSetIsCompleted = false,
        hasPrevSet = true,
        hasNextSet = false,
        hasMultipleIncompleteExercises = false,
        restIsActive = false,
      )
    val doneNotif = WorkoutLiveNotificationHelper.buildLiveNotification(context, doneSnapshot)
    assertEquals(2, doneNotif.actions?.size ?: 0)
    assertEquals("Save Workout", doneNotif.actions[0].title.toString())
    assertEquals("Hide", doneNotif.actions[1].title.toString())
    val doneInflated = doneNotif.bigContentView.apply(context, android.widget.FrameLayout(context))
    assertEquals(
      android.view.View.VISIBLE,
      doneInflated.findViewById<android.view.View>(R.id.notif_done_banner).visibility,
    )
    assertEquals(
      android.view.View.VISIBLE,
      doneInflated.findViewById<android.view.View>(R.id.notif_btn_edit_last).visibility,
    )
    assertEquals(
      android.view.View.VISIBLE,
      doneInflated.findViewById<android.view.View>(R.id.notif_upcoming_container).visibility,
    )
  }

  @Test
  fun `notification action receiver dispatches weight reps rir warmup focus and rest actions`() =
    runTest {
      val receiver = WorkoutNotificationActionReceiver()

      val logDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_LOG_NEXT_SET))
      assertEquals(LiveNotificationAction.LogNextSet(), logDeferred.await())

      val wIncDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_WEIGHT_INC))
      assertEquals(LiveNotificationAction.AdjustWeight(1), wIncDeferred.await())

      val wDecDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_WEIGHT_DEC))
      assertEquals(LiveNotificationAction.AdjustWeight(-1), wDecDeferred.await())

      val rIncDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_REPS_INC))
      assertEquals(LiveNotificationAction.AdjustReps(1), rIncDeferred.await())

      val rDecDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_REPS_DEC))
      assertEquals(LiveNotificationAction.AdjustReps(-1), rDecDeferred.await())

      val rirDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_CYCLE_RIR))
      assertEquals(LiveNotificationAction.CycleRir, rirDeferred.await())

      val typeDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_CYCLE_SET_TYPE))
      assertEquals(LiveNotificationAction.CycleSetType, typeDeferred.await())

      val warmupDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_ADD_WARMUP))
      assertEquals(LiveNotificationAction.AddWarmupSet, warmupDeferred.await())

      val focusDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(
        context,
        Intent(WorkoutNotificationActionReceiver.ACTION_FOCUS_SET).apply {
          putExtra(WorkoutNotificationActionReceiver.EXTRA_EXERCISE_ID, "bench")
          putExtra(WorkoutNotificationActionReceiver.EXTRA_SET_LOCAL_ID, "set_3")
        },
      )
      assertEquals(LiveNotificationAction.FocusSet("bench", "set_3"), focusDeferred.await())

      val prevSetDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_PREV_SET))
      assertEquals(LiveNotificationAction.PrevSet, prevSetDeferred.await())

      val nextSetDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_NEXT_SET))
      assertEquals(LiveNotificationAction.NextSet, nextSetDeferred.await())

      val unlogDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_UNLOG_SET))
      assertEquals(LiveNotificationAction.UnlogFocusedSet, unlogDeferred.await())

      val inlineDeferred =
        async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      val inlineIntent = Intent(WorkoutNotificationActionReceiver.ACTION_INLINE_LOG_SET)
      val remoteInput =
        RemoteInput.Builder(WorkoutLiveNotificationHelper.KEY_INLINE_LOG_INPUT).build()
      val resultsBundle =
        Bundle().apply {
          putCharSequence(WorkoutLiveNotificationHelper.KEY_INLINE_LOG_INPUT, "105x9@1")
        }
      RemoteInput.addResultsToIntent(arrayOf(remoteInput), inlineIntent, resultsBundle)
      receiver.onReceive(context, inlineIntent)
      assertEquals(
        LiveNotificationAction.LogNextSet(weightDisplayOverride = 105.0, repsOverride = 9, rirOverride = 1),
        inlineDeferred.await(),
      )

      val prevExDeferred =
        async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_PREV_EXERCISE))
      assertEquals(LiveNotificationAction.CyclePrevExercise, prevExDeferred.await())

      val nextExDeferred =
        async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_NEXT_EXERCISE))
      assertEquals(LiveNotificationAction.CycleNextExercise, nextExDeferred.await())

      val finishDeferred =
        async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_FINISH_WORKOUT))
      assertEquals(LiveNotificationAction.FinishWorkout, finishDeferred.await())

      val subDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_SUB_15S))
      assertEquals(LiveNotificationAction.AdjustRest(-15), subDeferred.await())

      val addDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_ADD_30S))
      assertEquals(LiveNotificationAction.AdjustRest(30), addDeferred.await())

      val skipDeferred = async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_SKIP_REST))
      assertEquals(LiveNotificationAction.SkipRest, skipDeferred.await())

      val dismissDeferred =
        async(start = CoroutineStart.UNDISPATCHED) { LiveWorkoutCoordinator.actions.first() }
      receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_DISMISSED))
      assertEquals(LiveNotificationAction.DismissForSession, dismissDeferred.await())
    }

  @Test
  fun `tools screen shows live notifications switch theme preview and permission button when missing`() {
    composeTestRule.setContent {
      AnatomyFlowTheme {
        ToolsAndSettingsScreen(
          dashboard =
            MainDashboardState(
              prefs = EquipmentPreferences(liveNotificationsEnabled = true),
            ),
          onOpenPlateCalculator = {},
          onSetWeightUnit = {},
          onSetBarWeight = { _, _ -> },
          onSetIntensityMode = {},
          onStartNewMesocycle = { _, _, _ -> },
          hasNotificationPermission = false,
          canPostPromotedNotifications = false,
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("live_notifications_switch"))
    composeTestRule.onNodeWithTag("live_notifications_switch").assertExists()
    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("notif_preview_card"))
    composeTestRule.onNodeWithTag("notif_preview_card").assertExists()
    composeTestRule.onNodeWithTag("tools_lazy_column")
      .performScrollToNode(hasTestTag("grant_notifications_btn"))
    composeTestRule.onNodeWithTag("grant_notifications_btn").assertExists()
  }
}
