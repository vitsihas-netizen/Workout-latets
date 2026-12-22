package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput

class WorkoutNotificationActionReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent?) {
    when (intent?.action) {
      ACTION_LOG_NEXT_SET -> {
        WorkoutLiveNotificationHelper.cancelRestCompleteAlert(context)
        dispatchActionOrCleanup(context, LiveNotificationAction.LogNextSet())
      }
      ACTION_INLINE_LOG_SET -> {
        WorkoutLiveNotificationHelper.cancelRestCompleteAlert(context)
        val remoteResults = RemoteInput.getResultsFromIntent(intent)
        val rawText = remoteResults?.getCharSequence(WorkoutLiveNotificationHelper.KEY_INLINE_LOG_INPUT)
        val parsed = InlineSetInputParser.parse(rawText)
        if (parsed != null) {
          dispatchActionOrCleanup(
            context,
            LiveNotificationAction.LogNextSet(
              weightDisplayOverride = parsed.weightDisplay,
              repsOverride = parsed.reps,
              rirOverride = parsed.rir,
            ),
          )
        } else {
          // Re-post or cancel live notification on invalid/empty RemoteInput so inline spinner stops.
          LiveWorkoutCoordinator.dispatchAction(LiveNotificationAction.RefreshNotification)
          refreshOrCancel(context)
        }
      }
      ACTION_WEIGHT_DEC -> dispatchActionOrCleanup(context, LiveNotificationAction.AdjustWeight(-1))
      ACTION_WEIGHT_INC -> dispatchActionOrCleanup(context, LiveNotificationAction.AdjustWeight(1))
      ACTION_REPS_DEC -> dispatchActionOrCleanup(context, LiveNotificationAction.AdjustReps(-1))
      ACTION_REPS_INC -> dispatchActionOrCleanup(context, LiveNotificationAction.AdjustReps(1))
      ACTION_CYCLE_RIR -> dispatchActionOrCleanup(context, LiveNotificationAction.CycleRir)
      ACTION_CYCLE_SET_TYPE -> dispatchActionOrCleanup(context, LiveNotificationAction.CycleSetType)
      ACTION_ADD_WARMUP -> dispatchActionOrCleanup(context, LiveNotificationAction.AddWarmupSet)
      ACTION_FOCUS_SET -> {
        val exId = intent.getStringExtra(EXTRA_EXERCISE_ID).orEmpty()
        val setId = intent.getStringExtra(EXTRA_SET_LOCAL_ID).orEmpty()
        if (exId.isNotBlank() && setId.isNotBlank()) {
          dispatchActionOrCleanup(context, LiveNotificationAction.FocusSet(exId, setId))
        } else if (!LiveWorkoutCoordinator.snapshot.value.isWorkoutActive) {
          WorkoutLiveNotificationHelper.stopLiveServiceAndCancel(context)
        }
      }
      ACTION_PREV_SET -> dispatchActionOrCleanup(context, LiveNotificationAction.PrevSet)
      ACTION_NEXT_SET -> dispatchActionOrCleanup(context, LiveNotificationAction.NextSet)
      ACTION_UNLOG_SET -> dispatchActionOrCleanup(context, LiveNotificationAction.UnlogFocusedSet)
      ACTION_PREV_EXERCISE -> dispatchActionOrCleanup(context, LiveNotificationAction.CyclePrevExercise)
      ACTION_NEXT_EXERCISE -> dispatchActionOrCleanup(context, LiveNotificationAction.CycleNextExercise)
      ACTION_FINISH_WORKOUT -> {
        WorkoutLiveNotificationHelper.cancelRestCompleteAlert(context)
        dispatchActionOrCleanup(context, LiveNotificationAction.FinishWorkout)
      }
      ACTION_SUB_15S -> dispatchActionOrCleanup(context, LiveNotificationAction.AdjustRest(-15))
      ACTION_ADD_30S -> dispatchActionOrCleanup(context, LiveNotificationAction.AdjustRest(30))
      ACTION_SKIP_REST -> {
        WorkoutLiveNotificationHelper.cancelRestCompleteAlert(context)
        dispatchActionOrCleanup(context, LiveNotificationAction.SkipRest)
      }
      ACTION_HIDE_LIVE,
      ACTION_DISMISSED -> {
        LiveWorkoutCoordinator.dispatchAction(LiveNotificationAction.DismissForSession)
        WorkoutLiveNotificationHelper.stopLiveServiceAndCancel(context)
      }
    }
  }

  private fun dispatchActionOrCleanup(context: Context, action: LiveNotificationAction) {
    val delivered = LiveWorkoutCoordinator.dispatchAction(action)
    if (!delivered || !LiveWorkoutCoordinator.snapshot.value.isWorkoutActive) {
      WorkoutLiveNotificationHelper.stopLiveServiceAndCancel(context)
    }
  }

  private fun refreshOrCancel(context: Context) {
    val current = LiveWorkoutCoordinator.snapshot.value
    if (current.shouldShowNotification) {
      WorkoutLiveNotificationHelper.postLiveNotificationDirectly(context, current)
    } else {
      WorkoutLiveNotificationHelper.stopLiveServiceAndCancel(context)
    }
  }

  companion object {
    const val EXTRA_EXERCISE_ID = "extra_exercise_id"
    const val EXTRA_SET_LOCAL_ID = "extra_set_local_id"

    const val ACTION_LOG_NEXT_SET = "com.example.notifications.ACTION_LOG_NEXT_SET"
    const val ACTION_INLINE_LOG_SET = "com.example.notifications.ACTION_INLINE_LOG_SET"
    const val ACTION_WEIGHT_DEC = "com.example.notifications.ACTION_WEIGHT_DEC"
    const val ACTION_WEIGHT_INC = "com.example.notifications.ACTION_WEIGHT_INC"
    const val ACTION_REPS_DEC = "com.example.notifications.ACTION_REPS_DEC"
    const val ACTION_REPS_INC = "com.example.notifications.ACTION_REPS_INC"
    const val ACTION_CYCLE_RIR = "com.example.notifications.ACTION_CYCLE_RIR"
    const val ACTION_CYCLE_SET_TYPE = "com.example.notifications.ACTION_CYCLE_SET_TYPE"
    const val ACTION_ADD_WARMUP = "com.example.notifications.ACTION_ADD_WARMUP"
    const val ACTION_FOCUS_SET = "com.example.notifications.ACTION_FOCUS_SET"
    const val ACTION_PREV_SET = "com.example.notifications.ACTION_PREV_SET"
    const val ACTION_NEXT_SET = "com.example.notifications.ACTION_NEXT_SET"
    const val ACTION_UNLOG_SET = "com.example.notifications.ACTION_UNLOG_SET"
    const val ACTION_PREV_EXERCISE = "com.example.notifications.ACTION_PREV_EXERCISE"
    const val ACTION_NEXT_EXERCISE = "com.example.notifications.ACTION_NEXT_EXERCISE"
    const val ACTION_FINISH_WORKOUT = "com.example.notifications.ACTION_FINISH_WORKOUT"
    const val ACTION_SUB_15S = "com.example.notifications.ACTION_SUB_15S"
    const val ACTION_ADD_30S = "com.example.notifications.ACTION_ADD_30S"
    const val ACTION_SKIP_REST = "com.example.notifications.ACTION_SKIP_REST"
    const val ACTION_HIDE_LIVE = "com.example.notifications.ACTION_HIDE_LIVE"
    const val ACTION_DISMISSED = "com.example.notifications.ACTION_DISMISSED"
  }
}
