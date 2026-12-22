package com.example.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.MuscleGroup
import com.example.domain.model.MuscleVolumeStatus
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.BentoCard
import com.example.ui.components.MuscleGroupGlyph
import com.example.ui.components.VolumeLandmarkBar
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.accentPalette

@Composable
fun MuscleGroupSplitCard(
  group: MuscleGroup,
  movementCount: Int,
  volumeStatus: MuscleVolumeStatus?,
  lastSession: WorkoutSessionEntity?,
  isRecommendedToday: Boolean = false,
  onStartWorkout: () -> Unit,
  onOpenMuscleHistory: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val effectiveSets = volumeStatus?.totalEffectiveSets ?: 0.0
  val palette = group.accentPalette()
  val barColor =
    when {
      effectiveSets > group.mrvSets -> CrimsonAnatomy
      effectiveSets >= group.mavMinSets -> EmeraldSuccess
      effectiveSets >= group.mevSets -> CobaltPrimary
      else -> AmberWarning
    }
  val milestoneText =
    when {
      effectiveSets > group.mrvSets -> "Over MRV — consider rest"
      effectiveSets >= group.mavMinSets -> "In optimal growth zone ✓"
      effectiveSets >= group.mevSets -> "${PlateAndWarmupCalculator.formatNumber((group.mavMinSets - effectiveSets).coerceAtLeast(0.0))} sets to sweet spot"
      effectiveSets > 0.0 -> "${PlateAndWarmupCalculator.formatNumber((group.mevSets - effectiveSets).coerceAtLeast(0.0))} sets to MEV"
      else -> "Target ${group.mevSets}+ sets/wk"
    }
  val milestoneColor =
    when {
      effectiveSets > group.mrvSets -> CrimsonAnatomy
      effectiveSets >= group.mavMinSets -> EmeraldDeepText
      effectiveSets >= group.mevSets -> CobaltPrimary
      else -> SlateSecondaryText
    }

  // Law of Similarity, Choice Paradox & Hick's Law:
  // Only the recommended split gets the bold primary fill; all others share a calm, uniform action style.
  BentoCard(
    contentPadding = PaddingValues(0.dp),
    borderColor = if (isRecommendedToday) CobaltPrimary.copy(alpha = 0.65f) else TableGridLine,
    borderWidth = if (isRecommendedToday) 1.5.dp else 1.dp,
    onClick = onOpenMuscleHistory,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MuscleGroupGlyph(muscleGroup = group, boxSize = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = group.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = SlatePrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          val historyTag =
            if (lastSession != null) {
              "Last ${MesocycleCalendarEngine.formatShortMonthDay(MesocycleCalendarEngine.epochDayFromMillis(lastSession.endedAt))}"
            } else {
              "Not trained yet"
            }
          Text(
            text = "$movementCount moves • $historyTag",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(modifier = Modifier.width(10.dp))

      if (isRecommendedToday) {
        AppPrimaryButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onStartWorkout()
          },
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.testTag("start_${group.name.lowercase()}_btn"),
        ) {
          Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Start", style = MaterialTheme.typography.labelLarge)
        }
      } else {
        AppOutlinedActionButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onStartWorkout()
          },
          borderColor = CobaltPrimary.copy(alpha = 0.45f),
          contentColor = CobaltPrimary,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.testTag("start_${group.name.lowercase()}_btn"),
        ) {
          Text("Start", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Law of Prägnanz: Clean tonal progress footer with zero noisy spreadsheet dividers
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(if (isRecommendedToday) CobaltContainer.copy(alpha = 0.45f) else SoftMistSurface.copy(alpha = 0.42f))
          .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${PlateAndWarmupCalculator.formatNumber(effectiveSets)} / ${group.mevSets}–${group.mavMaxSets} sets",
          style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold),
          color = SlatePrimaryText,
          maxLines = 1,
        )
        Text(
          text = "$milestoneText ›",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = if (group == MuscleGroup.ABS && milestoneColor == palette.primary) AmberDeepText else milestoneColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      VolumeLandmarkBar(
        effectiveSets = effectiveSets,
        mevSets = group.mevSets,
        mavMaxSets = group.mavMaxSets,
        mrvSets = group.mrvSets,
        activeColor = barColor,
      )
    }
  }
}

@Composable
fun RecentSessionSummaryCard(
  session: WorkoutSessionEntity,
  setCount: Int,
  unit: WeightUnit,
  onOpenSessionDetail: () -> Unit,
) {
  val dateLabel =
    MesocycleCalendarEngine.formatShortMonthDay(
      MesocycleCalendarEngine.epochDayFromMillis(session.endedAt)
    )

  BentoCard(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    onClick = onOpenSessionDetail,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${session.muscleGroup.displayName} • Wk ${session.weekNumber}",
          style = MaterialTheme.typography.titleSmall,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "$dateLabel • $setCount sets • ${
            PlateAndWarmupCalculator.formatWeightFromKg(session.totalTonnageKg, unit)
          }${if (session.isDeloadSession) " • Deload" else ""}",
          style = NumericTabularSmall,
          color = SlateSecondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = "Inspect session sets",
        tint = SlateSecondaryText,
      )
    }
  }
}
