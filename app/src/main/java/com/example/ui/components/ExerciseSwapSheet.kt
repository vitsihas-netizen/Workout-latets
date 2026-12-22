package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.MuscleGroup
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText

private enum class SwapCatalogFilter {
  ALL,
  MAIN,
  VARIATIONS,
}

@Composable
fun ExerciseSwapSheet(
  replacingExercise: ExerciseDefinition?,
  showSaveToCycleOption: Boolean,
  onConfirmSelection: (newExerciseId: String, saveToCyclePlan: Boolean) -> Unit,
  onDismiss: () -> Unit,
  customExercises: List<ExerciseDefinition> = emptyList(),
  onOpenCreateCustomExercise: ((MuscleGroup?) -> Unit)? = null,
  defaultSaveToCycle: Boolean = false,
) {
  var searchQuery by remember { mutableStateOf("") }
  var catalogFilter by remember { mutableStateOf(SwapCatalogFilter.ALL) }
  var selectedGroup by remember { mutableStateOf<MuscleGroup?>(replacingExercise?.muscleGroup) }
  var saveToCyclePlan by remember(defaultSaveToCycle) { mutableStateOf(defaultSaveToCycle) }

  val allCatalog =
    remember(customExercises) {
      val combined =
        if (customExercises.isEmpty()) AnatomyCatalogSeed.exercises
        else (AnatomyCatalogSeed.exercises + customExercises).distinctBy { it.id }
      combined
    }
  val customIdSet = remember(customExercises) { customExercises.map { it.id }.toSet() }
  val mainCount = remember(allCatalog) { allCatalog.count { !it.isVariation } }
  val variationCount = remember(allCatalog) { allCatalog.count { it.isVariation } }

  val smartVariations =
    remember(replacingExercise?.id) {
      if (replacingExercise == null) emptyList()
      else AnatomyCatalogSeed.swapCandidatesFor(replacingExercise)
    }

  val filteredExercises =
    remember(searchQuery, catalogFilter, selectedGroup, replacingExercise?.id, allCatalog) {
      val q = searchQuery.trim().lowercase()
      allCatalog.filter { ex ->
        if (ex.id == replacingExercise?.id) return@filter false
        val matchesScope =
          when (catalogFilter) {
            SwapCatalogFilter.ALL -> true
            SwapCatalogFilter.MAIN -> !ex.isVariation
            SwapCatalogFilter.VARIATIONS -> ex.isVariation
          }
        val matchesGroup = selectedGroup == null || ex.muscleGroup == selectedGroup
        val matchesQuery =
          q.isEmpty() ||
            ex.name.lowercase().contains(q) ||
            ex.equipment.lowercase().contains(q) ||
            (ex.variationTag?.lowercase()?.contains(q) == true) ||
            ex.primaryMuscles.any { it.lowercase().contains(q) }
        matchesScope && matchesGroup && matchesQuery
      }
    }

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
        eyebrow = if (replacingExercise != null) "SWAP EXERCISE" else "ADD EXERCISE",
        title = replacingExercise?.name ?: "Pick from ${allCatalog.size} Movements",
        onClose = onDismiss,
        closeButtonTag = "close_swap_sheet_btn",
      )

      if (showSaveToCycleOption) {
        Spacer(modifier = Modifier.height(6.dp))
        AppSegmentedToggle(
          options =
            listOf(
              SegmentedOption(false, "Just Today", "swap_just_today_opt"),
              SegmentedOption(true, "Save to Cycle Plan", "swap_save_cycle_opt"),
            ),
          selected = saveToCyclePlan,
          onSelect = { saveToCyclePlan = it },
          fillMaxWidth = true,
          isCapsule = false,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      AppSearchField(
        value = searchQuery,
        onValueChange = { searchQuery = it.take(50) },
        placeholder = "Search standing, cable, incline, muscle...",
        modifier = Modifier.testTag("swap_search_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      if (onOpenCreateCustomExercise != null) {
        AppOutlinedActionButton(
          onClick = { onOpenCreateCustomExercise(selectedGroup) },
          borderColor = CobaltPrimary,
          contentColor = CobaltPrimary,
          modifier = Modifier.fillMaxWidth().testTag("open_create_custom_ex_btn"),
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Create Custom Exercise", maxLines = 1)
        }
        Spacer(modifier = Modifier.height(6.dp))
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(SwapCatalogFilter.entries) { scope ->
          val scopeLabel =
            when (scope) {
              SwapCatalogFilter.ALL -> "All (${allCatalog.size})"
              SwapCatalogFilter.MAIN -> "Main ($mainCount)"
              SwapCatalogFilter.VARIATIONS -> "Variations ($variationCount)"
            }
          AppChoiceChip(
            label = scopeLabel,
            selected = catalogFilter == scope,
            onClick = { catalogFilter = scope },
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
          AppChoiceChip(
            label = "All Muscles",
            selected = selectedGroup == null,
            onClick = { selectedGroup = null },
          )
        }
        items(MuscleGroup.entries) { group ->
          AppChoiceChip(
            label = group.displayName,
            selected = selectedGroup == group,
            onClick = { selectedGroup = if (selectedGroup == group) null else group },
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (smartVariations.isNotEmpty() && searchQuery.isBlank() && catalogFilter == SwapCatalogFilter.ALL) {
          item {
            Text(
              text = "DIRECT VARIATIONS & SAME MOVEMENT PATTERN",
              style = MaterialTheme.typography.labelMedium,
              color = IndigoAccent,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          items(smartVariations.take(6), key = { "smart_${it.id}" }) { candidate ->
            SwapCandidateRow(
              exercise = candidate,
              highlightBadge = candidate.variationTag ?: "Variation Match",
              highlightBg = IndigoContainer,
              highlightFg = IndigoAccent,
              onSelect = { onConfirmSelection(candidate.id, saveToCyclePlan) },
            )
          }
          item {
            Text(
              text = "FULL CATALOG (${filteredExercises.size})",
              style = MaterialTheme.typography.labelMedium,
              color = SlateSecondaryText,
              modifier = Modifier.padding(top = 6.dp),
            )
          }
        }

        items(filteredExercises, key = { it.id }) { ex ->
          val isCustom = ex.id in customIdSet || ex.id.startsWith("custom_")
          SwapCandidateRow(
            exercise = ex,
            highlightBadge =
              when {
                isCustom -> "Custom"
                ex.isVariation -> ex.variationTag ?: "Variation"
                else -> "Main Lift"
              },
            highlightBg =
              when {
                isCustom -> IndigoContainer
                ex.isVariation -> CobaltContainer
                else -> EmeraldContainer
              },
            highlightFg =
              when {
                isCustom -> IndigoAccent
                ex.isVariation -> CobaltPrimary
                else -> EmeraldDeepText
              },
            onSelect = { onConfirmSelection(ex.id, saveToCyclePlan) },
          )
        }
      }
    }
  }
}

@Composable
private fun SwapCandidateRow(
  exercise: ExerciseDefinition,
  highlightBadge: String,
  highlightBg: androidx.compose.ui.graphics.Color,
  highlightFg: androidx.compose.ui.graphics.Color,
  onSelect: () -> Unit,
) {
  BentoCard(
    onClick = onSelect,
    borderColor = AppTheme.colors.separator,
    contentPadding = PaddingValues(12.dp),
    modifier = Modifier.testTag("swap_candidate_${exercise.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          MetricPill(
            text = highlightBadge,
            containerColor = highlightBg,
            contentColor = highlightFg,
          )
          Text(
            text = exercise.muscleGroup.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = SlateSecondaryText,
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = exercise.name,
          style = MaterialTheme.typography.titleMedium,
          color = SlatePrimaryText,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${exercise.equipment} • ${exercise.prescriptionSummary}",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Surface(
        shape = AppDesignTokens.ControlShape,
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianSurface),
        modifier = Modifier.size(40.dp),
      ) {
        Icon(
          imageVector = Icons.Default.SwapHoriz,
          contentDescription = "Select ${exercise.name}",
          tint = PureCardSurface,
          modifier = Modifier.padding(8.dp),
        )
      }
    }
  }
}
