package com.example.ui.viewmodel

import com.example.data.local.EquipmentPreferences
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.notifications.LiveNotificationSnapshot
import com.example.notifications.NotificationSetPreview

internal object LiveNotificationSnapshotBuilder {

  fun resolveFocusedBlockAndSet(
    workout: ActiveWorkoutState,
    focusedExerciseId: String?,
    focusedSetLocalId: String?,
  ): Pair<ActiveExerciseBlock?, ActiveSetDraft?> {
    if (focusedSetLocalId != null) {
      val explicitBlock =
        workout.blocks.firstOrNull { block ->
          (focusedExerciseId == null || block.exercise.id == focusedExerciseId) &&
            block.sets.any { it.localId == focusedSetLocalId }
        } ?: workout.blocks.firstOrNull { block -> block.sets.any { it.localId == focusedSetLocalId } }
      val explicitSet = explicitBlock?.sets?.firstOrNull { it.localId == focusedSetLocalId }
      if (explicitBlock != null && explicitSet != null) {
        return explicitBlock to explicitSet
      }
    }
    val incompleteBlocks = workout.blocks.filter { block -> block.sets.any { !it.completed } }
    val currentBlock =
      incompleteBlocks.firstOrNull { it.exercise.id == focusedExerciseId }
        ?: incompleteBlocks.firstOrNull()
        ?: workout.blocks.lastOrNull()
    val pendingSet = currentBlock?.sets?.firstOrNull { !it.completed }
    return currentBlock to pendingSet
  }

  fun build(
    workout: ActiveWorkoutState?,
    rest: RestTimerState,
    prefs: EquipmentPreferences,
    dismissed: Boolean,
    focusedExerciseId: String?,
    focusedSetLocalId: String?,
  ): LiveNotificationSnapshot {
    if (workout == null) {
      return LiveNotificationSnapshot(
        isWorkoutActive = false,
        liveNotificationsEnabled = prefs.liveNotificationsEnabled,
        dismissedForSession = dismissed,
        notificationTheme = prefs.notificationTheme,
        showNextSetsInNotification = prefs.notificationShowNextSets,
        showMuscleIconInNotification = prefs.notificationShowMuscleIcon,
        useCompactLiveChip = prefs.notificationUseCompactLiveChip,
      )
    }

    val completedSets = workout.blocks.sumOf { block -> block.sets.count { it.completed } }
    val totalSets = workout.blocks.sumOf { it.sets.size }
    val totalTonnageKg =
      workout.blocks.sumOf { block ->
        block.sets.filter { it.completed && it.setType != SetType.WARMUP }.sumOf { it.weightKg * it.reps }
      }
    val tonnageDisplay = PlateAndWarmupCalculator.formatWeightFromKg(totalTonnageKg, prefs.weightUnit)
    val incompleteBlocks = workout.blocks.filter { block -> block.sets.any { !it.completed } }
    val (currentBlock, pendingSet) =
      resolveFocusedBlockAndSet(workout, focusedExerciseId, focusedSetLocalId)
    val blockTotalSets = currentBlock?.sets?.size ?: 0
    val pendingSetPosition =
      if (currentBlock != null && pendingSet != null) {
        (currentBlock.sets.indexOfFirst { it.localId == pendingSet.localId } + 1).coerceAtLeast(1)
      } else {
        blockTotalSets
      }

    val unitSymbol = prefs.weightUnit.symbol
    val nextSetWeightDisplay = formatDisplayWeight(pendingSet, prefs.weightUnit)
    val formattedWeight = PlateAndWarmupCalculator.formatNumber(nextSetWeightDisplay)
    val pendingReps = if (pendingSet == null || pendingSet.isRepsBlank) 0 else pendingSet.reps
    val warmupTag = if (pendingSet?.setType == SetType.WARMUP) "Warm-up • " else ""

    val nextSetLabel =
      if (pendingSet != null) {
        val effortSuffix =
          if (prefs.intensityMode == IntensityDisplayMode.RPE) {
            "RPE ${(10 - pendingSet.rir).coerceIn(5, 10)}"
          } else {
            "${pendingSet.rir} RIR"
          }
        if (nextSetWeightDisplay > 0.01) {
          "${warmupTag}$formattedWeight $unitSymbol × $pendingReps @ $effortSuffix"
        } else {
          "${warmupTag}$pendingReps reps @ $effortSuffix"
        }
      } else {
        "All $totalSets sets complete"
      }

    val quickLogLabel =
      if (pendingSet != null) {
        if (nextSetWeightDisplay > 0.01) {
          "✓ Log ${formattedWeight}×$pendingReps"
        } else {
          "✓ Log ${pendingReps}r"
        }
      } else {
        ""
      }

    val weightStep =
      if (prefs.weightUnit == WeightUnit.KG) prefs.notificationWeightStepKg
      else prefs.notificationWeightStepLb
    val stepLabel = PlateAndWarmupCalculator.formatNumber(weightStep)

    val quickChoices =
      if (pendingSet != null) {
        if (nextSetWeightDisplay > 0.01) {
          val bumped = PlateAndWarmupCalculator.formatNumber(nextSetWeightDisplay + weightStep)
          listOf(
            "${formattedWeight}×$pendingReps",
            "${formattedWeight}×${pendingReps + 1}",
            "${formattedWeight}×${(pendingReps - 1).coerceAtLeast(1)}",
            "${bumped}×$pendingReps",
          )
        } else {
          listOf(
            "$pendingReps",
            "${pendingReps + 1}",
            "${(pendingReps - 1).coerceAtLeast(1)}",
            "${pendingReps + 2}",
          )
        }
      } else {
        emptyList()
      }

    val flatSets = workout.blocks.flatMap { block -> block.sets.map { block to it } }
    val hasAnyPendingInWorkout = flatSets.any { !it.second.completed }
    val focusedFlatIdx =
      if (pendingSet != null) flatSets.indexOfFirst { it.second.localId == pendingSet.localId } else -1
    val hasPrevSet = if (pendingSet != null) focusedFlatIdx > 0 else flatSets.isNotEmpty()
    val hasNextSet =
      if (pendingSet != null) {
        focusedFlatIdx in 0 until flatSets.lastIndex || (pendingSet.completed && !hasAnyPendingInWorkout)
      } else {
        false
      }

    val upcomingPreviews =
      buildUpcomingPreviews(
        flatSets = flatSets,
        focusedFlatIdx = focusedFlatIdx,
        hasAnyPendingInWorkout = hasAnyPendingInWorkout,
        currentBlock = currentBlock,
        pendingSet = pendingSet,
        prefs = prefs,
        unitSymbol = unitSymbol,
      )

    val restActive = rest.isVisible && rest.isRunning && rest.restEndWallMs > 0L

    return LiveNotificationSnapshot(
      isWorkoutActive = true,
      liveNotificationsEnabled = prefs.liveNotificationsEnabled,
      dismissedForSession = dismissed,
      muscleGroup = workout.muscleGroup,
      workoutStartedAtMs = workout.startedAt,
      completedSets = completedSets,
      totalSets = totalSets,
      totalTonnageDisplay = tonnageDisplay,
      currentExerciseId = currentBlock?.exercise?.id.orEmpty(),
      currentExerciseName = currentBlock?.exercise?.name ?: workout.muscleGroup.displayName,
      currentExerciseSetNumber = pendingSetPosition,
      currentExerciseTotalSets = blockTotalSets,
      nextSetId = pendingSet?.localId.orEmpty(),
      nextSetLabel = nextSetLabel,
      nextSetQuickLogActionLabel = quickLogLabel,
      nextSetQuickChoices = quickChoices,
      hasPendingSets = hasAnyPendingInWorkout,
      currentSetIsCompleted = pendingSet?.completed == true,
      hasPrevSet = hasPrevSet,
      hasNextSet = hasNextSet,
      hasMultipleExercises = workout.blocks.size > 1,
      hasMultipleIncompleteExercises = incompleteBlocks.size > 1,
      restIsActive = restActive,
      restExerciseName = rest.exerciseName,
      restTotalSeconds = rest.totalSeconds,
      restEndWallMs = if (restActive) rest.restEndWallMs else 0L,
      currentSetType = pendingSet?.setType ?: SetType.WORKING,
      currentSetWeightDisplay = formattedWeight,
      currentSetUnitSymbol = unitSymbol,
      currentSetReps = pendingReps,
      currentSetRir = pendingSet?.rir ?: 2,
      currentSetTempo = pendingSet?.tempo ?: "2-0-1-0",
      intensityMode = prefs.intensityMode,
      weightStepDisplay = stepLabel,
      hasWarmupSetsInExercise = currentBlock?.sets?.any { it.setType == SetType.WARMUP } == true,
      upcomingSets = upcomingPreviews,
      notificationTheme = prefs.notificationTheme,
      showNextSetsInNotification = prefs.notificationShowNextSets,
      showMuscleIconInNotification = prefs.notificationShowMuscleIcon,
      useCompactLiveChip = prefs.notificationUseCompactLiveChip,
    )
  }

  private fun formatDisplayWeight(set: ActiveSetDraft?, unit: WeightUnit): Double {
    if (set == null || set.isWeightBlank || set.weightKg <= 0.01) return 0.0
    return PlateAndWarmupCalculator.roundToIncrement(
      PlateAndWarmupCalculator.kgToDisplay(set.weightKg, unit),
      0.5,
    )
  }

  private fun buildUpcomingPreviews(
    flatSets: List<Pair<ActiveExerciseBlock, ActiveSetDraft>>,
    focusedFlatIdx: Int,
    hasAnyPendingInWorkout: Boolean,
    currentBlock: ActiveExerciseBlock?,
    pendingSet: ActiveSetDraft?,
    prefs: EquipmentPreferences,
    unitSymbol: String,
  ): List<NotificationSetPreview> {
    fun toPreview(block: ActiveExerciseBlock, s: ActiveSetDraft): NotificationSetPreview {
      val isSameEx = block.exercise.id == currentBlock?.exercise?.id
      val wDisplay = formatDisplayWeight(s, prefs.weightUnit)
      val wText = if (wDisplay > 0.01) "${PlateAndWarmupCalculator.formatNumber(wDisplay)} $unitSymbol" else "BW"
      val effText =
        if (prefs.intensityMode == IntensityDisplayMode.RPE) "RPE ${(10 - s.rir).coerceIn(5, 10)}"
        else "${s.rir} RIR"
      val prefix = if (isSameEx) "" else "${block.exercise.name} • "
      val compactLoadRepsText = "$wText × ${s.reps}"
      val compactHeaderText =
        when {
          !isSameEx -> block.exercise.name
          s.completed -> "Logged"
          s.setType == SetType.WARMUP -> "Warm"
          else -> effText
        }
      val codePrefix = if (s.completed) "✓" else ""
      return NotificationSetPreview(
        exerciseId = block.exercise.id,
        exerciseName = block.exercise.name,
        setLocalId = s.localId,
        setType = s.setType,
        badgeCode = "$codePrefix${s.setType.shortCode}${s.setNumber}",
        summaryText = "$prefix$wText × ${s.reps} @ $effText",
        isSameExercise = isSameEx,
        compactHeader = compactHeaderText,
        compactLoadReps = compactLoadRepsText,
        isCompleted = s.completed,
      )
    }

    val previews = mutableListOf<NotificationSetPreview>()
    if (currentBlock != null && pendingSet != null && focusedFlatIdx >= 0) {
      if (focusedFlatIdx > 0) {
        val (prevBlock, prevSet) = flatSets[focusedFlatIdx - 1]
        previews.add(toPreview(prevBlock, prevSet))
        flatSets.drop(focusedFlatIdx + 1).take(2).forEach { (b, s) -> previews.add(toPreview(b, s)) }
      } else {
        flatSets.drop(1).take(3).forEach { (b, s) -> previews.add(toPreview(b, s)) }
      }
    } else if (!hasAnyPendingInWorkout && flatSets.isNotEmpty()) {
      flatSets.takeLast(3).forEach { (b, s) -> previews.add(toPreview(b, s)) }
    }
    return previews
  }
}
