package com.example.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.AppThemeMode
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppSegmentedToggle
import com.example.ui.components.AppTableSelector
import com.example.ui.components.AppTextField
import com.example.ui.components.BentoCard
import com.example.ui.components.BorderedTableBox
import com.example.ui.components.SegmentedOption
import com.example.ui.components.TableSelectorOption
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.DisplayNumericLarge
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface
import kotlin.math.abs

private const val MAX_1RM_WEIGHT_INPUT = 1500.0
private const val MAX_1RM_REPS_INPUT = 100

@Composable
fun PlateToolLauncherCard(
  activeBar: Double,
  unit: WeightUnit,
  onOpenPlateCalculator: (Double) -> Unit,
) {
  val defaultTarget = if (unit == WeightUnit.KG) 100.0 else 225.0
  val quickLoads =
    if (unit == WeightUnit.KG) listOf(activeBar, 60.0, 100.0, 140.0, 180.0).distinct()
    else listOf(activeBar, 135.0, 225.0, 315.0, 405.0).distinct()

  BentoCard {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Olympic Plate & Warm-Up Calculator",
          style = MaterialTheme.typography.titleMedium,
          color = SlatePrimaryText,
        )
        Text(
          text =
            "Bar: ${PlateAndWarmupCalculator.formatNumber(activeBar)} ${unit.symbol} • Sleeve, warm-up ramp & gym plate inventory",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      AppPrimaryButton(
        onClick = { onOpenPlateCalculator(defaultTarget) },
        colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurface, contentColor = OnAccentLight),
        modifier = Modifier.testTag("open_plate_tool_btn"),
      ) {
        Text("Open")
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "Quick Olympic Loads",
      style = MaterialTheme.typography.labelSmall,
      color = SlateSecondaryText,
    )
    Spacer(modifier = Modifier.height(4.dp))
    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(quickLoads) { targetW ->
        val label =
          if (abs(targetW - activeBar) < 0.01) {
            "Bar (${PlateAndWarmupCalculator.formatNumber(targetW)})"
          } else {
            "${PlateAndWarmupCalculator.formatNumber(targetW)} ${unit.symbol}"
          }
        AppChoiceChip(
          label = label,
          selected = false,
          onClick = { onOpenPlateCalculator(targetW) },
          textStyle = NumericTabularSmall,
          containerColor = SoftMistSurface,
          contentColor = SlatePrimaryText,
          modifier = Modifier.testTag("quick_oly_chip_${targetW.toInt()}"),
        )
      }
    }
  }
}

@Composable
fun OneRmPercentageCard(
  unit: WeightUnit,
  calcWeightInput: String,
  calcRepsInput: String,
  onWeightInputChange: (String) -> Unit,
  onRepsInputChange: (String) -> Unit,
  onLoadInPlateCalc: (Double) -> Unit = {},
) {
  val parsedW = (calcWeightInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, MAX_1RM_WEIGHT_INPUT)
  val parsedR = (calcRepsInput.toIntOrNull() ?: 0).coerceIn(0, MAX_1RM_REPS_INPUT)
  val estimated1Rm = PlateAndWarmupCalculator.estimate1RM(parsedW, parsedR)
  val pctMatrix = PlateAndWarmupCalculator.percentageMatrix(estimated1Rm, unit)

  BentoCard {
    Column {
      Text(
        text = "1RM & Load Percentage Table",
        style = MaterialTheme.typography.titleMedium,
        color = SlatePrimaryText,
      )
      Text(
        text = "Epley e1RM estimator • Tap any % load to open in Olympic Plate Calculator",
        style = MaterialTheme.typography.bodySmall,
        color = SlateSecondaryText,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AppTextField(
        value = calcWeightInput,
        onValueChange = { raw ->
          var seenDot = false
          val filtered =
            raw.filter { ch ->
              when {
                ch.isDigit() -> true
                ch == '.' && !seenDot -> {
                  seenDot = true
                  true
                }
                else -> false
              }
            }.take(7)
          onWeightInputChange(if (filtered == ".") "0." else filtered)
        },
        label = "Weight (${unit.symbol})",
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.weight(1f),
      )
      AppTextField(
        value = calcRepsInput,
        onValueChange = { raw ->
          onRepsInputChange(raw.filter { it.isDigit() }.take(3))
        },
        label = "Reps",
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(0.75f),
      )
    }

    if (parsedR > 12) {
      Text(
        text = "Tip: Epley 1RM is most accurate for 1–12 reps; high-rep estimates skew upward.",
        style = MaterialTheme.typography.labelSmall,
        color = AmberDeepText,
        modifier = Modifier.padding(top = 6.dp),
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
    BorderedTableBox(cornerRadius = AppDesignTokens.SubCardCornerRadius, borderWidth = AppTheme.borders.standard) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(ObsidianSurface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "ESTIMATED 1RM",
          style = MaterialTheme.typography.labelMedium,
          color = OnAccentLight.copy(alpha = 0.8f),
        )
        Text(
          text = "${PlateAndWarmupCalculator.formatNumber(estimated1Rm)} ${unit.symbol}",
          style = DisplayNumericLarge,
          color = OnAccentLight,
        )
      }

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(TableHeaderSurface)
            .height(IntrinsicSize.Min),
      ) {
        Text(
          text = "HEAVY (95–80%)",
          style = MaterialTheme.typography.labelSmall,
          color = SlatePrimaryText,
          modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 7.dp),
        )
        VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
        Text(
          text = "VOLUME (75–60%)",
          style = MaterialTheme.typography.labelSmall,
          color = SlatePrimaryText,
          modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 7.dp),
        )
      }
      HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

      val heavySide = pctMatrix.take(4)
      val volumeSide = pctMatrix.drop(4)
      val rowCount = maxOf(heavySide.size, volumeSide.size)
      for (i in 0 until rowCount) {
        val leftItem = heavySide.getOrNull(i)
        val rightItem = volumeSide.getOrNull(i)
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
          MatrixPairCell(
            item = leftItem,
            unitSymbol = unit.symbol,
            onClick = { w -> onLoadInPlateCalc(w) },
            modifier = Modifier.weight(1f),
          )
          VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
          MatrixPairCell(
            item = rightItem,
            unitSymbol = unit.symbol,
            onClick = { w -> onLoadInPlateCalc(w) },
            modifier = Modifier.weight(1f),
          )
        }
        if (i < rowCount - 1) {
          HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        }
      }
    }
  }
}

@Composable
private fun MatrixPairCell(
  item: Pair<Int, Double>?,
  unitSymbol: String,
  onClick: (Double) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (item == null) {
    Spacer(modifier = modifier)
    return
  }
  val (pct, weight) = item
  Row(
    modifier =
      modifier
        .defaultMinSize(minHeight = 48.dp)
        .clickable(enabled = weight > 0.0) { onClick(weight) }
        .padding(horizontal = 10.dp, vertical = 10.dp)
        .testTag("onerm_pct_cell_$pct"),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "$pct%",
      style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold),
      color = CobaltPrimary,
    )
    Text(
      text = "${PlateAndWarmupCalculator.formatNumber(weight)} $unitSymbol",
      style = NumericTabularMedium,
      color = SlatePrimaryText,
      maxLines = 1,
    )
  }
}

@Composable
fun UnitsAndIntensityCard(
  unit: WeightUnit,
  activeBar: Double,
  barPresets: List<Double>,
  intensityMode: IntensityDisplayMode,
  onSetWeightUnit: (WeightUnit) -> Unit,
  onSetBarWeight: (Double, WeightUnit) -> Unit,
  onSetIntensityMode: (IntensityDisplayMode) -> Unit,
  compoundRestSec: Int = 120,
  isolationRestSec: Int = 75,
  onSetRestPresets: (Int, Int) -> Unit = { _, _ -> },
  themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  onSetThemeMode: (AppThemeMode) -> Unit = {},
) {
  BentoCard {
    Text(
      text = "Units, Theme & Preferences",
      style = MaterialTheme.typography.titleMedium,
      color = SlatePrimaryText,
    )
    Spacer(modifier = Modifier.height(10.dp))

    Text("Appearance", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(6.dp))
    AppSegmentedToggle(
      options =
        AppThemeMode.entries.map { mode ->
          SegmentedOption(
            value = mode,
            label = mode.displayName,
          )
        },
      selected = themeMode,
      onSelect = onSetThemeMode,
      fillMaxWidth = true,
      isCapsule = false,
      modifier = Modifier.testTag("theme_mode_toggle"),
    )

    Spacer(modifier = Modifier.height(12.dp))
    Text("Weight Unit", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(6.dp))
    AppSegmentedToggle(
      options =
        WeightUnit.entries.map { wUnit ->
          SegmentedOption(
            value = wUnit,
            label = if (wUnit == WeightUnit.KG) "kg (Metric)" else "lb (Imperial)",
          )
        },
      selected = unit,
      onSelect = onSetWeightUnit,
      fillMaxWidth = true,
      isCapsule = false,
    )

    Spacer(modifier = Modifier.height(12.dp))
    Text("Default Olympic Barbell", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(6.dp))
    val matchedPreset = barPresets.firstOrNull { abs(activeBar - it) < 0.01 } ?: activeBar
    AppTableSelector(
      options =
        barPresets.map { preset ->
          val barRole =
            when {
              (unit == WeightUnit.KG && abs(preset - 20.0) < 0.01) ||
                (unit == WeightUnit.LB && abs(preset - 45.0) < 0.01) -> "Men's Oly"
              (unit == WeightUnit.KG && abs(preset - 15.0) < 0.01) ||
                (unit == WeightUnit.LB && abs(preset - 35.0) < 0.01) -> "Women's"
              else -> "Tech"
            }
          TableSelectorOption(
            value = preset,
            label = "${PlateAndWarmupCalculator.formatNumber(preset)} ${unit.symbol}",
            sublabel = barRole,
          )
        },
      selected = matchedPreset,
      onSelect = { preset -> onSetBarWeight(preset, unit) },
      selectedContainerColor = ObsidianSurface,
      labelTextStyle = NumericTabularSmall,
      cellMinHeight = 52.dp,
      cellPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
    )

    Spacer(modifier = Modifier.height(12.dp))
    Text("Set Effort Scale", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(6.dp))
    AppSegmentedToggle(
      options =
        IntensityDisplayMode.entries.map { mode ->
          SegmentedOption(
            value = mode,
            label = if (mode == IntensityDisplayMode.RIR) "RIR (0–4+)" else "RPE (6–10)",
          )
        },
      selected = intensityMode,
      onSelect = onSetIntensityMode,
      fillMaxWidth = true,
      isCapsule = false,
    )

    Spacer(modifier = Modifier.height(12.dp))
    Text("Compound Lift Rest Timer", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(4.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(90, 120, 150, 180).forEach { sec ->
        val selected = compoundRestSec == sec
        AppChoiceChip(
          label = "${sec}s",
          selected = selected,
          onClick = { onSetRestPresets(sec, isolationRestSec) },
          fillMaxWidth = true,
          textStyle = NumericTabularSmall,
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
          containerColor = PureCardSurface,
          selectedContainerColor = CobaltContainer,
          contentColor = SlatePrimaryText,
          selectedContentColor = CobaltPrimary,
          selectedBorderColor = CobaltPrimary,
          modifier = Modifier.weight(1f).testTag("rest_compound_$sec"),
          visualModifier = Modifier.testTag("rest_compound_visual_$sec"),
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text("Isolation Lift Rest Timer", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(4.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(60, 75, 90, 120).forEach { sec ->
        val selected = isolationRestSec == sec
        AppChoiceChip(
          label = "${sec}s",
          selected = selected,
          onClick = { onSetRestPresets(compoundRestSec, sec) },
          fillMaxWidth = true,
          textStyle = NumericTabularSmall,
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
          containerColor = PureCardSurface,
          selectedContainerColor = CobaltContainer,
          contentColor = SlatePrimaryText,
          selectedContentColor = CobaltPrimary,
          selectedBorderColor = CobaltPrimary,
          modifier = Modifier.weight(1f).testTag("rest_isolation_$sec"),
          visualModifier = Modifier.testTag("rest_isolation_visual_$sec"),
        )
      }
    }
  }
}

@Composable
fun NewMesocycleCard(
  newMesoName: String,
  newMesoWeeks: Int,
  newMesoModel: PeriodizationModel,
  mesoLaunchedBanner: Boolean,
  onNameChange: (String) -> Unit,
  onSelectWeeks: (Int) -> Unit,
  onSelectModel: (PeriodizationModel) -> Unit,
  onLaunchMesocycle: () -> Unit,
) {
  BentoCard {
    Text(
      text = "Start Fresh Mesocycle Block",
      style = MaterialTheme.typography.titleMedium,
      color = SlatePrimaryText,
    )
    Spacer(modifier = Modifier.height(8.dp))
    AppTextField(
      value = newMesoName,
      onValueChange = { onNameChange(it.take(48)) },
      label = "Mesocycle Title",
      singleLine = true,
    )
    Spacer(modifier = Modifier.height(10.dp))

    Text("Duration", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(6.dp))
    val weekOptions = listOf(4, 5, 6)
    AppTableSelector(
      options = weekOptions.map { wks -> TableSelectorOption(value = wks, label = "$wks Weeks") },
      selected = newMesoWeeks,
      onSelect = onSelectWeeks,
      selectedContainerColor = ObsidianSurface,
      labelTextStyle = MaterialTheme.typography.labelLarge,
    )

    Spacer(modifier = Modifier.height(10.dp))
    Text("Progression Model", style = MaterialTheme.typography.labelMedium, color = SlateSecondaryText)
    Spacer(modifier = Modifier.height(6.dp))
    AppTableSelector(
      options = PeriodizationModel.entries.map { m -> TableSelectorOption(value = m, label = m.shortTag) },
      selected = newMesoModel,
      onSelect = onSelectModel,
      selectedContainerColor = ObsidianSurface,
      labelTextStyle = MaterialTheme.typography.labelSmall,
      labelMaxLines = 2,
      cellMinHeight = 52.dp,
      cellPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
    )

    Spacer(modifier = Modifier.height(12.dp))
    AppOutlinedActionButton(
      onClick = onLaunchMesocycle,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text("Launch New Mesocycle (Week 1)")
    }
    if (mesoLaunchedBanner) {
      val resolvedName = newMesoName.trim().ifBlank { "Hypertrophy Block" }
      Text(
        text = "New block \"$resolvedName\" started at Week 1 on the Today tab.",
        style = MaterialTheme.typography.bodySmall,
        color = CobaltPrimary,
        modifier = Modifier.padding(top = 8.dp),
      )
    }
  }
}
