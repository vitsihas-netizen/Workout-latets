package com.example.ui.screens.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.engine.CalendarDayStatus
import com.example.domain.engine.DayPerformanceStatus
import com.example.domain.engine.MesocycleCalendarEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppPill
import com.example.ui.components.AppProgressBar
import com.example.ui.components.AppSwitch
import com.example.ui.components.GlossaryTopic
import com.example.ui.components.ObsidianHeroCard
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberMid
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CalendarPalette
import com.example.ui.theme.CobaltMist
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CrimsonAlertBright
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.CrimsonRoseLight
import com.example.ui.theme.CrimsonRoseSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianMutedText
import com.example.ui.theme.ObsidianStrongBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.viewmodel.MainDashboardState

@Composable
fun MesocycleHeroSection(
  dashboard: MainDashboardState,
  daysListState: LazyListState,
  totalScrollableDays: Int,
  todayScrollIndex: Int,
  visibleRawWeek: Int,
  visibleInsideBlock: Boolean,
  isDeload: Boolean,
  isWaveAutoDeload: Boolean,
  totalWeeks: Int,
  activeModel: PeriodizationModel,
  weekSpanText: String,
  monthYearLabel: String,
  isAwayFromToday: Boolean,
  selectedDayEpoch: Long?,
  activeAnchorWeeksAgo: Int,
  showPlanOptions: Boolean,
  buildDayStatusForEpoch: (Long) -> CalendarDayStatus,
  onSelectDayEpoch: (Long?) -> Unit,
  onJumpBackToToday: () -> Unit,
  onStepVisibleWeek: (Int) -> Unit,
  onOpenCalendarJumper: () -> Unit,
  onTogglePlanOptions: () -> Unit,
  onOpenGlossary: (GlossaryTopic) -> Unit,
  onSelectModel: (PeriodizationModel) -> Unit,
  onSetBlockStartWeeksAgo: (Int) -> Unit,
  onToggleManualDeload: () -> Unit,
  onOpenSessionDetail: (WorkoutSessionEntity) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val meso = dashboard.mesocycle
  val actualWeek = dashboard.actualCurrentWeek

  ObsidianHeroCard {
    // Row 1: Uniform Single-Line Top Bar with AppPill badges and sleek stepper inside 48dp touch targets
    val statusIsCurrent = visibleInsideBlock && visibleRawWeek == actualWeek
    val fontScaleFactor = LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
    val stepperTrackHeight = AppDesignTokens.SegmentedVisualHeight * fontScaleFactor
    val heroPillPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f).padding(end = 4.dp),
      ) {
        AppPill(
          text = if (isDeload) "DELOAD" else activeModel.shortTag.uppercase(),
          containerColor = if (isDeload) AmberWarning.copy(alpha = 0.2f) else ObsidianElevated,
          contentColor = if (isDeload) AmberBright else CobaltSoft,
          borderColor = (if (isDeload) AmberBright else CobaltSoft).copy(alpha = 0.3f),
          textStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
          alignToTouchSlot = true,
          contentPadding = heroPillPadding,
          modifier = Modifier.weight(1f, fill = false).testTag("phase_pill"),
          visualModifier = Modifier.testTag("phase_pill_visual"),
        )

        AppPill(
          text =
            when {
              statusIsCurrent -> "ACTIVE • WK $actualWeek"
              visibleInsideBlock -> "VIEW • WK $visibleRawWeek"
              visibleRawWeek < 1 -> "PRE-BLOCK"
              else -> "POST-BLOCK"
            },
          containerColor =
            if (statusIsCurrent) EmeraldSuccess.copy(alpha = 0.18f) else ObsidianElevated,
          contentColor = if (statusIsCurrent) EmeraldSoft else ObsidianMutedText,
          borderColor = (if (statusIsCurrent) EmeraldSoft else ObsidianMutedText).copy(alpha = 0.35f),
          textStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
          onClick = onJumpBackToToday,
          enabled = !statusIsCurrent,
          alignToTouchSlot = true,
          contentPadding = heroPillPadding,
          modifier = Modifier.weight(1f, fill = false).testTag("active_week_pill"),
          visualModifier = Modifier.testTag("active_week_pill_visual"),
        )
      }

      Row(
        modifier =
          Modifier
            .defaultMinSize(minHeight = AppDesignTokens.MinTouchTarget)
            .drawBehind {
              val trackH = stepperTrackHeight.toPx().coerceAtMost(size.height)
              val topY = (size.height - trackH) / 2f
              val cornerPx = AppDesignTokens.ButtonCornerRadius.toPx()
              drawRoundRect(
                color = ObsidianElevated,
                topLeft = Offset(0f, topY),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
              )
              drawRoundRect(
                color = ObsidianBorder,
                topLeft = Offset(0f, topY),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                style = Stroke(width = AppDesignTokens.BorderWidth.toPx()),
              )
            }
            .testTag("week_stepper_pill"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(AppDesignTokens.MinTouchTarget)
              .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
              .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStepVisibleWeek(-1)
              }
              .testTag("week_prev_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Previous week",
            tint = OnAccentLight,
            modifier = Modifier.size(20.dp),
          )
        }
        Text(
          text =
            when {
              visibleInsideBlock -> "$visibleRawWeek/$totalWeeks"
              visibleRawWeek < 1 -> "Pre"
              else -> "Post"
            },
          style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold),
          color = OnAccentLight,
          maxLines = 1,
          softWrap = false,
        )
        Box(
          modifier =
            Modifier.size(AppDesignTokens.MinTouchTarget)
              .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
              .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStepVisibleWeek(1)
              }
              .testTag("week_next_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Next week",
            tint = OnAccentLight,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
      text = meso?.name ?: "Anatomy Hypertrophy Block",
      style = MaterialTheme.typography.titleLarge,
      color = OnAccentLight,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = "$weekSpanText • Mon–Sat train, Sun rest",
      style = MaterialTheme.typography.bodySmall,
      color = ObsidianMutedText,
      modifier = Modifier.padding(top = 2.dp),
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = AppDesignTokens.MinTouchTarget),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = AppDesignTokens.ButtonShape,
        color = ObsidianElevated,
        border = BorderStroke(AppDesignTokens.BorderWidth, ObsidianBorder),
        modifier =
          Modifier.weight(1f, fill = false)
            .padding(end = 8.dp)
            .defaultMinSize(minWidth = AppDesignTokens.MinTouchTarget, minHeight = AppDesignTokens.MinTouchTarget)
            .clip(AppDesignTokens.ButtonShape)
            .clickable(onClick = onOpenCalendarJumper)
            .testTag("open_calendar_jumper_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = "Jump to month or year",
            tint = CobaltMist,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = monthYearLabel,
            style = MaterialTheme.typography.labelLarge,
            color = OnAccentLight,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
          Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = null,
            tint = ObsidianMutedText,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Surface(
        shape = AppDesignTokens.ButtonShape,
        color = if (isAwayFromToday) CobaltPrimary else ObsidianElevated,
        border =
          BorderStroke(
            AppDesignTokens.BorderWidth,
            if (isAwayFromToday) CobaltSoft else ObsidianBorder,
          ),
        modifier =
          Modifier.defaultMinSize(minWidth = AppDesignTokens.MinTouchTarget, minHeight = AppDesignTokens.MinTouchTarget)
            .clip(AppDesignTokens.ButtonShape)
            .clickable(onClick = onJumpBackToToday)
            .testTag("jump_to_today_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Today,
            contentDescription = "Jump to Today",
            tint = if (isAwayFromToday) OnAccentLight else EmeraldSoft,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (isAwayFromToday) "Today ↺" else "Today",
            style = MaterialTheme.typography.labelLarge,
            color = if (isAwayFromToday) OnAccentLight else EmeraldSoft,
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    LazyRow(
      state = daysListState,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth().testTag("week_strip_lazy_row"),
    ) {
      items(
        count = totalScrollableDays,
        key = { index -> index },
      ) { index ->
        val dayEpoch = dashboard.todayEpochDay + (index - todayScrollIndex).toLong()
        val dayStatus =
          remember(
            dayEpoch,
            dashboard.todayEpochDay,
            dashboard.startMondayEpochDay,
            dashboard.sessions,
            dashboard.recentReadiness,
          ) {
            buildDayStatusForEpoch(dayEpoch)
          }
        WeekStripDayTile(
          day = dayStatus,
          isSelected = selectedDayEpoch == dayEpoch,
          onClick = {
            onSelectDayEpoch(if (selectedDayEpoch == dayEpoch) null else dayEpoch)
          },
          modifier = Modifier.width(48.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    val trainedDaysCount = dashboard.weekDays.count { !it.isRestDay && it.sessions.isNotEmpty() }
    val scheduledTrainDays = dashboard.weekDays.count { !it.isRestDay }.coerceAtLeast(1)
    val sundayBonusCount = dashboard.weekDays.count { it.isRestDay && it.sessions.isNotEmpty() }
    val weekReadinessList = dashboard.weekDays.mapNotNull { it.readinessCheckIn }
    val avgWeekReadiness =
      if (weekReadinessList.isNotEmpty()) weekReadinessList.map { it.readinessScore }.average().toInt()
      else null
    val weekGoalPct by
      animateFloatAsState(
        targetValue = (trainedDaysCount.toFloat() / scheduledTrainDays.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 280),
        label = "weekGoalPct",
      )

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            buildString {
              append("$trainedDaysCount/$scheduledTrainDays train days")
              if (sundayBonusCount > 0) append(" (+$sundayBonusCount)")
              if (avgWeekReadiness != null) append(" • $avgWeekReadiness% ready")
            },
          style = MaterialTheme.typography.labelSmall,
          color = OnAccentLight.copy(alpha = 0.9f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = "${(weekGoalPct * 100).toInt()}%",
          style = NumericTabularSmall.copy(fontSize = 11.sp),
          color = if (trainedDaysCount >= scheduledTrainDays) EmeraldSoft else CobaltMist,
          maxLines = 1,
        )
      }
      AppProgressBar(
        progress = weekGoalPct,
        color = if (trainedDaysCount >= scheduledTrainDays) EmeraldBright else CobaltSoft,
        trackColor = ObsidianElevated,
        height = 5.dp,
      )
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LegendDot(color = EmeraldBright, label = "Done")
        LegendDot(color = AmberMid, label = "Mod")
        LegendDot(color = CrimsonAlertBright, label = "Miss")
        LegendDot(color = CrimsonRoseSoft, label = "Rest")
      }
    }

    val inspectedDay =
      selectedDayEpoch?.let { epoch ->
        remember(
          epoch,
          dashboard.todayEpochDay,
          dashboard.startMondayEpochDay,
          dashboard.sessions,
          dashboard.recentReadiness,
        ) {
          buildDayStatusForEpoch(epoch)
        }
      }
    AnimatedVisibility(
      visible = inspectedDay != null,
      enter =
        fadeIn(animationSpec = tween(durationMillis = 140)) +
          expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = tween(durationMillis = 160),
          ),
      exit =
        fadeOut(animationSpec = tween(durationMillis = 110)) +
          shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(durationMillis = 140),
          ),
    ) {
      if (inspectedDay != null) {
        DayDetailInspectorCard(
          day = inspectedDay,
          totalWeeks = totalWeeks,
          weightUnit = dashboard.prefs.weightUnit,
          onOpenSessionDetail = onOpenSessionDetail,
          onClose = { onSelectDayEpoch(null) },
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(thickness = 0.75.dp, color = ObsidianBorder)
    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier =
          Modifier.weight(1f)
            .padding(end = 6.dp)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(AppDesignTokens.BadgeShape)
            .clickable(onClick = onTogglePlanOptions)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("adjust_plan_btn"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = if (showPlanOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = null,
          tint = CobaltMist,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (showPlanOptions) "Hide Plan Settings" else "Adjust Plan & Deload",
          style = MaterialTheme.typography.labelLarge,
          color = CobaltMist,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box(
        modifier =
          Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(AppDesignTokens.BadgeShape)
            .clickable { onOpenGlossary(GlossaryTopic.VOLUME_LANDMARKS) }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.CenterEnd,
      ) {
        Text(
          text = "Week & MEV Rules?",
          style = MaterialTheme.typography.labelLarge,
          color = ObsidianMutedText,
          maxLines = 1,
          softWrap = false,
        )
      }
    }

    AnimatedVisibility(
      visible = showPlanOptions,
      enter =
        fadeIn(animationSpec = tween(durationMillis = 140)) +
          expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = tween(durationMillis = 160),
          ),
      exit =
        fadeOut(animationSpec = tween(durationMillis = 110)) +
          shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(durationMillis = 140),
          ),
    ) {
      PlanOptionsDrawer(
        activeModel = activeModel,
        activeAnchorWeeksAgo = activeAnchorWeeksAgo,
        isWaveAutoDeload = isWaveAutoDeload,
        isDeload = isDeload,
        totalWeeks = totalWeeks,
        onSelectModel = onSelectModel,
        onSetBlockStartWeeksAgo = onSetBlockStartWeeksAgo,
        onToggleManualDeload = onToggleManualDeload,
      )
    }
  }
}

@Composable
private fun PlanOptionsDrawer(
  activeModel: PeriodizationModel,
  activeAnchorWeeksAgo: Int,
  isWaveAutoDeload: Boolean,
  isDeload: Boolean,
  totalWeeks: Int,
  onSelectModel: (PeriodizationModel) -> Unit,
  onSetBlockStartWeeksAgo: (Int) -> Unit,
  onToggleManualDeload: () -> Unit,
) {
  Column(modifier = Modifier.padding(top = 8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      PeriodizationModel.entries.forEach { model ->
        val selected = model == activeModel
        AppChoiceChip(
          label = model.shortTag,
          selected = selected,
          onClick = { onSelectModel(model) },
          fillMaxWidth = true,
          textStyle = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
          containerColor = ObsidianElevated,
          selectedContainerColor = CobaltPrimary,
          contentColor = ObsidianMutedText,
          selectedContentColor = OnAccentLight,
          borderColor = ObsidianBorder,
          selectedBorderColor = CobaltPrimary,
          modifier = Modifier.weight(1f).testTag("plan_model_chip_${model.name.lowercase()}"),
        )
      }
    }

    Text(
      text = activeModel.description,
      style = MaterialTheme.typography.bodySmall,
      color = ObsidianMutedText,
      modifier = Modifier.padding(top = 6.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    Surface(
      shape = AppDesignTokens.InsetCardShape,
      color = ObsidianElevated,
      border = BorderStroke(AppDesignTokens.BorderWidth, ObsidianBorder),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
        Text(
          text = "Block Calendar Anchor (Week 1 Start)",
          style = MaterialTheme.typography.titleSmall,
          color = OnAccentLight,
        )
        Text(
          text = "Rule: Today's week advances strictly every Monday. Set when Week 1 began:",
          style = MaterialTheme.typography.bodySmall,
          color = ObsidianMutedText,
          modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        val anchorOptions = listOf(0 to "This Mon", 1 to "1 Wk Ago", 2 to "2 Wks Ago", 3 to "3 Wks Ago")
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          anchorOptions.chunked(2).forEach { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              pair.forEach { (wksAgo, label) ->
                val selected = activeAnchorWeeksAgo == wksAgo
                AppChoiceChip(
                  label = label,
                  selected = selected,
                  onClick = { onSetBlockStartWeeksAgo(wksAgo) },
                  fillMaxWidth = true,
                  containerColor = ObsidianSurface,
                  selectedContainerColor = CobaltPrimary,
                  contentColor = ObsidianMutedText,
                  selectedContentColor = OnAccentLight,
                  borderColor = ObsidianBorder,
                  selectedBorderColor = CobaltPrimary,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Surface(
      shape = AppDesignTokens.InsetCardShape,
      color = ObsidianElevated,
      border = BorderStroke(1.dp, ObsidianBorder),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = if (isWaveAutoDeload) "Week $totalWeeks Auto-Deload" else "Manual Deload Mode",
            style = MaterialTheme.typography.titleSmall,
            color = OnAccentLight,
          )
          Text(
            text = "Halves working sets (~50%) & keeps 3–4 reps in reserve",
            style = MaterialTheme.typography.bodySmall,
            color = ObsidianMutedText,
          )
        }
        AppSwitch(
          checked = isDeload,
          onCheckedChange = { if (!isWaveAutoDeload) onToggleManualDeload() },
          enabled = !isWaveAutoDeload,
          checkedTrackColor = AmberWarning,
          uncheckedTrackColor = ObsidianStrongBorder,
          modifier = Modifier.testTag("manual_deload_switch"),
        )
      }
    }
  }
}

@Composable
private fun WeekStripDayTile(
  day: CalendarDayStatus,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor =
    when (day.status) {
      DayPerformanceStatus.TRAINED_OPTIMAL -> CalendarPalette.OptimalSurfaceDark
      DayPerformanceStatus.TRAINED_FATIGUED -> CalendarPalette.FatiguedSurfaceDark
      DayPerformanceStatus.TODAY_PENDING -> CalendarPalette.TodaySurfaceDark
      DayPerformanceStatus.MISSED -> CalendarPalette.MissedSurfaceDark
      DayPerformanceStatus.REST_SUNDAY,
      DayPerformanceStatus.REST_SUNDAY_LOGGED -> CalendarPalette.RestSurfaceDark
      DayPerformanceStatus.UPCOMING -> ObsidianElevated
    }
  val borderColor =
    when {
      day.isToday -> PureCardSurface
      isSelected -> CobaltSoft
      day.status == DayPerformanceStatus.TRAINED_OPTIMAL -> EmeraldBright.copy(alpha = 0.65f)
      day.status == DayPerformanceStatus.TRAINED_FATIGUED -> AmberMid.copy(alpha = 0.65f)
      day.status == DayPerformanceStatus.MISSED -> CrimsonAlertBright.copy(alpha = 0.45f)
      day.isRestDay -> CrimsonAnatomy.copy(alpha = 0.65f)
      else -> ObsidianBorder
    }
  val dotColor =
    when (day.status) {
      DayPerformanceStatus.TRAINED_OPTIMAL -> EmeraldBright
      DayPerformanceStatus.TRAINED_FATIGUED -> AmberMid
      DayPerformanceStatus.TODAY_PENDING -> CobaltSoft
      DayPerformanceStatus.MISSED -> CrimsonAlertBright
      DayPerformanceStatus.REST_SUNDAY -> CrimsonRoseSoft
      DayPerformanceStatus.REST_SUNDAY_LOGGED -> EmeraldBright
      DayPerformanceStatus.UPCOMING -> ObsidianMutedText.copy(alpha = 0.35f)
    }

  Surface(
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 72.dp)
        .clip(AppDesignTokens.SubCardShape)
        .clickable(onClick = onClick)
        .testTag(if (day.isToday) "calendar_day_today" else "calendar_day_${day.epochDay}"),
    shape = AppDesignTokens.SubCardShape,
    color = bgColor,
    border = BorderStroke(if (day.isToday || isSelected) 1.5.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = day.dayOfWeekShort,
        style =
          MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = if (day.isToday || day.isRestDay) FontWeight.Bold else FontWeight.Medium,
          ),
        color =
          when {
            day.isRestDay -> CrimsonRoseSoft
            day.isToday -> CobaltMist
            else -> ObsidianMutedText
          },
        maxLines = 1,
      )
      Text(
        text = day.dayNumber,
        style =
          NumericTabularMedium.copy(
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
          ),
        color =
          when {
            day.isFuture && !day.isRestDay -> ObsidianMutedText
            else -> OnAccentLight
          },
      )
      when {
        day.isRestDay -> {
          Text(
            text = "REST",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = CrimsonRoseSoft,
            maxLines = 1,
          )
        }
        day.sessions.isNotEmpty() -> {
          Box(
            modifier = Modifier.size(14.dp).clip(CircleShape).background(dotColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = "Trained",
              tint = ObsidianSurface,
              modifier = Modifier.size(10.dp),
            )
          }
        }
        else -> {
          Box(
            modifier =
              Modifier.size(if (day.isToday) 8.dp else 6.dp)
                .clip(CircleShape)
                .background(dotColor),
          )
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
      color = ObsidianMutedText,
    )
  }
}

@Composable
private fun DayDetailInspectorCard(
  day: CalendarDayStatus,
  totalWeeks: Int,
  weightUnit: WeightUnit,
  onOpenSessionDetail: (WorkoutSessionEntity) -> Unit,
  onClose: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).testTag("day_detail_inspector"),
    shape = AppDesignTokens.InsetCardShape,
    color = ObsidianElevated,
    border = BorderStroke(1.dp, ObsidianBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val weekBadge =
          when {
            day.mesocycleWeek in 1..totalWeeks -> "Wk ${day.mesocycleWeek} Day ${day.mesocycleDayOfWeek}"
            day.mesocycleWeek < 1 -> "Pre-Block"
            else -> "Post-Block"
          }
        Text(
          text = "${day.fullDateLabel} • $weekBadge",
          style = MaterialTheme.typography.titleSmall,
          color = OnAccentLight,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier =
            Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .clip(AppDesignTokens.BadgeShape)
              .clickable(onClick = onClose)
              .padding(horizontal = 8.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          Text(
            text = "Close",
            style = MaterialTheme.typography.labelMedium,
            color = CobaltMist,
          )
        }
      }

      if (day.isRestDay && day.sessions.isEmpty()) {
        Text(
          text = "Scheduled Sunday Rest Day — neural & connective-tissue recovery before Monday's next training week.",
          style = MaterialTheme.typography.bodySmall,
          color = CrimsonRoseLight,
        )
      } else if (day.sessions.isEmpty()) {
        Text(
          text =
            when {
              day.isToday -> "No workout logged yet today. Pick a muscle group below to train."
              day.isPast -> "No workout logged on this day."
              else -> "Upcoming training day."
            },
          style = MaterialTheme.typography.bodySmall,
          color = ObsidianMutedText,
        )
      } else {
        day.sessions.forEach { session ->
          Surface(
            shape = AppDesignTokens.ChipShape,
            color = ObsidianSurface,
            border = BorderStroke(AppDesignTokens.HairlineWidth, ObsidianBorder),
            modifier =
              Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(AppDesignTokens.ChipShape)
                .clickable { onOpenSessionDetail(session) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${session.muscleGroup.displayName} Session",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldSoft,
              )
              Text(
                text =
                  "${PlateAndWarmupCalculator.formatWeightFromKg(session.totalTonnageKg, weightUnit)} ›",
                style = NumericTabularSmall,
                color = OnAccentLight,
              )
            }
          }
        }
      }

      day.readinessCheckIn?.let { r ->
        val prevLabel = MesocycleCalendarEngine.formatShortMonthDay(r.evaluatedEpochDay)
        Text(
          text = "Morning Readiness: ${r.readinessScore}% (evaluated $prevLabel • Sleep ${r.sleepQuality}/5, Soreness ${r.muscleSoreness}/5, Joint ${r.jointFatigue}/5)",
          style = MaterialTheme.typography.bodySmall,
          color = ObsidianMutedText,
        )
      }
    }
  }
}
