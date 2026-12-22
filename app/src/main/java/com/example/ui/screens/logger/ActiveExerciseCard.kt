package com.example.ui.screens.logger

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ActiveSetDraft
import com.example.domain.model.ExecutionPattern
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.SetType
import com.example.domain.model.WarmupRecommendation
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppInfoBanner
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPill
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppProgressBar
import com.example.ui.components.BentoCard
import com.example.ui.components.BorderedTableBox
import com.example.ui.components.MetricPill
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
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.MutedCaptionText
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
import kotlin.math.abs

private val SetColumnWidth = 40.dp
private val EffortColumnWidth = 48.dp
private val ActionColumnWidth = 96.dp
private const val MAX_ENTRY_WEIGHT_DISPLAY = 2000.0
private const val MAX_ENTRY_REPS = 200

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveExerciseCard(
  block: ActiveExerciseBlock,
  prefs: EquipmentPreferences,
  onOpenDetail: () -> Unit,
  onOpenPlateSheet: (Double) -> Unit,
  onOpenTempoPicker: () -> Unit,
  onUpdateWeightDisplay: (String, Double?) -> Unit,
  onUpdateReps: (String, Int?) -> Unit,
  onUpdateRir: (String, Int) -> Unit,
  onCycleSetType: (String) -> Unit,
  onToggleComplete: (String) -> Unit,
  onAddSet: (SetType) -> Unit,
  onRemoveSet: (String) -> Unit,
  onApplyWarmupSuggestion: () -> Unit,
  onDismissWarmupSuggestion: () -> Unit,
  onSwapExercise: (() -> Unit)? = null,
) {
  val ex = block.exercise
  val unit = prefs.weightUnit
  val doneCount = block.sets.count { it.completed }
  val allDone = doneCount == block.sets.size && block.sets.isNotEmpty()
  var isExpanded by remember(ex.id) { mutableStateOf(true) }

  val activeTempo = block.sets.firstOrNull()?.tempo ?: ex.defaultTempo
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

  BentoCard(
    borderColor = if (allDone) EmeraldSuccess else HairlineOutline,
    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 0.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
        Text(
          text = ex.name,
          style = MaterialTheme.typography.titleMedium,
          color = SlatePrimaryText,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${ex.equipment} • $doneCount/${block.sets.size} sets done",
          style = MaterialTheme.typography.bodySmall,
          color = if (allDone) EmeraldDeepText else SlateSecondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(top = 2.dp),
        )
      }
      IconButton(
        onClick = { isExpanded = !isExpanded },
        modifier = Modifier.size(48.dp).testTag("collapse_exercise_${ex.id}"),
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
      Column {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (onSwapExercise != null) {
            androidx.compose.material3.TextButton(
              onClick = onSwapExercise,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
              modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("swap_exercise_${ex.id}"),
            ) {
              Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = "Swap ${ex.name}",
                tint = CobaltPrimary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Swap",
                style = MaterialTheme.typography.labelMedium,
                color = CobaltPrimary,
                maxLines = 1,
              )
            }
          }
          androidx.compose.material3.TextButton(
            onClick = { onOpenPlateSheet(firstWorkingWeightDisplay) },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("plate_calc_${ex.id}"),
          ) {
            Icon(
              imageVector = Icons.Default.FitnessCenter,
              contentDescription = "Open Olympic plate & warm-up calculator",
              tint = CobaltPrimary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Plates",
              style = MaterialTheme.typography.labelMedium,
              color = CobaltPrimary,
              maxLines = 1,
            )
          }
          androidx.compose.material3.TextButton(
            onClick = onOpenDetail,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("anatomy_info_${ex.id}"),
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = "View anatomy & form cues",
              tint = SlatePrimaryText,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Form",
              style = MaterialTheme.typography.labelMedium,
              color = SlatePrimaryText,
              maxLines = 1,
            )
          }
        }

        FlowRow(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          MetricPill(
            text = block.prescription.rirLabel,
            containerColor =
              when {
                block.prescription.targetRir == 0 -> CrimsonContainer
                block.prescription.isDeload -> AmberContainer
                else -> CobaltContainer
              },
            contentColor =
              when {
                block.prescription.targetRir == 0 -> CrimsonAnatomy
                block.prescription.isDeload -> AmberDeepText
                else -> CobaltPrimary
              },
            modifier = Modifier.align(Alignment.CenterVertically).testTag("rir_pill_${ex.id}"),
          )
          AppPill(
            text = "Tempo $activeTempo",
            containerColor = SoftMistSurface,
            contentColor = SlatePrimaryText,
            icon = Icons.Default.Schedule,
            borderColor = SlateSecondaryText.copy(alpha = 0.25f),
            onClick = onOpenTempoPicker,
            modifier = Modifier.align(Alignment.CenterVertically).testTag("tempo_pill_${ex.id}"),
            visualModifier = Modifier.testTag("tempo_pill_visual_${ex.id}"),
          )
          MetricPill(
            text = "Rest ${effectiveRestSec}s",
            containerColor = SoftMistSurface,
            contentColor = SlateSecondaryText,
            modifier = Modifier.align(Alignment.CenterVertically).testTag("rest_pill_${ex.id}"),
          )
          if (ex.executionPattern != ExecutionPattern.STANDARD) {
            MetricPill(
              text = ex.executionPattern.badgeLabel,
              containerColor = IndigoContainer,
              contentColor = IndigoAccent,
              icon = Icons.Default.LocalFireDepartment,
              modifier = Modifier.align(Alignment.CenterVertically),
            )
          }
        }

        if (block.lastSessionGhost != null) {
          Surface(
            shape = AppDesignTokens.ChipShape,
            color = CobaltContainer.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp),
          ) {
            Text(
              text = block.lastSessionGhost,
              style = NumericTabularSmall,
              color = CobaltPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        if (ex.executionPattern == ExecutionPattern.CLUSTER_50) {
          val totalDoneReps = block.sets.filter { it.completed }.sumOf { it.reps }
          val pct = (totalDoneReps / 50f).coerceIn(0f, 1f)
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            shape = AppDesignTokens.SubCardShape,
            color = CobaltContainer.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 4.dp),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "50-Rep Cluster Target",
                  style = MaterialTheme.typography.labelMedium,
                  color = CobaltPrimary,
                )
                Text(
                  text = "$totalDoneReps / 50 reps",
                  style = NumericTabularSmall,
                  color = CobaltPrimary,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              AppProgressBar(
                progress = pct,
                color = if (totalDoneReps >= 50) EmeraldSuccess else CobaltPrimary,
                trackColor = PureCardSurface,
                height = 6.dp,
              )
            }
          }
        }

        val existingWarmups = block.sets.filter { it.setType == SetType.WARMUP }
        val warmupRec = block.warmupRecommendation
        AnimatedVisibility(
          visible = !block.warmupsDismissed && warmupRec != null,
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
          if (warmupRec != null) {
            WarmupSuggestionBanner(
              exerciseId = ex.id,
              unit = unit,
              firstWorkingWeightDisplay = firstWorkingWeightDisplay,
              existingWarmupsCount = existingWarmups.size,
              warmupRec = warmupRec,
              onApply = onApplyWarmupSuggestion,
              onDismiss = onDismissWarmupSuggestion,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        BorderedTableBox(cornerRadius = 12.dp, borderWidth = 1.dp) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(TableHeaderSurface)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "SET",
              style = MaterialTheme.typography.labelSmall,
              color = SlatePrimaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(SetColumnWidth).padding(vertical = 8.dp),
            )
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
            Text(
              text = unit.symbol.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = SlatePrimaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f).padding(vertical = 8.dp),
            )
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
            Text(
              text = if (ex.isPerSideOrPerArm) "REPS/S" else "REPS",
              style = MaterialTheme.typography.labelSmall,
              color = SlatePrimaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(0.85f).padding(vertical = 8.dp),
            )
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
            Text(
              text = if (prefs.intensityMode == IntensityDisplayMode.RIR) "RIR" else "RPE",
              style = MaterialTheme.typography.labelSmall,
              color = SlatePrimaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(EffortColumnWidth).padding(vertical = 8.dp),
            )
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
            Text(
              text = "DONE",
              style = MaterialTheme.typography.labelSmall,
              color = SlatePrimaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(ActionColumnWidth).padding(vertical = 8.dp),
            )
          }
          HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

          val warmupCount = existingWarmups.size
          val nextPendingSetId = block.sets.firstOrNull { !it.completed }?.localId
          block.sets.forEachIndexed { idx, setItem ->
            key(setItem.localId) {
              SetEntryRow(
                set = setItem,
                warmupCount = warmupCount,
                isUpNext = (setItem.localId == nextPendingSetId),
                canRemove = block.sets.size > 1,
                prefs = prefs,
                onCycleType = { onCycleSetType(setItem.localId) },
                onWeightChange = { onUpdateWeightDisplay(setItem.localId, it) },
                onRepsChange = { onUpdateReps(setItem.localId, it) },
                onRirChange = { onUpdateRir(setItem.localId, it) },
                onToggleComplete = { onToggleComplete(setItem.localId) },
                onRemove = { onRemoveSet(setItem.localId) },
              )
              if (idx < block.sets.lastIndex) {
                HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AppOutlinedActionButton(
            onClick = { onAddSet(SetType.WARMUP) },
            borderColor = HairlineOutline,
            contentColor = SlatePrimaryText,
            modifier = Modifier.weight(1f).testTag("add_warmup_${ex.id}"),
          ) {
            Text("+ Warm-up", style = MaterialTheme.typography.labelLarge, maxLines = 1)
          }
          AppOutlinedActionButton(
            onClick = { onAddSet(SetType.WORKING) },
            borderColor = CobaltPrimary,
            contentColor = CobaltPrimary,
            modifier = Modifier.weight(1.2f).testTag("add_set_${ex.id}"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Set", style = MaterialTheme.typography.labelLarge, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun WarmupSuggestionBanner(
  exerciseId: String,
  unit: WeightUnit,
  firstWorkingWeightDisplay: Double,
  existingWarmupsCount: Int,
  warmupRec: WarmupRecommendation,
  onApply: () -> Unit,
  onDismiss: () -> Unit,
) {
  Column(modifier = Modifier.padding(horizontal = 2.dp)) {
    Spacer(modifier = Modifier.height(6.dp))
    if (warmupRec.isNeeded) {
      val stepsPreview =
        warmupRec.steps.joinToString("  •  ") { step ->
          "${PlateAndWarmupCalculator.formatNumber(step.targetWeight)} ${unit.symbol} × ${step.reps}"
        }
      val isFullyApplied = existingWarmupsCount >= warmupRec.recommendedCount
      AppInfoBanner(
        containerColor =
          if (isFullyApplied) EmeraldContainer.copy(alpha = 0.5f)
          else AmberContainer.copy(alpha = 0.55f),
        borderColor =
          if (isFullyApplied) EmeraldSuccess.copy(alpha = 0.35f)
          else AmberWarning.copy(alpha = 0.35f),
        cornerRadius = AppDesignTokens.SubCardCornerRadius,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier =
          Modifier.testTag(
            if (isFullyApplied) "warmup_active_$exerciseId" else "warmup_suggestion_$exerciseId"
          ),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              val headerText =
                when {
                  isFullyApplied ->
                    "Warm-up Plan Active • $existingWarmupsCount set${if (existingWarmupsCount > 1) "s" else ""} ready"
                  existingWarmupsCount > 0 ->
                    "Warm-up Plan • $existingWarmupsCount/${warmupRec.recommendedCount} added"
                  else ->
                    "Warm-up Plan • ${warmupRec.recommendedCount} set${if (warmupRec.recommendedCount > 1) "s" else ""} suggested"
                }
              Text(
                text = headerText,
                style = MaterialTheme.typography.labelLarge,
                color = if (isFullyApplied) EmeraldDeepText else AmberDeepText,
              )
              if (warmupRec.progressionContext.isNotBlank()) {
                Text(
                  text = warmupRec.progressionContext,
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateSecondaryText,
                )
              }
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(48.dp).testTag("dismiss_warmup_$exerciseId"),
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Hide warm-up suggestion",
                tint = SlateSecondaryText,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          if (stepsPreview.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stepsPreview,
              style = NumericTabularSmall,
              color = SlatePrimaryText,
            )
          }
          Text(
            text =
              if (isFullyApplied) {
                "Auto-synced with Set 1 (${PlateAndWarmupCalculator.formatNumber(firstWorkingWeightDisplay)} ${unit.symbol}) • tap + Warm-up below for extra"
              } else {
                warmupRec.reason
              },
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
            modifier = Modifier.padding(top = 2.dp),
          )
          if (!isFullyApplied) {
            Spacer(modifier = Modifier.height(8.dp))
            AppPrimaryButton(
              onClick = onApply,
              colors = ButtonDefaults.buttonColors(containerColor = AmberDeepText, contentColor = OnAccentLight),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
              modifier = Modifier.testTag("apply_warmup_$exerciseId"),
            ) {
              Text(
                text =
                  if (existingWarmupsCount == 0) {
                    "Add ${warmupRec.recommendedCount} Warm-up${if (warmupRec.recommendedCount > 1) "s" else ""} to Top"
                  } else {
                    "Apply Full Plan (${warmupRec.recommendedCount} sets)"
                  },
                style = MaterialTheme.typography.labelMedium,
                color = OnAccentLight,
              )
            }
          }
        }
      }
    } else {
      AppInfoBanner(
        containerColor = SoftMistSurface,
        borderColor = TableGridLine,
        cornerRadius = AppDesignTokens.ChipCornerRadius,
        contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        modifier = Modifier.testTag("warmup_not_needed_$exerciseId"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          val awaitingWeightEntry =
            firstWorkingWeightDisplay <= 0.01 &&
              warmupRec.reason.startsWith("Enter Set 1 weight")
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (awaitingWeightEntry) "Warm-up auto-calculates" else "No warm-up needed",
              style = MaterialTheme.typography.labelMedium,
              color = SlatePrimaryText,
            )
            Text(
              text = warmupRec.reason,
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(48.dp).testTag("dismiss_warmup_$exerciseId"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Dismiss warm-up notice",
              tint = SlateSecondaryText,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SetEntryRow(
  set: ActiveSetDraft,
  warmupCount: Int,
  isUpNext: Boolean,
  canRemove: Boolean,
  prefs: EquipmentPreferences,
  onCycleType: () -> Unit,
  onWeightChange: (Double?) -> Unit,
  onRepsChange: (Int?) -> Unit,
  onRirChange: (Int) -> Unit,
  onToggleComplete: () -> Unit,
  onRemove: () -> Unit,
) {
  val displayWeight =
    PlateAndWarmupCalculator.roundToIncrement(
      PlateAndWarmupCalculator.kgToDisplay(set.weightKg, prefs.weightUnit),
      0.01,
    )
  var weightText by remember(set.localId) {
    mutableStateOf(
      if (set.isWeightBlank) "" else PlateAndWarmupCalculator.formatNumber(displayWeight)
    )
  }
  LaunchedEffect(displayWeight, set.isWeightBlank) {
    if (set.isWeightBlank) {
      if (weightText.isNotEmpty() && weightText != ".") {
        weightText = ""
      }
    } else {
      val parsed = weightText.toDoubleOrNull()
      if (parsed == null || abs(parsed - displayWeight) > 0.02) {
        weightText = PlateAndWarmupCalculator.formatNumber(displayWeight)
      }
    }
  }
  var repsText by remember(set.localId) {
    mutableStateOf(if (set.isRepsBlank) "" else set.reps.toString())
  }
  LaunchedEffect(set.reps, set.isRepsBlank) {
    if (set.isRepsBlank) {
      if (repsText.isNotEmpty()) {
        repsText = ""
      }
    } else if (repsText.toIntOrNull() != set.reps) {
      repsText = set.reps.toString()
    }
  }
  val rowTagSuffix = if (set.setType == SetType.WARMUP) "w${set.setNumber}" else "${set.setNumber}"

  val targetRowTint =
    when {
      set.completed -> EmeraldContainer.copy(alpha = 0.62f)
      isUpNext -> CobaltContainer.copy(alpha = 0.45f)
      set.setType == SetType.WARMUP -> AmberContainer.copy(alpha = 0.30f)
      else -> PureCardSurface
    }
  val rowTint by
    animateColorAsState(
      targetValue = targetRowTint,
      animationSpec = tween(durationMillis = 160),
      label = "setRowTint",
    )
  val stripColor by
    animateColorAsState(
      targetValue =
        when {
          set.completed -> EmeraldSuccess
          isUpNext -> CobaltPrimary
          set.setType == SetType.WARMUP -> AmberWarning.copy(alpha = 0.65f)
          else -> PureCardSurface.copy(alpha = 0f)
        },
      animationSpec = tween(durationMillis = 160),
      label = "setStripColor",
    )

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .defaultMinSize(minHeight = 56.dp)
        .height(IntrinsicSize.Min)
        .background(rowTint)
        .drawBehind {
          drawRect(
            color = stripColor,
            topLeft = Offset.Zero,
            size = Size(3.dp.toPx(), size.height),
          )
        },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 1. SET column
    Box(
      modifier =
        Modifier.width(SetColumnWidth)
          .fillMaxHeight()
          .defaultMinSize(minHeight = 52.dp)
          .clickable(onClick = onCycleType)
          .padding(vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.width(32.dp).height(36.dp),
        shape = AppDesignTokens.BadgeShape,
        border = BorderStroke(1.dp, TableGridLine),
        color =
          when (set.setType) {
            SetType.WARMUP -> AmberContainer
            SetType.FAILURE -> CrimsonContainer
            SetType.DROP -> IndigoContainer
            SetType.WORKING -> SoftMistSurface
          },
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text =
              when (set.setType) {
                SetType.WARMUP -> if (warmupCount > 1) "W${set.setNumber}" else "W"
                SetType.WORKING -> set.setNumber.toString()
                else -> set.setType.shortCode
              },
            style = NumericTabularSmall,
            color =
              when (set.setType) {
                SetType.WARMUP -> AmberDeepText
                SetType.FAILURE -> CrimsonAnatomy
                SetType.DROP -> IndigoAccent
                SetType.WORKING -> SlatePrimaryText
              },
          )
        }
      }
    }
    VerticalDivider(thickness = 0.75.dp, color = TableGridLine)

    // 2. WEIGHT column
    Box(
      modifier = Modifier.weight(1f).defaultMinSize(minHeight = 52.dp).padding(horizontal = 3.dp, vertical = 7.dp),
      contentAlignment = Alignment.Center,
    ) {
      CompactNumericField(
        value = weightText,
        onValueChange = { raw ->
          var seenDot = false
          val cleaned =
            raw.filter { ch ->
              when {
                ch.isDigit() -> true
                ch == '.' && !seenDot -> {
                  seenDot = true
                  true
                }
                else -> false
              }
            }.take(7)
          weightText = cleaned
          when {
            cleaned.isEmpty() -> onWeightChange(null)
            cleaned == "." -> Unit
            else -> cleaned.toDoubleOrNull()?.coerceIn(0.0, MAX_ENTRY_WEIGHT_DISPLAY)?.let(onWeightChange)
          }
        },
        keyboardType = KeyboardType.Decimal,
        completed = set.completed,
        modifier = Modifier.testTag("weight_input_${set.exerciseId}_$rowTagSuffix"),
      )
    }
    VerticalDivider(thickness = 0.75.dp, color = TableGridLine)

    // 3. REPS column
    Box(
      modifier = Modifier.weight(0.85f).defaultMinSize(minHeight = 52.dp).padding(horizontal = 3.dp, vertical = 7.dp),
      contentAlignment = Alignment.Center,
    ) {
      CompactNumericField(
        value = repsText,
        onValueChange = { raw ->
          val cleaned = raw.filter { it.isDigit() }.take(3)
          repsText = cleaned
          if (cleaned.isEmpty()) {
            onRepsChange(null)
          } else {
            cleaned.toIntOrNull()?.coerceIn(0, MAX_ENTRY_REPS)?.let(onRepsChange)
          }
        },
        keyboardType = KeyboardType.Number,
        completed = set.completed,
        modifier = Modifier.testTag("reps_input_${set.exerciseId}_$rowTagSuffix"),
      )
    }
    VerticalDivider(thickness = 0.75.dp, color = TableGridLine)

    // 4. RIR / RPE column
    val intensityLabel =
      if (prefs.intensityMode == IntensityDisplayMode.RIR) {
        if (set.rir >= 4) "4+" else "${set.rir}"
      } else {
        "${10 - set.rir.coerceIn(0, 4)}"
      }
    Box(
      modifier =
        Modifier.width(EffortColumnWidth)
          .fillMaxHeight()
          .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
          .clickable { onRirChange((set.rir + 1) % 5) }
          .padding(vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.width(40.dp).height(36.dp),
        shape = AppDesignTokens.BadgeShape,
        color = if (set.rir == 0) CrimsonContainer else SoftMistSurface,
        border = BorderStroke(1.dp, if (set.rir == 0) CrimsonAnatomy.copy(alpha = 0.35f) else TableGridLine),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = intensityLabel,
            style = NumericTabularMedium,
            color = if (set.rir == 0) CrimsonAnatomy else SlatePrimaryText,
          )
        }
      }
    }
    VerticalDivider(thickness = 0.75.dp, color = TableGridLine)

    // 5. ACTIONS column (Full 48dp touch targets for complete & remove)
    Row(
      modifier = Modifier.width(ActionColumnWidth).defaultMinSize(minHeight = 52.dp).fillMaxHeight(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleComplete)
            .testTag("complete_set_${set.exerciseId}_$rowTagSuffix"),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          modifier = Modifier.size(36.dp),
          shape = CircleShape,
          color = if (set.completed) EmeraldSuccess else SoftMistSurface,
          border = BorderStroke(1.dp, if (set.completed) EmeraldSuccess else TableGridLine),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = if (set.completed) "Completed set" else "Complete set",
              tint = if (set.completed) OnAccentLight else SlateSecondaryText,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }
      if (canRemove && !set.completed) {
        IconButton(
          onClick = onRemove,
          modifier = Modifier.size(48.dp).testTag("remove_set_${set.exerciseId}_$rowTagSuffix"),
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Remove set",
            tint = SlateSecondaryText.copy(alpha = 0.75f),
            modifier = Modifier.size(18.dp),
          )
        }
      } else {
        Spacer(modifier = Modifier.width(48.dp))
      }
    }
  }
}

@Composable
private fun CompactNumericField(
  value: String,
  onValueChange: (String) -> Unit,
  keyboardType: KeyboardType,
  completed: Boolean,
  modifier: Modifier = Modifier,
) {
  val bgColor = if (completed) PureCardSurface.copy(alpha = 0.75f) else SoftMistSurface
  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    cursorBrush = SolidColor(CobaltPrimary),
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    textStyle = NumericTabularMedium.copy(color = SlatePrimaryText, textAlign = TextAlign.Center),
    decorationBox = { innerTextField ->
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(38.dp)
            .clip(AppDesignTokens.ChipShape)
            .background(bgColor)
            .border(1.dp, HairlineOutline, AppDesignTokens.ChipShape)
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center,
      ) {
        if (value.isEmpty()) {
          Text(
            text = "—",
            style = NumericTabularMedium,
            color = MutedCaptionText,
            textAlign = TextAlign.Center,
          )
        }
        innerTextField()
      }
    },
    modifier = modifier,
  )
}
