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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.EquipmentPreferences
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.WarmupStep
import com.example.domain.model.WeightUnit
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.DarkInkContrast
import com.example.ui.theme.NumericTabularLarge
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
import com.example.ui.viewmodel.PlateSheetConfig

@Composable
fun PlateCalculatorSheet(
  config: PlateSheetConfig,
  prefs: EquipmentPreferences,
  onDismiss: () -> Unit,
  onInsertWarmups: ((String, List<WarmupStep>) -> Unit)? = null,
  onSetPlatePairCount: (Double, Int, WeightUnit) -> Unit = { _, _, _ -> },
  onResetPlateInventory: (WeightUnit) -> Unit = {},
) {
  val unit = prefs.weightUnit
  val inventory =
    if (unit == WeightUnit.KG) prefs.kgPlateInventory else prefs.lbPlateInventory
  val barPresets =
    if (unit == WeightUnit.KG) {
      listOf(20.0 to "Men's Oly", 15.0 to "Women's Oly", 10.0 to "Tech Bar")
    } else {
      listOf(45.0 to "Olympic", 35.0 to "Women's Oly", 25.0 to "Tech Bar")
    }
  val quickLoads =
    if (unit == WeightUnit.KG) listOf(60.0, 100.0, 140.0, 180.0)
    else listOf(135.0, 225.0, 315.0, 405.0)
  val step = if (unit == WeightUnit.KG) 2.5 else 5.0
  val collarPairWeight = if (unit == WeightUnit.KG) 5.0 else 5.0

  var selectedTab by remember { mutableIntStateOf(0) }
  var targetWeight by remember { mutableDoubleStateOf(config.initialWeightDisplay) }
  var weightText by remember {
    mutableStateOf(PlateAndWarmupCalculator.formatNumber(config.initialWeightDisplay))
  }
  var barWeight by remember { mutableDoubleStateOf(config.barWeightDisplay) }
  var collarsEnabled by remember { mutableStateOf(false) }
  var perSideView by remember { mutableStateOf(true) }

  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    fillMaxHeight = true,
    containerColor = AlabasterBackground,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .fillMaxHeight()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      AppSheetHeader(
        title =
          config.targetExerciseName?.let { "Olympic Loader • $it" }
            ?: "Olympic Plate & Warm-Up Calculator",
        subtitle = "IWF/IPF color-coded 450mm competition sleeve & warm-up ramp",
      )
      Spacer(modifier = Modifier.height(12.dp))

      AppSegmentedToggle(
        options =
          listOf(
            SegmentedOption(0, "Plate Loader", testTag = "plate_tab_loader"),
            SegmentedOption(1, "Warm-Up Ramp", testTag = "plate_tab_warmup"),
          ),
        selected = selectedTab,
        onSelect = { selectedTab = it },
        fillMaxWidth = true,
        isCapsule = false,
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Target Weight Input, Quick Olympic Milestones & Bar Specs
      BentoCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = {
              val next = (targetWeight - step).coerceAtLeast(barWeight)
              targetWeight = next
              weightText = PlateAndWarmupCalculator.formatNumber(next)
            },
            modifier = Modifier.padding(top = 6.dp).size(48.dp).testTag("plate_minus_btn"),
          ) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease weight")
          }

          AppTextField(
            value = weightText,
            onValueChange = { raw ->
              var seenDot = false
              val cleaned =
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
              weightText = cleaned
              if (cleaned.isEmpty()) {
                targetWeight = 0.0
              } else {
                val normalized = if (cleaned == ".") "0." else cleaned
                normalized.toDoubleOrNull()?.let { parsed ->
                  targetWeight = parsed.coerceIn(0.0, 2000.0)
                }
              }
            },
            label = "Target Total (${unit.symbol})",
            singleLine = true,
            textStyle = NumericTabularLarge,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f).testTag("plate_weight_input"),
          )

          IconButton(
            onClick = {
              val next = targetWeight + step
              targetWeight = next
              weightText = PlateAndWarmupCalculator.formatNumber(next)
            },
            modifier = Modifier.padding(top = 6.dp).size(48.dp).testTag("plate_plus_btn"),
          ) {
            Icon(Icons.Default.Add, contentDescription = "Increase weight")
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Quick Olympic Loads",
          style = MaterialTheme.typography.labelMedium,
          color = SlateSecondaryText,
        )
        Spacer(modifier = Modifier.height(6.dp))
        val emptyWeight = barWeight + if (collarsEnabled) collarPairWeight else 0.0
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            AppChoiceChip(
              label = "Bar (${PlateAndWarmupCalculator.formatNumber(emptyWeight)})",
              selected = kotlin.math.abs(targetWeight - emptyWeight) < 0.01,
              onClick = {
                targetWeight = emptyWeight
                weightText = PlateAndWarmupCalculator.formatNumber(emptyWeight)
              },
              textStyle = NumericTabularSmall,
              containerColor = PureCardSurface,
              selectedContainerColor = ObsidianSurface,
              contentColor = SlatePrimaryText,
              selectedContentColor = OnAccentLight,
              modifier = Modifier.testTag("bar_load_chip"),
              visualModifier = Modifier.testTag("bar_load_chip_visual"),
            )
          }
          items(quickLoads) { qWeight ->
            val selected = kotlin.math.abs(targetWeight - qWeight) < 0.01
            AppChoiceChip(
              label = "${PlateAndWarmupCalculator.formatNumber(qWeight)} ${unit.symbol}",
              selected = selected,
              onClick = {
                targetWeight = qWeight
                weightText = PlateAndWarmupCalculator.formatNumber(qWeight)
              },
              textStyle = NumericTabularSmall.copy(fontWeight = FontWeight.SemiBold),
              containerColor = SoftMistSurface,
              selectedContainerColor = CobaltContainer,
              contentColor = SlatePrimaryText,
              selectedContentColor = CobaltPrimary,
              selectedBorderColor = CobaltPrimary,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Olympic Barbell",
            style = MaterialTheme.typography.labelMedium,
            color = SlateSecondaryText,
          )
          AppChoiceChip(
            label = "Collars (+${PlateAndWarmupCalculator.formatNumber(collarPairWeight)} ${unit.symbol})",
            selected = collarsEnabled,
            onClick = { collarsEnabled = !collarsEnabled },
            leadingIcon = Icons.Default.Lock,
            textStyle = MaterialTheme.typography.labelSmall,
            containerColor = PureCardSurface,
            selectedContainerColor = ObsidianSurface,
            contentColor = SlatePrimaryText,
            selectedContentColor = OnAccentLight,
            modifier = Modifier.testTag("collar_toggle_chip"),
            visualModifier = Modifier.testTag("collar_toggle_chip_visual"),
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        val matchedBarPreset =
          barPresets.firstOrNull { kotlin.math.abs(barWeight - it.first) < 0.01 }?.first ?: barWeight
        AppTableSelector(
          options =
            barPresets.map { (preset, roleLabel) ->
              TableSelectorOption(
                value = preset,
                label = "${PlateAndWarmupCalculator.formatNumber(preset)} ${unit.symbol}",
                sublabel = roleLabel,
              )
            },
          selected = matchedBarPreset,
          onSelect = { preset -> barWeight = preset },
          selectedContainerColor = ObsidianSurface,
          labelTextStyle = NumericTabularSmall,
          cellMinHeight = 52.dp,
          cellPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (selectedTab == 0) {
        val collarContribution = if (collarsEnabled) collarPairWeight else 0.0
        val plateTargetWeight = (targetWeight - collarContribution).coerceAtLeast(barWeight)
        val result =
          PlateAndWarmupCalculator.calculatePlates(
            targetTotalWeight = plateTargetWeight,
            barWeight = barWeight,
            unit = unit,
            availablePairs = inventory,
          )
        val achievedWithCollars = result.achievedTotalWeight + collarContribution

        BentoCard(contentPadding = PaddingValues(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text =
                  "Loaded: ${PlateAndWarmupCalculator.formatNumber(achievedWithCollars)} ${unit.symbol}",
                style = MaterialTheme.typography.titleMedium,
                color = SlatePrimaryText,
              )
              Text(
                text =
                  buildString {
                    append(if (perSideView) "Showing plates PER SIDE" else "Showing TOTAL plates")
                    if (collarsEnabled) {
                      append(" • incl. ${PlateAndWarmupCalculator.formatNumber(collarPairWeight)} ${unit.symbol} collars")
                    }
                  },
                style = MaterialTheme.typography.bodySmall,
                color = SlateSecondaryText,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AppChoiceChip(
              label = if (perSideView) "Per Side" else "Total",
              selected = perSideView,
              onClick = { perSideView = !perSideView },
              containerColor = PureCardSurface,
              selectedContainerColor = ObsidianSurface,
              contentColor = SlatePrimaryText,
              selectedContentColor = OnAccentLight,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          BarbellPlateVisualizer(
            perSidePlates = result.perSidePlates,
            unit = unit,
            collarsLocked = collarsEnabled,
          )
          Spacer(modifier = Modifier.height(10.dp))

          // Prominent per-side load cheat-sheet strip
          val loadSummary =
            if (result.perSidePlates.isEmpty()) {
              if (collarsEnabled) "Bar + Competition Collars only"
              else "Empty Barbell Only (${PlateAndWarmupCalculator.formatNumber(barWeight)} ${unit.symbol})"
            } else {
              "Load each sleeve: " +
                result.perSidePlates.joinToString(" + ") {
                  "${it.count}×${PlateAndWarmupCalculator.formatNumber(it.weight)}"
                } +
                " ${unit.symbol}" +
                if (collarsEnabled) " + collar" else ""
            }
          AppInfoBanner(
            containerColor = CobaltContainer,
            borderColor = CobaltPrimary.copy(alpha = 0.25f),
            cornerRadius = AppDesignTokens.ControlCornerRadius,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
          ) {
            Text(
              text = loadSummary,
              style = NumericTabularSmall.copy(fontWeight = FontWeight.Bold),
              color = CobaltPrimary,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          if (result.perSidePlates.isEmpty()) {
            BorderedTableBox(
              cornerRadius = AppDesignTokens.ControlCornerRadius,
              borderWidth = AppTheme.borders.standard,
              borderColor = TableGridLine,
            ) {
              Text(
                text = "Empty barbell only — tap a quick load above or enter target weight.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondaryText,
                modifier = Modifier.padding(12.dp),
              )
            }
          } else {
            BorderedTableBox(
              cornerRadius = AppDesignTokens.SubCardCornerRadius,
              borderWidth = AppTheme.borders.standard,
            ) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .background(TableHeaderSurface)
                    .height(IntrinsicSize.Min),
              ) {
                Text(
                  text = "PLATE",
                  style = MaterialTheme.typography.labelSmall,
                  color = SlatePrimaryText,
                  modifier =
                    Modifier.weight(1.2f)
                      .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                )
                VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
                Text(
                  text = if (perSideView) "PER SIDE" else "TOTAL QTY",
                  style = MaterialTheme.typography.labelSmall,
                  color = SlatePrimaryText,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 8.dp),
                )
                VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
                Text(
                  text = "SUBTOTAL",
                  style = MaterialTheme.typography.labelSmall,
                  color = SlatePrimaryText,
                  textAlign = TextAlign.End,
                  modifier =
                    Modifier.weight(1f)
                      .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                )
              }
              HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

              result.perSidePlates.forEachIndexed { idx, plate ->
                val countShown = if (perSideView) plate.count else plate.count * 2
                val color = plateColorFor(plate.weight, unit)
                val subtotal = plate.weight * countShown
                Row(
                  modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    modifier =
                      Modifier.weight(1.2f)
                        .padding(start = 14.dp, end = 8.dp, top = 9.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(
                      modifier = Modifier.size(12.dp),
                      shape = CircleShape,
                      color = color,
                      border = BorderStroke(1.dp, DarkInkContrast.copy(alpha = 0.35f)),
                    ) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "${PlateAndWarmupCalculator.formatNumber(plate.weight)} ${unit.symbol}",
                      style = NumericTabularMedium,
                      color = SlatePrimaryText,
                    )
                  }
                  VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
                  Text(
                    text = "${countShown}×",
                    style = NumericTabularMedium,
                    color = CobaltPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 9.dp),
                  )
                  VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
                  Text(
                    text = "${PlateAndWarmupCalculator.formatNumber(subtotal)} ${unit.symbol}",
                    style = NumericTabularSmall,
                    color = SlateSecondaryText,
                    textAlign = TextAlign.End,
                    modifier =
                      Modifier.weight(1f)
                        .padding(start = 8.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
                  )
                }
                if (idx < result.perSidePlates.lastIndex) {
                  HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
                }
              }
            }
          }

          if (result.remainderPerSide > 0.01) {
            Spacer(modifier = Modifier.height(10.dp))
            AppInfoBanner(
              containerColor = AmberContainer,
              borderColor = AmberWarning.copy(alpha = 0.4f),
              cornerRadius = AppDesignTokens.ControlCornerRadius,
              contentPadding = PaddingValues(10.dp),
            ) {
              Text(
                text =
                  "Remainder: ${PlateAndWarmupCalculator.formatNumber(result.remainderPerSide)} ${unit.symbol} per side cannot be matched with current plate inventory.",
                style = MaterialTheme.typography.bodySmall,
                color = AmberDeepText,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        GymPlateInventoryCard(
          inventory = inventory,
          unit = unit,
          onSetPlatePairCount = onSetPlatePairCount,
          onResetInventory = { onResetPlateInventory(unit) },
        )
      } else {
        val warmupSteps =
          PlateAndWarmupCalculator.generateWarmupRamp(
            workingWeight = targetWeight,
            barWeight = barWeight,
            unit = unit,
            availablePairs = inventory,
          )
        BentoCard {
          Text(
            text = "Progressive Warm-Up Pyramid",
            style = MaterialTheme.typography.titleMedium,
            color = SlatePrimaryText,
          )
          Text(
            text = "Gradually warm up joints & muscles without fatiguing working sets",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
          )
          Spacer(modifier = Modifier.height(12.dp))

          BorderedTableBox(cornerRadius = 12.dp, borderWidth = 1.dp) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .background(TableHeaderSurface)
                  .height(IntrinsicSize.Min),
            ) {
              Text(
                text = "STAGE / PLATES",
                style = MaterialTheme.typography.labelSmall,
                color = SlatePrimaryText,
                modifier =
                  Modifier.weight(1.4f)
                    .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
              )
              VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
              Text(
                text = "LOAD × REPS",
                style = MaterialTheme.typography.labelSmall,
                color = SlatePrimaryText,
                textAlign = TextAlign.End,
                modifier =
                  Modifier.weight(1f)
                    .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
              )
            }
            HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

            warmupSteps.forEachIndexed { idx, stepItem ->
              Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier =
                    Modifier.weight(1.4f)
                      .padding(start = 14.dp, end = 8.dp, top = 9.dp, bottom = 9.dp),
                ) {
                  Text(
                    text = "${stepItem.label} (${stepItem.percentage}%)",
                    style = MaterialTheme.typography.titleSmall,
                    color = SlatePrimaryText,
                  )
                  Text(
                    text = stepItem.perSideSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSecondaryText,
                  )
                }
                VerticalDivider(thickness = 0.75.dp, color = TableGridLine)
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .padding(start = 8.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
                  contentAlignment = Alignment.CenterEnd,
                ) {
                  Surface(
                    shape = AppDesignTokens.BadgeShape,
                    color = CobaltContainer,
                    border = BorderStroke(AppTheme.borders.hairline, CobaltPrimary.copy(alpha = 0.25f)),
                  ) {
                    Text(
                      text =
                        "${PlateAndWarmupCalculator.formatNumber(stepItem.targetWeight)} ${unit.symbol} × ${stepItem.reps}",
                      style = NumericTabularMedium,
                      color = CobaltPrimary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
              }
              if (idx < warmupSteps.lastIndex) {
                HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
              }
            }
          }

          if (config.targetExerciseId != null && onInsertWarmups != null) {
            Spacer(modifier = Modifier.height(12.dp))
            AppPrimaryButton(
              onClick = { onInsertWarmups(config.targetExerciseId, warmupSteps) },
              modifier = Modifier.fillMaxWidth().testTag("insert_warmups_btn"),
            ) {
              Text("Insert ${warmupSteps.size} Warm-Up Sets into Exercise")
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
