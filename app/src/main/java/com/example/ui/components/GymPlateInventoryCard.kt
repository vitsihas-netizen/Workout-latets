package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.WeightUnit
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.DarkInkContrast
import com.example.ui.theme.NumericTabularMedium
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine
import com.example.ui.theme.TableHeaderSurface

@Composable
fun GymPlateInventoryCard(
  inventory: Map<Double, Int>,
  unit: WeightUnit,
  onSetPlatePairCount: (Double, Int, WeightUnit) -> Unit,
  onResetInventory: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  BentoCard(modifier = modifier.testTag("gym_plate_inventory_card")) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Gym Plate Inventory (Pairs)",
          style = MaterialTheme.typography.titleMedium,
          color = SlatePrimaryText,
        )
        Text(
          text = "Adjust pairs so the Olympic solver matches your gym",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
        )
      }
      AppTextButton(
        onClick = onResetInventory,
        modifier = Modifier.testTag("reset_plate_inventory_btn"),
      ) {
        Text("Reset", color = CobaltPrimary)
      }
    }
    Spacer(modifier = Modifier.height(10.dp))

    BorderedTableBox(cornerRadius = AppDesignTokens.SubCardCornerRadius, borderWidth = 1.dp) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(TableHeaderSurface)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("PLATE", style = MaterialTheme.typography.labelSmall, color = SlatePrimaryText)
        Text("AVAILABLE PAIRS", style = MaterialTheme.typography.labelSmall, color = SlatePrimaryText)
      }
      HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)

      val sortedEntries = inventory.entries.sortedByDescending { it.key }
      sortedEntries.forEachIndexed { idx, (plateW, count) ->
        val plateKey = PlateAndWarmupCalculator.formatNumber(plateW).replace(".", "_")
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 12.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              modifier = Modifier.size(14.dp),
              shape = CircleShape,
              color = plateColorFor(plateW, unit),
              border = BorderStroke(1.dp, DarkInkContrast.copy(alpha = 0.35f)),
            ) {}
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${PlateAndWarmupCalculator.formatNumber(plateW)} ${unit.symbol}",
              style = NumericTabularMedium,
              color = SlatePrimaryText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { onSetPlatePairCount(plateW, (count - 1).coerceAtLeast(0), unit) },
              enabled = count > 0,
              modifier = Modifier.size(48.dp).testTag("plate_inv_minus_$plateKey"),
            ) {
              Icon(Icons.Default.Remove, contentDescription = "Fewer pairs")
            }
            Text(
              text = "$count pairs",
              style = NumericTabularMedium,
              color = CobaltPrimary,
              textAlign = TextAlign.Center,
              maxLines = 1,
              modifier = Modifier.defaultMinSize(minWidth = 64.dp),
            )
            IconButton(
              onClick = { onSetPlatePairCount(plateW, (count + 1).coerceAtMost(12), unit) },
              enabled = count < 12,
              modifier = Modifier.size(48.dp).testTag("plate_inv_plus_$plateKey"),
            ) {
              Icon(Icons.Default.Add, contentDescription = "More pairs")
            }
          }
        }
        if (idx < sortedEntries.lastIndex) {
          HorizontalDivider(thickness = 0.75.dp, color = TableGridLine)
        }
      }
    }
  }
}
