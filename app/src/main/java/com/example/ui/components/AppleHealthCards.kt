package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianHeroMid
import com.example.ui.theme.ObsidianHeroTop
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.TableGridLine

@Composable
fun BentoCard(
  modifier: Modifier = Modifier,
  containerColor: Color = PureCardSurface,
  borderColor: Color = HairlineOutline,
  borderWidth: Dp = AppDesignTokens.BorderWidth,
  cornerRadius: Dp = AppDesignTokens.CardCornerRadius,
  shadowElevation: Dp = 0.dp,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = shape,
    color = containerColor,
    border = BorderStroke(borderWidth, borderColor.copy(alpha = 0.72f)),
    tonalElevation = 0.dp,
    shadowElevation = if (shadowElevation > 0.dp) shadowElevation else 1.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun BorderedTableBox(
  modifier: Modifier = Modifier,
  borderColor: Color = HairlineOutline,
  borderWidth: Dp = AppDesignTokens.BorderWidth,
  cornerRadius: Dp = AppDesignTokens.SubCardCornerRadius,
  backgroundColor: Color = PureCardSurface,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(backgroundColor)
        .border(borderWidth, borderColor.copy(alpha = 0.75f), shape),
    content = content,
  )
}

@Composable
fun ObsidianHeroCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = AppDesignTokens.HeroShape
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = shape,
    color = ObsidianSurface,
    border = BorderStroke(AppDesignTokens.BorderWidth, ObsidianBorder.copy(alpha = 0.9f)),
    tonalElevation = 0.dp,
    shadowElevation = 4.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(ObsidianHeroTop, ObsidianHeroMid, ObsidianSurface)
            )
          )
    ) {
      Column(modifier = Modifier.padding(16.dp), content = content)
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  trailing: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = if (trailing != null) 8.dp else 0.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = SlatePrimaryText,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
          modifier = Modifier.padding(top = 2.dp),
        )
      }
    }
    if (trailing != null) {
      trailing()
    }
  }
}

@Composable
fun MetricPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector? = null,
  borderColor: Color? = contentColor.copy(alpha = 0.25f),
  modifier: Modifier = Modifier,
) {
  AppPill(
    text = text,
    containerColor = containerColor,
    contentColor = contentColor,
    icon = icon,
    borderColor = borderColor,
    modifier = modifier,
  )
}

@Composable
fun IconBadge(
  icon: ImageVector,
  tint: Color,
  backgroundColor: Color,
  borderColor: Color = TableGridLine,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(40.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(backgroundColor)
        .border(0.75.dp, borderColor, RoundedCornerShape(10.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
  }
}
