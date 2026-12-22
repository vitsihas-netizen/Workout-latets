package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.anatomy.BodyFigureCanvas
import com.example.ui.theme.AnatomyPalette
import com.example.ui.theme.OnAccentLight

@Composable
fun AnatomyDiagramCanvas(
  primaryMuscles: List<String>,
  secondaryMuscles: List<String>,
  modifier: Modifier = Modifier,
  selectedRegionId: String? = null,
  onSelectRegion: ((String?) -> Unit)? = null,
) {
  var internalSelectedId by remember(primaryMuscles, secondaryMuscles) {
    mutableStateOf<String?>(null)
  }
  val activeSelectedId = if (onSelectRegion != null) selectedRegionId else internalSelectedId
  val setSelectedId: (String?) -> Unit = { id ->
    if (onSelectRegion != null) onSelectRegion(id) else internalSelectedId = id
  }

  var activeView by remember { mutableStateOf(BodyView.BOTH) }
  val roleMap =
    remember(primaryMuscles, secondaryMuscles) {
      AnatomyMuscleCatalog.resolveRoleMap(primaryMuscles, secondaryMuscles)
    }

  LaunchedEffect(activeSelectedId) {
    if (activeSelectedId != null && activeView != BodyView.BOTH) {
      val onFront = AnatomyBodyPaths.anteriorMuscles.any { it.regionId == activeSelectedId }
      val onBack = AnatomyBodyPaths.posteriorMuscles.any { it.regionId == activeSelectedId }
      if (activeView == BodyView.FRONT && !onFront && onBack) {
        activeView = BodyView.BACK
      } else if (activeView == BodyView.BACK && !onBack && onFront) {
        activeView = BodyView.FRONT
      }
    }
  }

  val shape = AppDesignTokens.HeroShape
  Surface(
    modifier = modifier.fillMaxWidth().testTag("anatomy_heatmap_card"),
    shape = shape,
    color = AnatomyPalette.StageTop,
    border = BorderStroke(1.dp, AnatomyPalette.StageBorder),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(listOf(AnatomyPalette.StageTop, AnatomyPalette.StageBottom))
          )
          .padding(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = "MUSCLE HEATMAP",
            style =
              MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = AnatomyPalette.FocusCyan,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Tap muscle to locate",
            style = MaterialTheme.typography.bodySmall,
            color = AnatomyPalette.MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        AppSegmentedToggle(
          options =
            BodyView.entries.map {
              SegmentedOption(
                value = it,
                label = it.label,
                testTag = "anatomy_view_${it.name.lowercase()}",
              )
            },
          selected = activeView,
          onSelect = { activeView = it },
          containerColor = AnatomyPalette.ToggleContainer,
          borderColor = AnatomyPalette.StageBorder,
          selectedContainerColor = AnatomyPalette.ToggleSelected,
          selectedContentColor = OnAccentLight,
          unselectedContentColor = AnatomyPalette.MutedText,
          textStyle = MaterialTheme.typography.labelSmall,
          segmentHorizontalPadding = 8.dp,
          modifier = Modifier.testTag("anatomy_view_toggle"),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      when (activeView) {
        BodyView.BOTH -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              BodyFigureCanvas(
                viewSide = BodyView.FRONT,
                roleMap = roleMap,
                selectedRegionId = activeSelectedId,
                showAutoCallouts = false,
                onTapRegion = { tapped ->
                  setSelectedId(if (tapped == activeSelectedId) null else tapped)
                },
                modifier = Modifier.fillMaxWidth().aspectRatio(200f / 420f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              ViewCaptionPill("ANTERIOR • FRONT")
            }
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              BodyFigureCanvas(
                viewSide = BodyView.BACK,
                roleMap = roleMap,
                selectedRegionId = activeSelectedId,
                showAutoCallouts = false,
                onTapRegion = { tapped ->
                  setSelectedId(if (tapped == activeSelectedId) null else tapped)
                },
                modifier = Modifier.fillMaxWidth().aspectRatio(200f / 420f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              ViewCaptionPill("POSTERIOR • BACK")
            }
          }
        }

        BodyView.FRONT,
        BodyView.BACK -> {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            BodyFigureCanvas(
              viewSide = activeView,
              roleMap = roleMap,
              selectedRegionId = activeSelectedId,
              showAutoCallouts = true,
              onTapRegion = { tapped ->
                setSelectedId(if (tapped == activeSelectedId) null else tapped)
              },
              modifier = Modifier.fillMaxWidth().height(360.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            ViewCaptionPill(
              if (activeView == BodyView.FRONT) "ANTERIOR • FRONT (LABELED)"
              else "POSTERIOR • BACK (LABELED)"
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HeatmapLegendDot(color = AnatomyPalette.PrimaryCore, label = "Primary Target")
        Spacer(modifier = Modifier.width(18.dp))
        HeatmapLegendDot(color = AnatomyPalette.SecondaryCore, label = "Secondary Synergist")
      }

      val selectedSpec = activeSelectedId?.let { AnatomyMuscleCatalog.spec(it) }
      Spacer(modifier = Modifier.height(10.dp))
      AnimatedVisibility(
        visible = selectedSpec != null,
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
        selectedSpec?.let { spec ->
          val role = roleMap[spec.id] ?: MuscleRole.INACTIVE
          val roleLabel =
            when (role) {
              MuscleRole.PRIMARY -> "PRIMARY TARGET"
              MuscleRole.SECONDARY -> "SECONDARY SYNERGIST"
              MuscleRole.INACTIVE -> "ANATOMICAL REGION"
            }
          val roleColor =
            when (role) {
              MuscleRole.PRIMARY -> AnatomyPalette.PrimaryBright
              MuscleRole.SECONDARY -> AnatomyPalette.SecondaryBright
              MuscleRole.INACTIVE -> AnatomyPalette.FocusCyan
            }
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("selected_muscle_inspector"),
            shape = AppDesignTokens.InsetCardShape,
            color = AnatomyPalette.CardSurface,
            border = BorderStroke(1.dp, roleColor.copy(alpha = 0.55f)),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = null,
                    tint = roleColor,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = roleColor,
                  )
                }
                AppPill(
                  text = "Show All",
                  containerColor = AnatomyPalette.ClearChipBg,
                  contentColor = OnAccentLight,
                  icon = Icons.Default.Close,
                  iconContentDescription = "Clear muscle focus",
                  borderColor = AnatomyPalette.StageBorder,
                  textStyle = MaterialTheme.typography.labelSmall,
                  onClick = { setSelectedId(null) },
                  modifier = Modifier.testTag("anatomy_show_all_btn"),
                  visualModifier = Modifier.testTag("anatomy_show_all_visual"),
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = spec.displayName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = OnAccentLight,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = spec.anatomicalGuide,
                style = MaterialTheme.typography.bodySmall,
                color = AnatomyPalette.SubtleText,
              )
            }
          }
        }
      }

      if (selectedSpec == null) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = AppDesignTokens.SubCardShape,
          color = AnatomyPalette.CardSurface.copy(alpha = 0.65f),
          border = BorderStroke(0.75.dp, AnatomyPalette.StageBorder),
        ) {
          Text(
            text =
              if (activeView == BodyView.BOTH) {
                "Tip: Tap any muscle on the body or label chip below to pinpoint exact heads (e.g. Long vs Medial), or tap Front / Back to view labeled callouts."
              } else {
                "Tip: Tap any labeled head or muscle region to isolate and inspect its anatomical position."
              },
            style = MaterialTheme.typography.bodySmall,
            color = AnatomyPalette.MutedText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ViewCaptionPill(label: String) {
  AppPill(
    text = label,
    containerColor = AnatomyPalette.CardSurface,
    contentColor = AnatomyPalette.MutedText,
    borderColor = AnatomyPalette.StageBorder,
    textStyle = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
  )
}

@Composable
private fun HeatmapLegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier =
        Modifier.size(9.dp)
          .clip(CircleShape)
          .background(color)
          .border(1.dp, OnAccentLight.copy(alpha = 0.5f), CircleShape)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = AnatomyPalette.SubtleText)
  }
}
