package com.example.notifications

import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.SetType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotificationSetPreview(
  val exerciseId: String,
  val exerciseName: String,
  val setLocalId: String,
  val setType: SetType,
  val badgeCode: String,
  val summaryText: String,
  val isSameExercise: Boolean = true,
  val compactHeader: String = "",
  val compactLoadReps: String = "",
  val isCompleted: Boolean = false,
)

data class LiveNotificationSnapshot(
  val isWorkoutActive: Boolean = false,
  val liveNotificationsEnabled: Boolean = true,
  val dismissedForSession: Boolean = false,
  val muscleGroup: MuscleGroup? = null,
  val workoutStartedAtMs: Long = 0L,
  val completedSets: Int = 0,
  val totalSets: Int = 0,
  val totalTonnageDisplay: String = "0 kg",
  val currentExerciseId: String = "",
  val currentExerciseName: String = "",
  val currentExerciseSetNumber: Int = 0,
  val currentExerciseTotalSets: Int = 0,
  val nextSetId: String = "",
  val nextSetLabel: String = "",
  val nextSetQuickLogActionLabel: String = "",
  val nextSetQuickChoices: List<String> = emptyList(),
  val hasPendingSets: Boolean = false,
  val currentSetIsCompleted: Boolean = false,
  val hasPrevSet: Boolean = false,
  val hasNextSet: Boolean = false,
  val hasMultipleExercises: Boolean = false,
  val hasMultipleIncompleteExercises: Boolean = false,
  val restIsActive: Boolean = false,
  val restExerciseName: String = "",
  val restTotalSeconds: Int = 90,
  val restEndWallMs: Long = 0L,
  val currentSetType: SetType = SetType.WORKING,
  val currentSetWeightDisplay: String = "0",
  val currentSetUnitSymbol: String = "kg",
  val currentSetReps: Int = 0,
  val currentSetRir: Int = 2,
  val currentSetTempo: String = "2-0-1-0",
  val intensityMode: IntensityDisplayMode = IntensityDisplayMode.RIR,
  val weightStepDisplay: String = "2.5",
  val hasWarmupSetsInExercise: Boolean = false,
  val upcomingSets: List<NotificationSetPreview> = emptyList(),
  val notificationTheme: NotificationThemeStyle = NotificationThemeStyle.OBSIDIAN_PRO,
  val showNextSetsInNotification: Boolean = true,
  val showMuscleIconInNotification: Boolean = true,
  val useCompactLiveChip: Boolean = false,
) {
  val shouldShowNotification: Boolean
    get() = isWorkoutActive && liveNotificationsEnabled && !dismissedForSession

  fun remainingRestSeconds(nowMs: Long = System.currentTimeMillis()): Int {
    if (!restIsActive || restEndWallMs <= 0L) return 0
    val diff = restEndWallMs - nowMs
    if (diff <= 0L) return 0
    return ((diff + 999L) / 1000L).toInt()
  }
}

sealed class LiveNotificationAction {
  data class AdjustRest(val deltaSeconds: Int) : LiveNotificationAction()
  data object SkipRest : LiveNotificationAction()
  data object RestTimerFinished : LiveNotificationAction()
  data object DismissForSession : LiveNotificationAction()
  data class LogNextSet(
    val weightDisplayOverride: Double? = null,
    val repsOverride: Int? = null,
    val rirOverride: Int? = null,
  ) : LiveNotificationAction()
  data class AdjustWeight(val deltaSign: Int) : LiveNotificationAction()
  data class AdjustReps(val delta: Int) : LiveNotificationAction()
  data object CycleRir : LiveNotificationAction()
  data object CycleSetType : LiveNotificationAction()
  data object AddWarmupSet : LiveNotificationAction()
  data class FocusSet(val exerciseId: String, val setLocalId: String) : LiveNotificationAction()
  data object PrevSet : LiveNotificationAction()
  data object NextSet : LiveNotificationAction()
  data object UnlogFocusedSet : LiveNotificationAction()
  data object CyclePrevExercise : LiveNotificationAction()
  data object CycleNextExercise : LiveNotificationAction()
  data object FinishWorkout : LiveNotificationAction()
  data object RefreshNotification : LiveNotificationAction()
}

data class ParsedInlineSetInput(
  val weightDisplay: Double? = null,
  val reps: Int? = null,
  val rir: Int? = null,
)

object InlineSetInputParser {
  private val WEIGHT_X_REPS_RIR =
    Regex("""^\s*(\d+(?:\.\d+)?)\s*(?:kg|lb|lbs)?\s*[x×*]\s*(\d+)\s*(?:@\s*(\d+))?\s*$""", RegexOption.IGNORE_CASE)
  private val SPACE_SEPARATED =
    Regex("""^\s*(\d+(?:\.\d+)?)\s*(?:kg|lb|lbs)?\s+(\d+)(?:\s+(?:@\s*)?(\d+))?\s*$""", RegexOption.IGNORE_CASE)
  private val REPS_AT_RIR =
    Regex("""^\s*(\d+)\s*(?:reps?|r)?\s*@\s*(\d+)\s*(?:rir)?\s*$""", RegexOption.IGNORE_CASE)
  private val WEIGHT_ONLY =
    Regex("""^\s*(\d+(?:\.\d+)?)\s*(?:kg|lb|lbs)\s*$""", RegexOption.IGNORE_CASE)
  private val DECIMAL_ONLY =
    Regex("""^\s*(\d+\.\d+)\s*$""")
  private val INT_ONLY =
    Regex("""^\s*(\d+)\s*(?:reps?|r)?\s*$""", RegexOption.IGNORE_CASE)

  fun parse(raw: CharSequence?): ParsedInlineSetInput? {
    val text = raw?.toString()?.trim().orEmpty()
    if (text.isBlank()) return null

    WEIGHT_X_REPS_RIR.matchEntire(text)?.let { m ->
      val w = m.groupValues[1].toDoubleOrNull()?.coerceAtLeast(0.0) ?: return null
      val r = m.groupValues[2].toIntOrNull()?.coerceIn(0, 200) ?: return null
      val rir = m.groupValues[3].takeIf { it.isNotBlank() }?.toIntOrNull()?.coerceIn(0, 5)
      return ParsedInlineSetInput(weightDisplay = w, reps = r, rir = rir)
    }

    SPACE_SEPARATED.matchEntire(text)?.let { m ->
      val w = m.groupValues[1].toDoubleOrNull()?.coerceAtLeast(0.0) ?: return null
      val r = m.groupValues[2].toIntOrNull()?.coerceIn(0, 200) ?: return null
      val rir = m.groupValues[3].takeIf { it.isNotBlank() }?.toIntOrNull()?.coerceIn(0, 5)
      return ParsedInlineSetInput(weightDisplay = w, reps = r, rir = rir)
    }

    REPS_AT_RIR.matchEntire(text)?.let { m ->
      val r = m.groupValues[1].toIntOrNull()?.coerceIn(0, 200) ?: return null
      val rir = m.groupValues[2].toIntOrNull()?.coerceIn(0, 5) ?: return null
      return ParsedInlineSetInput(reps = r, rir = rir)
    }

    WEIGHT_ONLY.matchEntire(text)?.let { m ->
      val w = m.groupValues[1].toDoubleOrNull()?.coerceAtLeast(0.0) ?: return null
      return ParsedInlineSetInput(weightDisplay = w)
    }

    DECIMAL_ONLY.matchEntire(text)?.let { m ->
      val w = m.groupValues[1].toDoubleOrNull()?.coerceAtLeast(0.0) ?: return null
      return ParsedInlineSetInput(weightDisplay = w)
    }

    INT_ONLY.matchEntire(text)?.let { m ->
      val r = m.groupValues[1].toIntOrNull()?.coerceIn(0, 200) ?: return null
      return ParsedInlineSetInput(reps = r)
    }

    return null
  }
}

object LiveWorkoutCoordinator {
  private val _snapshot = MutableStateFlow(LiveNotificationSnapshot())
  val snapshot: StateFlow<LiveNotificationSnapshot> = _snapshot.asStateFlow()

  private val _actions = MutableSharedFlow<LiveNotificationAction>(extraBufferCapacity = 32)
  val actions: SharedFlow<LiveNotificationAction> = _actions.asSharedFlow()

  private var lastClaimedRestEndMs: Long = 0L

  fun publishSnapshot(next: LiveNotificationSnapshot) {
    _snapshot.value = next
  }

  fun dispatchAction(action: LiveNotificationAction): Boolean {
    return _actions.tryEmit(action)
  }

  /**
   * Atomically claims rest-completion notification/haptic ownership for [restEndWallMs]
   * so the Service watchdog and ViewModel ticker never double-fire alerts.
   */
  fun tryClaimRestAlert(restEndWallMs: Long): Boolean =
    synchronized(this) {
      if (restEndWallMs <= 0L || lastClaimedRestEndMs == restEndWallMs) {
        false
      } else {
        lastClaimedRestEndMs = restEndWallMs
        true
      }
    }

  fun resetForTests() {
    synchronized(this) {
      lastClaimedRestEndMs = 0L
    }
    _snapshot.value = LiveNotificationSnapshot()
  }
}
