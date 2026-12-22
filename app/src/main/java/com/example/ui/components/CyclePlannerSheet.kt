package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.TrainingCyclePreset
import com.example.domain.model.WorkoutDaySlot
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CyclePlannerSheet(
  prefs: EquipmentPreferences,
  initialDayOfWeek: Int = 1,
  onSelectPreset: (TrainingCyclePreset) -> Unit,
  onSetDaySlot: (dayOfWeek: Int, slot: WorkoutDaySlot) -> Unit,
  onToggleDayMixSlot: (dayOfWeek: Int, slot: WorkoutDaySlot) -> Unit = { _, _ -> },
  onOpenSwapInSlot: (dayOfWeek: Int, slot: WorkoutDaySlot, oldExerciseId: String?) -> Unit,
  onRemoveExerciseFromSlot: (dayOfWeek: Int, slot: WorkoutDaySlot, exerciseId: String) -> Unit,
  onResetSlotExercises: (dayOfWeek: Int, slot: WorkoutDaySlot) -> Unit,
  onStartSlotWorkout: (dayOfWeek: Int, slot: WorkoutDaySlot) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedDay by remember(initialDayOfWeek) { mutableIntStateOf(initialDayOfWeek.coerceIn(1, 7)) }
  val activeSlot = prefs.slotForDayOfWeek(selectedDay)
  val isCustomMix = activeSlot == WorkoutDaySlot.CUSTOM_MIX
  val mixSlots = prefs.mixSlotsForDay(selectedDay)
  val awaitingFirstMixPick =
    isCustomMix &&
      mixSlots.isEmpty() &&
      prefs.dailyExerciseOverrides[selectedDay].isNullOrEmpty()
  val dayExerciseIds =
    if (awaitingFirstMixPick) emptyList() else prefs.exerciseIdsForDay(selectedDay)
  val isDayCustomized =
    prefs.dailyExerciseOverrides.containsKey(selectedDay) ||
      prefs.slotExerciseOverrides.containsKey(activeSlot)

  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    fillMaxHeight = true,
    containerColor = AlabasterBackground,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      AppSheetHeader(
        eyebrow = "WEEKLY CYCLE & EXERCISE PLANNER",
        title = "Customize Your Split",
        onClose = onDismiss,
        closeButtonTag = "close_cycle_planner_btn",
      )

      Spacer(modifier = Modifier.height(6.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          BentoCard {
            Text(
              text = "Split Template",
              style = MaterialTheme.typography.titleSmall,
              color = SlatePrimaryText,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(TrainingCyclePreset.entries) { preset ->
                AppChoiceChip(
                  label = preset.shortLabel,
                  selected = prefs.cyclePreset == preset,
                  onClick = { onSelectPreset(preset) },
                  modifier = Modifier.testTag("cycle_preset_${preset.name}"),
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = prefs.cyclePreset.description,
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
        }

        item {
          BentoCard {
            Text(
              text = "Monday – Sunday Schedule",
              style = MaterialTheme.typography.titleSmall,
              color = SlatePrimaryText,
            )
            Text(
              text = "Tap any day to pick its focus (or Custom Mix) and mix exercises across muscle groups.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items((1..7).toList()) { day ->
                val daySlot = prefs.slotForDayOfWeek(day)
                val hasCustomDay = prefs.dailyExerciseOverrides.containsKey(day)
                val isSelected = day == selectedDay
                val baseTag = prefs.dayShortTag(day)
                val chipSuffix =
                  if (hasCustomDay && daySlot != WorkoutDaySlot.CUSTOM_MIX) "$baseTag*"
                  else baseTag
                AppChoiceChip(
                  label = "${WorkoutDaySlot.dayNameShort(day)}: $chipSuffix",
                  selected = isSelected,
                  onClick = { selectedDay = day },
                  selectedContainerColor = CobaltPrimary,
                  modifier = Modifier.testTag("cycle_day_$day"),
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${WorkoutDaySlot.dayNameFull(selectedDay)} Assignment",
                style = MaterialTheme.typography.labelLarge,
                color = SlatePrimaryText,
              )
              AppChoiceChip(
                label = if (isCustomMix) "Multi-Select On" else "Combine Multi",
                selected = isCustomMix,
                onClick = {
                  if (isCustomMix) {
                    val fallback = mixSlots.firstOrNull() ?: WorkoutDaySlot.CHEST_DAY
                    onSetDaySlot(selectedDay, fallback)
                  } else {
                    onSetDaySlot(selectedDay, WorkoutDaySlot.CUSTOM_MIX)
                  }
                },
                selectedContainerColor = CobaltPrimary,
                modifier = Modifier.testTag("cycle_toggle_multi_mix_btn"),
              )
            }
            if (isCustomMix) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text =
                  if (mixSlots.isEmpty()) {
                    "Multi-select active: tap focuses below in the order you want (e.g. Back → Abs) to combine them."
                  } else {
                    "Order: ${mixSlots.mapIndexed { idx, s -> "${idx + 1}. ${s.shortTag}" }.joinToString(" → ")} • Tap chips to add/remove."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = CobaltPrimary,
                modifier = Modifier.testTag("cycle_multi_mix_status"),
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
              WorkoutDaySlot.entries.forEach { candidateSlot ->
                val mixIndex =
                  if (isCustomMix && candidateSlot != WorkoutDaySlot.CUSTOM_MIX && candidateSlot != WorkoutDaySlot.REST) {
                    mixSlots.indexOf(candidateSlot)
                  } else {
                    -1
                  }
                val isChipSelected =
                  when {
                    isCustomMix && candidateSlot == WorkoutDaySlot.CUSTOM_MIX -> true
                    isCustomMix -> mixIndex >= 0
                    else -> activeSlot == candidateSlot
                  }
                val chipLabel =
                  if (mixIndex >= 0) "${mixIndex + 1} · ${candidateSlot.shortTag}"
                  else candidateSlot.shortTag

                AppChoiceChip(
                  label = chipLabel,
                  selected = isChipSelected,
                  onClick = {
                    when {
                      candidateSlot == WorkoutDaySlot.CUSTOM_MIX ->
                        onSetDaySlot(selectedDay, WorkoutDaySlot.CUSTOM_MIX)
                      candidateSlot == WorkoutDaySlot.REST ->
                        onSetDaySlot(selectedDay, WorkoutDaySlot.REST)
                      isCustomMix ->
                        onToggleDayMixSlot(selectedDay, candidateSlot)
                      else ->
                        onSetDaySlot(selectedDay, candidateSlot)
                    }
                  },
                  selectedContainerColor = ObsidianSurface,
                  modifier = Modifier.testTag("assign_slot_${candidateSlot.name}"),
                )
              }
            }
          }
        }

        item {
          val exercises = dayExerciseIds.mapNotNull { AnatomyCatalogSeed.byId(it) }
          val distinctMuscles = exercises.map { it.muscleGroup.displayName }.distinct()
          val lineupHeadline =
            when {
              isCustomMix && mixSlots.isNotEmpty() ->
                "${WorkoutDaySlot.dayNameFull(selectedDay)} • ${mixSlots.joinToString(" + ") { it.shortTag }}"
              distinctMuscles.size > 1 ->
                "${WorkoutDaySlot.dayNameFull(selectedDay)} Mix (${distinctMuscles.joinToString(" + ")})"
              else ->
                "${WorkoutDaySlot.dayNameFull(selectedDay)} • ${activeSlot.displayName}"
            }

          BentoCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = lineupHeadline,
                  style = MaterialTheme.typography.titleSmall,
                  color = SlatePrimaryText,
                )
                Text(
                  text =
                    if (distinctMuscles.size > 1 || (isCustomMix && mixSlots.size > 1)) {
                      "Combined in your exact selection order. Weight & RIR progress per exercise."
                    } else {
                      activeSlot.subtitle
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateSecondaryText,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (isDayCustomized && !activeSlot.isRestDay && !awaitingFirstMixPick) {
                AppTextButton(
                  onClick = { onResetSlotExercises(selectedDay, activeSlot) },
                ) {
                  Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Reset", style = MaterialTheme.typography.labelMedium)
                }
              }
            }

            if (activeSlot.isRestDay && exercises.isEmpty()) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Rest & recovery day — pick Custom Mix or another focus above to train on ${WorkoutDaySlot.dayNameFull(selectedDay)}.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateSecondaryText,
              )
            } else if (awaitingFirstMixPick) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Tap any muscle focuses above (e.g. Back, then Abs) to build ${WorkoutDaySlot.dayNameFull(selectedDay)}'s combined exercise list in order.",
                style = MaterialTheme.typography.bodySmall,
                color = CobaltPrimary,
                modifier = Modifier.testTag("cycle_custom_empty_hint"),
              )
            } else {
              Spacer(modifier = Modifier.height(10.dp))
              exercises.forEachIndexed { idx, ex ->
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text(
                      text = "${idx + 1}. ${ex.name}",
                      style = MaterialTheme.typography.titleSmall,
                      color = SlatePrimaryText,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${ex.muscleGroup.displayName} • ${ex.equipment} • ${ex.prescriptionSummary}",
                      style = MaterialTheme.typography.bodySmall,
                      color = SlateSecondaryText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = { onOpenSwapInSlot(selectedDay, activeSlot, ex.id) },
                      modifier = Modifier.size(48.dp).testTag("slot_swap_${ex.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Swap ${ex.name}",
                        tint = CobaltPrimary,
                      )
                    }
                    if (exercises.size > 1) {
                      IconButton(
                        onClick = { onRemoveExerciseFromSlot(selectedDay, activeSlot, ex.id) },
                        modifier = Modifier.size(48.dp).testTag("slot_remove_${ex.id}"),
                      ) {
                        Icon(
                          imageVector = Icons.Default.DeleteOutline,
                          contentDescription = "Remove ${ex.name}",
                          tint = CrimsonAnatomy,
                        )
                      }
                    }
                  }
                }
                if (idx < exercises.lastIndex) {
                  HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                AppOutlinedActionButton(
                  onClick = { onOpenSwapInSlot(selectedDay, activeSlot, null) },
                  borderColor = CobaltPrimary,
                  contentColor = CobaltPrimary,
                  modifier = Modifier.weight(1f).testTag("slot_add_exercise_btn"),
                ) {
                  Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Add Exercise", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                AppPrimaryButton(
                  onClick = {
                    onStartSlotWorkout(selectedDay, activeSlot)
                    onDismiss()
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = OnAccentLight),
                  modifier = Modifier.weight(1f).testTag("slot_start_now_btn"),
                ) {
                  Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Train Now", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
        }
      }
    }
  }
}
