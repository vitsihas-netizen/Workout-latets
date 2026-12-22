package com.example.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Icon
import androidx.annotation.RequiresApi
import com.example.R

/**
 * Isolated API 36 (Android 16) ProgressStyle & Promoted Ongoing Live Update builder.
 * Kept in a separate class so ART on Android 15 and below never loads or verifies
 * API-36-only classes like Notification.ProgressStyle.
 */
@RequiresApi(36)
internal object Api36NotificationHelper {

  fun canPostPromotedNotifications(context: Context): Boolean {
    val manager =
      context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
    return try {
      manager.canPostPromotedNotifications()
    } catch (_: Throwable) {
      false
    }
  }

  fun buildPromotedLiveNotificationOrNull(
    context: Context,
    channelId: String,
    title: String,
    contentText: String,
    subText: String,
    whenMs: Long,
    countdown: Boolean,
    chipShortText: String,
    progressPct: Int,
    isResting: Boolean,
    hasPendingSets: Boolean,
    hasMultipleIncompleteExercises: Boolean,
    quickLogLabel: String,
    remoteInputKey: String,
    remoteInputLabel: String,
    accentColor: Int = Color.parseColor("#059669"),
    largeIconBitmap: Bitmap? = null,
    openPendingIntent: PendingIntent,
    dismissPendingIntent: PendingIntent,
    add30PendingIntent: PendingIntent,
    skipRestPendingIntent: PendingIntent,
    hideLivePendingIntent: PendingIntent,
    logNextPendingIntent: PendingIntent,
    inlineLogPendingIntent: PendingIntent,
    nextExercisePendingIntent: PendingIntent,
    finishWorkoutPendingIntent: PendingIntent,
  ): Notification? {
    return try {
      val segmentColor =
        when {
          isResting -> Color.parseColor("#2563EB")
          !hasPendingSets -> Color.parseColor("#10B981")
          else -> accentColor
        }
      val progressStyle =
        Notification.ProgressStyle()
          .setStyledByProgress(true)
          .setProgress(progressPct)
          .setProgressSegments(
            listOf(Notification.ProgressStyle.Segment(100).setColor(segmentColor))
          )

      val builder =
        Notification.Builder(context, channelId)
          .setSmallIcon(R.drawable.ic_notification_workout)
          .apply {
            if (largeIconBitmap != null) {
              setLargeIcon(Icon.createWithBitmap(largeIconBitmap))
            }
          }
          .setColor(segmentColor)
          .setContentTitle(title)
          .setContentText(contentText)
          .setSubText(subText)
          .setContentIntent(openPendingIntent)
          .setDeleteIntent(dismissPendingIntent)
          .setOngoing(true)
          .setOnlyAlertOnce(true)
          .setCategory(Notification.CATEGORY_WORKOUT)
          .setVisibility(Notification.VISIBILITY_PUBLIC)
          .setWhen(whenMs)
          .setShowWhen(true)
          .setUsesChronometer(true)
          .setChronometerCountDown(countdown)
          .setRequestPromotedOngoing(true)
          .setShortCriticalText(chipShortText)
          .setStyle(progressStyle)

      when {
        isResting -> {
          builder.addAction(
            Notification.Action.Builder(
                null,
                context.getString(R.string.notification_action_add_30s),
                add30PendingIntent,
              )
              .build()
          )
          builder.addAction(
            Notification.Action.Builder(
                null,
                context.getString(R.string.notification_action_skip_rest),
                skipRestPendingIntent,
              )
              .build()
          )
          if (hasPendingSets) {
            builder.addAction(
              Notification.Action.Builder(
                  null,
                  context.getString(R.string.notification_action_log_next),
                  logNextPendingIntent,
                )
                .build()
            )
          } else {
            builder.addAction(
              Notification.Action.Builder(
                  null,
                  context.getString(R.string.notification_action_save_workout),
                  finishWorkoutPendingIntent,
                )
                .build()
            )
          }
        }
        hasPendingSets -> {
          builder.addAction(
            Notification.Action.Builder(
                null,
                quickLogLabel.ifBlank { context.getString(R.string.notification_action_log_next) },
                logNextPendingIntent,
              )
              .build()
          )
          val remoteInput =
            RemoteInput.Builder(remoteInputKey)
              .setLabel(remoteInputLabel)
              .build()
          builder.addAction(
            Notification.Action.Builder(
                null,
                context.getString(R.string.notification_action_edit_log),
                inlineLogPendingIntent,
              )
              .addRemoteInput(remoteInput)
              .build()
          )
          if (hasMultipleIncompleteExercises) {
            builder.addAction(
              Notification.Action.Builder(
                  null,
                  context.getString(R.string.notification_action_next_ex),
                  nextExercisePendingIntent,
                )
                .build()
            )
          } else {
            builder.addAction(
              Notification.Action.Builder(
                  null,
                  context.getString(R.string.notification_action_hide_live),
                  hideLivePendingIntent,
                )
                .build()
            )
          }
        }
        else -> {
          builder.addAction(
            Notification.Action.Builder(
                null,
                context.getString(R.string.notification_action_save_workout),
                finishWorkoutPendingIntent,
              )
              .build()
          )
          builder.addAction(
            Notification.Action.Builder(
                null,
                context.getString(R.string.notification_action_hide_live),
                hideLivePendingIntent,
              )
              .build()
          )
        }
      }
      builder.build()
    } catch (_: Throwable) {
      null
    }
  }
}
