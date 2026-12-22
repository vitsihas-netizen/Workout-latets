package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Locale

object WorkoutLiveNotificationHelper {

  const val CHANNEL_LIVE_WORKOUT = "workout_live_updates"
  const val CHANNEL_REST_COMPLETE = "rest_timer_alerts"

  const val NOTIFICATION_ID_LIVE = 4001
  const val NOTIFICATION_ID_REST_ALERT = 4002
  const val NOTIFICATION_ID_SAVED = 4003

  const val EXTRA_OPEN_ACTIVE_LOGGER = "extra_open_active_logger"
  const val KEY_INLINE_LOG_INPUT = "key_inline_log_input"

  private const val REQ_OPEN_LOGGER = 4100
  private const val REQ_ADD_30S = 4101
  private const val REQ_SKIP_REST = 4102
  private const val REQ_HIDE_LIVE = 4103
  private const val REQ_DISMISSED = 4104
  private const val REQ_REST_ALERT_OPEN = 4105
  private const val REQ_LOG_NEXT_SET = 4106
  private const val REQ_INLINE_LOG_SET = 4107
  private const val REQ_NEXT_EXERCISE = 4108
  private const val REQ_FINISH_WORKOUT = 4109
  private const val REQ_WEIGHT_DEC = 4110
  private const val REQ_WEIGHT_INC = 4111
  private const val REQ_REPS_DEC = 4112
  private const val REQ_REPS_INC = 4113
  private const val REQ_CYCLE_RIR = 4114
  private const val REQ_CYCLE_SET_TYPE = 4115
  private const val REQ_ADD_WARMUP = 4116
  private const val REQ_PREV_EXERCISE = 4117
  private const val REQ_SUB_15S = 4118
  private const val REQ_SAVED_OPEN = 4119
  private const val REQ_PREV_SET = 4130
  private const val REQ_NEXT_SET = 4131
  private const val REQ_UNLOG_SET = 4132

  fun ensureChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager =
      context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

    val liveChannel =
      NotificationChannel(
          CHANNEL_LIVE_WORKOUT,
          context.getString(R.string.notification_channel_live_name),
          NotificationManager.IMPORTANCE_DEFAULT,
        )
        .apply {
          description = context.getString(R.string.notification_channel_live_desc)
          setSound(null, null)
          enableVibration(false)
          setShowBadge(false)
          lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

    val restDoneChannel =
      NotificationChannel(
          CHANNEL_REST_COMPLETE,
          context.getString(R.string.notification_channel_rest_done_name),
          NotificationManager.IMPORTANCE_HIGH,
        )
        .apply {
          description = context.getString(R.string.notification_channel_rest_done_desc)
          enableVibration(true)
          vibrationPattern = longArrayOf(0L, 160L, 90L, 200L)
          lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

    manager.createNotificationChannel(liveChannel)
    manager.createNotificationChannel(restDoneChannel)
  }

  fun hasPostNotificationsPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return try {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
      false
    }
  }

  fun canPostPromotedNotifications(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 36) return true
    return try {
      Api36NotificationHelper.canPostPromotedNotifications(context)
    } catch (_: Throwable) {
      false
    }
  }

  fun syncLiveNotification(context: Context, snapshot: LiveNotificationSnapshot) {
    ensureChannels(context)
    if (!snapshot.shouldShowNotification || !hasPostNotificationsPermission(context)) {
      stopLiveServiceAndCancel(context)
      return
    }

    if (WorkoutLiveNotificationService.isServiceRunning) {
      postLiveNotificationDirectly(context, snapshot)
      return
    }

    val serviceIntent = Intent(context, WorkoutLiveNotificationService::class.java)
    try {
      ContextCompat.startForegroundService(context, serviceIntent)
    } catch (_: Throwable) {
      postLiveNotificationDirectly(context, snapshot)
    }
  }

  fun postLiveNotificationDirectly(context: Context, snapshot: LiveNotificationSnapshot) {
    if (!hasPostNotificationsPermission(context)) return
    ensureChannels(context)
    val notification = buildLiveNotification(context, snapshot)
    runCatching {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_LIVE, notification)
    }
  }

  fun stopLiveServiceAndCancel(context: Context) {
    if (WorkoutLiveNotificationService.isServiceRunning) {
      runCatching {
        context.stopService(Intent(context, WorkoutLiveNotificationService::class.java))
      }
    }
    runCatching {
      NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_LIVE)
      NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_REST_ALERT)
    }
  }

  fun cancelRestCompleteAlert(context: Context) {
    runCatching {
      NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_REST_ALERT)
    }
  }

  private fun broadcastActionPendingIntent(
    context: Context,
    requestCode: Int,
    actionName: String,
    mutable: Boolean = false,
  ): PendingIntent {
    val mutabilityFlag =
      if (mutable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE
      else if (mutable) 0
      else PendingIntent.FLAG_IMMUTABLE
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      Intent(context, WorkoutNotificationActionReceiver::class.java).apply { action = actionName },
      PendingIntent.FLAG_UPDATE_CURRENT or mutabilityFlag,
    )
  }

  fun buildLiveNotification(context: Context, snapshot: LiveNotificationSnapshot): Notification {
    ensureChannels(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_OPEN_ACTIVE_LOGGER, true)
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        REQ_OPEN_LOGGER,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val dismissPendingIntent =
      broadcastActionPendingIntent(context, REQ_DISMISSED, WorkoutNotificationActionReceiver.ACTION_DISMISSED)
    val add30PendingIntent =
      broadcastActionPendingIntent(context, REQ_ADD_30S, WorkoutNotificationActionReceiver.ACTION_ADD_30S)
    val sub15PendingIntent =
      broadcastActionPendingIntent(context, REQ_SUB_15S, WorkoutNotificationActionReceiver.ACTION_SUB_15S)
    val skipRestPendingIntent =
      broadcastActionPendingIntent(context, REQ_SKIP_REST, WorkoutNotificationActionReceiver.ACTION_SKIP_REST)
    val hideLivePendingIntent =
      broadcastActionPendingIntent(context, REQ_HIDE_LIVE, WorkoutNotificationActionReceiver.ACTION_HIDE_LIVE)
    val logNextPendingIntent =
      broadcastActionPendingIntent(context, REQ_LOG_NEXT_SET, WorkoutNotificationActionReceiver.ACTION_LOG_NEXT_SET)
    val inlineLogPendingIntent =
      broadcastActionPendingIntent(
        context,
        REQ_INLINE_LOG_SET,
        WorkoutNotificationActionReceiver.ACTION_INLINE_LOG_SET,
        mutable = true,
      )
    val prevExercisePendingIntent =
      broadcastActionPendingIntent(context, REQ_PREV_EXERCISE, WorkoutNotificationActionReceiver.ACTION_PREV_EXERCISE)
    val nextExercisePendingIntent =
      broadcastActionPendingIntent(context, REQ_NEXT_EXERCISE, WorkoutNotificationActionReceiver.ACTION_NEXT_EXERCISE)
    val finishWorkoutPendingIntent =
      broadcastActionPendingIntent(context, REQ_FINISH_WORKOUT, WorkoutNotificationActionReceiver.ACTION_FINISH_WORKOUT)

    val expandedActions =
      ExpandedActionIntents(
        weightDec = broadcastActionPendingIntent(context, REQ_WEIGHT_DEC, WorkoutNotificationActionReceiver.ACTION_WEIGHT_DEC),
        weightInc = broadcastActionPendingIntent(context, REQ_WEIGHT_INC, WorkoutNotificationActionReceiver.ACTION_WEIGHT_INC),
        repsDec = broadcastActionPendingIntent(context, REQ_REPS_DEC, WorkoutNotificationActionReceiver.ACTION_REPS_DEC),
        repsInc = broadcastActionPendingIntent(context, REQ_REPS_INC, WorkoutNotificationActionReceiver.ACTION_REPS_INC),
        cycleRir = broadcastActionPendingIntent(context, REQ_CYCLE_RIR, WorkoutNotificationActionReceiver.ACTION_CYCLE_RIR),
        cycleSetType = broadcastActionPendingIntent(context, REQ_CYCLE_SET_TYPE, WorkoutNotificationActionReceiver.ACTION_CYCLE_SET_TYPE),
        addWarmup = broadcastActionPendingIntent(context, REQ_ADD_WARMUP, WorkoutNotificationActionReceiver.ACTION_ADD_WARMUP),
        unlogSet = broadcastActionPendingIntent(context, REQ_UNLOG_SET, WorkoutNotificationActionReceiver.ACTION_UNLOG_SET),
        logNext = logNextPendingIntent,
        prevSet = broadcastActionPendingIntent(context, REQ_PREV_SET, WorkoutNotificationActionReceiver.ACTION_PREV_SET),
        nextSet = broadcastActionPendingIntent(context, REQ_NEXT_SET, WorkoutNotificationActionReceiver.ACTION_NEXT_SET),
        prevExercise = prevExercisePendingIntent,
        nextExercise = nextExercisePendingIntent,
        sub15s = sub15PendingIntent,
        add30s = add30PendingIntent,
        skipRest = skipRestPendingIntent,
        finishWorkout = finishWorkoutPendingIntent,
      )

    val muscleLabel = snapshot.muscleGroup?.displayName ?: "Workout"
    val safeTotalSets = snapshot.totalSets.coerceAtLeast(1)
    val safeCompletedSets = snapshot.completedSets.coerceIn(0, safeTotalSets)
    val nowMs = System.currentTimeMillis()
    val remainingSec = snapshot.remainingRestSeconds(nowMs)
    val isResting = snapshot.restIsActive && remainingSec > 0
    val hasPending = snapshot.hasPendingSets || safeCompletedSets < safeTotalSets
    val showEditor = snapshot.currentSetIsCompleted || hasPending

    val title: String
    val contentText: String
    val subText: String
    val whenMs: Long
    val countdown: Boolean
    val chipShortText: String
    val progressPct: Int

    when {
      isResting -> {
        val exTitle =
          snapshot.restExerciseName.ifBlank { snapshot.currentExerciseName.ifBlank { "Next Set" } }
        val totalRest = snapshot.restTotalSeconds.coerceAtLeast(1)
        val elapsedRest = (totalRest - remainingSec).coerceIn(0, totalRest)
        progressPct = ((elapsedRest * 100f) / totalRest).toInt().coerceIn(0, 100)
        title = "Rest • $exTitle"
        contentText =
          if (showEditor && snapshot.nextSetLabel.isNotBlank()) {
            "Up next: ${snapshot.nextSetLabel}"
          } else {
            "$safeCompletedSets/$safeTotalSets sets • ${snapshot.totalTonnageDisplay}"
          }
        subText = "$muscleLabel • $safeCompletedSets/$safeTotalSets"
        whenMs = snapshot.restEndWallMs
        countdown = true
        val mins = remainingSec / 60
        val secs = remainingSec % 60
        chipShortText = String.format(Locale.US, "%d:%02d", mins, secs)
      }
      showEditor -> {
        val exName = snapshot.currentExerciseName.ifBlank { "$muscleLabel Session" }
        val setSuffix =
          if (snapshot.currentExerciseSetNumber > 0 && snapshot.currentExerciseTotalSets > 0) {
            "Set ${snapshot.currentExerciseSetNumber}/${snapshot.currentExerciseTotalSets}"
          } else {
            "$safeCompletedSets/$safeTotalSets sets"
          }
        progressPct = ((safeCompletedSets * 100f) / safeTotalSets).toInt().coerceIn(0, 100)
        val titlePrefix = if (snapshot.currentSetIsCompleted) "✓ " else ""
        title = "$titlePrefix$exName • $setSuffix"
        contentText =
          if (snapshot.nextSetLabel.isNotBlank()) {
            "${snapshot.nextSetLabel} • ${snapshot.totalTonnageDisplay}"
          } else {
            "$safeCompletedSets/$safeTotalSets sets • ${snapshot.totalTonnageDisplay}"
          }
        subText = "$muscleLabel • $safeCompletedSets/$safeTotalSets"
        whenMs = snapshot.workoutStartedAtMs.takeIf { it > 0L } ?: nowMs
        countdown = false
        chipShortText = "$safeCompletedSets/$safeTotalSets"
      }
      else -> {
        progressPct = 100
        title = "$muscleLabel Complete • $safeCompletedSets/$safeTotalSets"
        contentText = "Total Vol: ${snapshot.totalTonnageDisplay} • Tap Save Workout"
        subText = "All Sets Done"
        whenMs = snapshot.workoutStartedAtMs.takeIf { it > 0L } ?: nowMs
        countdown = false
        chipShortText = "DONE"
      }
    }

    val quickLogLabel =
      snapshot.nextSetQuickLogActionLabel.ifBlank {
        context.getString(R.string.notification_action_log_next)
      }
    val remoteInputLabel = context.getString(R.string.notification_remote_input_label)

    val palette =
      NotificationThemeResolver.resolve(
        theme = snapshot.notificationTheme,
        muscleGroup = snapshot.muscleGroup,
        isResting = isResting,
      )
    val badgeProgressPct = ((safeCompletedSets * 100f) / safeTotalSets).toInt().coerceIn(0, 100)
    val badgeBitmap =
      if (snapshot.showMuscleIconInNotification) {
        NotificationBadgeRenderer.createMuscleProgressBadge(
          muscleGroup = snapshot.muscleGroup,
          accentColor = palette.accentColor,
          surfaceColor = palette.editorBg,
          progressPct = badgeProgressPct,
        )
      } else {
        null
      }

    if (snapshot.useCompactLiveChip && Build.VERSION.SDK_INT >= 36) {
      val promoted =
        try {
          Api36NotificationHelper.buildPromotedLiveNotificationOrNull(
            context = context,
            channelId = CHANNEL_LIVE_WORKOUT,
            title = title,
            contentText = contentText,
            subText = subText,
            whenMs = whenMs,
            countdown = countdown,
            chipShortText = chipShortText,
            progressPct = progressPct,
            isResting = isResting,
            hasPendingSets = hasPending,
            hasMultipleIncompleteExercises = snapshot.hasMultipleIncompleteExercises,
            quickLogLabel = quickLogLabel,
            remoteInputKey = KEY_INLINE_LOG_INPUT,
            remoteInputLabel = remoteInputLabel,
            accentColor = palette.accentColor,
            largeIconBitmap = badgeBitmap,
            openPendingIntent = openPendingIntent,
            dismissPendingIntent = dismissPendingIntent,
            add30PendingIntent = add30PendingIntent,
            skipRestPendingIntent = skipRestPendingIntent,
            hideLivePendingIntent = hideLivePendingIntent,
            logNextPendingIntent = logNextPendingIntent,
            inlineLogPendingIntent = inlineLogPendingIntent,
            nextExercisePendingIntent = nextExercisePendingIntent,
            finishWorkoutPendingIntent = finishWorkoutPendingIntent,
          )
        } catch (_: Throwable) {
          null
        }
      if (promoted != null) return promoted
    }

    val collapsedViews =
      WorkoutRemoteViewsBuilder.buildCollapsed(
        context = context,
        snapshot = snapshot,
        palette = palette,
        badgeBitmap = badgeBitmap,
        title = title,
        contentText = contentText,
        isResting = isResting,
        showEditor = showEditor,
        remainingSec = remainingSec,
        logNextPendingIntent = logNextPendingIntent,
        skipRestPendingIntent = skipRestPendingIntent,
        finishWorkoutPendingIntent = finishWorkoutPendingIntent,
      )

    val expandedViews =
      WorkoutRemoteViewsBuilder.buildExpanded(
        context = context,
        snapshot = snapshot,
        palette = palette,
        badgeBitmap = badgeBitmap,
        safeCompletedSets = safeCompletedSets,
        safeTotalSets = safeTotalSets,
        isResting = isResting,
        showEditor = showEditor,
        remainingSec = remainingSec,
        actions = expandedActions,
      )

    val compatBuilder =
      NotificationCompat.Builder(context, CHANNEL_LIVE_WORKOUT)
        .setSmallIcon(R.drawable.ic_notification_workout)
        .setColor(palette.systemColor)
        .setColorized(palette.useColorized)
        .setContentTitle(title)
        .setContentText(contentText)
        .setSubText(subText)
        .setStyle(NotificationCompat.DecoratedCustomViewStyle())
        .setCustomContentView(collapsedViews)
        .setCustomBigContentView(expandedViews)
        .setContentIntent(openPendingIntent)
        .setDeleteIntent(dismissPendingIntent)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .setCategory(NotificationCompat.CATEGORY_WORKOUT)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setWhen(whenMs)
        .setShowWhen(true)
        .setUsesChronometer(true)
        .setChronometerCountDown(countdown)

    val inlineInput =
      RemoteInput.Builder(KEY_INLINE_LOG_INPUT)
        .setLabel(remoteInputLabel)
        .build()

    if (showEditor) {
      val editAction =
        NotificationCompat.Action.Builder(
            R.drawable.ic_notif_edit,
            context.getString(R.string.notification_action_edit_log),
            inlineLogPendingIntent,
          )
          .addRemoteInput(inlineInput)
          .setAllowGeneratedReplies(false)
          .build()
      compatBuilder.addAction(editAction)
    } else {
      compatBuilder.addAction(
        R.drawable.ic_notif_check,
        context.getString(R.string.notification_action_save_workout),
        finishWorkoutPendingIntent,
      )
      compatBuilder.addAction(
        0,
        context.getString(R.string.notification_action_hide_live),
        hideLivePendingIntent,
      )
    }

    return compatBuilder.build()
  }

  fun postRestCompleteAlert(context: Context, exerciseName: String) {
    if (!hasPostNotificationsPermission(context)) return
    ensureChannels(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_OPEN_ACTIVE_LOGGER, true)
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        REQ_REST_ALERT_OPEN,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val nextLabel = exerciseName.ifBlank { "your next set" }
    val notification =
      NotificationCompat.Builder(context, CHANNEL_REST_COMPLETE)
        .setSmallIcon(R.drawable.ic_notification_workout)
        .setContentTitle("Rest Complete — Next Set!")
        .setContentText("Ready for $nextLabel")
        .setContentIntent(openPendingIntent)
        .setAutoCancel(true)
        .setTimeoutAfter(8000L)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()

    runCatching {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_REST_ALERT, notification)
    }
  }

  fun postWorkoutSavedConfirmation(
    context: Context,
    muscleLabel: String,
    completedSets: Int,
    tonnageDisplay: String,
    prCount: Int,
  ) {
    if (!hasPostNotificationsPermission(context)) return
    ensureChannels(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        REQ_SAVED_OPEN,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val prSuffix = if (prCount > 0) " • $prCount PR!" else ""
    val notification =
      NotificationCompat.Builder(context, CHANNEL_REST_COMPLETE)
        .setSmallIcon(R.drawable.ic_notification_workout)
        .setContentTitle("$muscleLabel Workout Saved")
        .setContentText("$completedSets sets • $tonnageDisplay$prSuffix")
        .setContentIntent(openPendingIntent)
        .setAutoCancel(true)
        .setTimeoutAfter(10_000L)
        .setCategory(NotificationCompat.CATEGORY_STATUS)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    runCatching {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SAVED, notification)
    }
  }
}
