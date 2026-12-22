package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.domain.model.MuscleGroup

internal var isAppDarkMode by mutableStateOf(false)

// Apple HIG Grouped Palette (Light & Obsidian Dark) + Hairline Precision Borders
val AlabasterBackground: Color
  get() = if (isAppDarkMode) Color(0xFF0B0E14) else Color(0xFFF2F2F7)
val PureCardSurface: Color
  get() = if (isAppDarkMode) Color(0xFF151B26) else Color(0xFFFFFFFF)
val SoftMistSurface: Color
  get() = if (isAppDarkMode) Color(0xFF1E2635) else Color(0xFFEBEFF5)
val TableHeaderSurface: Color
  get() = if (isAppDarkMode) Color(0xFF1A2230) else Color(0xFFE5EAF2)
val HairlineOutline: Color
  get() = if (isAppDarkMode) Color(0xFF2A3447) else Color(0xFFD1D8E3)
val TableGridLine: Color
  get() = if (isAppDarkMode) Color(0xFF242E40) else Color(0xFFD5DCE6)
val InkBorder: Color
  get() = if (isAppDarkMode) Color(0xFF64748B) else Color(0xFF475569)
val OnAccentLight = Color(0xFFFFFFFF)
val DarkInkContrast = Color(0xFF0F172A)
val SwitchOffTrack: Color
  get() = if (isAppDarkMode) Color(0xFF334155) else Color(0xFFD1D5DB)

// High-Contrast Obsidian Hero Surfaces & Gradients
val ObsidianSurface: Color
  get() = if (isAppDarkMode) Color(0xFF222D40) else Color(0xFF10141E)
val ObsidianHeroTop: Color
  get() = if (isAppDarkMode) Color(0xFF141C2B) else Color(0xFF111827)
val ObsidianHeroMid: Color
  get() = if (isAppDarkMode) Color(0xFF1B2538) else Color(0xFF172133)
val ObsidianHeroBottom = Color(0xFF0F172A)
val ObsidianElevated = Color(0xFF1A2130)
val ObsidianButtonDark = Color(0xFF1E293B)
val ObsidianBorder = Color(0xFF283145)
val ObsidianStrongBorder = Color(0xFF334155)
val ObsidianMutedText = Color(0xFF94A3B8)
val ObsidianSubtleText = Color(0xFFCBD5E1)
val ObsidianChipBg = Color(0xFF1E3A8A)
val ObsidianDeloadBg = Color(0xFF451A03)

// Brand & Semantic Accents
val CobaltPrimary: Color
  get() = if (isAppDarkMode) Color(0xFF3B82F6) else Color(0xFF2563EB)
val CobaltBright = Color(0xFF3B82F6)
val CobaltSoft = Color(0xFF60A5FA)
val CobaltMist = Color(0xFF93C5FD)
val CobaltContainer: Color
  get() = if (isAppDarkMode) Color(0xFF152544) else Color(0xFFEFF6FF)
val CobaltRestPill: Color
  get() = if (isAppDarkMode) Color(0xFF1C325C) else Color(0xFFDBEAFE)
val ObsidianAccent = CobaltSoft

val CrimsonAnatomy: Color
  get() = if (isAppDarkMode) Color(0xFFFB7185) else Color(0xFFE11D48)
val CrimsonRoseSoft = Color(0xFFFB7185)
val CrimsonRoseLight = Color(0xFFFDA4AF)
val CrimsonAlertBright = Color(0xFFF43F5E)
val CrimsonContainer: Color
  get() = if (isAppDarkMode) Color(0xFF33111C) else Color(0xFFFFF1F2)
val CrimsonDanger: Color
  get() = if (isAppDarkMode) Color(0xFFF87171) else Color(0xFFDC2626)
val DestructiveContainer: Color
  get() = if (isAppDarkMode) Color(0xFF33111C) else Color(0xFFFEF2F2)

val EmeraldSuccess: Color
  get() = if (isAppDarkMode) Color(0xFF10B981) else Color(0xFF059669)
val EmeraldDeepText: Color
  get() = if (isAppDarkMode) Color(0xFF34D399) else Color(0xFF047857)
val EmeraldBright = Color(0xFF10B981)
val EmeraldSoft = Color(0xFF34D399)
val EmeraldSoftTint = Color(0xFF6EE7B7)
val EmeraldContainer: Color
  get() = if (isAppDarkMode) Color(0xFF072A20) else Color(0xFFECFDF5)

val AmberWarning: Color
  get() = if (isAppDarkMode) Color(0xFFF59E0B) else Color(0xFFD97706)
val AmberBright = Color(0xFFFBBF24)
val AmberMid = Color(0xFFF59E0B)
val AmberWarmText = Color(0xFFFDE68A)
val AmberDeepText: Color
  get() = if (isAppDarkMode) Color(0xFFFBBF24) else Color(0xFFB45309)
val AmberContainer: Color
  get() = if (isAppDarkMode) Color(0xFF2D1E07) else Color(0xFFFFFBEB)
val AmberHighlightPill: Color
  get() = if (isAppDarkMode) Color(0xFF3D280A) else Color(0xFFFEF3C7)

val IndigoAccent: Color
  get() = if (isAppDarkMode) Color(0xFF818CF8) else Color(0xFF6366F1)
val IndigoContainer: Color
  get() = if (isAppDarkMode) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)

val TealBack: Color
  get() = if (isAppDarkMode) Color(0xFF2DD4BF) else Color(0xFF0D9488)
val TealContainer: Color
  get() = if (isAppDarkMode) Color(0xFF072B2A) else Color(0xFFF0FDFA)

// Typography Hierarchy
val SlatePrimaryText: Color
  get() = if (isAppDarkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
val SlateSecondaryText: Color
  get() = if (isAppDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
val TertiaryText: Color
  get() = if (isAppDarkMode) Color(0xFF7B8CA3) else Color(0xFF64748B)
val MutedCaptionText: Color
  get() = if (isAppDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8)

// Anatomy Heatmap & Silhouette Canvas Palette
object AnatomyPalette {
  val StageTop = Color(0xFF0C111B)
  val StageBottom = Color(0xFF141D2E)
  val StageBorder = Color(0xFF28344B)
  val CardSurface = Color(0xFF1A2436)
  val ToggleContainer = Color(0xFF192234)
  val ToggleSelected = Color(0xFF2D3C59)
  val ClearChipBg = Color(0xFF26334A)
  val MutedText = Color(0xFF94A3B8)
  val SubtleText = Color(0xFFCBD5E1)

  val BodyBaseTop = Color(0xFF222D40)
  val BodyBaseBottom = Color(0xFF182130)
  val BodyRimStroke = Color(0xFF3A4964)
  val LandmarkLine = Color(0xFF475775)
  val InactiveMuscleFill = Color(0xFF232E42)
  val InactiveMuscleSeam = Color(0xFF32405A)

  val PrimaryBright = Color(0xFFFF4D6D)
  val PrimaryCore = Color(0xFFFF2D55)
  val PrimaryDeep = Color(0xFFBE123C)
  val PrimaryRim = Color(0xFFFF9EB0)

  val SecondaryBright = Color(0xFFFFB703)
  val SecondaryCore = Color(0xFFFF9F0A)
  val SecondaryDeep = Color(0xFFD97706)
  val SecondaryRim = Color(0xFFFDE68A)

  val FocusCyan = Color(0xFF38BDF8)
  val FocusCyanMid = Color(0xFF0284C7)
  val FocusCyanDeep = Color(0xFF0369A1)
  val FocusCyanRim = Color(0xFFBAE6FD)
}

// Calendar Tile & Strip Tokens (Obsidian Hero + Sheet Calendar)
object CalendarPalette {
  val OptimalSurfaceDark = Color(0xFF0A2920)
  val OptimalSurfaceLight = Color(0xFFECFDF5)
  val FatiguedSurfaceDark = Color(0xFF2B1E08)
  val FatiguedSurfaceLight = Color(0xFFFFFBEB)
  val TodaySurfaceDark = Color(0xFF172542)
  val MissedSurfaceDark = Color(0xFF231319)
  val RestSurfaceDark = Color(0xFF2C111B)
  val MissedBorderDark = Color(0xFF64748B)
  val UpcomingSurfaceDark = Color(0xFF141B29)
  val NeutralSurfaceLight = Color(0xFFF1F5F9)
  val RestLightSurface = Color(0xFFE2E8F0)
}

// Live Notification Lock-Screen Preview Tokens
object NotificationPreviewPalette {
  val ObsidianBg = Color(0xFF0F172A)
  val ObsidianSurface = Color(0xFF1E293B)
  val ObsidianBtn = Color(0xFF3B4963)
  val CrimsonBg = Color(0xFF18181B)
  val CrimsonSurface = Color(0xFF27272A)
  val CrimsonBtn = Color(0xFF3F3F46)
  val CrimsonSwatch = Color(0xFF9F1239)
  val EmeraldBg = Color(0xFF052E16)
  val EmeraldSurface = Color(0xFF064E3B)
  val EmeraldBtn = Color(0xFF047857)
  val EmeraldText = Color(0xFFA7F3D0)
}

// IWF / IPF Olympic Plate Colors
val PlateRed25 = Color(0xFFE53935)
val PlateBlue20 = Color(0xFF1E88E5)
val PlateYellow15 = Color(0xFFFBC02D)
val PlateGreen10 = Color(0xFF43A047)
val PlateWhite5 = Color(0xFFF8FAFC)
val PlateBlack2_5 = Color(0xFF1E293B)
val PlateSilver1_25 = Color(0xFF94A3B8)
val BarbellChrome = Color(0xFFCBD5E1)
val BarbellSleeveShadow = Color(0xFF94A3B8)

data class MuscleAccentPalette(
  val primary: Color,
  val container: Color,
)

fun MuscleGroup.accentPalette(): MuscleAccentPalette =
  when (this) {
    MuscleGroup.SHOULDERS -> MuscleAccentPalette(CobaltPrimary, CobaltContainer)
    MuscleGroup.ARMS -> MuscleAccentPalette(IndigoAccent, IndigoContainer)
    MuscleGroup.BACK -> MuscleAccentPalette(TealBack, TealContainer)
    MuscleGroup.CHEST -> MuscleAccentPalette(CrimsonAnatomy, CrimsonContainer)
    MuscleGroup.ABS -> MuscleAccentPalette(AmberWarning, AmberContainer)
    MuscleGroup.LEGS -> MuscleAccentPalette(EmeraldSuccess, EmeraldContainer)
  }
