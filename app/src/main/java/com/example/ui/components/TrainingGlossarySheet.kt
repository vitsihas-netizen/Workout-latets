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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface

enum class GlossaryTopic {
  ALL,
  VOLUME_LANDMARKS,
  EFFORT_AND_TEMPO,
}

private val GlossaryKeyColumnWidth = 84.dp

@Composable
fun TrainingGlossarySheet(
  initialTopic: GlossaryTopic = GlossaryTopic.ALL,
  onDismiss: () -> Unit,
) {
  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = AlabasterBackground,
  ) {
    TrainingGlossaryContent(initialTopic = initialTopic)
  }
}

@Composable
internal fun TrainingGlossaryContent(
  initialTopic: GlossaryTopic = GlossaryTopic.ALL,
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
        text = "Beginner-Friendly Guide",
        containerColor = CobaltContainer,
        contentColor = CobaltPrimary,
        icon = Icons.AutoMirrored.Filled.HelpOutline,
      )
      AppSheetHeader(
        title =
          if (initialTopic == GlossaryTopic.VOLUME_LANDMARKS) "Weekly Volume Landmarks"
          else "Training Terms Explained",
        subtitle =
          "Plain-English definitions for every metric in Workout Logger so you know how many sets and how hard to train.",
      )

      // 1. Weekly Volume Landmarks Table Card
      BentoCard(contentPadding = PaddingValues(0.dp)) {
        GlossarySectionHeader(
          title = "Weekly Set Targets (MV → MRV)",
          subtitle = "Hard working sets per muscle group each week",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

        // Flush 4-Zone Spectrum Strip
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
          ZoneSpectrumCell("MV", "Keep", AmberContainer, AmberDeepText, Modifier.weight(1f))
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          ZoneSpectrumCell("MEV", "Start", CobaltContainer, CobaltPrimary, Modifier.weight(1f))
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          ZoneSpectrumCell("MAV", "Sweet Spot", EmeraldContainer, EmeraldDeepText, Modifier.weight(1.25f))
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          ZoneSpectrumCell("MRV", "Limit", CrimsonContainer, CrimsonAnatomy, Modifier.weight(1f))
        }
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

        GlossaryTableRow(
          code = "MV",
          badgeBg = AmberContainer,
          badgeFg = AmberDeepText,
          title = "Maintenance Volume",
          body =
            "Minimum weekly sets needed to maintain current muscle size during busy weeks or travel.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "MEV",
          badgeBg = CobaltContainer,
          badgeFg = CobaltPrimary,
          title = "Minimum Effective Volume",
          body =
            "Minimum weekly sets required to trigger new muscle growth. Ideal Week 1 starting target.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "MAV",
          badgeBg = EmeraldContainer,
          badgeFg = EmeraldDeepText,
          title = "Maximum Adaptive Volume",
          body =
            "Your productive sweet spot where muscle grows fastest while still recovering well between sessions.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "MRV",
          badgeBg = AmberContainer,
          badgeFg = AmberDeepText,
          title = "Maximum Recoverable Volume",
          body =
            "Your recovery ceiling. Exceeding MRV causes excess fatigue—switch to a Deload week to rebound.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(TableHeaderSurface.copy(alpha = 0.55f))
              .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
          Text(
            text =
              "Direct vs. Indirect Sets: Main muscle sets count 1.0× (e.g., Shoulder Press = 1.0× Shoulders). Assisting muscles on compound lifts count 0.5× (e.g., Flat Press adds 0.5× to Shoulders & Arms).",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
          )
        }
      }

      // 2. Effort Scale Table Card (Fixed Keyline)
      BentoCard(contentPadding = PaddingValues(0.dp)) {
        GlossarySectionHeader(
          title = "Effort Scale (RIR & RPE)",
          subtitle = "How close to muscular failure to take each set",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "RIR",
          badgeBg = CobaltContainer,
          badgeFg = CobaltPrimary,
          title = "Reps in Reserve",
          body =
            "Good-form reps left in the tank. 2 RIR stops with 2 reps left; 0 RIR reaches true failure.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "RPE",
          badgeBg = IndigoContainer,
          badgeFg = IndigoAccent,
          title = "Rate of Perceived Exertion (6–10)",
          body =
            "Effort out of 10 (RPE = 10 − RIR). 2 RIR equals RPE 8 (challenging); 0 RIR equals RPE 10.",
        )
      }

      // 3. Tempo, e1RM & Deloads Table Card (Fixed Keyline)
      BentoCard(contentPadding = PaddingValues(0.dp)) {
        GlossarySectionHeader(
          title = "Tempo, e1RM & Deloads",
          subtitle = "Pacing, strength tracking, and planned recovery",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "2-0-1-0",
          badgeBg = SoftMistSurface,
          badgeFg = SlatePrimaryText,
          title = "Rep Tempo (Seconds)",
          body =
            "1st = Lowering (2s) • 2nd = Bottom pause (0s) • 3rd = Lifting (1s) • 4th = Top pause (0s).",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "e1RM",
          badgeBg = CobaltContainer,
          badgeFg = CobaltPrimary,
          title = "Estimated 1-Rep Max",
          body =
            "Estimates max single-rep strength from working sets (e.g., 60 kg × 10 ≈ 80 kg) without maxing out.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "DELOAD",
          badgeBg = AmberContainer,
          badgeFg = AmberDeepText,
          title = "Planned Recovery Week",
          body =
            "Halves working sets (~50%) and keeps 3–4 RIR so joints and muscles recover for the next block.",
        )
      }

      // 4. Set Type Badges Table Card (Fixed Keyline)
      BentoCard(contentPadding = PaddingValues(0.dp)) {
        GlossarySectionHeader(
          title = "Set Type Badges in Logger",
          subtitle = "Tap any set badge on the left of a row to cycle types",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "1, 2, 3",
          badgeBg = SoftMistSurface,
          badgeFg = SlatePrimaryText,
          title = "Working Set",
          body = "Counts toward weekly direct/indirect volume and e1RM personal records.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "W",
          badgeBg = AmberContainer,
          badgeFg = AmberDeepText,
          title = "Warm-Up Set",
          body = "Prepares joints and neural drive; excluded from working volume and PR tracking.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "D",
          badgeBg = IndigoContainer,
          badgeFg = IndigoAccent,
          title = "Drop Set",
          body = "Immediate weight reduction after a working set to extend metabolic stress.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "F",
          badgeBg = CrimsonContainer,
          badgeFg = CrimsonAnatomy,
          title = "Failure Set",
          body = "All-out set taken to 0 RIR where no additional clean repetition is possible.",
        )
      }

      // 5. Week Calendar & Morning Check-In Rules
      BentoCard(contentPadding = PaddingValues(0.dp)) {
        GlossarySectionHeader(
          title = "Week Rule & Morning Check-In",
          subtitle = "How Workout Logger keeps weeks, colors, and readiness consistent",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "MON–SUN",
          badgeBg = CobaltContainer,
          badgeFg = CobaltPrimary,
          title = "Calendar-Anchored Week Rule",
          body =
            "Week 1 starts on a Monday and advances automatically every 7 days. Arrows browse weeks without changing Today's actual week.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "SUN REST",
          badgeBg = CrimsonContainer,
          badgeFg = CrimsonAnatomy,
          title = "6-Day Split + Sunday Rest",
          body =
            "Mon–Sat are your 6 training days (Green = Trained, Amber = Moderate/Caution, Red = Missed). Sunday is highlighted Red as your scheduled recovery day.",
        )
        HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        GlossaryTableRow(
          code = "AM LOG",
          badgeBg = EmeraldContainer,
          badgeFg = EmeraldDeepText,
          title = "Previous-Day Check-In",
          body =
            "Filled upon waking to rate last night's sleep and yesterday's soreness/joint fatigue before selecting today's muscle group.",
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }

@Composable
private fun GlossarySectionHeader(
  title: String,
  subtitle: String,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(TableHeaderSurface)
        .padding(horizontal = 16.dp, vertical = 11.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = SlatePrimaryText,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = SlateSecondaryText,
    )
  }
}

@Composable
private fun ZoneSpectrumCell(
  code: String,
  label: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxHeight().background(bg).padding(horizontal = 6.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = code,
      style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold),
      color = fg,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = fg.copy(alpha = 0.85f),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun GlossaryTableRow(
  code: String,
  badgeBg: Color,
  badgeFg: Color,
  title: String,
  body: String,
) {
  Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
    Box(
      modifier =
        Modifier.width(GlossaryKeyColumnWidth)
          .fillMaxHeight()
          .padding(horizontal = 10.dp, vertical = 11.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Surface(
        shape = AppDesignTokens.BadgeShape,
        color = badgeBg,
        border = BorderStroke(0.75.dp, badgeFg.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = code,
          style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 15.sp),
          color = badgeFg,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
      }
    }
    VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
    Column(
      modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = SlatePrimaryText,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = SlateSecondaryText,
        modifier = Modifier.padding(top = 2.dp),
      )
    }
  }
}
