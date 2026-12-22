package com.example.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReadinessCheckInEntity
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.BentoCard
import com.example.ui.components.BorderedTableBox
import com.example.ui.components.MetricPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.DisplayNumericLarge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine
import com.example.ui.viewmodel.MainDashboardState

@Composable
fun ReadinessSummaryTable(
  todayCheckIn: ReadinessCheckInEntity?,
  visibleRawWeek: Int,
  visibleInsideBlock: Boolean,
  inspectedDirectTotal: Double,
  inspectedWeekSessionsCount: Int,
  yesterdayShort: String,
  showReadinessEditor: Boolean,
  onToggleReadinessEditor: () -> Unit,
) {
  val previewSummary =
    if (todayCheckIn != null) {
      PeriodizationEngine.evaluateBiofeedback(
        todayCheckIn.sleepQuality,
        todayCheckIn.muscleSoreness,
        todayCheckIn.jointFatigue,
      )
    } else {
      null
    }
  val setsHeader =
    if (visibleInsideBlock) "WK $visibleRawWeek SETS"
    else "WEEK SETS"

  val readinessTint =
    when {
      previewSummary?.recommendDeload == true -> AmberDeepText
      todayCheckIn != null -> EmeraldDeepText
      else -> CobaltPrimary
    }
  val readinessBg =
    when {
      previewSummary?.recommendDeload == true -> AmberContainer.copy(alpha = 0.65f)
      todayCheckIn != null -> EmeraldContainer.copy(alpha = 0.55f)
      else -> CobaltContainer.copy(alpha = 0.55f)
    }

  BentoCard(contentPadding = PaddingValues(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(
        modifier =
          Modifier.weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(SoftMistSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = setsHeader,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = SlateSecondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = PlateAndWarmupCalculator.formatNumber(inspectedDirectTotal),
          style = DisplayNumericLarge.copy(lineHeight = 26.sp),
          color = CobaltPrimary,
        )
        Text(
          text = "$inspectedWeekSessionsCount logged sessions",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Column(
        modifier =
          Modifier.weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(readinessBg)
            .clickable(onClick = onToggleReadinessEditor)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("toggle_readiness_btn"),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "CHECK-IN",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = SlateSecondaryText,
            maxLines = 1,
          )
          Icon(
            imageVector =
              if (previewSummary?.recommendDeload == true) Icons.Default.Warning
              else Icons.Default.Favorite,
            contentDescription = null,
            tint = readinessTint,
            modifier = Modifier.size(14.dp),
          )
        }
        Text(
          text = if (todayCheckIn != null) "${todayCheckIn.readinessScore}%" else "Check In",
          style = DisplayNumericLarge.copy(lineHeight = 26.sp),
          color = readinessTint,
          maxLines = 1,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text =
              when {
                showReadinessEditor -> "Hide check-in"
                todayCheckIn != null -> "$yesterdayShort logged"
                else -> "Review $yesterdayShort"
              },
            style =
              MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (todayCheckIn == null) FontWeight.SemiBold else FontWeight.Normal,
              ),
            color = if (todayCheckIn == null && !showReadinessEditor) CobaltPrimary else SlateSecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Icon(
            imageVector = if (showReadinessEditor) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (showReadinessEditor) "Collapse check-in" else "Expand check-in",
            tint = if (todayCheckIn == null && !showReadinessEditor) CobaltPrimary else SlateSecondaryText,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ReadinessEditorCard(
  dashboard: MainDashboardState,
  todayCheckIn: ReadinessCheckInEntity?,
  todayShort: String,
  yesterdayShort: String,
  yesterdayLabel: String,
  yesterdayWeek: Int,
  sleepInput: Int,
  sorenessInput: Int,
  jointInput: Int,
  onSelectSleep: (Int) -> Unit,
  onSelectSoreness: (Int) -> Unit,
  onSelectJoint: (Int) -> Unit,
  onSaveCheckIn: () -> Unit,
) {
  val yesterdayIsSunday =
    remember(dashboard.yesterdayEpochDay) {
      MesocycleCalendarEngine.mondayOfWeekEpochDay(dashboard.yesterdayEpochDay) + 6L ==
        dashboard.yesterdayEpochDay
    }
  val yesterdayContextText =
    when {
      dashboard.yesterdaySessions.isNotEmpty() -> {
        val groups = dashboard.yesterdaySessions.joinToString(", ") { it.muscleGroup.displayName }
        "Yesterday ($yesterdayLabel) was Wk $yesterdayWeek • Trained $groups"
      }
      yesterdayIsSunday -> "Yesterday ($yesterdayLabel) was Wk $yesterdayWeek • Sunday Rest Day"
      else -> "Yesterday ($yesterdayLabel) was Wk $yesterdayWeek • No session logged"
    }
  val liveEval = PeriodizationEngine.evaluateBiofeedback(sleepInput, sorenessInput, jointInput)

  BentoCard(
    borderColor = if (todayCheckIn == null) CobaltPrimary else HairlineOutline,
    borderWidth = if (todayCheckIn == null) 1.5.dp else 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MetricPill(
        text = "MORNING CHECK-IN • $todayShort",
        containerColor = CobaltContainer,
        contentColor = CobaltPrimary,
        modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp),
      )
      MetricPill(
        text = "${liveEval.readinessScore}% Ready",
        containerColor = if (liveEval.recommendDeload) AmberContainer else EmeraldContainer,
        contentColor = if (liveEval.recommendDeload) AmberDeepText else EmeraldDeepText,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "How did $yesterdayLabel leave you feeling?",
      style = MaterialTheme.typography.titleMedium,
      color = SlatePrimaryText,
    )
    Text(
      text = "$yesterdayContextText • Syncs Today & Coach readiness",
      style = MaterialTheme.typography.bodySmall,
      color = SlateSecondaryText,
      modifier = Modifier.padding(top = 2.dp),
    )
    Spacer(modifier = Modifier.height(10.dp))
    RatingRow(
      label = "Sleep Quality ($yesterdayShort → $todayShort)",
      lowLabel = "1 • Poor",
      highLabel = "5 • Great",
      scaleLabels = listOf("Poor", "Low", "Fair", "Good", "Great"),
      higherIsBetter = true,
      value = sleepInput,
      onSelect = onSelectSleep,
    )
    RatingRow(
      label = "Muscle Soreness ($yesterdayLabel)",
      lowLabel = "1 • Fresh",
      highLabel = "5 • Extreme",
      scaleLabels = listOf("Fresh", "Mild", "Moderate", "High", "Extreme"),
      higherIsBetter = false,
      value = sorenessInput,
      onSelect = onSelectSoreness,
    )
    RatingRow(
      label = "Joint & Tendon Fatigue",
      lowLabel = "1 • None",
      highLabel = "5 • Achy",
      scaleLabels = listOf("None", "Minimal", "Noticeable", "Stiff", "Achy"),
      higherIsBetter = false,
      value = jointInput,
      onSelect = onSelectJoint,
    )
    Spacer(modifier = Modifier.height(10.dp))
    AppPrimaryButton(
      onClick = onSaveCheckIn,
      modifier = Modifier.fillMaxWidth().testTag("save_readiness_btn"),
    ) {
      Text(
        if (todayCheckIn != null) "Update Check-In for $yesterdayShort"
        else "Save Check-In for $yesterdayShort"
      )
    }
  }
}

@Composable
fun DeloadAdviceBannerCard(
  advice: String,
  onActivateDeload: () -> Unit,
) {
  BentoCard(
    modifier = Modifier.testTag("deload_advice_banner"),
    containerColor = AmberContainer,
    borderColor = AmberWarning.copy(alpha = 0.4f),
  ) {
    MetricPill(
      text = "RECOVERY DELOAD SUGGESTED",
      containerColor = PureCardSurface,
      contentColor = AmberDeepText,
      icon = Icons.Default.Warning,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = advice,
      style = MaterialTheme.typography.bodySmall,
      color = SlatePrimaryText,
    )
    Spacer(modifier = Modifier.height(8.dp))
    AppPrimaryButton(
      onClick = onActivateDeload,
      colors = ButtonDefaults.buttonColors(containerColor = AmberDeepText, contentColor = OnAccentLight),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text("Activate Recommended Deload Week", color = OnAccentLight)
    }
  }
}

@Composable
private fun RatingRow(
  label: String,
  lowLabel: String,
  highLabel: String,
  scaleLabels: List<String>,
  higherIsBetter: Boolean,
  value: Int,
  onSelect: (Int) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val currentDescriptor = scaleLabels.getOrNull((value - 1).coerceIn(0, 4)).orEmpty()
  val currentColor =
    if (higherIsBetter) {
      when {
        value >= 4 -> EmeraldDeepText
        value == 3 -> AmberDeepText
        else -> CrimsonAnatomy
      }
    } else {
      when {
        value <= 2 -> EmeraldDeepText
        value == 3 -> AmberDeepText
        else -> CrimsonAnatomy
      }
    }

  Column(modifier = Modifier.padding(vertical = 6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = SlatePrimaryText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(end = 8.dp),
      )
      Text(
        text = "$value · $currentDescriptor",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = currentColor,
        maxLines = 1,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    BorderedTableBox(cornerRadius = AppDesignTokens.ControlCornerRadius, borderWidth = AppDesignTokens.BorderWidth) {
      Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        (1..5).forEachIndexed { idx, score ->
          val selected = value == score
          val selectedColor =
            if (higherIsBetter) {
              when {
                score >= 4 -> EmeraldSuccess
                score == 3 -> AmberDeepText
                else -> CrimsonAnatomy
              }
            } else {
              when {
                score <= 2 -> EmeraldSuccess
                score == 3 -> AmberDeepText
                else -> CrimsonAnatomy
              }
            }
          Box(
            modifier =
              Modifier.weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .background(if (selected) selectedColor else PureCardSurface)
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelect(score)
                },
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = score.toString(),
              style = NumericTabularMedium,
              color = if (selected) OnAccentLight else SlatePrimaryText,
            )
          }
          if (idx < 4) {
            VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          }
        }
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp, start = 2.dp, end = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = lowLabel,
        style = MaterialTheme.typography.labelSmall,
        color = SlateSecondaryText,
      )
      Text(
        text = highLabel,
        style = MaterialTheme.typography.labelSmall,
        color = SlateSecondaryText,
      )
    }
  }
}
