package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CobaltMist
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianStrongBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SoftMistSurface
import com.example.ui.viewmodel.RestTimerState
import java.util.Locale

@Composable
fun RestTimerBanner(
  state: RestTimerState,
  onAdjustSeconds: (Int) -> Unit,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  AnimatedVisibility(
    visible = state.isVisible,
    enter = slideInVertically(animationSpec = tween(durationMillis = 160)) { it } +
      fadeIn(animationSpec = tween(durationMillis = 140)),
    exit = slideOutVertically(animationSpec = tween(durationMillis = 130)) { it } +
      fadeOut(animationSpec = tween(durationMillis = 110)),
    modifier = modifier.testTag("rest_timer_banner"),
  ) {
    val targetProgress =
      if (state.totalSeconds > 0) {
        (state.remainingSeconds.toFloat() / state.totalSeconds.toFloat()).coerceIn(0f, 1f)
      } else {
        0f
      }
    val smoothProgress by
      animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 220),
        label = "restTimerProgress",
      )
    val done = state.remainingSeconds == 0
    val accentColor by
      animateColorAsState(
        targetValue = if (done) EmeraldSuccess else CobaltPrimary,
        animationSpec = tween(durationMillis = 180),
        label = "restTimerAccent",
      )
    val borderColor by
      animateColorAsState(
        targetValue = if (done) EmeraldSoft else ObsidianStrongBorder,
        animationSpec = tween(durationMillis = 180),
        label = "restTimerBorder",
      )
    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val timeString = String.format(Locale.US, "%d:%02d", mins, secs)

    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
      shape = AppDesignTokens.BannerShape,
      color = ObsidianSurface,
      border = BorderStroke(if (done) 1.5.dp else AppTheme.borders.standard, borderColor),
      shadowElevation = 10.dp,
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isNarrow = maxWidth < 360.dp
        if (isNarrow) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              TimerSummaryBlock(
                progress = smoothProgress,
                timeString = timeString,
                done = done,
                exerciseName = state.exerciseName,
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSkip()
                },
                modifier = Modifier.size(48.dp).testTag("rest_skip_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Skip rest timer",
                  tint = PureCardSurface.copy(alpha = 0.9f),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
              RestAdjustPill(
                label = "-30s",
                contentColor = OnAccentLight,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onAdjustSeconds(-30)
                },
                modifier = Modifier.testTag("rest_minus_30"),
              )
              RestAdjustPill(
                label = "+30s",
                contentColor = CobaltMist,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onAdjustSeconds(30)
                },
                modifier = Modifier.testTag("rest_plus_30"),
              )
            }
          }
        } else {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            TimerSummaryBlock(
              progress = smoothProgress,
              timeString = timeString,
              done = done,
              exerciseName = state.exerciseName,
              accentColor = accentColor,
              modifier = Modifier.weight(1f),
            )

            Spacer(modifier = Modifier.width(6.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              RestAdjustPill(
                label = "-30s",
                contentColor = OnAccentLight,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onAdjustSeconds(-30)
                },
                modifier = Modifier.testTag("rest_minus_30"),
              )
              RestAdjustPill(
                label = "+30s",
                contentColor = CobaltMist,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onAdjustSeconds(30)
                },
                modifier = Modifier.testTag("rest_plus_30"),
              )
              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSkip()
                },
                modifier = Modifier.size(48.dp).testTag("rest_skip_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Skip rest timer",
                  tint = OnAccentLight.copy(alpha = 0.9f),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TimerSummaryBlock(
  progress: Float,
  timeString: String,
  done: Boolean,
  exerciseName: String,
  accentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(42.dp)) {
      CircularProgressIndicator(
        progress = { if (done) 1f else progress },
        color = accentColor,
        trackColor = SoftMistSurface.copy(alpha = 0.22f),
        strokeWidth = 3.5.dp,
        modifier = Modifier.size(40.dp),
      )
      Text(
        text = if (done) "GO" else timeString,
        style = NumericTabularMedium.copy(
          fontSize = MaterialTheme.typography.labelSmall.fontSize,
          fontWeight = FontWeight.Bold,
        ),
        color = if (done) EmeraldSoft else OnAccentLight,
      )
    }
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = if (done) "Ready — Start Next Set" else "Resting",
        style = MaterialTheme.typography.labelMedium,
        color = if (done) EmeraldSoft else OnAccentLight.copy(alpha = 0.72f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = exerciseName.ifBlank { "Active Recovery" },
        style = MaterialTheme.typography.titleSmall,
        color = OnAccentLight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RestAdjustPill(
  label: String,
  contentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // Fitts's Law: full 48dp touch height with sleek tactile pill visual inside
  Box(
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = AppDesignTokens.PillShape,
      color = ObsidianElevated,
      border = BorderStroke(1.dp, ObsidianStrongBorder),
    ) {
      Text(
        text = label,
        style = NumericTabularMedium.copy(
          fontSize = MaterialTheme.typography.labelMedium.fontSize,
          fontWeight = FontWeight.Bold,
        ),
        color = contentColor,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      )
    }
  }
}
