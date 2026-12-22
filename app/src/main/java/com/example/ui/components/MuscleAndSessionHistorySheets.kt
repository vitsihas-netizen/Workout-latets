package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LoggedSetEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.MuscleGroup
import com.example.domain.model.MuscleVolumeStatus
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MuscleGroupHistorySheet(
  muscleGroup: MuscleGroup,
  volumeStatus: MuscleVolumeStatus?,
  sessions: List<WorkoutSessionEntity>,
  allLoggedSets: List<LoggedSetEntity>,
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode,
  onStartWorkout: () -> Unit,
  onInspectCues: () -> Unit,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
  onOpenGlossary: () -> Unit,
  onDismiss: () -> Unit,
) {
  val dateFormatter = remember { SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()) }
  val groupSessions = remember(sessions, muscleGroup) {
    sessions.filter { it.muscleGroup == muscleGroup }
  }
  val groupExercises = remember(muscleGroup) { AnatomyCatalogSeed.byGroup(muscleGroup) }
  val setsBySessionId = remember(allLoggedSets) { allLoggedSets.groupBy { it.sessionId } }
  val setsByExerciseId = remember(allLoggedSets) { allLoggedSets.groupBy { it.exerciseId } }

  val effectiveSets = volumeStatus?.totalEffectiveSets ?: 0.0
  val zoneColor =
    when {
      effectiveSets > muscleGroup.mrvSets -> CrimsonAnatomy
      effectiveSets >= muscleGroup.mavMinSets -> EmeraldSuccess
      effectiveSets >= muscleGroup.mevSets -> CobaltPrimary
      else -> AmberDeepText
    }

  val beginnerGuidance =
    when {
      effectiveSets == 0.0 ->
        "No sets logged this week yet. Aim for ${muscleGroup.mevSets}–${muscleGroup.mavMaxSets} weekly sets to grow ${muscleGroup.displayName}."
      effectiveSets < muscleGroup.mvSets ->
        "You've done ${PlateAndWarmupCalculator.formatNumber(effectiveSets)} sets. Reach ${muscleGroup.mvSets} sets to maintain, or ${muscleGroup.mevSets}+ to grow."
      effectiveSets < muscleGroup.mevSets ->
        "Maintenance zone (${muscleGroup.mvSets}–${muscleGroup.mevSets - 1} sets). Add a few more sets to hit your growth threshold (${muscleGroup.mevSets}+)."
      effectiveSets < muscleGroup.mavMinSets ->
        "Growing (MEV reached)! Ideal sweet spot is ${muscleGroup.mavMinSets}–${muscleGroup.mavMaxSets} weekly sets."
      effectiveSets <= muscleGroup.mavMaxSets ->
        "Optimal growth sweet spot (MAV: ${muscleGroup.mavMinSets}–${muscleGroup.mavMaxSets} sets). Great progress!"
      effectiveSets <= muscleGroup.mrvSets ->
        "High volume—approaching your recovery limit (${muscleGroup.mrvSets} sets). Monitor soreness & sleep."
      else ->
        "Above your recovery limit (>${muscleGroup.mrvSets} sets). Consider a lighter Deload week."
    }

  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = AlabasterBackground,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        MetricPill(
          text = "${groupExercises.size} Exercises • ${groupSessions.size} Logged Sessions",
          containerColor = CobaltContainer,
          contentColor = CobaltPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = muscleGroup.displayName,
          style = MaterialTheme.typography.headlineMedium,
          color = SlatePrimaryText,
        )
      }
      Text(
        text = muscleGroup.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = SlateSecondaryText,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AppOutlinedActionButton(
          onClick = onInspectCues,
          modifier = Modifier.weight(1f),
        ) {
          Text("Form & Cues")
        }
        AppPrimaryButton(
          onClick = onStartWorkout,
          modifier = Modifier.weight(1.3f),
        ) {
          Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Start ${muscleGroup.displayName}")
        }
      }

      BentoCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Weekly Volume Status",
              style = MaterialTheme.typography.titleMedium,
              color = SlatePrimaryText,
            )
            Text(
              text =
                "${PlateAndWarmupCalculator.formatNumber(effectiveSets)} effective sets (Direct ${
                  PlateAndWarmupCalculator.formatNumber(volumeStatus?.directSets ?: 0.0)
                } + Indirect ${PlateAndWarmupCalculator.formatNumber(volumeStatus?.indirectSets ?: 0.0)})",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
          Box(
            modifier =
              Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenGlossary),
            contentAlignment = Alignment.CenterEnd,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "Explain MV, MEV, MAV, and MRV",
              tint = SlatePrimaryText,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        VolumeLandmarkBar(
          effectiveSets = effectiveSets,
          mevSets = muscleGroup.mevSets,
          mavMaxSets = muscleGroup.mavMaxSets,
          mrvSets = muscleGroup.mrvSets,
          activeColor = zoneColor,
        )
        Spacer(modifier = Modifier.height(10.dp))
        BorderedTableBox(cornerRadius = AppDesignTokens.ControlCornerRadius, borderWidth = 1.dp) {
          Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            LandmarkTableCell("KEEP (MV)", "${muscleGroup.mvSets} sets", SlatePrimaryText, Modifier.weight(1f))
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
            LandmarkTableCell("GROWTH (MEV)", "${muscleGroup.mevSets} sets", CobaltPrimary, Modifier.weight(1f))
          }
          HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
          Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            LandmarkTableCell(
              "SWEET SPOT (MAV)",
              "${muscleGroup.mavMinSets}–${muscleGroup.mavMaxSets} sets",
              EmeraldDeepText,
              Modifier.weight(1f),
            )
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
            LandmarkTableCell("LIMIT (MRV)", "${muscleGroup.mrvSets} sets", AmberDeepText, Modifier.weight(1f))
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = beginnerGuidance,
          style = MaterialTheme.typography.bodySmall,
          color = SlatePrimaryText,
        )
      }

      SectionHeader(
        title = "${muscleGroup.displayName} Workout History",
        subtitle = "Every session & exact sets you logged",
      )

      if (groupSessions.isEmpty()) {
        BentoCard {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "No ${muscleGroup.displayName} sessions logged yet",
              style = MaterialTheme.typography.titleSmall,
              color = SlatePrimaryText,
            )
            Text(
              text =
                "Tap \"Start ${muscleGroup.displayName}\" above to log your first session and track set-by-set progress here.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
        }
      } else {
        groupSessions.forEach { session ->
          val sessionSets = setsBySessionId[session.id].orEmpty().sortedBy { it.setOrder }
          SessionBreakdownCard(
            session = session,
            sets = sessionSets,
            unit = unit,
            intensityMode = intensityMode,
            dateFormatter = dateFormatter,
            onOpenExerciseDetail = onOpenExerciseDetail,
          )
        }
      }

      SectionHeader(
        title = "Exercises in ${muscleGroup.displayName}",
        subtitle = "Tap any exercise to inspect form cues & full history",
      )

      groupExercises.forEach { ex ->
        val exWorking =
          setsByExerciseId[ex.id]
            .orEmpty()
            .filter { it.completed && it.setType != SetType.WARMUP }
        val bestE1Rm = exWorking.maxOfOrNull { it.estimated1RmKg } ?: 0.0
        val lastSet = exWorking.maxByOrNull { it.loggedAt }

        BentoCard(onClick = { onOpenExerciseDetail(ex) }) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = ex.name,
                style = MaterialTheme.typography.titleSmall,
                color = SlatePrimaryText,
              )
              Text(
                text =
                  if (lastSet != null) {
                    "Last: ${PlateAndWarmupCalculator.formatWeightFromKg(lastSet.weightKg, unit)} × ${lastSet.reps} • ${exWorking.size} sets logged"
                  } else {
                    "${ex.equipment} • ${ex.prescriptionSummary}"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = if (lastSet != null) CobaltPrimary else SlateSecondaryText,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (bestE1Rm > 0.0) {
                MetricPill(
                  text = "e1RM ${PlateAndWarmupCalculator.formatWeightFromKg(bestE1Rm, unit)}",
                  containerColor = CobaltContainer,
                  contentColor = CobaltPrimary,
                )
              }
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Inspect ${ex.name}",
                tint = SlatePrimaryText,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun LandmarkTableCell(
  title: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxHeight().padding(horizontal = 12.dp, vertical = 9.dp)) {
    Text(text = title, style = MaterialTheme.typography.labelSmall, color = SlateSecondaryText)
    Text(
      text = value,
      style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold),
      color = valueColor,
    )
  }
}
