package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ExecutionPattern
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutDaySlot
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppInfoBanner
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppSetBadge
import com.example.ui.components.AppTextButton
import com.example.ui.components.AppTextField
import com.example.ui.components.BentoCard
import com.example.ui.components.GlossaryTopic
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.screens.logger.ActiveExerciseCard
import com.example.ui.screens.logger.EmptyFinishDialog
import com.example.ui.screens.logger.TempoEditorDialog
import com.example.ui.screens.today.ActiveWorkoutBannerCard
import com.example.ui.screens.today.DeloadAdviceBannerCard
import com.example.ui.screens.today.MesocycleCalendarJumperHost
import com.example.ui.screens.today.TodaySectionHeader
import com.example.ui.screens.today.rememberMesocycleCalendarController
import com.example.ui.screens.today.todayMesocycleAndReadinessItems
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface
import com.example.ui.viewmodel.ActiveExerciseBlock
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.CoachWalkthroughState
import com.example.ui.viewmodel.MainDashboardState

@Composable
fun CoachScreen(
  dashboard: MainDashboardState,
  coach: CoachWalkthroughState,
  activeWorkout: ActiveWorkoutState?,
  onSelectDay: (Int) -> Unit,
  onStartSlotWorkout: (WorkoutDaySlot, Int?) -> Unit,
  onSelectModel: (PeriodizationModel) -> Unit,
  onStepWeek: (Int) -> Unit,
  onSetWeekOffset: (Int) -> Unit,
  onJumpToCurrentWeek: () -> Unit,
  onJumpToDate: (Long) -> Unit,
  onSetBlockStartWeeksAgo: (Int) -> Unit,
  onToggleManualDeload: () -> Unit,
  onSubmitReadiness: (Int, Int, Int) -> Unit,
  onSwapSlotExercise: (slot: WorkoutDaySlot, oldExerciseId: String?) -> Unit,
  onOpenCyclePlanner: () -> Unit,
  onOpenSessionDetail: (WorkoutSessionEntity) -> Unit,
  onOpenGlossary: (GlossaryTopic) -> Unit,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
  onOpenPlateCalculator: (Double, Double?, String, String) -> Unit,
  onOpenFullLogger: () -> Unit,
  onUpdateSetWeightDisplay: (exerciseId: String, localId: String, weightDisplay: Double?) -> Unit,
  onUpdateSetReps: (exerciseId: String, localId: String, reps: Int?) -> Unit,
  onUpdateSetRir: (exerciseId: String, localId: String, rir: Int) -> Unit,
  onUpdateSetTempo: (exerciseId: String, localId: String, tempo: String) -> Unit = { _, _, _ -> },
  onCycleSetType: (exerciseId: String, localId: String) -> Unit = { _, _ -> },
  onToggleSetComplete: (exerciseId: String, localId: String) -> Unit,
  onAddSet: (exerciseId: String, SetType) -> Unit,
  onRemoveSet: (exerciseId: String, localId: String) -> Unit = { _, _ -> },
  onApplyWarmupSuggestion: (exerciseId: String) -> Unit = {},
  onDismissWarmupSuggestion: (exerciseId: String) -> Unit = {},
  onUpdateNotes: (String) -> Unit = {},
  onSwapActiveExercise: (oldExerciseId: String) -> Unit,
  onAddActiveExercise: () -> Unit = {},
  onFinishWorkout: () -> Unit,
  modifier: Modifier = Modifier,
  bottomContentPadding: Dp = 16.dp,
  isFullLoggerExpanded: Boolean = false,
) {
  val haptics = LocalHapticFeedback.current
  val prefs = dashboard.prefs
  val controller =
    rememberMesocycleCalendarController(
      dashboard = dashboard,
      onStepWeek = onStepWeek,
      onSetWeekOffset = onSetWeekOffset,
      onJumpToCurrentWeek = onJumpToCurrentWeek,
      onJumpToDate = onJumpToDate,
    )

  var tempoDialogBlock by remember { mutableStateOf<ActiveExerciseBlock?>(null) }
  var showEmptyFinishDialog by remember { mutableStateOf(false) }

  val selectedDay = coach.selectedDayOfWeek.coerceIn(1, 7)
  val displayTitle =
    if (!coach.slotManuallySelected || prefs.slotForDayOfWeek(selectedDay) == coach.selectedSlot) {
      prefs.dayDisplayTitle(selectedDay)
    } else {
      coach.selectedSlot.displayName
    }
  val hasExercisesForDay = coach.plannedBlocks.isNotEmpty()
  val canStartSelected = !coach.selectedSlot.isRestDay || hasExercisesForDay

  LazyColumn(
    modifier = modifier.fillMaxSize().background(AlabasterBackground).testTag("coach_lazy_column"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      TodaySectionHeader(
        eyebrow = "${controller.todayLabel.uppercase()} • HYPERTROPHY STUDIO",
        title =
          if (activeWorkout != null) activeWorkout.sessionTitle ?: "${activeWorkout.muscleGroup.displayName} Session"
          else "Coach",
        guideButtonTag = "coach_guide_btn",
        onOpenGuide = { onOpenGlossary(GlossaryTopic.ALL) },
      )
    }

    if (activeWorkout == null) {
      todayMesocycleAndReadinessItems(
        controller = controller,
        onSelectModel = onSelectModel,
        onSetBlockStartWeeksAgo = onSetBlockStartWeeksAgo,
        onToggleManualDeload = onToggleManualDeload,
        onSubmitReadiness = onSubmitReadiness,
        onOpenSessionDetail = onOpenSessionDetail,
        onOpenGlossary = onOpenGlossary,
      )

      if (coach.autoDeloadAlert.triggered && !controller.isDeload) {
        item(key = "coach_auto_deload_banner") {
          DeloadAdviceBannerCard(
            advice = coach.autoDeloadAlert.message,
            onActivateDeload = onToggleManualDeload,
          )
        }
      }

      item(key = "coach_cycle_card") {
        BentoCard(modifier = Modifier.testTag("coach_cycle_card")) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = "${prefs.cyclePreset.shortLabel} • ${WorkoutDaySlot.dayNameFull(selectedDay)}".uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CobaltPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium,
                color = SlatePrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            AppTextButton(
              onClick = onOpenCyclePlanner,
              modifier = Modifier.testTag("coach_edit_cycle_btn"),
            ) {
              Text("Edit Cycle", maxLines = 1)
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items((1..7).toList()) { day ->
              val isToday = day == coach.dayOfWeek
              val isSelected = day == selectedDay
              val dayTag = prefs.dayShortTag(day)
              val label =
                if (isToday) "Today ($dayTag)"
                else "${WorkoutDaySlot.dayNameShort(day)} · $dayTag"
              AppChoiceChip(
                label = label,
                selected = isSelected,
                onClick = { onSelectDay(day) },
                selectedContainerColor = ObsidianSurface,
                modifier = Modifier.testTag("coach_day_chip_$day"),
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          AppPrimaryButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onStartSlotWorkout(coach.selectedSlot, selectedDay)
            },
            enabled = canStartSelected,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("coach_cycle_start_btn"),
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (canStartSelected) "Start ${coach.selectedSlot.shortTag}" else "Rest Day",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (canStartSelected) {
        val totalSetsCount = coach.plannedBlocks.sumOf { it.sets.size }
        val estSessionMinutes = (totalSetsCount * 2.3 + 4).toInt().coerceAtLeast(10)
        item(key = "coach_plan_header") {
          SectionHeader(
            title = "Workout Plan",
            subtitle = "${coach.plannedBlocks.size} exercises • ~$estSessionMinutes min • Tap any row for sets",
            trailing = {
              AppTextButton(
                onClick = { onSwapSlotExercise(coach.selectedSlot, null) },
                modifier = Modifier.testTag("coach_add_exercise_btn"),
              ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", style = MaterialTheme.typography.labelLarge)
              }
            },
          )
        }

        itemsIndexed(
          items = coach.plannedBlocks,
          key = { _, it -> "coach_plan_${it.exercise.id}" },
        ) { idx, block ->
          PlannedExerciseCard(
            stepNumber = idx + 1,
            block = block,
            prefs = prefs,
            onSwap = { onSwapSlotExercise(coach.selectedSlot, block.exercise.id) },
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
          )
        }

        item(key = "coach_start_btn") {
          AppPrimaryButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onStartSlotWorkout(coach.selectedSlot, selectedDay)
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = OnAccentLight),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 54.dp).testTag("coach_start_workout_btn"),
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Start ${coach.selectedSlot.shortTag} Workout",
              style = MaterialTheme.typography.titleMedium,
              color = OnAccentLight,
            )
          }
        }
      } else {
        item(key = "coach_rest_day") {
          BentoCard {
            Text(
              text = "Active Recovery Day",
              style = MaterialTheme.typography.titleMedium,
              color = SlatePrimaryText,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Want to train today instead? Tap Edit Cycle above or pick another day chip.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
            Spacer(modifier = Modifier.height(10.dp))
            AppOutlinedActionButton(
              onClick = onOpenCyclePlanner,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("Customize Today's Cycle Slot")
            }
          }
        }
      }
    } else {
      val completedSets = activeWorkout.blocks.sumOf { b -> b.sets.count { it.completed } }

      item(key = "coach_active_banner") {
        ActiveWorkoutBannerCard(
          activeWorkout = activeWorkout,
          onResumeWorkout = onOpenFullLogger,
          resumeLabel = "Full Logger",
          resumeButtonTag = "coach_open_full_logger_btn",
        )
      }

      if (!isFullLoggerExpanded) {
        items(
          items = activeWorkout.blocks,
          key = { "coach_active_${it.exercise.id}" },
        ) { block ->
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
            onUpdateWeightDisplay = { setId, w ->
              onUpdateSetWeightDisplay(block.exercise.id, setId, w)
            },
            onUpdateReps = { setId, r -> onUpdateSetReps(block.exercise.id, setId, r) },
            onUpdateRir = { setId, rir -> onUpdateSetRir(block.exercise.id, setId, rir) },
            onCycleSetType = { setId -> onCycleSetType(block.exercise.id, setId) },
            onToggleComplete = { setId ->
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onToggleSetComplete(block.exercise.id, setId)
            },
            onAddSet = { type -> onAddSet(block.exercise.id, type) },
            onRemoveSet = { setId -> onRemoveSet(block.exercise.id, setId) },
            onApplyWarmupSuggestion = { onApplyWarmupSuggestion(block.exercise.id) },
            onDismissWarmupSuggestion = { onDismissWarmupSuggestion(block.exercise.id) },
            onSwapExercise = { onSwapActiveExercise(block.exercise.id) },
          )
        }

        item(key = "coach_active_add_exercise") {
          AppOutlinedActionButton(
            onClick = onAddActiveExercise,
            borderColor = CobaltPrimary,
            contentColor = CobaltPrimary,
            modifier = Modifier.fillMaxWidth().testTag("coach_add_active_exercise_btn"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add / Swap Exercise from 140-Movement Catalog")
          }
        }

        item(key = "coach_active_save_footer") {
          BentoCard {
            Text(
              text = "Session Notes & Biofeedback",
              style = MaterialTheme.typography.titleMedium,
              color = SlatePrimaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AppTextField(
              value = activeWorkout.notes,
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
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  onFinishWorkout()
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = OnAccentLight),
              modifier =
                Modifier.fillMaxWidth()
                  .defaultMinSize(minHeight = 52.dp)
                  .testTag("coach_active_save_bottom_btn"),
            ) {
              Text(
                text = "Complete & Save Workout",
                style = MaterialTheme.typography.titleMedium,
                color = OnAccentLight,
              )
            }
          }
        }
      }
    }
  }

  MesocycleCalendarJumperHost(controller = controller)

  tempoDialogBlock?.let { targetBlock ->
    TempoEditorDialog(
      block = targetBlock,
      onApplyTempo = { tempo ->
        targetBlock.sets.forEach { set ->
          onUpdateSetTempo(targetBlock.exercise.id, set.localId, tempo)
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlannedExerciseCard(
  stepNumber: Int,
  block: ActiveExerciseBlock,
  prefs: EquipmentPreferences,
  onSwap: () -> Unit,
  onOpenDetail: () -> Unit,
  onOpenPlateSheet: (Double) -> Unit,
) {
  val ex = block.exercise
  val unit = prefs.weightUnit
  var isExpanded by remember(ex.id) { mutableStateOf(false) }

  val firstWorkingSet = block.sets.firstOrNull { it.setType != SetType.WARMUP } ?: block.sets.lastOrNull()
  val firstWorkingWeightDisplay =
    if (firstWorkingSet == null || firstWorkingSet.isWeightBlank || firstWorkingSet.weightKg <= 0.01) {
      0.0
    } else {
      PlateAndWarmupCalculator.roundToIncrement(
        PlateAndWarmupCalculator.kgToDisplay(firstWorkingSet.weightKg, unit),
        0.5,
      )
    }
  val effectiveRestSec =
    if (ex.defaultRestSeconds >= 120) prefs.defaultCompoundRestSec
    else prefs.defaultIsolationRestSec
  val effortBadgeText =
    if (prefs.intensityMode == IntensityDisplayMode.RIR) {
      block.prescription.rirLabel
    } else {
      "RPE ${10 - block.prescription.targetRir.coerceIn(0, 4)}"
    }
  val targetRepsText = firstWorkingSet?.reps?.let { "×$it" }.orEmpty()
  val summaryLine = buildString {
    append("${ex.equipment} • ${block.sets.size}$targetRepsText @ $effortBadgeText")
    if (firstWorkingWeightDisplay > 0.01) {
      append(" • ${PlateAndWarmupCalculator.formatNumber(firstWorkingWeightDisplay)} ${unit.symbol}")
    }
  }

  BentoCard(
    borderColor = if (isExpanded) CobaltPrimary.copy(alpha = 0.35f) else HairlineOutline.copy(alpha = 0.72f),
    contentPadding = PaddingValues(0.dp),
    modifier = Modifier.testTag("coach_planned_card_${ex.id}"),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .defaultMinSize(minHeight = 64.dp)
          .clickable { isExpanded = !isExpanded }
          .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f).padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = if (isExpanded) CobaltContainer else SoftMistSurface,
          modifier = Modifier.size(28.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = stepNumber.toString(),
              style = NumericTabularSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (isExpanded) CobaltPrimary else SlateSecondaryText,
            )
          }
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = ex.name,
            style = MaterialTheme.typography.titleMedium,
            color = SlatePrimaryText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = summaryLine,
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      IconButton(
        onClick = { isExpanded = !isExpanded },
        modifier = Modifier.size(48.dp).testTag("coach_collapse_${ex.id}"),
      ) {
        Icon(
          imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (isExpanded) "Collapse exercise" else "Expand exercise",
          tint = SlateSecondaryText,
        )
      }
    }

    AnimatedVisibility(
      visible = isExpanded,
      enter =
        fadeIn(animationSpec = tween(durationMillis = 140)) +
          expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = tween(durationMillis = 160),
          ),
      exit =
        fadeOut(animationSpec = tween(durationMillis = 110)) +
          shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(durationMillis = 140),
          ),
    ) {
      Column(modifier = Modifier.padding(bottom = 8.dp)) {
        HorizontalDivider(
          thickness = 0.75.dp,
          color = TableGridLine.copy(alpha = 0.55f),
          modifier = Modifier.padding(horizontal = 14.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        val metaParts = buildList {
          add("Rest ${effectiveRestSec}s")
          add("Tempo ${ex.defaultTempo}")
          if (ex.executionPattern != ExecutionPattern.STANDARD) {
            add(ex.executionPattern.badgeLabel)
          }
        }
        Text(
          text = metaParts.joinToString("  •  "),
          style = MaterialTheme.typography.labelSmall,
          color = SlateSecondaryText,
          modifier = Modifier.padding(horizontal = 14.dp),
        )

        if (block.lastSessionGhost != null) {
          Text(
            text = block.lastSessionGhost,
            style = NumericTabularSmall,
            color = CobaltPrimary,
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp),
          )
        }

        val warmupRec = block.warmupRecommendation
        if (warmupRec != null && warmupRec.isNeeded) {
          val stepsPreview =
            warmupRec.steps.joinToString("  •  ") { step ->
              "${PlateAndWarmupCalculator.formatNumber(step.targetWeight)} ${unit.symbol} × ${step.reps}"
            }
          AppInfoBanner(
            containerColor = AmberContainer.copy(alpha = 0.5f),
            borderColor = AmberWarning.copy(alpha = 0.3f),
            cornerRadius = AppDesignTokens.ChipCornerRadius,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp),
          ) {
            Column {
              Text(
                text = "Warm-up • ${warmupRec.recommendedCount} set${if (warmupRec.recommendedCount > 1) "s" else ""}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AmberDeepText,
              )
              if (stepsPreview.isNotBlank()) {
                Text(
                  text = stepsPreview,
                  style = NumericTabularSmall,
                  color = SlatePrimaryText,
                  modifier = Modifier.padding(top = 2.dp),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Clean borderless set list (horizontal rules only, zero spreadsheet gridlines)
        Column(modifier = Modifier.padding(horizontal = 14.dp)) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(SoftMistSurface, shape = AppDesignTokens.ChipShape)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "SET",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = SlateSecondaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(36.dp),
            )
            Text(
              text = unit.symbol.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = SlateSecondaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = if (ex.isPerSideOrPerArm) "REPS/S" else "REPS",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = SlateSecondaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = if (prefs.intensityMode == IntensityDisplayMode.RIR) "RIR" else "RPE",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = SlateSecondaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(48.dp),
            )
          }

          block.sets.forEachIndexed { idx, setItem ->
            val displayWeight =
              PlateAndWarmupCalculator.roundToIncrement(
                PlateAndWarmupCalculator.kgToDisplay(setItem.weightKg, unit),
                0.01,
              )
            val weightText =
              if (displayWeight > 0.01) PlateAndWarmupCalculator.formatNumber(displayWeight)
              else "—"
            val effortText =
              if (prefs.intensityMode == IntensityDisplayMode.RIR) {
                if (setItem.rir >= 4) "4+" else "${setItem.rir}"
              } else {
                "${10 - setItem.rir.coerceIn(0, 4)}"
              }
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .defaultMinSize(minHeight = 40.dp)
                  .padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = setItem.setNumber.toString(),
                style = NumericTabularSmall.copy(fontWeight = FontWeight.SemiBold),
                color = SlateSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(36.dp),
              )
              Text(
                text = weightText,
                style = NumericTabularMedium,
                color = SlatePrimaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "${setItem.reps}",
                style = NumericTabularMedium,
                color = SlatePrimaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = effortText,
                style = NumericTabularMedium,
                color = if (setItem.rir == 0) CrimsonAnatomy else SlatePrimaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(48.dp),
              )
            }
            if (idx < block.sets.lastIndex) {
              HorizontalDivider(
                thickness = 0.75.dp,
                color = TableGridLine.copy(alpha = 0.45f),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(
          thickness = 0.75.dp,
          color = TableGridLine.copy(alpha = 0.5f),
          modifier = Modifier.padding(horizontal = 14.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AppTextButton(
            onClick = onSwap,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("coach_swap_${ex.id}"),
          ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Swap", style = MaterialTheme.typography.labelLarge)
          }
          AppTextButton(
            onClick = { onOpenPlateSheet(firstWorkingWeightDisplay) },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("coach_plate_calc_${ex.id}"),
          ) {
            Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Plates", style = MaterialTheme.typography.labelLarge)
          }
          AppTextButton(
            onClick = onOpenDetail,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("coach_anatomy_info_${ex.id}"),
          ) {
            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Form", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}
