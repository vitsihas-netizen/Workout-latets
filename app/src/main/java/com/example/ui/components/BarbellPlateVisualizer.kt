package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.PlateCount
import com.example.domain.model.WeightUnit
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.BarbellChrome
import com.example.ui.theme.BarbellSleeveShadow
import com.example.ui.theme.DarkInkContrast
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianButtonDark
import com.example.ui.theme.ObsidianHeroBottom
import com.example.ui.theme.ObsidianHeroTop
import com.example.ui.theme.ObsidianMutedText
import com.example.ui.theme.ObsidianStrongBorder
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PlateBlack2_5
import com.example.ui.theme.PlateBlue20
import com.example.ui.theme.PlateGreen10
import com.example.ui.theme.PlateRed25
import com.example.ui.theme.PlateSilver1_25
import com.example.ui.theme.PlateWhite5
import com.example.ui.theme.PlateYellow15

/**
 * Full-width IWF/IPF Olympic competition barbell & bumper/change plate sleeve visualizer.
 * Uses true device-independent pixel geometry (`dp.toPx()`), uniform 450mm bumper diameters,
 * stamped plate markings, bronze bushing sleeve stop, and competition jaw collar clamp.
 */
@Composable
fun BarbellPlateVisualizer(
  perSidePlates: List<PlateCount>,
  unit: WeightUnit,
  modifier: Modifier = Modifier,
  collarsLocked: Boolean = false,
) {
  val textMeasurer = rememberTextMeasurer()
  val labelStyle =
    MaterialTheme.typography.labelSmall.copy(
      fontSize = 10.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 0.sp,
    )
  val microLabelStyle =
    MaterialTheme.typography.labelSmall.copy(
      fontSize = 8.5.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.sp,
    )

  val totalPlateCount = perSidePlates.sumOf { it.count }
  val accessibilityDesc =
    if (perSidePlates.isEmpty()) {
      if (collarsLocked) "Empty Olympic barbell with competition collars locked"
      else "Empty Olympic barbell with no plates loaded"
    } else {
      val listDesc =
        perSidePlates.joinToString(", ") {
          "${it.count} times ${PlateAndWarmupCalculator.formatNumber(it.weight)} ${unit.symbol}"
        }
      "Olympic sleeve loaded per side: $listDesc" +
        if (collarsLocked) " plus competition collar" else ""
    }

  val specText =
    if (unit == WeightUnit.KG) "IWF OLYMPIC • 50MM SLEEVE • 450MM BUMPER"
    else "IPF / OLYMPIC • 2\" SLEEVE • 17.7\" BUMPER"
  val specMeasured =
    remember(specText, textMeasurer) {
      textMeasurer.measure(
        text = specText,
        style =
          TextStyle(
            color = ObsidianMutedText,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
          ),
      )
    }
  val footerText =
    when {
      totalPlateCount == 0 -> "Empty bar — adjust target weight or quick load below"
      collarsLocked -> "$totalPlateCount plates + collar per side"
      else -> "$totalPlateCount plates per side"
    }
  val footerMeasured =
    remember(footerText, textMeasurer) {
      textMeasurer.measure(
        text = footerText,
        style =
          TextStyle(
            color = ObsidianMutedText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
          ),
      )
    }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .height(204.dp)
        .testTag("barbell_plate_visualizer")
        .semantics { contentDescription = accessibilityDesc },
    shape = RoundedCornerShape(16.dp),
    color = ObsidianHeroTop,
    border = BorderStroke(1.dp, ObsidianBorder),
  ) {
    Box(
      modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cy = h * 0.50f

        // Subtle studio grid lines & stage glow
        drawRect(
          brush =
            Brush.verticalGradient(
              colors = listOf(ObsidianHeroTop, ObsidianHeroBottom),
            ),
          topLeft = Offset.Zero,
          size = size,
        )
        val gridStep = 28.dp.toPx()
        var gx = gridStep
        while (gx < w) {
          drawLine(
            color = ObsidianBorder.copy(alpha = 0.25f),
            start = Offset(gx, 0f),
            end = Offset(gx, h),
            strokeWidth = 0.75.dp.toPx(),
          )
          gx += gridStep
        }

        // Top-left Olympic spec badge text painted directly on stage
        drawText(
          textLayoutResult = specMeasured,
          topLeft = Offset(8.dp.toPx(), 4.dp.toPx()),
        )

        // Bar layout geometry in dp -> px
        val shaftDiameter = 11.dp.toPx() // 28mm Olympic shaft proportion
        val sleeveDiameter = 19.dp.toPx() // 50mm Olympic sleeve proportion
        val shaftEnd = (w * 0.16f).coerceAtLeast(34.dp.toPx())
        val bushingW = 6.dp.toPx()
        val flangeW = 10.dp.toPx()
        val flangeH = 38.dp.toPx()
        val sleeveStart = shaftEnd + bushingW + flangeW
        val sleeveEnd = w - 8.dp.toPx()
        val sleeveLength = (sleeveEnd - sleeveStart).coerceAtLeast(80.dp.toPx())

        // 1. Knurled 28mm Olympic Shaft (left)
        drawRect(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  BarbellSleeveShadow,
                  BarbellChrome,
                  OnAccentLight.copy(alpha = 0.9f),
                  BarbellSleeveShadow,
                ),
              startY = cy - shaftDiameter / 2f,
              endY = cy + shaftDiameter / 2f,
            ),
          topLeft = Offset(0f, cy - shaftDiameter / 2f),
          size = Size(shaftEnd, shaftDiameter),
        )
        // Precision knurl crosshatch lines
        val knurlStep = 3.5.dp.toPx()
        var kx = 4.dp.toPx()
        while (kx < shaftEnd - 6.dp.toPx()) {
          drawLine(
            color = DarkInkContrast.copy(alpha = 0.35f),
            start = Offset(kx, cy - shaftDiameter * 0.42f),
            end = Offset(kx + 1.5.dp.toPx(), cy + shaftDiameter * 0.42f),
            strokeWidth = 0.8.dp.toPx(),
          )
          kx += knurlStep
        }

        // 2. Bronze/Copper Needle-Bearing Bushing
        drawRect(
          brush =
            Brush.verticalGradient(
              colors = listOf(AmberDeepText, AmberBright, AmberDeepText),
              startY = cy - sleeveDiameter * 0.42f,
              endY = cy + sleeveDiameter * 0.42f,
            ),
          topLeft = Offset(shaftEnd, cy - sleeveDiameter * 0.42f),
          size = Size(bushingW, sleeveDiameter * 0.84f),
        )

        // 3. Machined Flange Collar Stop
        drawRoundRect(
          brush =
            Brush.verticalGradient(
              colors = listOf(ObsidianStrongBorder, BarbellChrome, ObsidianStrongBorder),
              startY = cy - flangeH / 2f,
              endY = cy + flangeH / 2f,
            ),
          topLeft = Offset(shaftEnd + bushingW, cy - flangeH / 2f),
          size = Size(flangeW, flangeH),
          cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
        )

        // 4. Brushed Chrome 50mm Olympic Loading Sleeve
        drawRoundRect(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  BarbellSleeveShadow,
                  BarbellChrome,
                  OnAccentLight.copy(alpha = 0.85f),
                  BarbellSleeveShadow,
                ),
              startY = cy - sleeveDiameter / 2f,
              endY = cy + sleeveDiameter / 2f,
            ),
          topLeft = Offset(sleeveStart, cy - sleeveDiameter / 2f),
          size = Size(sleeveLength, sleeveDiameter),
          cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        // Subtle machined sleeve ribs
        val ribStep = 6.dp.toPx()
        var rx = sleeveStart + 8.dp.toPx()
        while (rx < sleeveEnd - 6.dp.toPx()) {
          drawLine(
            color = DarkInkContrast.copy(alpha = 0.14f),
            start = Offset(rx, cy - sleeveDiameter / 2f),
            end = Offset(rx, cy + sleeveDiameter / 2f),
            strokeWidth = 0.7.dp.toPx(),
          )
          rx += ribStep
        }

        // 5. Compute plate stack + auto-fit compression if heavy load exceeds sleeve width
        val maxPlateHeight = (h - 32.dp.toPx()).coerceAtLeast(110.dp.toPx())
        val baseGap = 2.5.dp.toPx()
        val collarClampW = if (collarsLocked) 14.dp.toPx() else 0f
        val endMargin = 10.dp.toPx() + collarClampW
        val usableSleeve = (sleeveLength - endMargin - 6.dp.toPx()).coerceAtLeast(40.dp.toPx())

        val rawStackWidth =
          perSidePlates.sumOf { entry ->
            val wDp = plateWidthDp(entry.weight, unit)
            (wDp.dp.toPx() + baseGap) * entry.count.toDouble()
          }.toFloat()
        val scaleFactor =
          if (rawStackWidth > usableSleeve && rawStackWidth > 0f) {
            (usableSleeve / rawStackWidth).coerceIn(0.45f, 1f)
          } else {
            1f
          }

        var cursorX = sleeveStart + 4.dp.toPx()
        val cornerR = CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx())

        for (entry in perSidePlates) {
          val plateColor = plateColorFor(entry.weight, unit)
          val plateHeight = plateHeightRatio(entry.weight, unit) * maxPlateHeight
          val plateWidth = (plateWidthDp(entry.weight, unit).dp.toPx() * scaleFactor).coerceAtLeast(7.dp.toPx())
          val plateLabel = PlateAndWarmupCalculator.formatNumber(entry.weight)
          val isDarkPlate = plateColor == PlateBlack2_5 || plateColor == PlateBlue20 || plateColor == PlateRed25 || plateColor == PlateGreen10
          val inkOnPlate = if (isDarkPlate) OnAccentLight else DarkInkContrast

          repeat(entry.count) {
            if (cursorX + plateWidth <= sleeveEnd - collarClampW - 2.dp.toPx()) {
              val topY = cy - plateHeight / 2f

              // Main Olympic bumper body
              drawRoundRect(
                color = plateColor,
                topLeft = Offset(cursorX, topY),
                size = Size(plateWidth, plateHeight),
                cornerRadius = cornerR,
              )

              // Left metallic chamfer highlight + right shadow edge
              val highlightW = (plateWidth * 0.20f).coerceIn(2.dp.toPx(), 5.dp.toPx())
              drawRoundRect(
                color = OnAccentLight.copy(alpha = 0.25f),
                topLeft = Offset(cursorX + 1.5.dp.toPx(), topY + 3.dp.toPx()),
                size = Size(highlightW, plateHeight - 6.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
              )

              // Competition center steel hub band for 450mm bumper plates (>= 10 kg / >= 25 lb)
              val isBumper =
                if (unit == WeightUnit.KG) entry.weight >= 10.0 else entry.weight >= 25.0
              if (isBumper) {
                val hubH = 26.dp.toPx()
                drawRect(
                  color = DarkInkContrast.copy(alpha = 0.30f),
                  topLeft = Offset(cursorX, cy - hubH / 2f),
                  size = Size(plateWidth, hubH),
                )
              }

              // Crisp outer rim stroke
              drawRoundRect(
                color = DarkInkContrast.copy(alpha = 0.45f),
                topLeft = Offset(cursorX, topY),
                size = Size(plateWidth, plateHeight),
                cornerRadius = cornerR,
                style = Stroke(width = 1.25.dp.toPx()),
              )

              // Stamped plate weight number (when plate is wide enough)
              if (plateWidth >= 14.dp.toPx()) {
                val chosenStyle = if (plateWidth >= 18.dp.toPx() && plateLabel.length <= 2) labelStyle else microLabelStyle
                val measured = textMeasurer.measure(plateLabel, style = chosenStyle.copy(color = inkOnPlate))
                if (measured.size.width <= plateWidth - 2.dp.toPx()) {
                  val textX = cursorX + (plateWidth - measured.size.width) / 2f
                  val textY = topY + (plateHeight * 0.16f) - measured.size.height / 2f
                  drawText(measured, topLeft = Offset(textX, textY))
                }
              }

              cursorX += plateWidth + (baseGap * scaleFactor)
            }
          }
        }

        // 6. Optional Competition Jaw Collar locked snugly against outer plate
        if (collarsLocked) {
          val collarX = (cursorX + 1.dp.toPx()).coerceAtMost(sleeveEnd - 15.dp.toPx())
          val collarH = 34.dp.toPx()
          val collarW = 13.dp.toPx()
          drawRoundRect(
            color = ObsidianButtonDark,
            topLeft = Offset(collarX, cy - collarH / 2f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
          )
          drawRoundRect(
            color = AmberBright,
            topLeft = Offset(collarX + 2.dp.toPx(), cy - collarH / 2f - 4.dp.toPx()),
            size = Size(collarW - 4.dp.toPx(), 6.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
          )
          drawRoundRect(
            color = OnAccentLight.copy(alpha = 0.35f),
            topLeft = Offset(collarX, cy - collarH / 2f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
          )
        }

        // 7. Bottom sleeve summary hint
        drawText(
          textLayoutResult = footerMeasured,
          topLeft = Offset(8.dp.toPx(), h - footerMeasured.size.height - 2.dp.toPx()),
        )
      }
    }
  }
}

fun plateColorFor(weight: Double, unit: WeightUnit): Color {
  return if (unit == WeightUnit.KG) {
    when {
      weight >= 25.0 -> PlateRed25
      weight >= 20.0 -> PlateBlue20
      weight >= 15.0 -> PlateYellow15
      weight >= 10.0 -> PlateGreen10
      weight >= 5.0 -> PlateWhite5
      weight >= 2.5 -> PlateBlack2_5
      else -> PlateSilver1_25
    }
  } else {
    when {
      weight >= 45.0 -> PlateBlue20
      weight >= 35.0 -> PlateYellow15
      weight >= 25.0 -> PlateGreen10
      weight >= 10.0 -> PlateWhite5
      weight >= 5.0 -> PlateBlack2_5
      else -> PlateSilver1_25
    }
  }
}

/**
 * True IWF/IPF Olympic bumper proportions:
 * Full 450mm competition diameter across 25/20/15/10 kg (and 45/35/25 lb) bumper plates,
 * with distinct smaller diameter steps for 5 / 2.5 / 1.25 kg fractional change plates.
 */
private fun plateHeightRatio(weight: Double, unit: WeightUnit): Float {
  return if (unit == WeightUnit.KG) {
    when {
      weight >= 10.0 -> 1.0f // Uniform 450mm IWF Olympic bumper diameter
      weight >= 5.0 -> 0.60f // 228mm change plate
      weight >= 2.5 -> 0.48f // 190mm change plate
      else -> 0.38f // 160mm fractional change plate
    }
  } else {
    when {
      weight >= 25.0 -> 1.0f // Uniform 17.7" Olympic bumper diameter
      weight >= 10.0 -> 0.62f
      weight >= 5.0 -> 0.48f
      else -> 0.38f
    }
  }
}

/**
 * Physical thickness of each plate rendered in device-independent dp, giving crisp,
 * proportional, wide Olympic plate slabs on all screen densities.
 */
private fun plateWidthDp(weight: Double, unit: WeightUnit): Float {
  return if (unit == WeightUnit.KG) {
    when {
      weight >= 25.0 -> 26f
      weight >= 20.0 -> 23f
      weight >= 15.0 -> 20f
      weight >= 10.0 -> 17f
      weight >= 5.0 -> 13f
      else -> 10f
    }
  } else {
    when {
      weight >= 45.0 -> 25f
      weight >= 35.0 -> 22f
      weight >= 25.0 -> 18f
      weight >= 10.0 -> 13f
      else -> 10f
    }
  }
}
