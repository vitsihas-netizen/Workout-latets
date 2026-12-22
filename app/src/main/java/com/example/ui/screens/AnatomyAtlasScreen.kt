package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LoggedSetEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.MuscleGroup
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppHeaderActionButton
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppScreenHeader
import com.example.ui.components.AppSearchField
import com.example.ui.components.BentoCard
import com.example.ui.components.MetricPill
import com.example.ui.components.MuscleGroupGlyph
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface
import com.example.ui.theme.accentPalette

private enum class CatalogScopeFilter {
  ALL,
  MAIN,
  VARIATIONS,
}

@Composable
fun AnatomyAtlasScreen(
  selectedGroup: MuscleGroup?,
  onSelectGroup: (MuscleGroup?) -> Unit,
  allLoggedSets: List<LoggedSetEntity>,
  unit: WeightUnit,
  onSelectExercise: (ExerciseDefinition) -> Unit,
  modifier: Modifier = Modifier,
  bottomContentPadding: Dp = 16.dp,
  customExercises: List<ExerciseDefinition> = emptyList(),
  onOpenCreateCustomExercise: (() -> Unit)? = null,
) {
  var searchQuery by remember { mutableStateOf("") }
  var scopeFilter by remember { mutableStateOf(CatalogScopeFilter.ALL) }

  val allExercises =
    remember(customExercises) {
      if (customExercises.isEmpty()) AnatomyCatalogSeed.exercises
      else (AnatomyCatalogSeed.exercises + customExercises).distinctBy { it.id }
    }
  val customIdSet = remember(customExercises) { customExercises.map { it.id }.toSet() }
  val mainCount = remember(allExercises) { allExercises.count { !it.isVariation } }
  val variationCount = remember(allExercises) { allExercises.count { it.isVariation } }

  val bestByExercise =
    remember(allLoggedSets) {
      allLoggedSets
        .filter { it.completed && it.setType != SetType.WARMUP && it.estimated1RmKg > 0.0 }
        .groupBy { it.exerciseId }
        .mapValues { (_, sets) -> sets.maxOf { it.estimated1RmKg } }
    }

  val filteredExercises =
    remember(selectedGroup, searchQuery, scopeFilter, allExercises) {
      allExercises.filter { ex ->
        val matchesGroup = selectedGroup == null || ex.muscleGroup == selectedGroup
        val matchesScope =
          when (scopeFilter) {
            CatalogScopeFilter.ALL -> true
            CatalogScopeFilter.MAIN -> !ex.isVariation
            CatalogScopeFilter.VARIATIONS -> ex.isVariation
          }
        val q = searchQuery.trim().lowercase()
        val matchesQuery =
          q.isEmpty() ||
            ex.name.lowercase().contains(q) ||
            ex.equipment.lowercase().contains(q) ||
            ex.targetArea.lowercase().contains(q) ||
            (ex.variationTag?.lowercase()?.contains(q) == true) ||
            ex.primaryMuscles.any { it.lowercase().contains(q) } ||
            ex.secondaryMuscles.any { it.lowercase().contains(q) }
        matchesGroup && matchesScope && matchesQuery
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      AppScreenHeader(
        eyebrow = "EXERCISE ENCYCLOPEDIA & HISTORY",
        title = "Anatomy Atlas",
        modifier = Modifier.padding(top = 4.dp),
        trailing =
          if (onOpenCreateCustomExercise != null) {
            {
              AppHeaderActionButton(
                label = "Custom",
                icon = Icons.Default.Add,
                containerColor = CobaltContainer,
                contentColor = CobaltPrimary,
                borderColor = CobaltPrimary.copy(alpha = 0.35f),
                onClick = onOpenCreateCustomExercise,
                modifier = Modifier.testTag("atlas_add_custom_btn"),
              )
            }
          } else null,
      )
    }

    item {
      AppSearchField(
        value = searchQuery,
        onValueChange = { searchQuery = it.take(60) },
        placeholder = "Search exercise, muscle, or gear...",
        modifier = Modifier.testTag("anatomy_search_input"),
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(CatalogScopeFilter.entries) { scope ->
            val scopeLabel =
              when (scope) {
                CatalogScopeFilter.ALL -> "All (${allExercises.size})"
                CatalogScopeFilter.MAIN -> "Main ($mainCount)"
                CatalogScopeFilter.VARIATIONS -> "Variations ($variationCount)"
              }
            AppChoiceChip(
              label = scopeLabel,
              selected = scopeFilter == scope,
              onClick = { scopeFilter = scope },
              selectedContainerColor = CobaltPrimary,
              modifier = Modifier.testTag("atlas_scope_${scope.name}"),
            )
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            val selected = selectedGroup == null
            AppChoiceChip(
              label = "All Muscles",
              selected = selected,
              onClick = { onSelectGroup(null) },
            )
          }
          items(MuscleGroup.entries) { group ->
            val selected = selectedGroup == group
            AppChoiceChip(
              label = group.displayName,
              selected = selected,
              onClick = { onSelectGroup(if (selectedGroup == group) null else group) },
            )
          }
        }
      }
    }

    if (filteredExercises.isEmpty()) {
      item {
        BentoCard {
          Text(
            text = "No matching exercises",
            style = MaterialTheme.typography.titleMedium,
            color = SlatePrimaryText,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Try searching by muscle head (e.g., Lateral Deltoid, Rectus Femoris) or reset your filters.",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
          )
          if (searchQuery.isNotBlank() || selectedGroup != null || scopeFilter != CatalogScopeFilter.ALL) {
            Spacer(modifier = Modifier.height(10.dp))
            AppOutlinedActionButton(
              onClick = {
                searchQuery = ""
                onSelectGroup(null)
                scopeFilter = CatalogScopeFilter.ALL
              },
              borderColor = CobaltPrimary,
              contentColor = CobaltPrimary,
            ) {
              Text("Clear Filters")
            }
          }
        }
      }
    } else {
      item {
        Text(
          text = "Showing ${filteredExercises.size} movement${if (filteredExercises.size == 1) "" else "s"}",
          style = MaterialTheme.typography.labelSmall,
          color = SlateSecondaryText,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }
      items(filteredExercises, key = { it.id }) { ex ->
        val bestE1Rm = bestByExercise[ex.id]
        val palette = ex.muscleGroup.accentPalette()
        val groupTextAccent = if (ex.muscleGroup == MuscleGroup.ABS) AmberDeepText else palette.primary
        BentoCard(
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
          onClick = { onSelectExercise(ex) },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              MuscleGroupGlyph(muscleGroup = ex.muscleGroup, boxSize = 42.dp)
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = ex.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = SlatePrimaryText,
                )
                Text(
                  text = ex.primaryMuscles.take(2).joinToString(" • "),
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateSecondaryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                val isCustom = ex.id in customIdSet || ex.id.startsWith("custom_")
                if (isCustom) {
                  Spacer(modifier = Modifier.height(4.dp))
                  MetricPill(
                    text = "Custom",
                    containerColor = IndigoContainer,
                    contentColor = IndigoAccent,
                  )
                } else if (ex.isVariation && !ex.variationTag.isNullOrBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  MetricPill(
                    text = ex.variationTag,
                    containerColor = CobaltContainer,
                    contentColor = CobaltPrimary,
                  )
                }
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Inspect exercise anatomy and history",
              tint = SlateSecondaryText,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(thickness = 0.75.dp, color = TableGridLine.copy(alpha = 0.65f))
          Spacer(modifier = Modifier.height(8.dp))

          // Law of Prägnanz: clean single-line metadata strip instead of dense spreadsheet dividers
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${ex.muscleGroup.displayName} • ${ex.equipment} • ${ex.prescriptionSummary}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
              color = groupTextAccent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Text(
              text =
                if (bestE1Rm != null) "PR ${PlateAndWarmupCalculator.formatWeightFromKg(bestE1Rm, unit)}"
                else "Not logged",
              style = NumericTabularSmall,
              color = if (bestE1Rm != null) EmeraldDeepText else SlateSecondaryText,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
