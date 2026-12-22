package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.MuscleGroup
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.theme.accentPalette

/**
 * Custom vector-drawn anatomical glyph badge for each of the 6 muscle groups,
 * replacing generic repeated dumbbell icons with instant visual recognition.
 */
@Composable
fun MuscleGroupGlyph(
  muscleGroup: MuscleGroup,
  modifier: Modifier = Modifier,
  boxSize: Dp = 46.dp,
) {
  val palette = muscleGroup.accentPalette()
  val mutedSilhouette = palette.primary.copy(alpha = 0.22f)
  val highlight = palette.primary

  Box(
    modifier =
      modifier
        .size(boxSize)
        .clip(AppDesignTokens.SubCardShape)
        .background(palette.container)
        .border(1.dp, palette.primary.copy(alpha = 0.35f), AppDesignTokens.SubCardShape),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(boxSize * 0.68f)) {
      val w = size.width
      val h = size.height
      val cx = w / 2f

      when (muscleGroup) {
        MuscleGroup.SHOULDERS -> {
          // Tapered upper torso + highlighted deltoid caps
          val torso =
            Path().apply {
              moveTo(cx - w * 0.28f, h * 0.30f)
              lineTo(cx + w * 0.28f, h * 0.30f)
              lineTo(cx + w * 0.20f, h * 0.86f)
              lineTo(cx - w * 0.20f, h * 0.86f)
              close()
            }
          drawPath(torso, color = mutedSilhouette)
          drawCircle(color = mutedSilhouette, radius = w * 0.13f, center = Offset(cx, h * 0.15f))
          // Left & right sculpted deltoid caps
          val leftDelt =
            Path().apply {
              moveTo(cx - w * 0.22f, h * 0.24f)
              cubicTo(w * 0.05f, h * 0.25f, w * 0.02f, h * 0.45f, w * 0.14f, h * 0.56f)
              cubicTo(w * 0.24f, h * 0.50f, w * 0.28f, h * 0.36f, cx - w * 0.22f, h * 0.24f)
              close()
            }
          val rightDelt =
            Path().apply {
              moveTo(cx + w * 0.22f, h * 0.24f)
              cubicTo(w * 0.95f, h * 0.25f, w * 0.98f, h * 0.45f, w * 0.86f, h * 0.56f)
              cubicTo(w * 0.76f, h * 0.50f, w * 0.72f, h * 0.36f, cx + w * 0.22f, h * 0.24f)
              close()
            }
          drawPath(leftDelt, color = highlight)
          drawPath(rightDelt, color = highlight)
        }

        MuscleGroup.ARMS -> {
          // Flexed upper arm + peak bicep + forearm
          val forearm =
            Path().apply {
              moveTo(w * 0.62f, h * 0.68f)
              lineTo(w * 0.74f, h * 0.24f)
              lineTo(w * 0.88f, h * 0.28f)
              lineTo(w * 0.78f, h * 0.78f)
              close()
            }
          drawPath(forearm, color = mutedSilhouette)
          val bicepPeak =
            Path().apply {
              moveTo(w * 0.12f, h * 0.56f)
              cubicTo(w * 0.14f, h * 0.26f, w * 0.46f, h * 0.24f, w * 0.58f, h * 0.46f)
              lineTo(w * 0.66f, h * 0.74f)
              cubicTo(w * 0.42f, h * 0.82f, w * 0.14f, h * 0.76f, w * 0.12f, h * 0.56f)
              close()
            }
          drawPath(bicepPeak, color = highlight)
          drawCircle(color = highlight, radius = w * 0.11f, center = Offset(w * 0.78f, h * 0.20f))
        }

        MuscleGroup.BACK -> {
          // V-taper posterior torso with diamond traps + flared lats
          val spine =
            Path().apply {
              moveTo(cx, h * 0.16f)
              lineTo(cx, h * 0.88f)
            }
          val leftLat =
            Path().apply {
              moveTo(cx - w * 0.04f, h * 0.28f)
              cubicTo(w * 0.06f, h * 0.30f, w * 0.08f, h * 0.54f, cx - w * 0.18f, h * 0.80f)
              lineTo(cx - w * 0.04f, h * 0.80f)
              close()
            }
          val rightLat =
            Path().apply {
              moveTo(cx + w * 0.04f, h * 0.28f)
              cubicTo(w * 0.94f, h * 0.30f, w * 0.92f, h * 0.54f, cx + w * 0.18f, h * 0.80f)
              lineTo(cx + w * 0.04f, h * 0.80f)
              close()
            }
          val traps =
            Path().apply {
              moveTo(cx, h * 0.12f)
              lineTo(cx + w * 0.28f, h * 0.26f)
              lineTo(cx, h * 0.42f)
              lineTo(cx - w * 0.28f, h * 0.26f)
              close()
            }
          drawPath(leftLat, color = highlight)
          drawPath(rightLat, color = highlight)
          drawPath(traps, color = mutedSilhouette)
          drawPath(spine, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 2.5f))
        }

        MuscleGroup.CHEST -> {
          // Sculpted bilateral pectoralis plates
          val torsoBase =
            Path().apply {
              moveTo(w * 0.14f, h * 0.22f)
              lineTo(w * 0.86f, h * 0.22f)
              lineTo(w * 0.74f, h * 0.88f)
              lineTo(w * 0.26f, h * 0.88f)
              close()
            }
          drawPath(torsoBase, color = mutedSilhouette)
          val leftPec =
            Path().apply {
              moveTo(w * 0.14f, h * 0.26f)
              lineTo(cx - w * 0.03f, h * 0.26f)
              lineTo(cx - w * 0.03f, h * 0.56f)
              cubicTo(w * 0.24f, h * 0.60f, w * 0.12f, h * 0.46f, w * 0.14f, h * 0.26f)
              close()
            }
          val rightPec =
            Path().apply {
              moveTo(w * 0.86f, h * 0.26f)
              lineTo(cx + w * 0.03f, h * 0.26f)
              lineTo(cx + w * 0.03f, h * 0.56f)
              cubicTo(w * 0.76f, h * 0.60f, w * 0.88f, h * 0.46f, w * 0.86f, h * 0.26f)
              close()
            }
          drawPath(leftPec, color = highlight)
          drawPath(rightPec, color = highlight)
        }

        MuscleGroup.ABS -> {
          // Tapered core with crisp 6-pack rectus abdominis blocks
          val waist =
            Path().apply {
              moveTo(w * 0.16f, h * 0.14f)
              lineTo(w * 0.84f, h * 0.14f)
              lineTo(w * 0.74f, h * 0.88f)
              lineTo(w * 0.26f, h * 0.88f)
              close()
            }
          drawPath(waist, color = mutedSilhouette)
          for (row in 0..2) {
            val top = h * (0.20f + row * 0.22f)
            drawRoundRect(
              color = highlight,
              topLeft = Offset(cx - w * 0.21f, top),
              size = Size(w * 0.18f, h * 0.17f),
              cornerRadius = CornerRadius(5f, 5f),
            )
            drawRoundRect(
              color = highlight,
              topLeft = Offset(cx + w * 0.03f, top),
              size = Size(w * 0.18f, h * 0.17f),
              cornerRadius = CornerRadius(5f, 5f),
            )
          }
        }

        MuscleGroup.LEGS -> {
          // Sculpted athletic quadriceps & calves
          val leftLeg =
            Path().apply {
              moveTo(w * 0.18f, h * 0.12f)
              lineTo(w * 0.44f, h * 0.14f)
              cubicTo(w * 0.46f, h * 0.42f, w * 0.42f, h * 0.62f, w * 0.38f, h * 0.88f)
              lineTo(w * 0.22f, h * 0.88f)
              cubicTo(w * 0.14f, h * 0.56f, w * 0.12f, h * 0.34f, w * 0.18f, h * 0.12f)
              close()
            }
          val rightLeg =
            Path().apply {
              moveTo(w * 0.82f, h * 0.12f)
              lineTo(w * 0.56f, h * 0.14f)
              cubicTo(w * 0.54f, h * 0.42f, w * 0.58f, h * 0.62f, w * 0.62f, h * 0.88f)
              lineTo(w * 0.78f, h * 0.88f)
              cubicTo(w * 0.86f, h * 0.56f, w * 0.88f, h * 0.34f, w * 0.82f, h * 0.12f)
              close()
            }
          drawPath(leftLeg, color = highlight)
          drawPath(rightLeg, color = highlight)
          // Subtle quad sweep highlight line
          drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(w * 0.28f, h * 0.22f),
            end = Offset(w * 0.32f, h * 0.50f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(w * 0.72f, h * 0.22f),
            end = Offset(w * 0.68f, h * 0.50f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round,
          )
        }
      }
    }
  }
}

/**
 * Progress bar with visual MEV (start growing) and MAV-max (optimal ceiling) tick markers,
 * so volume zones are intuitive at a single glance.
 */
@Composable
fun VolumeLandmarkBar(
  effectiveSets: Double,
  mevSets: Int,
  mavMaxSets: Int,
  mrvSets: Int,
  activeColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxWidth().height(12.dp)) {
    val w = size.width
    val h = size.height
    val barHeight = 7.dp.toPx()
    val topY = (h - barHeight) / 2f
    val corner = CornerRadius(barHeight / 2f, barHeight / 2f)

    // Track + crisp outline
    drawRoundRect(
      color = SoftMistSurface,
      topLeft = Offset(0f, topY),
      size = Size(w, barHeight),
      cornerRadius = corner,
    )
    drawRoundRect(
      color = HairlineOutline,
      topLeft = Offset(0f, topY),
      size = Size(w, barHeight),
      cornerRadius = corner,
      style = Stroke(width = 0.75.dp.toPx()),
    )

    // Active fill
    val fillFraction = (effectiveSets / mrvSets.toDouble()).toFloat().coerceIn(0f, 1f)
    val fillWidth = if (fillFraction > 0f) (w * fillFraction).coerceAtLeast(barHeight) else 0f
    if (fillFraction > 0f) {
      drawRoundRect(
        color = activeColor,
        topLeft = Offset(0f, topY),
        size = Size(fillWidth, barHeight),
        cornerRadius = corner,
      )
    }

    // High-contrast MEV & MAV-max tick notches (dark slate on light track, white on filled track)
    val mevX = (mevSets.toFloat() / mrvSets.toFloat()).coerceIn(0.05f, 0.95f) * w
    val mavX = (mavMaxSets.toFloat() / mrvSets.toFloat()).coerceIn(0.05f, 0.95f) * w
    val mevColor = if (fillWidth >= mevX) Color.White else SlateSecondaryText.copy(alpha = 0.75f)
    val mavColor = if (fillWidth >= mavX) Color.White else SlateSecondaryText.copy(alpha = 0.75f)
    drawLine(
      color = mevColor,
      start = Offset(mevX, 0f),
      end = Offset(mevX, h),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawLine(
      color = mavColor,
      start = Offset(mavX, 0f),
      end = Offset(mavX, h),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}
