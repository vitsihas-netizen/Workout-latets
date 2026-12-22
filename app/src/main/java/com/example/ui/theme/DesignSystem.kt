package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Apple Human Interface Guidelines (HIG) / Apple Health-aligned Design System for AnatomyFlow.
 *
 * Exposes structured semantic tokens via [AppTheme]:
 * - [AppTheme.colors]: System grouped light surfaces, Obsidian stage surfaces, semantic fills, and ink labels.
 * - [AppTheme.spacing]: 8dp baseline rhythm (`xxs` 2dp -> `xxl` 24dp).
 * - [AppTheme.radius] / [AppTheme.shapes]: Continuous corner hierarchy (`6dp` micro -> `28dp` modal sheet).
 * - [AppTheme.borders]: Hairline `0.75.dp`, default `1.dp`, emphasized `1.5.dp`, and `48.dp` accessible touch targets.
 * - [AppTheme.typography]: Apple HIG text roles paired with tabular numeric styles (`tnum`).
 */
@Immutable
data class AppColors(
  // Apple HIG Grouped Surfaces
  val groupedBackground: Color = AlabasterBackground,
  val cardSurface: Color = PureCardSurface,
  val secondarySurface: Color = SoftMistSurface,
  val tableHeaderSurface: Color = TableHeaderSurface,
  val switchOffTrack: Color = SwitchOffTrack,

  // Borders & Separators
  val separator: Color = HairlineOutline,
  val tableGrid: Color = TableGridLine,
  val strongBorder: Color = InkBorder,

  // Labels & Typography Ink
  val labelPrimary: Color = SlatePrimaryText,
  val labelSecondary: Color = SlateSecondaryText,
  val labelTertiary: Color = TertiaryText,
  val labelMuted: Color = MutedCaptionText,
  val onAccent: Color = OnAccentLight,

  // High-Contrast Obsidian Stage
  val stageSurface: Color = ObsidianSurface,
  val stageElevated: Color = ObsidianElevated,
  val stageButton: Color = ObsidianButtonDark,
  val stageBorder: Color = ObsidianBorder,
  val stageStrongBorder: Color = ObsidianStrongBorder,
  val stageMutedText: Color = ObsidianMutedText,
  val stageSubtleText: Color = ObsidianSubtleText,
  val stageAccent: Color = ObsidianAccent,

  // Brand & Semantic Accents
  val accent: Color = CobaltPrimary,
  val accentBright: Color = CobaltBright,
  val accentContainer: Color = CobaltContainer,
  val positive: Color = EmeraldSuccess,
  val positiveDeep: Color = EmeraldDeepText,
  val positiveContainer: Color = EmeraldContainer,
  val warning: Color = AmberWarning,
  val warningDeep: Color = AmberDeepText,
  val warningContainer: Color = AmberContainer,
  val destructive: Color = CrimsonDanger,
  val destructiveContainer: Color = DestructiveContainer,
  val anatomy: Color = CrimsonAnatomy,
  val anatomyContainer: Color = CrimsonContainer,
)

@Immutable
data class AppSpacing(
  val xxs: Dp = 2.dp,
  val xs: Dp = 4.dp,
  val sm: Dp = 8.dp,
  val md: Dp = 12.dp,
  val lg: Dp = 16.dp,
  val xl: Dp = 20.dp,
  val xxl: Dp = 24.dp,
  val screenHorizontal: Dp = 16.dp,
  val cardPadding: Dp = 16.dp,
  val sectionGap: Dp = 16.dp,
)

@Immutable
data class AppRadius(
  val micro: Dp = 6.dp,
  val badge: Dp = 8.dp,
  val control: Dp = 10.dp,
  val button: Dp = 12.dp,
  val insetCard: Dp = 14.dp,
  val card: Dp = 16.dp,
  val hero: Dp = 20.dp,
  val banner: Dp = 22.dp,
  val sheet: Dp = 28.dp,
)

@Immutable
data class AppShapes(
  val micro: RoundedCornerShape = RoundedCornerShape(6.dp),
  val badge: RoundedCornerShape = RoundedCornerShape(8.dp),
  val control: RoundedCornerShape = RoundedCornerShape(10.dp),
  val button: RoundedCornerShape = RoundedCornerShape(12.dp),
  val insetCard: RoundedCornerShape = RoundedCornerShape(14.dp),
  val card: RoundedCornerShape = RoundedCornerShape(16.dp),
  val hero: RoundedCornerShape = RoundedCornerShape(20.dp),
  val banner: RoundedCornerShape = RoundedCornerShape(22.dp),
  val sheetTop: RoundedCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  val pill: RoundedCornerShape = RoundedCornerShape(50),
)

@Immutable
data class AppBorders(
  val hairline: Dp = 0.75.dp,
  val standard: Dp = 1.dp,
  val emphasized: Dp = 1.5.dp,
  val minTouchTarget: Dp = 48.dp,
)

@Immutable
data class AppTypographyTokens(
  val largeTitle: TextStyle = Typography.displaySmall,
  val title1: TextStyle = Typography.headlineMedium,
  val title2: TextStyle = Typography.titleLarge,
  val title3: TextStyle = Typography.titleMedium,
  val headline: TextStyle = Typography.titleSmall,
  val body: TextStyle = Typography.bodyLarge,
  val callout: TextStyle = Typography.bodyMedium,
  val subheadline: TextStyle = Typography.labelLarge,
  val footnote: TextStyle = Typography.bodySmall,
  val caption1: TextStyle = Typography.labelMedium,
  val caption2: TextStyle = Typography.labelSmall,
  val metricDisplay: TextStyle = DisplayNumericLarge,
  val metricLarge: TextStyle = NumericTabularLarge,
  val metricMedium: TextStyle = NumericTabularMedium,
  val metricSmall: TextStyle = NumericTabularSmall,
)

internal val LocalAppColors = staticCompositionLocalOf { AppColors() }
internal val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
internal val LocalAppRadius = staticCompositionLocalOf { AppRadius() }
internal val LocalAppShapes = staticCompositionLocalOf { AppShapes() }
internal val LocalAppBorders = staticCompositionLocalOf { AppBorders() }
internal val LocalAppTypography = staticCompositionLocalOf { AppTypographyTokens() }

object AppTheme {
  val colors: AppColors
    @Composable @ReadOnlyComposable get() = LocalAppColors.current

  val spacing: AppSpacing
    @Composable @ReadOnlyComposable get() = LocalAppSpacing.current

  val radius: AppRadius
    @Composable @ReadOnlyComposable get() = LocalAppRadius.current

  val shapes: AppShapes
    @Composable @ReadOnlyComposable get() = LocalAppShapes.current

  val borders: AppBorders
    @Composable @ReadOnlyComposable get() = LocalAppBorders.current

  val typography: AppTypographyTokens
    @Composable @ReadOnlyComposable get() = LocalAppTypography.current
}

@Composable
fun ProvideAppDesignSystem(
  colors: AppColors = AppColors(),
  spacing: AppSpacing = AppSpacing(),
  radius: AppRadius = AppRadius(),
  shapes: AppShapes = AppShapes(),
  borders: AppBorders = AppBorders(),
  typography: AppTypographyTokens = AppTypographyTokens(),
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(
    LocalAppColors provides colors,
    LocalAppSpacing provides spacing,
    LocalAppRadius provides radius,
    LocalAppShapes provides shapes,
    LocalAppBorders provides borders,
    LocalAppTypography provides typography,
    content = content,
  )
}
