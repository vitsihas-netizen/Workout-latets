package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private fun buildLightColorScheme() =
  lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = OnAccentLight,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltPrimary,
    secondary = EmeraldSuccess,
    onSecondary = OnAccentLight,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = SlatePrimaryText,
    tertiary = CrimsonAnatomy,
    onTertiary = OnAccentLight,
    tertiaryContainer = CrimsonContainer,
    onTertiaryContainer = CrimsonAnatomy,
    background = AlabasterBackground,
    onBackground = SlatePrimaryText,
    surface = PureCardSurface,
    onSurface = SlatePrimaryText,
    surfaceVariant = SoftMistSurface,
    onSurfaceVariant = SlateSecondaryText,
    outline = HairlineOutline,
    outlineVariant = HairlineOutline,
    error = CrimsonAnatomy,
    onError = OnAccentLight,
  )

private fun buildDarkColorScheme() =
  darkColorScheme(
    primary = CobaltPrimary,
    onPrimary = OnAccentLight,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltSoft,
    secondary = EmeraldSuccess,
    onSecondary = OnAccentLight,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = SlatePrimaryText,
    tertiary = CrimsonAnatomy,
    onTertiary = OnAccentLight,
    tertiaryContainer = CrimsonContainer,
    onTertiaryContainer = CrimsonAnatomy,
    background = AlabasterBackground,
    onBackground = SlatePrimaryText,
    surface = PureCardSurface,
    onSurface = SlatePrimaryText,
    surfaceVariant = SoftMistSurface,
    onSurfaceVariant = SlateSecondaryText,
    outline = HairlineOutline,
    outlineVariant = HairlineOutline,
    error = CrimsonDanger,
    onError = OnAccentLight,
  )

private val DefaultAppRadius = AppRadius()

val AnatomyFlowShapes =
  Shapes(
    small = RoundedCornerShape(DefaultAppRadius.control),
    medium = RoundedCornerShape(DefaultAppRadius.card),
    large = RoundedCornerShape(DefaultAppRadius.banner),
    extraLarge = RoundedCornerShape(DefaultAppRadius.sheet),
  )

@Composable
fun AnatomyFlowTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  isAppDarkMode = darkTheme
  val colorScheme = if (darkTheme) buildDarkColorScheme() else buildLightColorScheme()

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  ProvideAppDesignSystem(colors = AppColors()) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AnatomyFlowShapes,
      content = content,
    )
  }
}
