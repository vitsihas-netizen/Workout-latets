package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText

/**
 * Universal UI Component & Box Hierarchy for Workout Logger.
 *
 * All interactive and informational boxes across the app follow a 5-tier contract:
 * - Tier 1 (Containers): Hero 20dp, Card 16dp, Sub-Card/Table 12dp, 1dp outer border, 0.75dp inner grid lines.
 * - Tier 2 (`AppPill`): Sleek capsule badges (`RoundedCornerShape(50)`, 10x5dp padding). Interactive pills center
 *   the visual capsule inside a `48dp` outer touch wrapper so visual height stays identical to static pills.
 * - Tier 3 (`AppChoiceChip`): Uniform selectable filter/preset/swatch chips (`RoundedCornerShape(10dp)`, 34dp
 *   visual min-height, 12x6dp padding) centered inside a `48dp` outer touch wrapper with animated state feedback.
 * - Tier 4 (`AppSegmentedToggle`): Sleek `34dp` visual segmented track centered vertically inside a `48dp`
 *   interactive segment row, giving `>= 48dp` touch targets without bloating the toggle height.
 * - Tier 5 (`AppPrimaryButton` / `AppOutlinedActionButton`): Unified `12dp` action buttons using `defaultMinSize(minHeight = 48dp)`
 *   so text never clips at elevated system font scales.
 */
object AppDesignTokens {
  val MinTouchTarget: Dp = 48.dp

  // Tier 1: Containers, Cards & Apple HIG Continuous Radii
  val MicroCornerRadius: Dp = 6.dp
  val BadgeCornerRadius: Dp = 8.dp
  val ControlCornerRadius: Dp = 10.dp
  val SubCardCornerRadius: Dp = 12.dp
  val InsetCardCornerRadius: Dp = 14.dp
  val CardCornerRadius: Dp = 16.dp
  val HeroCornerRadius: Dp = 20.dp
  val BannerCornerRadius: Dp = 22.dp
  val SheetCornerRadius: Dp = 28.dp

  val MicroShape: RoundedCornerShape = RoundedCornerShape(MicroCornerRadius)
  val BadgeShape: RoundedCornerShape = RoundedCornerShape(BadgeCornerRadius)
  val ControlShape: RoundedCornerShape = RoundedCornerShape(ControlCornerRadius)
  val SubCardShape: RoundedCornerShape = RoundedCornerShape(SubCardCornerRadius)
  val InsetCardShape: RoundedCornerShape = RoundedCornerShape(InsetCardCornerRadius)
  val CardShape: RoundedCornerShape = RoundedCornerShape(CardCornerRadius)
  val HeroShape: RoundedCornerShape = RoundedCornerShape(HeroCornerRadius)
  val BannerShape: RoundedCornerShape = RoundedCornerShape(BannerCornerRadius)
  val SheetTopShape: RoundedCornerShape =
    RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius)

  val BorderWidth: Dp = 1.dp
  val HairlineWidth: Dp = 0.75.dp
  val EmphasizedBorderWidth: Dp = 1.5.dp

  // Tier 2: Status & Interactive Pills
  val PillShape: RoundedCornerShape = RoundedCornerShape(50)
  val PillTouchShape: RoundedCornerShape = RoundedCornerShape(12.dp)
  val PillPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
  val PillIconSize: Dp = 13.dp
  val PillIconSpacing: Dp = 4.dp

  // Tier 3: Selectable Choice / Filter / Preset Chips
  val ChipCornerRadius: Dp = ControlCornerRadius
  val ChipShape: RoundedCornerShape = ControlShape
  val ChipMinVisualHeight: Dp = 34.dp
  val ChipPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
  val ChipIconSize: Dp = 15.dp
  val ChipSwatchSize: Dp = 10.dp
  val ChipElementSpacing: Dp = 6.dp

  // Tier 4: Compact Segmented Toggles
  val SegmentedVisualHeight: Dp = 34.dp
  val SegmentedCapsuleShape: RoundedCornerShape = RoundedCornerShape(50)
  val SegmentedBoxShape: RoundedCornerShape = SubCardShape

  // Tier 5: Primary & Secondary Action Buttons
  val ButtonCornerRadius: Dp = 12.dp
  val ButtonShape: RoundedCornerShape = RoundedCornerShape(ButtonCornerRadius)
}

/**
 * Tier 2: Universal Status & Metadata Pill.
 * Visual geometry is fixed to sleek capsule proportions; interactive instances automatically wrap
 * inside a `48dp` outer touch target so reactiveness and visual scale stay uniform app-wide.
 */
@Composable
fun AppPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  visualModifier: Modifier = Modifier,
  icon: ImageVector? = null,
  iconContentDescription: String? = null,
  borderColor: Color? = contentColor.copy(alpha = 0.25f),
  textStyle: TextStyle? = null,
  maxLines: Int = 1,
  onClick: (() -> Unit)? = null,
  enabled: Boolean = true,
  alignToTouchSlot: Boolean = (onClick != null),
  contentPadding: PaddingValues = AppDesignTokens.PillPadding,
) {
  val animatedBg by animateColorAsState(
    targetValue = containerColor,
    animationSpec = tween(durationMillis = 55),
    label = "appPillBg",
  )
  val animatedFg by animateColorAsState(
    targetValue = contentColor,
    animationSpec = tween(durationMillis = 55),
    label = "appPillFg",
  )
  val resolvedTextStyle =
    (textStyle ?: MaterialTheme.typography.labelMedium).copy(
      platformStyle = PlatformTextStyle(includeFontPadding = false),
      lineHeightStyle =
        LineHeightStyle(
          alignment = LineHeightStyle.Alignment.Center,
          trim = LineHeightStyle.Trim.Both,
        ),
    )

  val pillSurface: @Composable (Modifier) -> Unit = { surfaceMod ->
    Surface(
      modifier = surfaceMod,
      shape = AppDesignTokens.PillShape,
      color = animatedBg,
      border =
        if (borderColor != null) BorderStroke(AppDesignTokens.BorderWidth, borderColor)
        else null,
    ) {
      Row(
        modifier = Modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = iconContentDescription,
            tint = animatedFg,
            modifier = Modifier.size(AppDesignTokens.PillIconSize),
          )
          Spacer(modifier = Modifier.width(AppDesignTokens.PillIconSpacing))
        }
        Text(
          text = text,
          style = resolvedTextStyle,
          color = animatedFg,
          maxLines = maxLines,
          softWrap = maxLines > 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }

  if (onClick != null || alignToTouchSlot) {
    Box(
      modifier =
        modifier
          .defaultMinSize(
            minWidth = AppDesignTokens.MinTouchTarget,
            minHeight = AppDesignTokens.MinTouchTarget,
          )
          .clip(AppDesignTokens.PillTouchShape)
          .then(
            if (onClick != null) {
              Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            } else {
              Modifier
            }
          ),
      contentAlignment = Alignment.Center,
    ) {
      pillSurface(visualModifier)
    }
  } else {
    pillSurface(modifier.then(visualModifier))
  }
}

/**
 * Tier 3: Universal Selectable Choice / Filter / Swatch / Preset Chip.
 * Every filter, rest preset, quick-load, theme swatch, or drawer choice shares identical `34dp`
 * visual min-height, `10dp` corners, animated active/inactive transitions, and `48dp` outer touch bounds.
 */
@Composable
fun AppChoiceChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  visualModifier: Modifier = Modifier,
  enabled: Boolean = true,
  fillMaxWidth: Boolean = false,
  leadingIcon: ImageVector? = null,
  leadingSwatchColor: Color? = null,
  textStyle: TextStyle? = null,
  maxLines: Int = 1,
  containerColor: Color = PureCardSurface,
  selectedContainerColor: Color = ObsidianSurface,
  contentColor: Color = SlatePrimaryText,
  selectedContentColor: Color = OnAccentLight,
  borderColor: Color = HairlineOutline,
  selectedBorderColor: Color = selectedContainerColor,
  contentPadding: PaddingValues = AppDesignTokens.ChipPadding,
) {
  val animatedBg by animateColorAsState(
    targetValue = if (selected) selectedContainerColor else containerColor,
    animationSpec = tween(durationMillis = 55),
    label = "choiceChipBg",
  )
  val animatedFg by animateColorAsState(
    targetValue = if (selected) selectedContentColor else contentColor,
    animationSpec = tween(durationMillis = 55),
    label = "choiceChipFg",
  )
  val animatedBorder by animateColorAsState(
    targetValue = if (selected) selectedBorderColor else borderColor,
    animationSpec = tween(durationMillis = 55),
    label = "choiceChipBorder",
  )
  val resolvedTextStyle =
    (textStyle ?: MaterialTheme.typography.labelMedium).copy(
      platformStyle = PlatformTextStyle(includeFontPadding = false),
      lineHeightStyle =
        LineHeightStyle(
          alignment = LineHeightStyle.Alignment.Center,
          trim = LineHeightStyle.Trim.Both,
        ),
    )

  Box(
    modifier =
      modifier
        .defaultMinSize(
          minWidth = AppDesignTokens.MinTouchTarget,
          minHeight = AppDesignTokens.MinTouchTarget,
        )
        .clip(AppDesignTokens.ChipShape)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .semantics { this.selected = selected },
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        visualModifier
          .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
          .defaultMinSize(minHeight = AppDesignTokens.ChipMinVisualHeight),
      shape = AppDesignTokens.ChipShape,
      color = animatedBg,
      border = BorderStroke(AppDesignTokens.BorderWidth, animatedBorder),
    ) {
      Row(
        modifier = Modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (leadingSwatchColor != null) {
          Box(
            modifier =
              Modifier.size(AppDesignTokens.ChipSwatchSize)
                .clip(CircleShape)
                .background(leadingSwatchColor),
          )
          Spacer(modifier = Modifier.width(AppDesignTokens.ChipElementSpacing))
        }
        if (leadingIcon != null) {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = animatedFg,
            modifier = Modifier.size(AppDesignTokens.ChipIconSize),
          )
          Spacer(modifier = Modifier.width(AppDesignTokens.ChipElementSpacing))
        }
        Text(
          text = label,
          style = resolvedTextStyle,
          color = animatedFg,
          maxLines = maxLines,
          softWrap = maxLines > 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Immutable
data class SegmentedOption<T>(
  val value: T,
  val label: String,
  val testTag: String? = null,
)

/**
 * Tier 4: Universal Compact Segmented Toggle.
 * Paints a sleek `34dp` visual pill/rounded track centered inside a `48dp` interactive row so every
 * segment maintains accessible `>= 48dp` hit targets without bloated capsules on screen.
 */
@Composable
fun <T> AppSegmentedToggle(
  options: List<SegmentedOption<T>>,
  selected: T,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  fillMaxWidth: Boolean = false,
  isCapsule: Boolean = true,
  containerColor: Color = PureCardSurface,
  borderColor: Color = HairlineOutline,
  selectedContainerColor: Color = ObsidianSurface,
  selectedContentColor: Color = OnAccentLight,
  unselectedContentColor: Color = SlateSecondaryText,
  textStyle: TextStyle? = null,
  segmentHorizontalPadding: Dp = 12.dp,
) {
  val fontScaleFactor = LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
  val visualTrackHeight = AppDesignTokens.SegmentedVisualHeight * fontScaleFactor
  val resolvedTextStyle =
    (textStyle ?: MaterialTheme.typography.labelMedium).copy(
      platformStyle = PlatformTextStyle(includeFontPadding = false),
      lineHeightStyle =
        LineHeightStyle(
          alignment = LineHeightStyle.Alignment.Center,
          trim = LineHeightStyle.Trim.Both,
        ),
    )
  val segmentShape =
    if (isCapsule) AppDesignTokens.SegmentedCapsuleShape else AppDesignTokens.SegmentedBoxShape

  Row(
    modifier =
      modifier
        .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
        .defaultMinSize(minHeight = AppDesignTokens.MinTouchTarget)
        .drawBehind {
          val trackH = visualTrackHeight.toPx().coerceAtMost(size.height)
          val topY = (size.height - trackH) / 2f
          val cornerPx = if (isCapsule) trackH / 2f else AppDesignTokens.ButtonCornerRadius.toPx()
          drawRoundRect(
            color = containerColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, trackH),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
          )
          drawRoundRect(
            color = borderColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, trackH),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
            style = Stroke(width = AppDesignTokens.BorderWidth.toPx()),
          )
        }
        .padding(horizontal = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    options.forEach { option ->
      val isSelected = option.value == selected
      val segmentBg by animateColorAsState(
        targetValue = if (isSelected) selectedContainerColor else Color.Transparent,
        animationSpec = tween(durationMillis = 55),
        label = "segmentedOptionBg",
      )
      val segmentFg by animateColorAsState(
        targetValue = if (isSelected) selectedContentColor else unselectedContentColor,
        animationSpec = tween(durationMillis = 55),
        label = "segmentedOptionFg",
      )
      Box(
        modifier =
          (if (fillMaxWidth) Modifier.weight(1f) else Modifier)
            .defaultMinSize(
              minWidth = AppDesignTokens.MinTouchTarget,
              minHeight = AppDesignTokens.MinTouchTarget,
            )
            .clip(segmentShape)
            .clickable(role = Role.RadioButton) { onSelect(option.value) }
            .semantics { this.selected = isSelected }
            .then(if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier)
            .drawBehind {
              if (segmentBg.alpha > 0.001f) {
                val trackH = visualTrackHeight.toPx().coerceAtMost(size.height)
                val vInset = 3.dp.toPx()
                val hInset = 1.5.dp.toPx()
                val innerH = (trackH - vInset * 2f).coerceAtLeast(16.dp.toPx())
                val innerW = (size.width - hInset * 2f).coerceAtLeast(16.dp.toPx())
                val topY = (size.height - innerH) / 2f
                val segCorner = if (isCapsule) innerH / 2f else AppDesignTokens.ChipCornerRadius.toPx()
                drawRoundRect(
                  color = segmentBg,
                  topLeft = Offset(hInset, topY),
                  size = Size(innerW, innerH),
                  cornerRadius = CornerRadius(segCorner, segCorner),
                )
              }
            }
            .padding(horizontal = segmentHorizontalPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = option.label,
          style =
            resolvedTextStyle.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
          color = segmentFg,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/**
 * Tier 5: Primary Action Button following universal `12dp` shape & `minHeight = 48dp` scaling rules.
 */
@Composable
fun AppPrimaryButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: ButtonColors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary, contentColor = OnAccentLight),
  contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
  content: @Composable RowScope.() -> Unit,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = AppDesignTokens.ButtonShape,
    colors = colors,
    contentPadding = contentPadding,
    modifier = modifier.defaultMinSize(minWidth = AppDesignTokens.MinTouchTarget, minHeight = AppDesignTokens.MinTouchTarget),
    content = content,
  )
}

/**
 * Tier 5: Secondary Outlined Action Button following universal `12dp` shape & `minHeight = 48dp` scaling rules.
 */
@Composable
fun AppOutlinedActionButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  borderColor: Color = HairlineOutline,
  contentColor: Color = SlatePrimaryText,
  contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
  content: @Composable RowScope.() -> Unit,
) {
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    shape = AppDesignTokens.ButtonShape,
    border = BorderStroke(AppDesignTokens.BorderWidth, borderColor),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
    contentPadding = contentPadding,
    modifier = modifier.defaultMinSize(minWidth = AppDesignTokens.MinTouchTarget, minHeight = AppDesignTokens.MinTouchTarget),
    content = content,
  )
}

/**
 * Tier 5: Destructive Action Button with `12dp` continuous corners and `48dp` minimum height.
 */
@Composable
fun AppDestructiveButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
  content: @Composable RowScope.() -> Unit,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = AppDesignTokens.ButtonShape,
    colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger, contentColor = OnAccentLight),
    contentPadding = contentPadding,
    modifier = modifier.defaultMinSize(minWidth = AppDesignTokens.MinTouchTarget, minHeight = AppDesignTokens.MinTouchTarget),
    content = content,
  )
}

/**
 * Tier 5: Low-emphasis Apple HIG Text Button enforcing `48dp` minimum touch targets.
 */
@Composable
fun AppTextButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  contentColor: Color = CobaltPrimary,
  contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
  content: @Composable RowScope.() -> Unit,
) {
  TextButton(
    onClick = onClick,
    enabled = enabled,
    shape = AppDesignTokens.ButtonShape,
    colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
    contentPadding = contentPadding,
    modifier = modifier.defaultMinSize(minWidth = AppDesignTokens.MinTouchTarget, minHeight = AppDesignTokens.MinTouchTarget),
    content = content,
  )
}

/**
 * Tier 5: Apple HIG Square/Soft Icon Action Button (`48dp` touch target, optional Mist/Card pill).
 */
@Composable
fun AppIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  tint: Color = SlatePrimaryText,
  containerColor: Color = Color.Transparent,
  borderColor: Color? = null,
  iconSize: Dp = 20.dp,
) {
  Surface(
    modifier =
      modifier
        .defaultMinSize(
          minWidth = AppDesignTokens.MinTouchTarget,
          minHeight = AppDesignTokens.MinTouchTarget,
        )
        .clip(AppDesignTokens.ButtonShape)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    shape = AppDesignTokens.ButtonShape,
    color = containerColor,
    border = if (borderColor != null) BorderStroke(AppDesignTokens.BorderWidth, borderColor) else null,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(iconSize),
      )
    }
  }
}
