package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DisplayNumericLarge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutSessionDetailSheet(
  session: WorkoutSessionEntity,
  sessionSets: List<LoggedSetEntity>,
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
  onDismiss: () -> Unit,
) {
  val dateFormatter = remember { SimpleDateFormat("EEE, MMM d, yyyy • h:mm a", Locale.getDefault()) }
  val durationMin = ((session.endedAt - session.startedAt) / 60000L).coerceAtLeast(1L)
  val workingCount = sessionSets.count { it.completed && it.setType != SetType.WARMUP }
  val prCount = sessionSets.count { it.isPr }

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
      MetricPill(
        text =
          if (session.isDeloadSession) "Week ${session.weekNumber} • Deload Session"
          else "Week ${session.weekNumber} • Working Session",
        containerColor = if (session.isDeloadSession) AmberContainer else EmeraldContainer,
        contentColor = if (session.isDeloadSession) AmberDeepText else EmeraldDeepText,
      )
      Text(
        text = "${session.muscleGroup.displayName} Workout",
        style = MaterialTheme.typography.headlineMedium,
        color = SlatePrimaryText,
      )
      Text(
        text = dateFormatter.format(Date(session.endedAt)),
        style = MaterialTheme.typography.bodyMedium,
        color = SlateSecondaryText,
      )

      BorderedTableBox(cornerRadius = AppDesignTokens.InsetCardCornerRadius, borderWidth = AppTheme.borders.standard) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(TableHeaderSurface)
              .height(IntrinsicSize.Min),
        ) {
          Text(
            text = "TONNAGE",
            style = MaterialTheme.typography.labelSmall,
            color = SlatePrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1.2f).padding(vertical = 8.dp),
          )
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          Text(
            text = "SETS",
            style = MaterialTheme.typography.labelSmall,
            color = SlatePrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.8f).padding(vertical = 8.dp),
          )
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          Text(
            text = "DURATION",
            style = MaterialTheme.typography.labelSmall,
            color = SlatePrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.9f).padding(vertical = 8.dp),
          )
        }
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
          Text(
            text = PlateAndWarmupCalculator.formatWeightFromKg(session.totalTonnageKg, unit),
            style = DisplayNumericLarge.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
            color = CobaltPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1.2f).padding(vertical = 10.dp),
          )
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          Text(
            text = "$workingCount",
            style = DisplayNumericLarge.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
            color = EmeraldDeepText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.8f).padding(vertical = 10.dp),
          )
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          Text(
            text = "${durationMin}m",
            style = DisplayNumericLarge.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
            color = SlatePrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.9f).padding(vertical = 10.dp),
          )
        }
      }

      if (prCount > 0) {
        MetricPill(
          text = "$prCount Personal Record${if (prCount > 1) "s" else ""} in this session",
          containerColor = AmberContainer,
          contentColor = AmberDeepText,
          icon = Icons.Default.EmojiEvents,
        )
      }

      if (session.notes.isNotBlank()) {
        BentoCard {
          Text("Session Notes", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
          Text(
            text = session.notes,
            style = MaterialTheme.typography.bodyMedium,
            color = SlatePrimaryText,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }

      SessionExercisesList(
        sets = sessionSets.sortedBy { it.setOrder },
        unit = unit,
        intensityMode = intensityMode,
        onOpenExerciseDetail = onOpenExerciseDetail,
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
internal fun SessionBreakdownCard(
  session: WorkoutSessionEntity,
  sets: List<LoggedSetEntity>,
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode,
  dateFormatter: SimpleDateFormat,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
) {
  val durationMin = ((session.endedAt - session.startedAt) / 60000L).coerceAtLeast(1L)
  val workingCount = sets.count { it.completed && it.setType != SetType.WARMUP }

  BentoCard {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = dateFormatter.format(Date(session.endedAt)),
          style = MaterialTheme.typography.titleSmall,
          color = SlatePrimaryText,
        )
        Text(
          text =
            "Week ${session.weekNumber} • $durationMin min • $workingCount working sets" +
              if (session.isDeloadSession) " • Deload" else "",
          style = MaterialTheme.typography.bodySmall,
          color = if (session.isDeloadSession) AmberDeepText else SlateSecondaryText,
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = PlateAndWarmupCalculator.formatWeightFromKg(session.totalTonnageKg, unit),
        style = NumericTabularMedium,
        color = CobaltPrimary,
      )
    }

    if (session.notes.isNotBlank()) {
      Text(
        text = "Note: ${session.notes}",
        style = MaterialTheme.typography.bodySmall,
        color = CobaltPrimary,
        modifier = Modifier.padding(top = 6.dp),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    HorizontalDivider(color = TableGridLine)
    Spacer(modifier = Modifier.height(8.dp))

    if (sets.isEmpty()) {
      Text(
        text = "No completed sets were recorded in this session.",
        style = MaterialTheme.typography.bodySmall,
        color = SlateSecondaryText,
      )
    } else {
      SessionExercisesList(
        sets = sets,
        unit = unit,
        intensityMode = intensityMode,
        onOpenExerciseDetail = onOpenExerciseDetail,
        compact = true,
      )
    }
  }
}

@Composable
internal fun SessionExercisesList(
  sets: List<LoggedSetEntity>,
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
  compact: Boolean = false,
) {
  val groupedByExercise = remember(sets) { sets.groupBy { it.exerciseId } }
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    groupedByExercise.forEach { (exerciseId, exSets) ->
      val exercise = AnatomyCatalogSeed.byId(exerciseId)
      val content: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = exercise?.name ?: exerciseId,
              style = MaterialTheme.typography.titleSmall,
              color = CobaltPrimary,
              modifier = Modifier.weight(1f),
            )
            if (exercise != null) {
              Spacer(modifier = Modifier.width(8.dp))
              AppOutlinedActionButton(
                onClick = { onOpenExerciseDetail(exercise) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Text("History & Form", style = MaterialTheme.typography.labelSmall)
              }
            }
          }

          BorderedTableBox(cornerRadius = AppDesignTokens.ControlCornerRadius, borderWidth = AppTheme.borders.standard) {
            exSets.forEachIndexed { idx, set ->
              Column(modifier = Modifier.padding(horizontal = 10.dp)) {
                LoggedSetHistoryRow(
                  displayIndex = idx + 1,
                  set = set,
                  unit = unit,
                  intensityMode = intensityMode,
                )
              }
              if (idx < exSets.lastIndex) {
                HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
              }
            }
          }
        }
      }

      if (compact) {
        content()
      } else {
        BentoCard { content() }
      }
    }
  }
}

@Composable
fun LoggedSetHistoryRow(
  displayIndex: Int,
  set: LoggedSetEntity,
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode,
) {
  val typeBg =
    when (set.setType) {
      SetType.WARMUP -> AmberContainer
      SetType.FAILURE -> CrimsonContainer
      SetType.DROP -> IndigoContainer
      SetType.WORKING -> SoftMistSurface
    }
  val typeFg =
    when (set.setType) {
      SetType.WARMUP -> AmberDeepText
      SetType.FAILURE -> CrimsonAnatomy
      SetType.DROP -> IndigoAccent
      SetType.WORKING -> SlatePrimaryText
    }
  val effortLabel =
    if (intensityMode == IntensityDisplayMode.RIR) {
      "${set.rir} RIR"
    } else {
      "RPE ${10 - set.rir.coerceIn(0, 4)}"
    }

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      AppSetBadge(
        text = if (set.setType == SetType.WORKING) "$displayIndex" else set.setType.shortCode,
        containerColor = typeBg,
        contentColor = typeFg,
        borderColor = TableGridLine,
        size = 30.dp,
        textStyle = NumericTabularSmall,
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text =
            "${PlateAndWarmupCalculator.formatWeightFromKg(set.weightKg, unit)} × ${set.reps} reps",
          style = NumericTabularMedium,
          color = SlatePrimaryText,
        )
        Text(
          text = "$effortLabel • Tempo ${set.tempo}",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
        )
      }
    }

    Spacer(modifier = Modifier.width(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      if (set.isPr) {
        Icon(
          imageVector = Icons.Default.EmojiEvents,
          contentDescription = "Personal Record",
          tint = AmberDeepText,
          modifier = Modifier.size(16.dp),
        )
      }
      if (set.estimated1RmKg > 0.0 && set.setType != SetType.WARMUP) {
        Surface(
          shape = AppDesignTokens.BadgeShape,
          color = if (set.isPr) AmberContainer else SoftMistSurface,
          border = BorderStroke(AppTheme.borders.standard, TableGridLine),
        ) {
          Text(
            text = "e1RM ${PlateAndWarmupCalculator.formatWeightFromKg(set.estimated1RmKg, unit)}",
            style = NumericTabularSmall,
            color = if (set.isPr) AmberDeepText else SlateSecondaryText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}
