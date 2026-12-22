package com.example.ui.components.anatomy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnatomyBodyPaths
import com.example.ui.components.AnatomyMuscleCatalog
import com.example.ui.components.BodyView
import com.example.ui.components.MuscleGeometry
import com.example.ui.components.MuscleRole
import com.example.ui.theme.AnatomyPalette
import com.example.ui.theme.OnAccentLight
import kotlin.math.min

private data class QuadColors(
  val bright: Color,
  val core: Color,
  val deep: Color,
  val rim: Color,
)

@Composable
internal fun BodyFigureCanvas(
  viewSide: BodyView,
  roleMap: Map<String, MuscleRole>,
  selectedRegionId: String?,
  showAutoCallouts: Boolean,
  onTapRegion: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val muscles =
    remember(viewSide) {
      if (viewSide == BodyView.FRONT) AnatomyBodyPaths.anteriorMuscles
      else AnatomyBodyPaths.posteriorMuscles
    }
  val silhouette =
    remember(viewSide) {
      if (viewSide == BodyView.FRONT) AnatomyBodyPaths.anteriorSilhouette
      else AnatomyBodyPaths.posteriorSilhouette
    }
  val landmarks =
    remember(viewSide) {
      if (viewSide == BodyView.FRONT) AnatomyBodyPaths.anteriorLandmarkLines
      else AnatomyBodyPaths.posteriorLandmarkLines
    }
  val activeIds =
    remember(roleMap) {
      roleMap.filterValues { it != MuscleRole.INACTIVE }.keys
    }

  Canvas(
    modifier =
      modifier.pointerInput(viewSide, activeIds, showAutoCallouts) {
        detectTapGestures { offset ->
          val w = size.width.toFloat()
          val h = size.height.toFloat()
          val maxFigW = if (showAutoCallouts) w * 0.54f else w
          val scale = min(maxFigW / AnatomyBodyPaths.VIEWBOX_WIDTH, h / AnatomyBodyPaths.VIEWBOX_HEIGHT)
          val offsetX = (w - AnatomyBodyPaths.VIEWBOX_WIDTH * scale) / 2f
          val offsetY = (h - AnatomyBodyPaths.VIEWBOX_HEIGHT * scale) / 2f
          val vx = (offset.x - offsetX) / scale
          val vy = (offset.y - offsetY) / scale
          val hit = AnatomyBodyPaths.hitTest(viewSide, Offset(vx, vy), activeIds)
          if (hit != null) {
            onTapRegion(hit)
          }
        }
      }
  ) {
    val w = size.width
    val h = size.height
    val maxFigW = if (showAutoCallouts) w * 0.54f else w
    val scale = min(maxFigW / AnatomyBodyPaths.VIEWBOX_WIDTH, h / AnatomyBodyPaths.VIEWBOX_HEIGHT)
    val offsetX = (w - AnatomyBodyPaths.VIEWBOX_WIDTH * scale) / 2f
    val offsetY = (h - AnatomyBodyPaths.VIEWBOX_HEIGHT * scale) / 2f

    withTransform({
      translate(offsetX, offsetY)
      scale(scale, scale, pivot = Offset.Zero)
    }) {
      // 1. Body silhouette base gradient
      drawPath(
        path = silhouette,
        brush =
          Brush.verticalGradient(
            colors = listOf(AnatomyPalette.BodyBaseTop, AnatomyPalette.BodyBaseBottom),
            startY = 0f,
            endY = AnatomyBodyPaths.VIEWBOX_HEIGHT,
          ),
      )

      // 2. Crisp anatomical body rim stroke
      drawPath(
        path = silhouette,
        color = AnatomyPalette.BodyRimStroke,
        style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      // 3. Clinical skeleton/fascia reference landmarks (clavicle, spine, costal arch, patella)
      for ((a, b) in landmarks) {
        drawLine(
          color = AnatomyPalette.LandmarkLine.copy(alpha = 0.55f),
          start = a,
          end = b,
          strokeWidth = 0.9f,
          cap = StrokeCap.Round,
        )
      }

      // 4. Inactive muscle layer
      for (geom in muscles) {
        val role = roleMap[geom.regionId] ?: MuscleRole.INACTIVE
        if (role == MuscleRole.INACTIVE && geom.regionId != selectedRegionId) {
          for (p in geom.paths) {
            drawPath(path = p, color = AnatomyPalette.InactiveMuscleFill)
            drawPath(
              path = p,
              color = AnatomyPalette.InactiveMuscleSeam,
              style = Stroke(width = 0.7f, join = StrokeJoin.Round),
            )
          }
          for ((fa, fb) in geom.fiberLines) {
            drawLine(
              color = AnatomyPalette.InactiveMuscleSeam.copy(alpha = 0.45f),
              start = fa,
              end = fb,
              strokeWidth = 0.5f,
              cap = StrokeCap.Round,
            )
          }
        }
      }

      // 5. Active Heatmap Muscles (Secondary first, Primary on top, Selected highest)
      val orderedActive =
        muscles
          .filter {
            (roleMap[it.regionId] ?: MuscleRole.INACTIVE) != MuscleRole.INACTIVE ||
              it.regionId == selectedRegionId
          }
          .sortedBy { geom ->
            when {
              geom.regionId == selectedRegionId -> 3
              roleMap[geom.regionId] == MuscleRole.PRIMARY -> 2
              else -> 1
            }
          }

      for (geom in orderedActive) {
        val role = roleMap[geom.regionId] ?: MuscleRole.INACTIVE
        val isSelected = geom.regionId == selectedRegionId
        val dimAlpha = if (selectedRegionId != null && !isSelected) 0.42f else 1f

        val (brightColor, coreColor, deepColor, rimColor) =
          when (role) {
            MuscleRole.PRIMARY ->
              QuadColors(
                AnatomyPalette.PrimaryBright,
                AnatomyPalette.PrimaryCore,
                AnatomyPalette.PrimaryDeep,
                AnatomyPalette.PrimaryRim,
              )
            MuscleRole.SECONDARY ->
              QuadColors(
                AnatomyPalette.SecondaryBright,
                AnatomyPalette.SecondaryCore,
                AnatomyPalette.SecondaryDeep,
                AnatomyPalette.SecondaryRim,
              )
            MuscleRole.INACTIVE ->
              QuadColors(
                AnatomyPalette.FocusCyan,
                AnatomyPalette.FocusCyanMid,
                AnatomyPalette.FocusCyanDeep,
                AnatomyPalette.FocusCyanRim,
              )
          }

        for (p in geom.paths) {
          drawPath(
            path = p,
            color = coreColor.copy(alpha = (if (isSelected) 0.45f else 0.22f) * dimAlpha),
            style = Stroke(width = if (isSelected) 5.5f else 3.2f, join = StrokeJoin.Round),
          )
          drawPath(
            path = p,
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    brightColor.copy(alpha = dimAlpha),
                    coreColor.copy(alpha = dimAlpha),
                    deepColor.copy(alpha = 0.92f * dimAlpha),
                  ),
                startY = (geom.anchor.y - 40f).coerceAtLeast(0f),
                endY = (geom.anchor.y + 45f).coerceAtMost(AnatomyBodyPaths.VIEWBOX_HEIGHT),
              ),
          )
          drawPath(
            path = p,
            color = if (isSelected) OnAccentLight else rimColor.copy(alpha = 0.72f * dimAlpha),
            style = Stroke(width = if (isSelected) 1.8f else 0.9f, join = StrokeJoin.Round),
          )
        }

        for ((fa, fb) in geom.fiberLines) {
          drawLine(
            color = OnAccentLight.copy(alpha = 0.22f * dimAlpha),
            start = fa,
            end = fb,
            strokeWidth = 0.65f,
            cap = StrokeCap.Round,
          )
        }
      }

      // 6. Selected Head Anchor Dot
      if (selectedRegionId != null) {
        val selectedGeom = muscles.firstOrNull { it.regionId == selectedRegionId }
        if (selectedGeom != null) {
          val anchorPt =
            if (selectedGeom.labelSideLeft) selectedGeom.anchor
            else Offset(AnatomyBodyPaths.VIEWBOX_WIDTH - selectedGeom.anchor.x, selectedGeom.anchor.y)
          drawCircle(
            color = OnAccentLight.copy(alpha = 0.35f),
            radius = 5.5f,
            center = anchorPt,
          )
          drawCircle(
            color = OnAccentLight,
            radius = 2.8f,
            center = anchorPt,
          )
        }
      }
    }

    // 7. Margin Callout Labels & Leader Lines
    if (showAutoCallouts) {
      val visibleActive =
        muscles.filter { (roleMap[it.regionId] ?: MuscleRole.INACTIVE) != MuscleRole.INACTIVE }
      drawMarginCallouts(
        muscles = visibleActive,
        roleMap = roleMap,
        selectedRegionId = selectedRegionId,
        scale = scale,
        offsetX = offsetX,
        offsetY = offsetY,
        textMeasurer = textMeasurer,
      )
    } else if (selectedRegionId != null) {
      val selectedGeom = muscles.firstOrNull { it.regionId == selectedRegionId }
      if (selectedGeom != null) {
        drawSingleFocusedCallout(
          geom = selectedGeom,
          role = roleMap[selectedGeom.regionId] ?: MuscleRole.INACTIVE,
          scale = scale,
          offsetX = offsetX,
          offsetY = offsetY,
          canvasWidth = w,
          textMeasurer = textMeasurer,
        )
      }
    }
  }
}

private fun DrawScope.drawMarginCallouts(
  muscles: List<MuscleGeometry>,
  roleMap: Map<String, MuscleRole>,
  selectedRegionId: String?,
  scale: Float,
  offsetX: Float,
  offsetY: Float,
  textMeasurer: TextMeasurer,
) {
  if (muscles.isEmpty()) return
  val leftItems = muscles.filter { it.labelSideLeft }.sortedBy { it.labelY }
  val rightItems = muscles.filter { !it.labelSideLeft }.sortedBy { it.labelY }

  val minGapPx = 22.dp.toPx()
  val labelStyle =
    TextStyle(
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = OnAccentLight,
    )

  fun layoutSide(items: List<MuscleGeometry>, isLeft: Boolean) {
    val placedYs = mutableListOf<Float>()
    for (geom in items) {
      val spec = AnatomyMuscleCatalog.spec(geom.regionId) ?: continue
      val role = roleMap[geom.regionId] ?: MuscleRole.INACTIVE
      val isSelected = geom.regionId == selectedRegionId
      val anchorViewBox =
        if (isLeft) geom.anchor else Offset(AnatomyBodyPaths.VIEWBOX_WIDTH - geom.anchor.x, geom.anchor.y)
      val anchorPx = Offset(offsetX + anchorViewBox.x * scale, offsetY + anchorViewBox.y * scale)

      var targetY = offsetY + geom.labelY * scale
      if (placedYs.isNotEmpty() && targetY < placedYs.last() + minGapPx) {
        targetY = placedYs.last() + minGapPx
      }
      targetY = targetY.coerceIn(14.dp.toPx(), size.height - 14.dp.toPx())
      placedYs.add(targetY)

      val measured = textMeasurer.measure(spec.shortTag, style = labelStyle)
      val padH = 7.dp.toPx()
      val padV = 3.dp.toPx()
      val pillW = measured.size.width + padH * 2f
      val pillH = measured.size.height + padV * 2f

      val pillX =
        if (isLeft) {
          (offsetX - 6.dp.toPx() - pillW).coerceAtLeast(2.dp.toPx())
        } else {
          (offsetX + AnatomyBodyPaths.VIEWBOX_WIDTH * scale + 6.dp.toPx())
            .coerceAtMost(size.width - pillW - 2.dp.toPx())
        }
      val pillTop = targetY - pillH / 2f

      val lineEndX = if (isLeft) pillX + pillW else pillX
      val elbowX =
        if (isLeft) min(anchorPx.x - 10.dp.toPx(), lineEndX + 10.dp.toPx())
        else maxOf(anchorPx.x + 10.dp.toPx(), lineEndX - 10.dp.toPx())

      val accent =
        when {
          isSelected -> OnAccentLight
          role == MuscleRole.PRIMARY -> AnatomyPalette.PrimaryBright
          role == MuscleRole.SECONDARY -> AnatomyPalette.SecondaryBright
          else -> AnatomyPalette.FocusCyan
        }
      val dimAlpha = if (selectedRegionId != null && !isSelected) 0.45f else 1f

      val leader =
        Path().apply {
          moveTo(anchorPx.x, anchorPx.y)
          lineTo(elbowX, targetY)
          lineTo(lineEndX, targetY)
        }
      drawPath(
        path = leader,
        color = accent.copy(alpha = 0.85f * dimAlpha),
        style = Stroke(width = if (isSelected) 1.6.dp.toPx() else 1.dp.toPx(), cap = StrokeCap.Round),
      )
      drawCircle(color = accent.copy(alpha = dimAlpha), radius = 3.dp.toPx(), center = anchorPx)

      drawRoundRect(
        color =
          if (isSelected) accent.copy(alpha = 0.22f)
          else AnatomyPalette.CardSurface.copy(alpha = 0.94f * dimAlpha),
        topLeft = Offset(pillX, pillTop),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
      )
      drawRoundRect(
        color = accent.copy(alpha = (if (isSelected) 0.95f else 0.55f) * dimAlpha),
        topLeft = Offset(pillX, pillTop),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
        style = Stroke(width = if (isSelected) 1.3.dp.toPx() else 0.8.dp.toPx()),
      )
      drawText(
        textLayoutResult = measured,
        color = OnAccentLight.copy(alpha = dimAlpha),
        topLeft = Offset(pillX + padH, pillTop + padV),
      )
    }
  }

  layoutSide(leftItems, isLeft = true)
  layoutSide(rightItems, isLeft = false)
}

private fun DrawScope.drawSingleFocusedCallout(
  geom: MuscleGeometry,
  role: MuscleRole,
  scale: Float,
  offsetX: Float,
  offsetY: Float,
  canvasWidth: Float,
  textMeasurer: TextMeasurer,
) {
  val spec = AnatomyMuscleCatalog.spec(geom.regionId) ?: return
  val isLeft = geom.labelSideLeft
  val anchorViewBox =
    if (isLeft) geom.anchor else Offset(AnatomyBodyPaths.VIEWBOX_WIDTH - geom.anchor.x, geom.anchor.y)
  val anchorPx = Offset(offsetX + anchorViewBox.x * scale, offsetY + anchorViewBox.y * scale)
  val labelStyle = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OnAccentLight)
  val measured = textMeasurer.measure(spec.shortTag, style = labelStyle)
  val padH = 7.dp.toPx()
  val padV = 3.dp.toPx()
  val pillW = measured.size.width + padH * 2f
  val pillH = measured.size.height + padV * 2f

  val targetY = (anchorPx.y - 18.dp.toPx()).coerceIn(6.dp.toPx(), size.height - pillH - 6.dp.toPx())
  val pillX =
    if (anchorPx.x > canvasWidth * 0.5f) {
      (anchorPx.x - pillW - 10.dp.toPx()).coerceAtLeast(2.dp.toPx())
    } else {
      (anchorPx.x + 10.dp.toPx()).coerceAtMost(canvasWidth - pillW - 2.dp.toPx())
    }

  val accent =
    when (role) {
      MuscleRole.PRIMARY -> AnatomyPalette.PrimaryBright
      MuscleRole.SECONDARY -> AnatomyPalette.SecondaryBright
      MuscleRole.INACTIVE -> AnatomyPalette.FocusCyan
    }

  val lineEndX = if (pillX + pillW / 2f < anchorPx.x) pillX + pillW else pillX
  drawLine(
    color = OnAccentLight.copy(alpha = 0.9f),
    start = anchorPx,
    end = Offset(lineEndX, targetY + pillH / 2f),
    strokeWidth = 1.4.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawRoundRect(
    color = AnatomyPalette.StageTop.copy(alpha = 0.94f),
    topLeft = Offset(pillX, targetY),
    size = Size(pillW, pillH),
    cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
  )
  drawRoundRect(
    color = accent,
    topLeft = Offset(pillX, targetY),
    size = Size(pillW, pillH),
    cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
    style = Stroke(width = 1.2.dp.toPx()),
  )
  drawText(
    textLayoutResult = measured,
    topLeft = Offset(pillX + padH, targetY + padV),
  )
}
