package com.example.notifications

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class WorkoutLiveNotificationService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var observerJob: Job? = null
  private var restWatchdogJob: Job? = null
  private var foregroundStarted = false
  private var lastAlertedRestEndMs = 0L

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val current = LiveWorkoutCoordinator.snapshot.value
    // Always call startForeground() first whenever started via startForegroundService()
    // so Android never throws ForegroundServiceDidNotStartInTimeException even if we immediately stop.
    val promoted = promoteToForeground(current)
    if (!promoted ||
      !current.shouldShowNotification ||
      !WorkoutLiveNotificationHelper.hasPostNotificationsPermission(this)
    ) {
      stopForegroundAndSelf()
      return START_NOT_STICKY
    }

    isServiceRunning = true
    startObservingSnapshot()
    return START_NOT_STICKY
  }

  private fun promoteToForeground(snapshot: LiveNotificationSnapshot): Boolean {
    WorkoutLiveNotificationHelper.ensureChannels(this)
    val notification = WorkoutLiveNotificationHelper.buildLiveNotification(this, snapshot)
    val fgsType =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
      } else {
        0
      }

    return try {
      ServiceCompat.startForeground(
        this,
        WorkoutLiveNotificationHelper.NOTIFICATION_ID_LIVE,
        notification,
        fgsType,
      )
      foregroundStarted = true
      true
    } catch (_: Throwable) {
      false
    }
  }

  private fun startObservingSnapshot() {
    if (observerJob?.isActive == true) return
    observerJob =
      serviceScope.launch {
        LiveWorkoutCoordinator.snapshot.collectLatest { snapshot ->
          if (!snapshot.shouldShowNotification ||
            !WorkoutLiveNotificationHelper.hasPostNotificationsPermission(this@WorkoutLiveNotificationService)
          ) {
            stopForegroundAndSelf()
            return@collectLatest
          }

          if (!foregroundStarted) {
            if (!promoteToForeground(snapshot)) {
              stopForegroundAndSelf()
              return@collectLatest
            }
          } else {
            val notification =
              WorkoutLiveNotificationHelper.buildLiveNotification(
                this@WorkoutLiveNotificationService,
                snapshot,
              )
            runCatching {
              NotificationManagerCompat.from(this@WorkoutLiveNotificationService)
                .notify(WorkoutLiveNotificationHelper.NOTIFICATION_ID_LIVE, notification)
            }
          }

          restWatchdogJob?.cancel()
          if (snapshot.restIsActive && snapshot.restEndWallMs > 0L) {
            val targetEndMs = snapshot.restEndWallMs
            restWatchdogJob =
              launch {
                val delayMs = (targetEndMs - System.currentTimeMillis()).coerceAtLeast(0L)
                if (delayMs > 0L) {
                  delay(delayMs)
                }
                if (lastAlertedRestEndMs != targetEndMs &&
                  LiveWorkoutCoordinator.tryClaimRestAlert(targetEndMs)
                ) {
                  lastAlertedRestEndMs = targetEndMs
                  triggerRestDoneHaptic()
                  WorkoutLiveNotificationHelper.postRestCompleteAlert(
                    this@WorkoutLiveNotificationService,
                    snapshot.restExerciseName,
                  )
                  LiveWorkoutCoordinator.dispatchAction(LiveNotificationAction.RestTimerFinished)
                }
              }
          }
        }
      }
  }

  private fun stopForegroundAndSelf() {
    isServiceRunning = false
    observerJob?.cancel()
    restWatchdogJob?.cancel()
    foregroundStarted = false
    runCatching {
      ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }
    stopSelf()
  }

  private fun triggerRestDoneHaptic() {
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator?.vibrate(
          VibrationEffect.createWaveform(longArrayOf(0, 140, 90, 180), -1)
        )
      } else {
        @Suppress("DEPRECATION")
        val vib = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vib?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 140, 90, 180), -1))
        }
      }
    }
  }

  override fun onDestroy() {
    isServiceRunning = false
    observerJob?.cancel()
    restWatchdogJob?.cancel()
    serviceScope.cancel()
    super.onDestroy()
  }

  companion object {
    @Volatile var isServiceRunning: Boolean = false
  }
}
