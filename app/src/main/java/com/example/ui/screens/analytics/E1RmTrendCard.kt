package com.example.ui.screens.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LoggedSetEntity
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.BentoCard
import com.example.ui.components.BorderedTableBox
import com.example.ui.components.LoggedSetHistoryRow
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedCaptionText
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface

@Composable
fun E1RmTrendCard(
  candidateExercises: List<ExerciseDefinition>,
  selectedExerciseId: String,
  selectedExercise: ExerciseDefinition?,
  selectedSets: List<LoggedSetEntity>,
  bestE1Rm: Double,
  unit: WeightUnit,
  intensityMode: IntensityDisplayMode,
  onSelectExerciseId: (String) -> Unit,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
) {
  BentoCard {
    SectionHeader(
      title = "Estimated 1RM Trend",
      subtitle = "Strength ceiling across completed working sets",
      trailing = {
        if (bestE1Rm > 0.0) {
          MetricPill(
            text = "PR ${PlateAndWarmupCalculator.formatWeightFromKg(bestE1Rm, unit)}",
            containerColor = AmberContainer,
            contentColor = AmberDeepText,
            icon = Icons.Default.EmojiEvents,
          )
        }
      },
    )
    Spacer(modifier = Modifier.height(10.dp))

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(candidateExercises, key = { it.id }) { ex ->
        val selected = ex.id == selectedExerciseId
        AppChoiceChip(
          label = ex.name,
          selected = selected,
          onClick = { onSelectExerciseId(ex.id) },
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    if (selectedSets.isEmpty()) {
      BorderedTableBox(cornerRadius = AppDesignTokens.SubCardCornerRadius, borderWidth = 1.dp, borderColor = TableGridLine) {
        Text(
          text = "No completed sets for this exercise yet. Log a workout to chart your e1RM curve.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
          modifier = Modifier.padding(12.dp),
        )
      }
    } else {
      val pointsDisplay =
        selectedSets.map { PlateAndWarmupCalculator.kgToDisplay(it.estimated1RmKg, unit).toFloat() }
      val minLabel =
        PlateAndWarmupCalculator.formatWeightFromKg(
          selectedSets.minOf { it.estimated1RmKg },
          unit,
        )
      val maxLabel =
        PlateAndWarmupCalculator.formatWeightFromKg(
          selectedSets.maxOf { it.estimated1RmKg },
          unit,
        )
      val startLabel =
        MesocycleCalendarEngine.formatShortMonthDay(
          MesocycleCalendarEngine.epochDayFromMillis(selectedSets.first().loggedAt)
        )
      val endLabel =
        MesocycleCalendarEngine.formatShortMonthDay(
          MesocycleCalendarEngine.epochDayFromMillis(selectedSets.last().loggedAt)
        )

      val latestValLabel =
        PlateAndWarmupCalculator.formatWeightFromKg(
          selectedSets.last().estimated1RmKg,
          unit,
        )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(text = "Peak: $maxLabel", style = NumericTabularSmall, color = CobaltPrimary)
        Text(text = "Latest: $latestValLabel", style = NumericTabularSmall, color = EmeraldDeepText)
      }
      Spacer(modifier = Modifier.height(6.dp))
      E1RmLineChart(
        points = pointsDisplay,
        highLabel = maxLabel,
        lowLabel = minLabel,
      )
      Spacer(modifier = Modifier.height(6.dp))
      val leftDateText = if (startLabel == endLabel) "Set 1 • $startLabel" else startLabel
      val rightDateText =
        if (startLabel == endLabel) "Set ${selectedSets.size} • $endLabel" else endLabel
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(text = leftDateText, style = MaterialTheme.typography.labelSmall, color = SlateSecondaryText)
        Text(text = "${selectedSets.size} sets", style = NumericTabularSmall, color = CobaltPrimary)
        Text(text = rightDateText, style = MaterialTheme.typography.labelSmall, color = SlateSecondaryText)
      }

      Spacer(modifier = Modifier.height(12.dp))
      BorderedTableBox(cornerRadius = AppDesignTokens.SubCardCornerRadius, borderWidth = 1.dp) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(TableHeaderSurface)
              .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("RECENT SETS", style = MaterialTheme.typography.labelSmall, color = SlatePrimaryText)
          Text("EST. 1RM", style = MaterialTheme.typography.labelSmall, color = SlatePrimaryText)
        }
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        val recentThree = selectedSets.takeLast(3).reversed()
        recentThree.forEachIndexed { idx, set ->
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            LoggedSetHistoryRow(
              displayIndex = idx + 1,
              set = set,
              unit = unit,
              intensityMode = intensityMode,
            )
          }
          if (idx < recentThree.lastIndex) {
            HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
          }
        }
      }
    }

    if (selectedExercise != null) {
      Spacer(modifier = Modifier.height(12.dp))
      AppOutlinedActionButton(
        onClick = { onOpenExerciseDetail(selectedExercise) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Inspect Full ${selectedExercise.name} History & Form")
      }
    }
  }
}

@Composable
private fun E1RmLineChart(
  points: List<Float>,
  highLabel: String,
  lowLabel: String,
) {
  val textMeasurer: TextMeasurer = rememberTextMeasurer()
  val axisTextStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = MutedCaptionText)

  Canvas(modifier = Modifier.fillMaxWidth().height(152.dp)) {
    val w = size.width
    val h = size.height
    val rawMin = points.minOrNull() ?: 0f
    val rawMax = points.maxOrNull() ?: 1f
    val minVal = rawMin * 0.94f
    val maxVal = (rawMax * 1.04f).coerceAtLeast(minVal + 1f)
    val range = (maxVal - minVal).coerceAtLeast(1f)

    val hPad = 14.dp.toPx()
    val vPad = 16.dp.toPx()
    val dashOn = 5.dp.toPx()
    val dashOff = 4.dp.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
    val gridStroke = 1.dp.toPx()

    listOf(0.18f, 0.50f, 0.82f).forEach { frac ->
      val yLine = h * frac
      drawLine(
        color = TableGridLine,
        start = Offset(0f, yLine),
        end = Offset(w, yLine),
        strokeWidth = gridStroke,
        pathEffect = dash,
      )
    }

    val highMeasured = textMeasurer.measure(highLabel, axisTextStyle)
    drawText(
      textLayoutResult = highMeasured,
      topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
    )
    if (highLabel != lowLabel) {
      val lowMeasured = textMeasurer.measure(lowLabel, axisTextStyle)
      drawText(
        textLayoutResult = lowMeasured,
        topLeft = Offset(2.dp.toPx(), h - lowMeasured.size.height - 2.dp.toPx()),
      )
    }

    if (points.size == 1) {
      val center = Offset(w / 2f, h / 2f)
      drawCircle(color = CobaltPrimary, radius = 7.dp.toPx(), center = center)
      drawCircle(color = OnAccentLight, radius = 3.dp.toPx(), center = center)
      return@Canvas
    }

    val plotWidth = (w - hPad * 2f).coerceAtLeast(1f)
    val plotHeight = (h - vPad * 2f).coerceAtLeast(1f)
    val coords =
      points.mapIndexed { idx, value ->
        val x = (idx.toFloat() / (points.size - 1)) * plotWidth + hPad
        val y = h - ((value - minVal) / range) * plotHeight - vPad
        Offset(x, y)
      }

    val fillPath =
      Path().apply {
        moveTo(coords.first().x, h)
        coords.forEach { pt -> lineTo(pt.x, pt.y) }
        lineTo(coords.last().x, h)
        close()
      }
    drawPath(
      path = fillPath,
      brush =
        Brush.verticalGradient(
          colors = listOf(CobaltPrimary.copy(alpha = 0.22f), CobaltPrimary.copy(alpha = 0.0f)),
          startY = 0f,
          endY = h,
        ),
    )

    val strokePath =
      Path().apply {
        coords.forEachIndexed { idx, pt ->
          if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
        }
      }
    drawPath(
      path = strokePath,
      color = CobaltPrimary,
      style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    coords.forEachIndexed { idx, pt ->
      val isLast = idx == coords.lastIndex
      drawCircle(
        color = if (isLast) EmeraldSuccess else CobaltPrimary,
        radius = if (isLast) 5.dp.toPx() else 3.5.dp.toPx(),
        center = pt,
      )
      drawCircle(
        color = OnAccentLight,
        radius = if (isLast) 2.2.dp.toPx() else 1.5.dp.toPx(),
        center = pt,
      )
    }
  }
}
