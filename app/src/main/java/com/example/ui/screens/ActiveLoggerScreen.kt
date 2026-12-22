package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppProgressBar
import com.example.ui.components.AppTextField
import com.example.ui.components.BentoCard
import com.example.ui.components.GlossaryTopic
import com.example.ui.screens.logger.ActiveExerciseCard
import com.example.ui.screens.logger.DiscardWorkoutDialog
import com.example.ui.screens.logger.EmptyFinishDialog
import com.example.ui.screens.logger.TempoEditorDialog
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRoseSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianMutedText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.viewmodel.ActiveExerciseBlock
import com.example.ui.viewmodel.ActiveWorkoutState
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ActiveLoggerScreen(
  workout: ActiveWorkoutState,
  prefs: EquipmentPreferences,
  onNavigateBack: () -> Unit,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
  onOpenPlateCalculator: (Double, Double?, String, String) -> Unit,
  onUpdateWeightDisplay: (String, String, Double?) -> Unit,
  onUpdateReps: (String, String, Int?) -> Unit,
  onUpdateRir: (String, String, Int) -> Unit,
  onUpdateTempo: (String, String, String) -> Unit,
  onCycleSetType: (String, String) -> Unit,
  onToggleSetComplete: (String, String) -> Unit,
  onAddSet: (String, SetType) -> Unit,
  onRemoveSet: (String, String) -> Unit,
  onApplyWarmupSuggestion: (String) -> Unit = {},
  onDismissWarmupSuggestion: (String) -> Unit = {},
  onUpdateNotes: (String) -> Unit,
  onFinishWorkout: () -> Unit,
  onDiscardWorkout: () -> Unit,
  onOpenGlossary: (GlossaryTopic) -> Unit,
  isRestTimerVisible: Boolean = false,
  isLiveNotificationActive: Boolean = false,
  onToggleLiveNotification: () -> Unit = {},
  onSwapExercise: ((String) -> Unit)? = null,
  onAddExercise: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  BackHandler { onNavigateBack() }

  val haptics = LocalHapticFeedback.current
  var showDiscardConfirm by remember { mutableStateOf(false) }
  var showEmptyFinishDialog by remember { mutableStateOf(false) }
  var tempoDialogBlock by remember { mutableStateOf<ActiveExerciseBlock?>(null) }

  val completedSets =
    workout.blocks.sumOf { block -> block.sets.count { it.completed } }
  val totalSets = workout.blocks.sumOf { it.sets.size }
  val remainingSets = (totalSets - completedSets).coerceAtLeast(0)
  val estMinutesLeft = ((remainingSets * 2.2) + 0.5).toInt().coerceAtLeast(0)
  val totalTonnageKg =
    workout.blocks.sumOf { block ->
      block.sets
        .filter { it.completed && it.setType != SetType.WARMUP }
        .sumOf { it.weightKg * it.reps }
    }
  val mins = workout.elapsedSeconds / 60
  val secs = workout.elapsedSeconds % 60
  val durationText = String.format(Locale.US, "%02d:%02d", mins, secs)

  Column(modifier = modifier.fillMaxSize().background(AlabasterBackground)) {
    Surface(
      color = ObsidianSurface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier =
          Modifier.statusBarsPadding()
            .padding(start = 6.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
      ) {
        // Row 1: Spacious Session Title + Finish CTA (Discard safely separated onto Row 2)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.size(48.dp).testTag("logger_back_btn"),
            ) {
              Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Minimize workout",
                tint = OnAccentLight,
              )
            }
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = workout.sessionTitle?.let { "$it Session" } ?: "${workout.muscleGroup.displayName} Session",
                style = MaterialTheme.typography.titleMedium,
                color = OnAccentLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (remainingSets == 0 && totalSets > 0) {
                    "$durationText • All sets done • ${PlateAndWarmupCalculator.formatWeightFromKg(totalTonnageKg, prefs.weightUnit)}"
                  } else {
                    "$durationText • $completedSets/$totalSets • ~$estMinutesLeft min left"
                  },
                style = NumericTabularSmall,
                color = if (remainingSets == 0 && totalSets > 0) EmeraldSoft else ObsidianMutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          AppPrimaryButton(
            onClick = {
              if (completedSets == 0) {
                showEmptyFinishDialog = true
              } else {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onFinishWorkout()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = OnAccentLight),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier.testTag("finish_workout_btn"),
          ) {
            Text("Finish", style = MaterialTheme.typography.labelLarge, color = OnAccentLight)
          }
        }

        HorizontalDivider(
          thickness = 0.75.dp,
          color = ObsidianBorder.copy(alpha = 0.65f),
          modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 4.dp),
        )

        // Row 2: Secondary controls with full 48dp targets cleanly separated from Finish
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val isDeload = workout.blocks.firstOrNull()?.prescription?.isDeload == true
          Text(
            text = "${workout.blocks.size} exercises • ${if (isDeload) "Deload Phase" else "Working Phase"}",
            style = MaterialTheme.typography.labelMedium,
            color = if (isDeload) ObsidianMutedText else EmeraldSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onToggleLiveNotification,
              modifier = Modifier.size(48.dp).testTag("toggle_live_notification_btn"),
            ) {
              Icon(
                imageVector =
                  if (isLiveNotificationActive) Icons.Default.NotificationsActive
                  else Icons.Default.NotificationsOff,
                contentDescription =
                  if (isLiveNotificationActive) "Live notification active, tap to pause"
                  else "Enable live notification",
                tint = if (isLiveNotificationActive) EmeraldSoft else ObsidianMutedText,
              )
            }
            IconButton(
              onClick = { onOpenGlossary(GlossaryTopic.EFFORT_AND_TEMPO) },
              modifier = Modifier.size(48.dp).testTag("logger_help_btn"),
            ) {
              Icon(
                Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = "Explain RIR, Tempo, and set badges",
                tint = ObsidianMutedText,
              )
            }
            IconButton(
              onClick = { showDiscardConfirm = true },
              modifier = Modifier.size(48.dp).testTag("discard_workout_btn"),
            ) {
              Icon(
                Icons.Default.DeleteOutline,
                contentDescription = "Discard session",
                tint = CrimsonRoseSoft,
              )
            }
          }
        }

        val targetSessionPct =
          if (totalSets > 0) (completedSets.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f)
          else 0f
        val smoothSessionPct by
          animateFloatAsState(
            targetValue = targetSessionPct,
            animationSpec = tween(durationMillis = 220),
            label = "sessionProgressPct",
          )
        AppProgressBar(
          progress = smoothSessionPct,
          color = EmeraldSuccess,
          trackColor = ObsidianElevated,
          height = 5.dp,
          modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp),
        )
      }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dynamicBottomPadding by
      animateDpAsState(
        targetValue = (if (isRestTimerVisible) 104.dp else 16.dp) + navBarBottom,
        animationSpec = tween(durationMillis = 150),
        label = "loggerBottomPadding",
      )
    val listState = rememberLazyListState()
    var wasAtBottomBeforeBanner by remember { mutableStateOf(false) }
    LaunchedEffect(listState, isRestTimerVisible) {
      if (!isRestTimerVisible) {
        snapshotFlow { !listState.canScrollForward }.collect { atBottom ->
          wasAtBottomBeforeBanner = atBottom
        }
      }
    }
    LaunchedEffect(isRestTimerVisible) {
      if (isRestTimerVisible && wasAtBottomBeforeBanner && workout.blocks.isNotEmpty()) {
        delay(180)
        listState.animateScrollToItem(workout.blocks.size)
        delay(180)
        if (listState.canScrollForward) {
          listState.animateScrollToItem(workout.blocks.size)
        }
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize().testTag("active_logger_lazy_column"),
      contentPadding =
        PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = dynamicBottomPadding),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      items(workout.blocks, key = { it.exercise.id }) { block ->
        ActiveExerciseCard(
          block = block,
          prefs = prefs,
          onOpenDetail = { onOpenExerciseDetail(block.exercise) },
          onOpenPlateSheet = { weightDisplay ->
            val barDisplay =
              if (block.exercise.isBarbellExercise) {
                if (prefs.weightUnit == WeightUnit.KG) prefs.barWeightKg else prefs.barWeightLb
              } else {
                null
              }
            onOpenPlateCalculator(
              weightDisplay,
              barDisplay,
              block.exercise.id,
              block.exercise.name,
            )
          },
          onOpenTempoPicker = { tempoDialogBlock = block },
          onUpdateWeightDisplay = { setId, w -> onUpdateWeightDisplay(block.exercise.id, setId, w) },
          onUpdateReps = { setId, r -> onUpdateReps(block.exercise.id, setId, r) },
          onUpdateRir = { setId, rir -> onUpdateRir(block.exercise.id, setId, rir) },
          onCycleSetType = { setId -> onCycleSetType(block.exercise.id, setId) },
          onToggleComplete = { setId ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleSetComplete(block.exercise.id, setId)
          },
          onAddSet = { type -> onAddSet(block.exercise.id, type) },
          onRemoveSet = { setId -> onRemoveSet(block.exercise.id, setId) },
          onApplyWarmupSuggestion = { onApplyWarmupSuggestion(block.exercise.id) },
          onDismissWarmupSuggestion = { onDismissWarmupSuggestion(block.exercise.id) },
          onSwapExercise = if (onSwapExercise != null) { { onSwapExercise(block.exercise.id) } } else null,
        )
      }

      if (onAddExercise != null) {
        item {
          AppOutlinedActionButton(
            onClick = onAddExercise,
            borderColor = CobaltPrimary,
            contentColor = CobaltPrimary,
            modifier = Modifier.fillMaxWidth().testTag("logger_add_exercise_btn"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add / Swap Exercise from 140-Movement Catalog")
          }
        }
      }

      item {
        BentoCard {
          Text(
            text = "Session Notes & Biofeedback",
            style = MaterialTheme.typography.titleMedium,
            color = SlatePrimaryText,
          )
          Spacer(modifier = Modifier.height(8.dp))
          AppTextField(
            value = workout.notes,
            onValueChange = { onUpdateNotes(it.take(500)) },
            placeholder = "Pump quality, joint comfort, mind-muscle notes...",
            singleLine = false,
            minLines = 2,
            containerColor = SoftMistSurface,
          )
          Spacer(modifier = Modifier.height(12.dp))
          AppPrimaryButton(
            onClick = {
              if (completedSets == 0) {
                showEmptyFinishDialog = true
              } else {
                onFinishWorkout()
              }
            },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp),
          ) {
            Text("Complete & Save Workout")
          }
        }
      }
    }
  }

  tempoDialogBlock?.let { targetBlock ->
    TempoEditorDialog(
      block = targetBlock,
      onApplyTempo = { tempo ->
        targetBlock.sets.forEach { set ->
          onUpdateTempo(targetBlock.exercise.id, set.localId, tempo)
        }
        tempoDialogBlock = null
      },
      onDismiss = { tempoDialogBlock = null },
    )
  }

  if (showEmptyFinishDialog) {
    EmptyFinishDialog(
      onSaveAnyway = {
        showEmptyFinishDialog = false
        onFinishWorkout()
      },
      onDismiss = { showEmptyFinishDialog = false },
    )
  }

  if (showDiscardConfirm) {
    DiscardWorkoutDialog(
      onConfirmDiscard = {
        showDiscardConfirm = false
        onDiscardWorkout()
      },
      onDismiss = { showDiscardConfirm = false },
    )
  }
}
