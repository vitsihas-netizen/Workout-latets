package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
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
import androidx.compose.ui.unit.dp
import com.example.data.local.LoggedSetEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailSheet(
  exercise: ExerciseDefinition,
  historySets: List<LoggedSetEntity>,
  sessions: List<WorkoutSessionEntity> = emptyList(),
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode = IntensityDisplayMode.RIR,
  onSelectRelatedExercise: ((ExerciseDefinition) -> Unit)? = null,
  onDismiss: () -> Unit,
) {
  val completedHistory = remember(historySets) { historySets.filter { it.completed } }
  val workingHistory =
    remember(completedHistory) { completedHistory.filter { it.setType != SetType.WARMUP } }
  val bestE1Rm = workingHistory.maxOfOrNull { it.estimated1RmKg } ?: 0.0
  val heaviestWeight = workingHistory.maxOfOrNull { it.weightKg } ?: 0.0
  val sessionLookup = remember(sessions) { sessions.associateBy { it.id } }
  val groupedBySession =
    remember(completedHistory) {
      completedHistory
        .groupBy { it.sessionId }
        .entries
        .sortedByDescending { entry ->
          sessionLookup[entry.key]?.endedAt ?: entry.value.maxOfOrNull { it.loggedAt } ?: 0L
        }
    }
  val dateFormatter = remember { SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()) }

  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = AlabasterBackground,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      MetricPill(
        text = "${exercise.muscleGroup.displayName} • ${exercise.equipment}",
        containerColor = CobaltContainer,
        contentColor = CobaltPrimary,
        icon = Icons.Default.FitnessCenter,
        modifier = Modifier.testTag("exercise_header_pill"),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = exercise.name,
        style = MaterialTheme.typography.headlineMedium,
        color = SlatePrimaryText,
      )
      Text(
        text = "${exercise.targetArea} — ${exercise.goal}",
        style = MaterialTheme.typography.bodyMedium,
        color = SlateSecondaryText,
        modifier = Modifier.padding(top = 2.dp),
      )

      Spacer(modifier = Modifier.height(14.dp))

      var selectedRegionId by remember(exercise.id) { mutableStateOf<String?>(null) }

      AnatomyDiagramCanvas(
        primaryMuscles = exercise.primaryMuscles,
        secondaryMuscles = exercise.secondaryMuscles,
        selectedRegionId = selectedRegionId,
        onSelectRegion = { selectedRegionId = it },
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Grouped Anatomical Muscle Labels (explicit text groups for accessibility, not color alone)
      BentoCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Anatomical Muscle Labels",
            style = MaterialTheme.typography.titleSmall,
            color = SlatePrimaryText,
          )
          Text(
            text = "Tap to pinpoint",
            style = MaterialTheme.typography.labelSmall,
            color = SlateSecondaryText,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Primary Targets",
          style = MaterialTheme.typography.labelSmall,
          color = CrimsonAnatomy,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          exercise.primaryMuscles.forEach { muscle ->
            val mappedIds = remember(muscle) { AnatomyMuscleCatalog.mapLabelToRegionIds(muscle) }
            val isFocused = selectedRegionId != null && selectedRegionId in mappedIds
            val muscleTag = remember(muscle) { muscle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_') }
            AppPill(
              text = muscle,
              containerColor = if (isFocused) CrimsonAnatomy else CrimsonContainer,
              contentColor = if (isFocused) OnAccentLight else CrimsonAnatomy,
              borderColor = CrimsonAnatomy.copy(alpha = if (isFocused) 1f else 0.3f),
              maxLines = 2,
              onClick = {
                val targetId = mappedIds.firstOrNull()
                selectedRegionId = if (isFocused) null else targetId
              },
              modifier = Modifier.align(Alignment.CenterVertically).testTag("muscle_chip_$muscleTag"),
              visualModifier = Modifier.testTag("muscle_chip_visual_$muscleTag"),
            )
          }
        }
        if (exercise.secondaryMuscles.isNotEmpty()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Secondary Synergists",
            style = MaterialTheme.typography.labelSmall,
            color = AmberDeepText,
          )
          Spacer(modifier = Modifier.height(2.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
          ) {
            exercise.secondaryMuscles.forEach { muscle ->
              val mappedIds = remember(muscle) { AnatomyMuscleCatalog.mapLabelToRegionIds(muscle) }
              val isFocused = selectedRegionId != null && selectedRegionId in mappedIds
              val muscleTag = remember(muscle) { muscle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_') }
              AppPill(
                text = muscle,
                containerColor = if (isFocused) AmberDeepText else AmberContainer,
                contentColor = if (isFocused) OnAccentLight else AmberDeepText,
                borderColor = AmberDeepText.copy(alpha = if (isFocused) 1f else 0.3f),
                maxLines = 2,
                onClick = {
                  val targetId = mappedIds.firstOrNull()
                  selectedRegionId = if (isFocused) null else targetId
                },
                modifier = Modifier.align(Alignment.CenterVertically).testTag("muscle_chip_$muscleTag"),
                visualModifier = Modifier.testTag("muscle_chip_visual_$muscleTag"),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      BentoCard {
        Text(
          text = "Form Cues & Visual Execution",
          style = MaterialTheme.typography.titleMedium,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(8.dp))
        exercise.formCues.forEach { cue ->
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = EmeraldSuccess,
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = cue,
              style = MaterialTheme.typography.bodyMedium,
              color = SlatePrimaryText,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      BentoCard(contentPadding = PaddingValues(0.dp)) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
          Column(modifier = Modifier.weight(1.2f).padding(16.dp)) {
            Text(
              text = "BASE PRESCRIPTION",
              style = MaterialTheme.typography.labelSmall,
              color = SlateSecondaryText,
            )
            Text(
              text = exercise.prescriptionSummary,
              style = MaterialTheme.typography.titleSmall,
              color = SlatePrimaryText,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          Column(
            modifier = Modifier.weight(1f).padding(16.dp),
            horizontalAlignment = Alignment.End,
          ) {
            Text(
              text = "BEST e1RM",
              style = MaterialTheme.typography.labelSmall,
              color = SlateSecondaryText,
            )
            Text(
              text =
                if (bestE1Rm > 0.0) PlateAndWarmupCalculator.formatWeightFromKg(bestE1Rm, unit)
                else "—",
              style = NumericTabularMedium,
              color = CobaltPrimary,
              modifier = Modifier.padding(top = 4.dp),
            )
            if (heaviestWeight > 0.0) {
              Text(
                text =
                  "Top: ${PlateAndWarmupCalculator.formatWeightFromKg(heaviestWeight, unit)}",
                style = MaterialTheme.typography.labelSmall,
                color = SlateSecondaryText,
              )
            }
          }
        }
      }

      val relatedVariations = remember(exercise.id) { AnatomyCatalogSeed.swapCandidatesFor(exercise).take(6) }
      if (exercise.scienceNote.isNotBlank() || exercise.progressionRule.isNotBlank() || relatedVariations.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        BentoCard {
          if (exercise.progressionRule.isNotBlank()) {
            Text(
              text = "PROGRESSION RULE",
              style = MaterialTheme.typography.labelSmall,
              color = CobaltPrimary,
            )
            Text(
              text = exercise.progressionRule,
              style = MaterialTheme.typography.bodySmall,
              color = SlatePrimaryText,
              modifier = Modifier.padding(top = 2.dp),
            )
          }
          if (exercise.scienceNote.isNotBlank()) {
            if (exercise.progressionRule.isNotBlank()) Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "BIOMECHANICS & HYPERTROPHY NOTE",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldDeepText,
            )
            Text(
              text = exercise.scienceNote,
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
              modifier = Modifier.padding(top = 2.dp),
            )
          }
          if (relatedVariations.isNotEmpty()) {
            if (exercise.scienceNote.isNotBlank() || exercise.progressionRule.isNotBlank()) {
              Spacer(modifier = Modifier.height(10.dp))
            }
            Text(
              text = "RELATED VARIATIONS & SWAPS",
              style = MaterialTheme.typography.labelSmall,
              color = SlateSecondaryText,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              relatedVariations.forEach { rel ->
                AppPill(
                  text = rel.name,
                  containerColor = CobaltContainer,
                  contentColor = CobaltPrimary,
                  onClick =
                    if (onSelectRelatedExercise != null) {
                      { onSelectRelatedExercise(rel) }
                    } else null,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      SectionHeader(
        title = "Logged Exercise History",
        subtitle =
          if (groupedBySession.isEmpty()) "No sets recorded yet"
          else "${groupedBySession.size} session${if (groupedBySession.size > 1) "s" else ""} • ${workingHistory.size} working sets",
      )
      Spacer(modifier = Modifier.height(8.dp))

      if (groupedBySession.isEmpty()) {
        BentoCard {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "No history for ${exercise.name} yet",
              style = MaterialTheme.typography.titleSmall,
              color = SlatePrimaryText,
            )
            Text(
              text =
                "Start a ${exercise.muscleGroup.displayName} workout from the Today tab to track every set, weight, rep, and RIR.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          groupedBySession.forEach { (sessionId, sessionSets) ->
            val session = sessionLookup[sessionId]
            val timestamp = session?.endedAt ?: sessionSets.maxOfOrNull { it.loggedAt } ?: 0L
            val orderedSets = sessionSets.sortedBy { it.setOrder }
            val sessionVolume =
              orderedSets
                .filter { it.setType != SetType.WARMUP }
                .sumOf { it.weightKg * it.reps }

            BentoCard {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = dateFormatter.format(Date(timestamp)),
                    style = MaterialTheme.typography.titleSmall,
                    color = SlatePrimaryText,
                  )
                  val subtitleParts = buildList {
                    session?.let { add("Week ${it.weekNumber}") }
                    if (session?.isDeloadSession == true) add("Deload")
                    add("Volume: ${PlateAndWarmupCalculator.formatWeightFromKg(sessionVolume, unit)}")
                  }
                  Text(
                    text = subtitleParts.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSecondaryText,
                  )
                }
                if (orderedSets.any { it.isPr }) {
                  MetricPill(
                    text = "PR Set",
                    containerColor = AmberContainer,
                    contentColor = AmberDeepText,
                  )
                } else {
                  MetricPill(
                    text = "${orderedSets.count { it.setType != SetType.WARMUP }} sets",
                    containerColor = EmeraldContainer,
                    contentColor = EmeraldDeepText,
                  )
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              HorizontalDivider(color = TableGridLine)
              Spacer(modifier = Modifier.height(4.dp))

              var workingCounter = 0
              orderedSets.forEachIndexed { idx, set ->
                if (set.setType == SetType.WORKING) workingCounter++
                LoggedSetHistoryRow(
                  displayIndex = if (set.setType == SetType.WORKING) workingCounter else set.setOrder,
                  set = set,
                  unit = unit,
                  intensityMode = intensityMode,
                )
                if (idx < orderedSets.lastIndex) {
                  HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
