package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AppTheme
import com.example.ui.theme.NumericTabularMedium

/**
 * Apple HIG Large-Title Screen Header used across all 5 root navigation destinations.
 * Keeps eyebrow / large title hierarchy, optional subtitle, and consistent trailing action capsule.
 */
@Composable
fun AppScreenHeader(
  eyebrow: String,
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  eyebrowColor: Color = AppTheme.colors.accent,
  trailing: (@Composable () -> Unit)? = null,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = if (trailing != null) 12.dp else 0.dp)) {
        Text(
          text = eyebrow.uppercase(),
          style = AppTheme.typography.caption1.copy(letterSpacing = 1.2.sp),
          color = eyebrowColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = title,
          style = AppTheme.typography.largeTitle,
          color = AppTheme.colors.labelPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (trailing != null) {
        trailing()
      }
    }
    if (!subtitle.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(AppTheme.spacing.xs))
      Text(
        text = subtitle,
        style = AppTheme.typography.footnote,
        color = AppTheme.colors.labelSecondary,
      )
    }
  }
}

/**
 * Apple HIG Header Trailing Action Button (`48dp` outer touch target with crisp `34dp` visual capsule).
 */
@Composable
fun AppHeaderActionButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  containerColor: Color = AppTheme.colors.cardSurface,
  contentColor: Color = AppTheme.colors.labelPrimary,
  borderColor: Color = AppTheme.colors.separator,
) {
  Box(
    modifier = modifier.defaultMinSize(minHeight = AppTheme.borders.minTouchTarget),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.defaultMinSize(minHeight = AppDesignTokens.ChipMinVisualHeight)
          .clip(AppTheme.shapes.pill)
          .clickable(role = Role.Button, onClick = onClick),
      shape = AppTheme.shapes.pill,
      color = containerColor,
      border = BorderStroke(AppTheme.borders.standard, borderColor),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(15.dp),
          )
        }
        Text(
          text = label,
          style = AppTheme.typography.caption1,
          fontWeight = FontWeight.SemiBold,
          color = contentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/**
 * Apple HIG Modal Sheet Header with optional eyebrow, title, subtitle, trailing accessory, and
 * optional 48dp dismiss close button.
 */
@Composable
fun AppSheetHeader(
  title: String,
  modifier: Modifier = Modifier,
  eyebrow: String? = null,
  eyebrowColor: Color = AppTheme.colors.accent,
  subtitle: String? = null,
  trailing: (@Composable () -> Unit)? = null,
  onClose: (() -> Unit)? = null,
  closeButtonTag: String? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      if (!eyebrow.isNullOrBlank()) {
        Text(
          text = eyebrow.uppercase(),
          style = AppTheme.typography.caption1.copy(letterSpacing = 1.sp),
          color = eyebrowColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
      }
      Text(
        text = title,
        style = AppTheme.typography.title1,
        color = AppTheme.colors.labelPrimary,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = subtitle,
          style = AppTheme.typography.footnote,
          color = AppTheme.colors.labelSecondary,
        )
      }
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (trailing != null) {
        trailing()
      }
      if (onClose != null) {
        IconButton(
          onClick = onClose,
          modifier =
            Modifier.defaultMinSize(
              minWidth = AppTheme.borders.minTouchTarget,
              minHeight = AppTheme.borders.minTouchTarget,
            ).then(if (closeButtonTag != null) Modifier.testTag(closeButtonTag) else Modifier),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close",
            tint = AppTheme.colors.labelSecondary,
          )
        }
      }
    }
  }
}

/**
 * Apple HIG Unified Text Field (`12dp` continuous corners, pure/mist surface, hairline border,
 * cobalt focus ring, crimson error outline).
 */
@Composable
fun AppTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  placeholder: String? = null,
  label: String? = null,
  leadingIcon: ImageVector? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else 4,
  minLines: Int = 1,
  isError: Boolean = false,
  supportingText: (@Composable () -> Unit)? = null,
  textStyle: TextStyle = AppTheme.typography.callout,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  containerColor: Color = AppTheme.colors.cardSurface,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier.fillMaxWidth(),
    singleLine = singleLine,
    maxLines = maxLines,
    minLines = minLines,
    isError = isError,
    textStyle = textStyle.copy(color = AppTheme.colors.labelPrimary),
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    label = if (label != null) { { Text(label) } } else null,
    placeholder =
      if (placeholder != null) {
        {
          Text(
            text = placeholder,
            style = AppTheme.typography.callout,
            color = AppTheme.colors.labelMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      } else null,
    leadingIcon =
      if (leadingIcon != null) {
        {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = AppTheme.colors.labelSecondary,
          )
        }
      } else null,
    trailingIcon = trailingIcon,
    supportingText = supportingText,
    shape = AppTheme.shapes.button,
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = containerColor,
        unfocusedContainerColor = containerColor,
        errorContainerColor = containerColor,
        focusedBorderColor = AppTheme.colors.accent,
        unfocusedBorderColor = AppTheme.colors.separator,
        errorBorderColor = AppTheme.colors.destructive,
        focusedTextColor = AppTheme.colors.labelPrimary,
        unfocusedTextColor = AppTheme.colors.labelPrimary,
        cursorColor = AppTheme.colors.accent,
      ),
  )
}

/**
 * Apple HIG Search Bar Field with search glyph and one-tap 48dp clear button.
 */
@Composable
fun AppSearchField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  containerColor: Color = AppTheme.colors.cardSurface,
) {
  AppTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    placeholder = placeholder,
    leadingIcon = Icons.Rounded.Search,
    singleLine = true,
    containerColor = containerColor,
    trailingIcon =
      if (value.isNotEmpty()) {
        {
          IconButton(
            onClick = { onValueChange("") },
            modifier =
              Modifier.defaultMinSize(
                minWidth = AppTheme.borders.minTouchTarget,
                minHeight = AppTheme.borders.minTouchTarget,
              ),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Clear search",
              tint = AppTheme.colors.labelSecondary,
            )
          }
        }
      } else null,
  )
}

/**
 * Apple HIG iOS-style Toggle Switch (`50x30dp` pill track, animated white thumb with subtle outline)
 * centered inside a `48dp` minimum touch target.
 */
@Composable
fun AppSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  checkedTrackColor: Color = AppTheme.colors.positive,
  uncheckedTrackColor: Color = AppTheme.colors.switchOffTrack,
  thumbColor: Color = AppTheme.colors.cardSurface,
) {
  val trackColor by animateColorAsState(
    targetValue = if (checked) checkedTrackColor else uncheckedTrackColor,
    animationSpec = tween(durationMillis = 120),
    label = "appSwitchTrack",
  )
  val thumbOffset by animateDpAsState(
    targetValue = if (checked) 21.dp else 3.dp,
    animationSpec = tween(durationMillis = 120),
    label = "appSwitchThumb",
  )

  Box(
    modifier =
      modifier
        .defaultMinSize(
          minWidth = AppTheme.borders.minTouchTarget,
          minHeight = AppTheme.borders.minTouchTarget,
        )
        .clip(AppTheme.shapes.button)
        .toggleable(
          value = checked,
          enabled = enabled,
          role = Role.Switch,
          onValueChange = onCheckedChange,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.width(50.dp)
          .height(30.dp)
          .clip(CircleShape)
          .background(if (enabled) trackColor else trackColor.copy(alpha = 0.5f)),
      contentAlignment = Alignment.CenterStart,
    ) {
      Surface(
        modifier = Modifier.offset(x = thumbOffset).size(24.dp),
        shape = CircleShape,
        color = thumbColor,
        shadowElevation = 2.dp,
        border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.08f)),
      ) {}
    }
  }
}

/**
 * Apple HIG Alert Dialog (`PureCardSurface`, `22dp` continuous corners, hairline border,
 * consistent button bar with `48dp` minimum touch targets).
 */
@Composable
fun AppAlertDialog(
  onDismissRequest: () -> Unit,
  title: String,
  modifier: Modifier = Modifier,
  eyebrow: String? = null,
  eyebrowColor: Color = AppTheme.colors.accent,
  icon: (@Composable () -> Unit)? = null,
  body: @Composable ColumnScope.() -> Unit,
  confirmButton: @Composable RowScope.() -> Unit,
  dismissButton: (@Composable RowScope.() -> Unit)? = null,
) {
  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        modifier
          .padding(horizontal = 20.dp)
          .widthIn(max = 420.dp)
          .fillMaxWidth(),
      shape = AppTheme.shapes.banner,
      color = AppTheme.colors.cardSurface,
      border = BorderStroke(AppTheme.borders.standard, AppTheme.colors.separator),
      shadowElevation = 12.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (icon != null || !eyebrow.isNullOrBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (icon != null) {
              icon()
            }
            if (!eyebrow.isNullOrBlank()) {
              Text(
                text = eyebrow.uppercase(),
                style = AppTheme.typography.caption1.copy(letterSpacing = 1.sp),
                color = eyebrowColor,
              )
            }
          }
        }
        Text(
          text = title,
          style = AppTheme.typography.title2,
          color = AppTheme.colors.labelPrimary,
        )
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          content = body,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (dismissButton != null) {
            dismissButton()
          }
          confirmButton()
        }
      }
    }
  }
}

@Immutable
data class TableSelectorOption<T>(
  val value: T,
  val label: String,
  val sublabel: String? = null,
  val testTag: String? = null,
  val selectedColor: Color? = null,
)

/**
 * Apple HIG Grouped Table Selector Row inside a [BorderedTableBox] (`48dp` interactive cells with
 * subtle hairline dividers and animated active fill).
 */
@Composable
fun <T> AppTableSelector(
  options: List<TableSelectorOption<T>>,
  selected: T,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  selectedContainerColor: Color = AppTheme.colors.accent,
  selectedContentColor: Color = AppTheme.colors.onAccent,
  unselectedContainerColor: Color = AppTheme.colors.cardSurface,
  labelTextStyle: TextStyle = NumericTabularMedium,
  labelMaxLines: Int = 1,
  cellMinHeight: Dp = AppTheme.borders.minTouchTarget,
  cornerRadius: Dp = AppDesignTokens.ControlCornerRadius,
  cellPadding: PaddingValues = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
) {
  BorderedTableBox(modifier = modifier, cornerRadius = cornerRadius) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      options.forEachIndexed { idx, option ->
        val isSelected = option.value == selected
        val activeColor = option.selectedColor ?: selectedContainerColor
        val bg by animateColorAsState(
          targetValue = if (isSelected) activeColor else unselectedContainerColor,
          animationSpec = tween(durationMillis = 80),
          label = "tableSelectorBg",
        )
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .defaultMinSize(minHeight = cellMinHeight)
              .background(bg)
              .clickable(role = Role.RadioButton) { onSelect(option.value) }
              .semantics { this.selected = isSelected }
              .then(if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier)
              .padding(cellPadding),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = option.label,
              style =
                labelTextStyle.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                ),
              color = if (isSelected) selectedContentColor else AppTheme.colors.labelPrimary,
              maxLines = labelMaxLines,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
            if (!option.sublabel.isNullOrBlank()) {
              Text(
                text = option.sublabel,
                style = AppTheme.typography.caption2,
                color =
                  if (isSelected) selectedContentColor.copy(alpha = 0.85f)
                  else AppTheme.colors.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
        if (idx < options.lastIndex) {
          VerticalDivider(thickness = AppTheme.borders.hairline, color = AppTheme.colors.tableGrid)
        }
      }
    }
  }
}

/**
 * Apple HIG Inset Info / Status Callout Banner (`12dp` continuous corners, semantic tinted fill,
 * subtle border, leading icon + structured text or custom content).
 */
@Composable
fun AppInfoBanner(
  containerColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = AppDesignTokens.SubCardCornerRadius,
  contentPadding: PaddingValues = PaddingValues(12.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable RowScope.() -> Unit,
) {
  val shape = androidx.compose.foundation.shape.RoundedCornerShape(cornerRadius)
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .then(
          if (onClick != null) {
            Modifier.defaultMinSize(minHeight = AppTheme.borders.minTouchTarget)
              .clickable(role = Role.Button, onClick = onClick)
          } else {
            Modifier
          }
        ),
    shape = shape,
    color = containerColor,
    border = BorderStroke(AppTheme.borders.standard, borderColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(contentPadding),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      content = content,
    )
  }
}

/**
 * Compact Set/Index/Code Square Badge (`8dp` continuous corner, tabular numeral or code text).
 */
@Composable
fun AppSetBadge(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  borderColor: Color? = null,
  size: Dp = 28.dp,
  textStyle: TextStyle = AppTheme.typography.metricSmall,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(AppTheme.shapes.badge)
        .background(containerColor)
        .then(
          if (borderColor != null) {
            Modifier.border(AppTheme.borders.standard, borderColor, AppTheme.shapes.badge)
          } else {
            Modifier
          }
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = textStyle,
      fontWeight = FontWeight.Bold,
      color = contentColor,
      maxLines = 1,
    )
  }
}

/**
 * Apple HIG Capsule Progress Track (`50%` rounded ends, crisp track/fill contrast).
 */
@Composable
fun AppProgressBar(
  progress: Float,
  color: Color,
  modifier: Modifier = Modifier,
  trackColor: Color = AppTheme.colors.secondarySurface,
  height: Dp = 6.dp,
) {
  LinearProgressIndicator(
    progress = { progress.coerceIn(0f, 1f) },
    modifier = modifier.fillMaxWidth().height(height).clip(AppTheme.shapes.pill),
    color = color,
    trackColor = trackColor,
    strokeCap = StrokeCap.Round,
  )
}

/**
 * Standard hairline divider matching Apple HIG inset list separators.
 */
@Composable
fun AppHairlineDivider(
  modifier: Modifier = Modifier,
  color: Color = AppTheme.colors.tableGrid,
) {
  HorizontalDivider(
    modifier = modifier,
    thickness = AppTheme.borders.hairline,
    color = color,
  )
}
