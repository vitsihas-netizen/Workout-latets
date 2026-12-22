package com.example.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.SetType

internal object WorkoutRemoteViewsBuilder {

  private const val REQ_FOCUS_SET_BASE = 4120

  fun buildCollapsed(
    context: Context,
    snapshot: LiveNotificationSnapshot,
    palette: NotificationPalette,
    badgeBitmap: Bitmap?,
    title: String,
    contentText: String,
    isResting: Boolean,
    showEditor: Boolean,
    remainingSec: Int,
    logNextPendingIntent: PendingIntent,
    skipRestPendingIntent: PendingIntent,
    finishWorkoutPendingIntent: PendingIntent,
  ): RemoteViews {
    return RemoteViews(context.packageName, R.layout.notification_workout_collapsed).apply {
      setTextViewText(R.id.notif_collapsed_title, title)
      setTextColor(R.id.notif_collapsed_title, palette.primaryText)
      setTextViewText(R.id.notif_collapsed_subtitle, contentText)
      setTextColor(R.id.notif_collapsed_subtitle, palette.secondaryText)

      if (badgeBitmap != null) {
        setViewVisibility(R.id.notif_collapsed_muscle_icon, View.VISIBLE)
        setImageViewBitmap(R.id.notif_collapsed_muscle_icon, badgeBitmap)
      } else {
        setViewVisibility(R.id.notif_collapsed_muscle_icon, View.GONE)
      }

      if (isResting) {
        val restBase = SystemClock.elapsedRealtime() + remainingSec.coerceAtLeast(0) * 1000L
        setViewVisibility(R.id.notif_collapsed_rest_chrono, View.VISIBLE)
        setChronometer(R.id.notif_collapsed_rest_chrono, restBase, null, true)
        setChronometerCountDown(R.id.notif_collapsed_rest_chrono, true)
        setTextColor(R.id.notif_collapsed_rest_chrono, palette.accentColor)
        setInt(R.id.notif_collapsed_action_bg, "setColorFilter", palette.accentColor)
        setTextViewText(R.id.notif_collapsed_action_text, "Skip")
        setTextColor(R.id.notif_collapsed_action_text, Color.WHITE)
        setOnClickPendingIntent(R.id.notif_collapsed_action_container, skipRestPendingIntent)
      } else if (showEditor) {
        setViewVisibility(R.id.notif_collapsed_rest_chrono, View.GONE)
        setInt(R.id.notif_collapsed_action_bg, "setColorFilter", palette.ctaBg)
        setTextViewText(
          R.id.notif_collapsed_action_text,
          if (snapshot.currentSetIsCompleted) "✓ Save" else "✓ Log",
        )
        setTextColor(R.id.notif_collapsed_action_text, palette.ctaText)
        setOnClickPendingIntent(R.id.notif_collapsed_action_container, logNextPendingIntent)
      } else {
        setViewVisibility(R.id.notif_collapsed_rest_chrono, View.GONE)
        setInt(R.id.notif_collapsed_action_bg, "setColorFilter", palette.ctaBg)
        setTextViewText(R.id.notif_collapsed_action_text, "Save")
        setTextColor(R.id.notif_collapsed_action_text, palette.ctaText)
        setOnClickPendingIntent(R.id.notif_collapsed_action_container, finishWorkoutPendingIntent)
      }
    }
  }

  fun buildExpanded(
    context: Context,
    snapshot: LiveNotificationSnapshot,
    palette: NotificationPalette,
    badgeBitmap: Bitmap?,
    safeCompletedSets: Int,
    safeTotalSets: Int,
    isResting: Boolean,
    showEditor: Boolean,
    remainingSec: Int,
    actions: ExpandedActionIntents,
  ): RemoteViews {
    val views = RemoteViews(context.packageName, R.layout.notification_workout_expanded)

    bindHeader(views, snapshot, palette, badgeBitmap, showEditor, actions)
    bindProgressBar(views, palette, safeCompletedSets, safeTotalSets)
    bindRestBanner(views, palette, isResting, remainingSec, actions)
    if (showEditor) {
      bindEditorSection(views, snapshot, palette, actions)
    } else {
      bindDoneBanner(views, palette, actions)
    }
    bindSetTimelineStrip(context, views, snapshot, palette, actions)

    return views
  }

  private fun bindHeader(
    views: RemoteViews,
    snapshot: LiveNotificationSnapshot,
    palette: NotificationPalette,
    badgeBitmap: Bitmap?,
    showEditor: Boolean,
    actions: ExpandedActionIntents,
  ) {
    if (badgeBitmap != null) {
      views.setViewVisibility(R.id.notif_muscle_badge, View.VISIBLE)
      views.setImageViewBitmap(R.id.notif_muscle_badge, badgeBitmap)
    } else {
      views.setViewVisibility(R.id.notif_muscle_badge, View.GONE)
    }

    val exTitle =
      if (showEditor) {
        snapshot.currentExerciseName.ifBlank { "${snapshot.muscleGroup?.displayName ?: "Workout"} Session" }
      } else {
        "${snapshot.muscleGroup?.displayName ?: "Workout"} Complete"
      }
    views.setTextViewText(R.id.notif_exercise_title, exTitle)
    views.setTextColor(R.id.notif_exercise_title, palette.primaryText)

    val setPart =
      if (showEditor && snapshot.currentExerciseSetNumber > 0 && snapshot.currentExerciseTotalSets > 0) {
        val prefix = if (snapshot.currentSetIsCompleted) "✓ Set " else "Set "
        "$prefix${snapshot.currentExerciseSetNumber}/${snapshot.currentExerciseTotalSets} • "
      } else {
        ""
      }
    views.setTextViewText(R.id.notif_session_meta, "${setPart}${snapshot.totalTonnageDisplay}")
    views.setTextColor(R.id.notif_session_meta, palette.secondaryText)

    val showExerciseSwitcher = snapshot.hasMultipleExercises || snapshot.hasMultipleIncompleteExercises
    if (showExerciseSwitcher) {
      views.setViewVisibility(R.id.notif_btn_prev_ex, View.VISIBLE)
      views.setViewVisibility(R.id.notif_btn_next_ex, View.VISIBLE)
      views.setInt(R.id.notif_btn_prev_ex_bg, "setColorFilter", palette.stepperBtnBg)
      views.setInt(R.id.notif_btn_next_ex_bg, "setColorFilter", palette.stepperBtnBg)
      views.setInt(R.id.notif_btn_prev_ex_icon, "setColorFilter", palette.primaryText)
      views.setInt(R.id.notif_btn_next_ex_icon, "setColorFilter", palette.primaryText)
      views.setOnClickPendingIntent(R.id.notif_btn_prev_ex, actions.prevExercise)
      views.setOnClickPendingIntent(R.id.notif_btn_next_ex, actions.nextExercise)
    } else {
      views.setViewVisibility(R.id.notif_btn_prev_ex, View.GONE)
      views.setViewVisibility(R.id.notif_btn_next_ex, View.GONE)
    }
  }

  private fun bindProgressBar(
    views: RemoteViews,
    palette: NotificationPalette,
    safeCompletedSets: Int,
    safeTotalSets: Int,
  ) {
    val pct = ((safeCompletedSets * 100f) / safeTotalSets.coerceAtLeast(1)).toInt().coerceIn(0, 100)
    views.setProgressBar(R.id.notif_progress_bar, 100, pct, false)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      views.setColorStateList(
        R.id.notif_progress_bar,
        "setProgressTintList",
        ColorStateList.valueOf(palette.accentColor),
      )
    }
  }

  private fun bindRestBanner(
    views: RemoteViews,
    palette: NotificationPalette,
    isResting: Boolean,
    remainingSec: Int,
    actions: ExpandedActionIntents,
  ) {
    if (!isResting) {
      views.setViewVisibility(R.id.notif_rest_banner, View.GONE)
      return
    }
    views.setViewVisibility(R.id.notif_rest_banner, View.VISIBLE)
    views.setInt(R.id.notif_rest_banner_bg, "setColorFilter", palette.restBannerBg)
    views.setInt(R.id.notif_rest_icon, "setColorFilter", palette.restBannerText)
    views.setTextColor(R.id.notif_rest_label, palette.restBannerText)
    val restBase = SystemClock.elapsedRealtime() + remainingSec.coerceAtLeast(0) * 1000L
    views.setChronometer(R.id.notif_rest_chronometer, restBase, null, true)
    views.setChronometerCountDown(R.id.notif_rest_chronometer, true)
    views.setTextColor(R.id.notif_rest_chronometer, palette.restBannerText)

    views.setInt(R.id.notif_btn_sub_15s_bg, "setColorFilter", palette.stepperBtnBg)
    views.setTextColor(R.id.notif_btn_sub_15s_txt, palette.primaryText)
    views.setOnClickPendingIntent(R.id.notif_btn_sub_15s, actions.sub15s)

    views.setInt(R.id.notif_btn_add_30s_bg, "setColorFilter", palette.stepperBtnBg)
    views.setTextColor(R.id.notif_btn_add_30s_txt, palette.primaryText)
    views.setOnClickPendingIntent(R.id.notif_btn_add_30s, actions.add30s)

    views.setInt(R.id.notif_btn_skip_rest_bg, "setColorFilter", palette.accentColor)
    views.setTextColor(R.id.notif_btn_skip_rest_txt, Color.WHITE)
    views.setOnClickPendingIntent(R.id.notif_btn_skip_rest, actions.skipRest)
  }

  private fun bindEditorSection(
    views: RemoteViews,
    snapshot: LiveNotificationSnapshot,
    palette: NotificationPalette,
    actions: ExpandedActionIntents,
  ) {
    views.setViewVisibility(R.id.notif_editor_section, View.VISIBLE)
    views.setViewVisibility(R.id.notif_done_banner, View.GONE)
    views.setInt(R.id.notif_editor_bg, "setColorFilter", palette.editorBg)

    val isWarmup = snapshot.currentSetType == SetType.WARMUP
    val setTypeColor =
      NotificationThemeResolver.setTypeBadgeColor(
        if (isWarmup) SetType.WARMUP else SetType.WORKING,
        palette.accentColor,
      )
    views.setInt(R.id.notif_btn_set_type_bg, "setColorFilter", setTypeColor)
    views.setTextViewText(R.id.notif_btn_set_type_txt, if (isWarmup) "WARM" else "WORK")
    views.setTextColor(R.id.notif_btn_set_type_txt, Color.WHITE)
    views.setOnClickPendingIntent(R.id.notif_btn_set_type, actions.cycleSetType)

    val effortText =
      if (snapshot.intensityMode == IntensityDisplayMode.RPE) {
        val rpe = (10.0 - snapshot.currentSetRir).coerceIn(5.0, 10.0)
        "RPE ${rpe.toInt()}"
      } else {
        "${snapshot.currentSetRir} RIR"
      }
    views.setInt(R.id.notif_btn_rir_bg, "setColorFilter", palette.rirPillBg)
    views.setTextViewText(R.id.notif_btn_rir_txt, effortText)
    views.setTextColor(R.id.notif_btn_rir_txt, palette.rirPillText)
    views.setOnClickPendingIntent(R.id.notif_btn_rir, actions.cycleRir)

    if (snapshot.currentSetIsCompleted) {
      views.setViewVisibility(R.id.notif_btn_add_warmup, View.GONE)
      views.setViewVisibility(R.id.notif_btn_unlog, View.VISIBLE)
      views.setInt(R.id.notif_btn_unlog_bg, "setColorFilter", palette.rirPillBg)
      views.setTextColor(R.id.notif_btn_unlog_txt, palette.rirPillText)
      views.setOnClickPendingIntent(R.id.notif_btn_unlog, actions.unlogSet)
    } else {
      views.setViewVisibility(R.id.notif_btn_add_warmup, View.VISIBLE)
      views.setViewVisibility(R.id.notif_btn_unlog, View.GONE)
      views.setInt(R.id.notif_btn_add_warmup_bg, "setColorFilter", palette.warmupPillBg)
      views.setInt(R.id.notif_btn_add_warmup_icon, "setColorFilter", palette.warmupPillText)
      views.setTextColor(R.id.notif_btn_add_warmup_txt, palette.warmupPillText)
      views.setTextViewText(R.id.notif_btn_add_warmup_txt, "+Warm")
      views.setOnClickPendingIntent(R.id.notif_btn_add_warmup, actions.addWarmup)
    }

    views.setInt(R.id.notif_btn_log_set_bg, "setColorFilter", palette.ctaBg)
    views.setInt(R.id.notif_btn_log_set_icon, "setColorFilter", palette.ctaText)
    views.setTextViewText(
      R.id.notif_btn_log_set_txt,
      if (snapshot.currentSetIsCompleted) "SAVE" else "LOG",
    )
    views.setTextColor(R.id.notif_btn_log_set_txt, palette.ctaText)
    views.setOnClickPendingIntent(R.id.notif_btn_log_set, actions.logNext)

    views.setInt(R.id.notif_weight_stepper_bg, "setColorFilter", palette.stepperBg)
    views.setInt(R.id.notif_btn_weight_dec_bg, "setColorFilter", palette.stepperBtnBg)
    views.setInt(R.id.notif_btn_weight_inc_bg, "setColorFilter", palette.stepperBtnBg)
    views.setTextColor(R.id.notif_btn_weight_dec_txt, palette.primaryText)
    views.setTextColor(R.id.notif_btn_weight_inc_txt, palette.primaryText)
    val weightDisplayText =
      if (snapshot.currentSetWeightDisplay.isNotBlank() && snapshot.currentSetWeightDisplay != "0") {
        "${snapshot.currentSetWeightDisplay} ${snapshot.currentSetUnitSymbol}"
      } else {
        "BW / 0 ${snapshot.currentSetUnitSymbol}"
      }
    views.setTextViewText(R.id.notif_weight_value_txt, weightDisplayText)
    views.setTextColor(R.id.notif_weight_value_txt, palette.primaryText)
    views.setOnClickPendingIntent(R.id.notif_btn_weight_dec, actions.weightDec)
    views.setOnClickPendingIntent(R.id.notif_btn_weight_inc, actions.weightInc)

    views.setInt(R.id.notif_reps_stepper_bg, "setColorFilter", palette.stepperBg)
    views.setInt(R.id.notif_btn_reps_dec_bg, "setColorFilter", palette.stepperBtnBg)
    views.setInt(R.id.notif_btn_reps_inc_bg, "setColorFilter", palette.stepperBtnBg)
    views.setTextColor(R.id.notif_btn_reps_dec_txt, palette.primaryText)
    views.setTextColor(R.id.notif_btn_reps_inc_txt, palette.primaryText)
    views.setTextViewText(R.id.notif_reps_value_txt, "${snapshot.currentSetReps} reps")
    views.setTextColor(R.id.notif_reps_value_txt, palette.primaryText)
    views.setOnClickPendingIntent(R.id.notif_btn_reps_dec, actions.repsDec)
    views.setOnClickPendingIntent(R.id.notif_btn_reps_inc, actions.repsInc)
  }

  private fun bindDoneBanner(
    views: RemoteViews,
    palette: NotificationPalette,
    actions: ExpandedActionIntents,
  ) {
    views.setViewVisibility(R.id.notif_editor_section, View.GONE)
    views.setViewVisibility(R.id.notif_done_banner, View.VISIBLE)
    views.setInt(R.id.notif_btn_edit_last_bg, "setColorFilter", palette.stepperBtnBg)
    views.setTextColor(R.id.notif_btn_edit_last_txt, palette.primaryText)
    views.setOnClickPendingIntent(R.id.notif_btn_edit_last, actions.prevSet)
    views.setInt(R.id.notif_done_banner_bg, "setColorFilter", palette.ctaBg)
    views.setTextColor(R.id.notif_done_banner_txt, palette.ctaText)
    views.setOnClickPendingIntent(R.id.notif_done_save_area, actions.finishWorkout)
  }

  private fun bindSetTimelineStrip(
    context: Context,
    views: RemoteViews,
    snapshot: LiveNotificationSnapshot,
    palette: NotificationPalette,
    actions: ExpandedActionIntents,
  ) {
    val upcoming = snapshot.upcomingSets.take(3)
    if (!snapshot.showNextSetsInNotification ||
      (upcoming.isEmpty() && !snapshot.hasPrevSet && !snapshot.hasNextSet)
    ) {
      views.setViewVisibility(R.id.notif_upcoming_container, View.GONE)
      return
    }
    views.setViewVisibility(R.id.notif_upcoming_container, View.VISIBLE)

    if (snapshot.hasPrevSet) {
      views.setViewVisibility(R.id.notif_btn_prev_set, View.VISIBLE)
      views.setInt(R.id.notif_btn_prev_set_bg, "setColorFilter", palette.stepperBtnBg)
      views.setInt(R.id.notif_btn_prev_set_icon, "setColorFilter", palette.primaryText)
      views.setOnClickPendingIntent(R.id.notif_btn_prev_set, actions.prevSet)
    } else {
      views.setViewVisibility(R.id.notif_btn_prev_set, View.GONE)
    }

    if (snapshot.hasNextSet) {
      views.setViewVisibility(R.id.notif_btn_next_set, View.VISIBLE)
      views.setInt(R.id.notif_btn_next_set_bg, "setColorFilter", palette.stepperBtnBg)
      views.setInt(R.id.notif_btn_next_set_icon, "setColorFilter", palette.primaryText)
      views.setOnClickPendingIntent(R.id.notif_btn_next_set, actions.nextSet)
    } else {
      views.setViewVisibility(R.id.notif_btn_next_set, View.GONE)
    }

    val rowIds = intArrayOf(R.id.notif_upcoming_row_0, R.id.notif_upcoming_row_1, R.id.notif_upcoming_row_2)
    val cardBgIds = intArrayOf(R.id.notif_upcoming_card_bg_0, R.id.notif_upcoming_card_bg_1, R.id.notif_upcoming_card_bg_2)
    val badgeBgIds = intArrayOf(R.id.notif_upcoming_badge_bg_0, R.id.notif_upcoming_badge_bg_1, R.id.notif_upcoming_badge_bg_2)
    val badgeTxtIds = intArrayOf(R.id.notif_upcoming_badge_0, R.id.notif_upcoming_badge_1, R.id.notif_upcoming_badge_2)
    val subTxtIds = intArrayOf(R.id.notif_upcoming_sub_0, R.id.notif_upcoming_sub_1, R.id.notif_upcoming_sub_2)
    val rowTxtIds = intArrayOf(R.id.notif_upcoming_text_0, R.id.notif_upcoming_text_1, R.id.notif_upcoming_text_2)

    for (idx in 0 until 3) {
      val item = upcoming.getOrNull(idx)
      if (item == null) {
        views.setViewVisibility(rowIds[idx], View.GONE)
      } else {
        views.setViewVisibility(rowIds[idx], View.VISIBLE)
        views.setInt(cardBgIds[idx], "setColorFilter", palette.editorBg)
        val badgeColor =
          if (item.isCompleted) palette.ctaBg
          else NotificationThemeResolver.setTypeBadgeColor(item.setType, palette.accentColor)
        val badgeTextColor = if (item.isCompleted) palette.ctaText else Color.WHITE
        views.setInt(badgeBgIds[idx], "setColorFilter", badgeColor)
        views.setTextViewText(badgeTxtIds[idx], item.badgeCode)
        views.setTextColor(badgeTxtIds[idx], badgeTextColor)
        val subTextStr =
          item.compactHeader.ifBlank {
            when {
              !item.isSameExercise -> item.exerciseName
              item.isCompleted -> "Logged"
              else -> "Up Next"
            }
          }
        val loadRepsStr = item.compactLoadReps.ifBlank { item.summaryText }
        views.setTextViewText(subTxtIds[idx], subTextStr)
        views.setTextColor(subTxtIds[idx], palette.secondaryText)
        views.setTextViewText(rowTxtIds[idx], loadRepsStr)
        views.setTextColor(rowTxtIds[idx], palette.primaryText)

        val focusIntent =
          Intent(context, WorkoutNotificationActionReceiver::class.java).apply {
            action = WorkoutNotificationActionReceiver.ACTION_FOCUS_SET
            data = Uri.parse("anatomyflow://focus/$idx/${item.setLocalId}")
            putExtra(WorkoutNotificationActionReceiver.EXTRA_EXERCISE_ID, item.exerciseId)
            putExtra(WorkoutNotificationActionReceiver.EXTRA_SET_LOCAL_ID, item.setLocalId)
          }
        val focusPendingIntent =
          PendingIntent.getBroadcast(
            context,
            REQ_FOCUS_SET_BASE + idx,
            focusIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
          )
        views.setOnClickPendingIntent(rowIds[idx], focusPendingIntent)
      }
    }
  }
}

internal data class ExpandedActionIntents(
  val weightDec: PendingIntent,
  val weightInc: PendingIntent,
  val repsDec: PendingIntent,
  val repsInc: PendingIntent,
  val cycleRir: PendingIntent,
  val cycleSetType: PendingIntent,
  val addWarmup: PendingIntent,
  val unlogSet: PendingIntent,
  val logNext: PendingIntent,
  val prevSet: PendingIntent,
  val nextSet: PendingIntent,
  val prevExercise: PendingIntent,
  val nextExercise: PendingIntent,
  val sub15s: PendingIntent,
  val add30s: PendingIntent,
  val skipRest: PendingIntent,
  val finishWorkout: PendingIntent,
)
