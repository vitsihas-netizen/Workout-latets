package com.example.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.MuscleGroup
import com.example.domain.model.MuscleVolumeStatus
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppAlertDialog
import com.example.ui.components.AppDestructiveButton
import com.example.ui.components.AppTextButton
import com.example.ui.components.BentoCard
import com.example.ui.components.MetricPill
import com.example.ui.components.VolumeLandmarkBar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.DisplayNumericLarge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine

@Composable
fun AnalyticsKpiSummaryTable(
  sessionsCount: Int,
  workingSetsCount: Int,
  totalPrs: Int,
) {
  BentoCard(contentPadding = PaddingValues(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(
        modifier =
          Modifier.weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(CobaltContainer.copy(alpha = 0.55f))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = sessionsCount.toString(),
          style = DisplayNumericLarge,
          color = CobaltPrimary,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
        Text(
          text = "SESSIONS",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = SlateSecondaryText,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Column(
        modifier =
          Modifier.weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(EmeraldContainer.copy(alpha = 0.55f))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = workingSetsCount.toString(),
          style = DisplayNumericLarge,
          color = EmeraldDeepText,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
        Text(
          text = "WORK SETS",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = SlateSecondaryText,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Column(
        modifier =
          Modifier.weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(SoftMistSurface)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = totalPrs.toString(),
          style = DisplayNumericLarge,
          color = SlatePrimaryText,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
        Text(
          text = "e1RM PRs",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = SlateSecondaryText,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun WeeklyVolumeLandmarksTable(
  weeklyVolume: List<MuscleVolumeStatus>,
  onOpenMuscleHistory: (MuscleGroup) -> Unit,
) {
  BentoCard(contentPadding = PaddingValues(0.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "MUSCLE",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = SlateSecondaryText,
        modifier = Modifier.weight(1.25f),
      )
      Text(
        text = "SETS / GOAL",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = SlateSecondaryText,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1.0f),
      )
      Text(
        text = "ZONE",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = SlateSecondaryText,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1.15f),
      )
    }
    HorizontalDivider(thickness = 0.75.dp, color = TableGridLine.copy(alpha = 0.65f))

    weeklyVolume.forEachIndexed { idx, status ->
      val group = status.muscleGroup
      val barColor =
        when {
          status.totalEffectiveSets > group.mrvSets -> AmberWarning
          status.totalEffectiveSets >= group.mavMinSets -> EmeraldSuccess
          status.totalEffectiveSets >= group.mevSets -> CobaltPrimary
          else -> SlateSecondaryText
        }
      val zoneTextColor =
        when {
          status.totalEffectiveSets > group.mrvSets -> AmberDeepText
          status.totalEffectiveSets >= group.mavMinSets -> EmeraldDeepText
          status.totalEffectiveSets >= group.mevSets -> CobaltPrimary
          else -> SlateSecondaryText
        }
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable { onOpenMuscleHistory(group) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = group.displayName,
            style = MaterialTheme.typography.titleSmall,
            color = SlatePrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.25f).padding(end = 6.dp),
          )
          Text(
            text = "${PlateAndWarmupCalculator.formatNumber(status.totalEffectiveSets)} / ${group.mevSets}–${group.mavMaxSets}",
            style = NumericTabularSmall.copy(fontWeight = FontWeight.SemiBold),
            color = SlatePrimaryText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.0f),
          )
          Row(
            modifier = Modifier.weight(1.15f).padding(start = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = status.zoneLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = zoneTextColor,
              maxLines = 1,
              textAlign = TextAlign.End,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Open ${group.displayName} details",
              tint = SlateSecondaryText,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        VolumeLandmarkBar(
          effectiveSets = status.totalEffectiveSets,
          mevSets = group.mevSets,
          mavMaxSets = group.mavMaxSets,
          mrvSets = group.mrvSets,
          activeColor = if (barColor == SlateSecondaryText) CobaltPrimary else barColor,
        )
      }
      if (idx < weeklyVolume.lastIndex) {
        HorizontalDivider(
          thickness = 0.75.dp,
          color = TableGridLine.copy(alpha = 0.55f),
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }
  }
}

@Composable
fun SessionHistoryCard(
  session: WorkoutSessionEntity,
  setCount: Int,
  formattedDate: String,
  unit: WeightUnit,
  onOpenDetail: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val tonnageText = PlateAndWarmupCalculator.formatWeightFromKg(session.totalTonnageKg, unit)
  BentoCard(
    contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
    onClick = onOpenDetail,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "${session.muscleGroup.displayName} • Wk ${session.weekNumber}",
            style = MaterialTheme.typography.titleSmall,
            color = SlatePrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (session.isDeloadSession) {
            MetricPill(
              text = "Deload",
              containerColor = AmberContainer,
              contentColor = AmberDeepText,
            )
          }
        }
        Text(
          text = "$formattedDate • $setCount sets • $tonnageText",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (session.notes.isNotBlank()) {
          Spacer(modifier = Modifier.height(1.dp))
          Text(
            text = session.notes,
            style = MaterialTheme.typography.bodySmall,
            color = CobaltPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      IconButton(
        onClick = onRequestDelete,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = "Delete session",
          tint = SlateSecondaryText,
        )
      }
    }
  }
}

@Composable
fun DeleteSessionDialog(
  session: WorkoutSessionEntity,
  formattedDate: String,
  onConfirmDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  AppAlertDialog(
    onDismissRequest = onDismiss,
    eyebrow = "Remove Workout",
    eyebrowColor = com.example.ui.theme.CrimsonDanger,
    title = "Delete ${session.muscleGroup.displayName} Session?",
    body = {
      Text(
        text = "This will permanently remove the logged workout from $formattedDate and all its sets.",
        style = MaterialTheme.typography.bodyMedium,
        color = SlateSecondaryText,
      )
    },
    confirmButton = {
      AppDestructiveButton(onClick = onConfirmDelete) {
        Text("Delete")
      }
    },
    dismissButton = {
      AppTextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
