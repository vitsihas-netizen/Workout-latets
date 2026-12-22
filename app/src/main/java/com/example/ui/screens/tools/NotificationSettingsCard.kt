package com.example.ui.screens.tools

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EquipmentPreferences
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.WeightUnit
import com.example.notifications.NotificationThemeResolver
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppDesignTokens
import com.example.ui.components.AppInfoBanner
import com.example.ui.components.AppOutlinedActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppSwitch
import com.example.ui.components.AppTableSelector
import com.example.ui.components.BentoCard
import com.example.ui.components.MetricPill
import com.example.ui.components.MuscleGroupGlyph
import com.example.ui.components.TableSelectorOption
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonAnatomy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NotificationPreviewPalette
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import kotlin.math.abs

@Composable
fun LiveNotificationsCard(
  prefs: EquipmentPreferences,
  unit: WeightUnit,
  hasNotificationPermission: Boolean,
  canPostPromotedNotifications: Boolean,
  onSetLiveNotificationsEnabled: (Boolean) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onOpenPromotedNotificationSettings: () -> Unit,
  onSetNotificationTheme: (NotificationThemeStyle) -> Unit,
  onSetNotificationWeightStep: (Double, WeightUnit) -> Unit,
  onSetNotificationShowNextSets: (Boolean) -> Unit,
  onSetNotificationShowMuscleIcon: (Boolean) -> Unit,
  onSetNotificationUseCompactLiveChip: (Boolean) -> Unit,
) {
  BentoCard {
    val enabled = prefs.liveNotificationsEnabled
    val statusLabel: String
    val statusBg: Color
    val statusFg: Color
    when {
      !enabled -> {
        statusLabel = "OFF"
        statusBg = SoftMistSurface
        statusFg = SlateSecondaryText
      }
      !hasNotificationPermission -> {
        statusLabel = "PERMISSION NEEDED"
        statusBg = AmberContainer
        statusFg = AmberDeepText
      }
      else -> {
        statusLabel = "ENABLED"
        statusBg = EmeraldContainer
        statusFg = EmeraldDeepText
      }
    }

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
          imageVector =
            if (enabled && hasNotificationPermission) Icons.Default.NotificationsActive
            else Icons.Default.NotificationsOff,
          contentDescription = null,
          tint = if (enabled && hasNotificationPermission) CobaltPrimary else SlateSecondaryText,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Live Notifications",
          style = MaterialTheme.typography.titleMedium,
          color = SlatePrimaryText,
        )
      }
      MetricPill(
        text = statusLabel,
        containerColor = statusBg,
        contentColor = statusFg,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
        Text(
          text = "Interactive Lock Screen & Live Console",
          style = MaterialTheme.typography.titleSmall,
          color = SlatePrimaryText,
        )
        Text(
          text =
            "Adjust weight, reps, RIR, and warm-ups, see your next 3 sets, and log sets straight from the lock screen.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
        )
      }
      AppSwitch(
        checked = enabled,
        onCheckedChange = { next ->
          onSetLiveNotificationsEnabled(next)
          if (next && !hasNotificationPermission) {
            onRequestNotificationPermission()
          }
        },
        checkedTrackColor = CobaltPrimary,
        modifier = Modifier.testTag("live_notifications_switch"),
      )
    }

    if (enabled) {
      Spacer(modifier = Modifier.height(12.dp))
      NotificationLockScreenPreviewCard(
        theme = prefs.notificationTheme,
        unit = unit,
        weightStep = if (unit == WeightUnit.KG) prefs.notificationWeightStepKg else prefs.notificationWeightStepLb,
        showNextSets = prefs.notificationShowNextSets,
        showMuscleIcon = prefs.notificationShowMuscleIcon,
      )

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Notification Color Theme",
        style = MaterialTheme.typography.labelMedium,
        color = SlateSecondaryText,
      )
      Spacer(modifier = Modifier.height(6.dp))
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(NotificationThemeStyle.entries) { themeOption ->
          val selected = prefs.notificationTheme == themeOption
          val swatchColor =
            when (themeOption) {
              NotificationThemeStyle.OBSIDIAN_PRO -> ObsidianSurface
              NotificationThemeStyle.AUTO_MUSCLE -> CrimsonAnatomy
              NotificationThemeStyle.COBALT_STUDIO -> CobaltPrimary
              NotificationThemeStyle.CRIMSON_IRON -> NotificationPreviewPalette.CrimsonSwatch
              NotificationThemeStyle.EMERALD_PULSE -> EmeraldSuccess
            }
          AppChoiceChip(
            label = themeOption.displayName,
            selected = selected,
            onClick = { onSetNotificationTheme(themeOption) },
            leadingSwatchColor = swatchColor,
            containerColor = SoftMistSurface,
            selectedContainerColor = ObsidianSurface,
            contentColor = SlatePrimaryText,
            selectedContentColor = OnAccentLight,
            selectedBorderColor = CobaltPrimary,
            modifier = Modifier.testTag("notif_theme_${themeOption.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Lock Screen −/+ Weight Step",
        style = MaterialTheme.typography.labelMedium,
        color = SlateSecondaryText,
      )
      Spacer(modifier = Modifier.height(6.dp))
      val stepPresets = if (unit == WeightUnit.KG) listOf(1.25, 2.5, 5.0) else listOf(2.5, 5.0, 10.0)
      val activeStep = if (unit == WeightUnit.KG) prefs.notificationWeightStepKg else prefs.notificationWeightStepLb
      val matchedStep = stepPresets.firstOrNull { abs(activeStep - it) < 0.01 } ?: activeStep
      AppTableSelector(
        options =
          stepPresets.map { stepVal ->
            TableSelectorOption(
              value = stepVal,
              label = "±${PlateAndWarmupCalculator.formatNumber(stepVal)} ${unit.symbol}",
            )
          },
        selected = matchedStep,
        onSelect = { stepVal -> onSetNotificationWeightStep(stepVal, unit) },
        selectedContainerColor = ObsidianSurface,
        labelTextStyle = NumericTabularSmall,
      )

      Spacer(modifier = Modifier.height(8.dp))
      NotificationPreferenceToggleRow(
        title = "Show Next 3 Sets Queue",
        subtitle = "Preview & tap upcoming sets right inside the card",
        checked = prefs.notificationShowNextSets,
        onCheckedChange = onSetNotificationShowNextSets,
        testTag = "notif_show_next_sets_switch",
      )
      NotificationPreferenceToggleRow(
        title = "Show Muscle Group Icon Badge",
        subtitle = "Display live progress ring & anatomical glyph icon",
        checked = prefs.notificationShowMuscleIcon,
        onCheckedChange = onSetNotificationShowMuscleIcon,
        testTag = "notif_show_icon_switch",
      )
      if (Build.VERSION.SDK_INT >= 36) {
        NotificationPreferenceToggleRow(
          title = "Compact Status Chip Mode (Android 16)",
          subtitle = "Use minimal status chip instead of the full interactive lock-screen card",
          checked = prefs.notificationUseCompactLiveChip,
          onCheckedChange = onSetNotificationUseCompactLiveChip,
          testTag = "notif_compact_chip_switch",
        )
      }
    }

    if (enabled && !hasNotificationPermission) {
      Spacer(modifier = Modifier.height(10.dp))
      AppInfoBanner(
        containerColor = AmberContainer.copy(alpha = 0.6f),
        borderColor = AmberWarning.copy(alpha = 0.35f),
        cornerRadius = AppDesignTokens.ControlCornerRadius,
        contentPadding = PaddingValues(12.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "Notification permission is required to show your live rest countdown and lock screen workout card.",
            style = MaterialTheme.typography.bodySmall,
            color = SlatePrimaryText,
          )
          Spacer(modifier = Modifier.height(8.dp))
          AppPrimaryButton(
            onClick = onRequestNotificationPermission,
            colors = ButtonDefaults.buttonColors(containerColor = AmberDeepText, contentColor = OnAccentLight),
            modifier = Modifier.testTag("grant_notifications_btn"),
          ) {
            Text("Allow Live Notifications", color = OnAccentLight)
          }
        }
      }
    } else if (enabled && hasNotificationPermission && Build.VERSION.SDK_INT >= 36 && prefs.notificationUseCompactLiveChip && !canPostPromotedNotifications) {
      Spacer(modifier = Modifier.height(10.dp))
      AppOutlinedActionButton(
        onClick = onOpenPromotedNotificationSettings,
        borderColor = CobaltPrimary,
        contentColor = CobaltPrimary,
        modifier = Modifier.fillMaxWidth().testTag("promoted_settings_btn"),
      ) {
        Text("Enable Status Bar Live Chip in Settings")
      }
    }
  }
}

@Composable
private fun NotificationPreferenceToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = SlatePrimaryText,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = SlateSecondaryText,
      )
    }
    AppSwitch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      checkedTrackColor = CobaltPrimary,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun NotificationLockScreenPreviewCard(
  theme: NotificationThemeStyle,
  unit: WeightUnit,
  weightStep: Double,
  showNextSets: Boolean,
  showMuscleIcon: Boolean,
) {
  val palette =
    NotificationThemeResolver.resolve(
      theme = theme,
      muscleGroup = MuscleGroup.CHEST,
      isResting = false,
    )
  val cardBg = Color(palette.cardBg)
  val editorBg = Color(palette.editorBg)
  val stepperBg = Color(palette.stepperBg)
  val stepperBtnBg = Color(palette.stepperBtnBg)
  val primaryText = Color(palette.primaryText)
  val secondaryText = Color(palette.secondaryText)
  val accentColor = Color(palette.accentColor)
  val ctaBg = Color(palette.ctaBg)
  val ctaText = Color(palette.ctaText)
  val warmupBg = Color(palette.warmupPillBg)
  val warmupText = Color(palette.warmupPillText)
  val rirBg = Color(palette.rirPillBg)
  val rirText = Color(palette.rirPillText)

  val baseW = if (unit == WeightUnit.KG) 80.0 else 185.0
  val stepText = PlateAndWarmupCalculator.formatNumber(weightStep)
  val wText = "${PlateAndWarmupCalculator.formatNumber(baseW)} ${unit.symbol}"

  Surface(
    shape = AppDesignTokens.InsetCardShape,
    color = cardBg,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("notif_preview_card"),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showMuscleIcon) {
          MuscleGroupGlyph(muscleGroup = MuscleGroup.CHEST, boxSize = 24.dp)
          Spacer(modifier = Modifier.width(6.dp))
        }
        Surface(shape = AppDesignTokens.MicroShape, color = stepperBtnBg) {
          Text(
            text = "‹",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = primaryText,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Incline Barbell Press",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = primaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Surface(shape = AppDesignTokens.MicroShape, color = stepperBtnBg) {
          Text(
            text = "›",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = primaryText,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Set 2/4 • 1,240 ${unit.symbol}",
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
          color = secondaryText,
          maxLines = 1,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(3.dp)
            .clip(AppDesignTokens.PillShape)
            .background(secondaryText.copy(alpha = 0.25f)),
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth(0.32f)
              .height(3.dp)
              .clip(AppDesignTokens.PillShape)
              .background(accentColor),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = AppDesignTokens.ControlShape,
        color = editorBg,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.weight(1f, fill = false),
            ) {
              Surface(shape = AppDesignTokens.PillShape, color = accentColor) {
                Text(
                  text = "WORK",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                  color = OnAccentLight,
                  maxLines = 1,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
              }
              Surface(shape = AppDesignTokens.PillShape, color = rirBg) {
                Text(
                  text = "2 RIR",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                  color = rirText,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Surface(shape = AppDesignTokens.PillShape, color = warmupBg) {
                Text(
                  text = "+Warm",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                  color = warmupText,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
              }
            }
            Surface(shape = AppDesignTokens.PillShape, color = ctaBg) {
              Text(
                text = "✓ LOG",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = ctaText,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = AppDesignTokens.BadgeShape,
              color = stepperBg,
              modifier = Modifier.weight(1.15f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Surface(shape = AppDesignTokens.MicroShape, color = stepperBtnBg) {
                  Text(
                    text = "−$stepText",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = primaryText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  )
                }
                Text(
                  text = wText,
                  style = NumericTabularSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                  color = primaryText,
                  maxLines = 1,
                )
                Surface(shape = AppDesignTokens.MicroShape, color = stepperBtnBg) {
                  Text(
                    text = "+$stepText",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = primaryText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  )
                }
              }
            }
            Surface(
              shape = AppDesignTokens.BadgeShape,
              color = stepperBg,
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Surface(shape = AppDesignTokens.MicroShape, color = stepperBtnBg) {
                  Text(
                    text = "−",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = primaryText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
                Text(
                  text = "8 reps",
                  style = NumericTabularSmall.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
                  color = primaryText,
                  maxLines = 1,
                )
                Surface(shape = AppDesignTokens.MicroShape, color = stepperBtnBg) {
                  Text(
                    text = "+",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = primaryText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
          }
        }
      }

      if (showNextSets) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(shape = AppDesignTokens.BadgeShape, color = stepperBtnBg) {
            Text(
              text = "‹",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = primaryText,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp),
            )
          }
          listOf(
            Triple("✓S1", ctaBg, "Logged" to "$wText × 8"),
            Triple("S3", accentColor, "2 RIR" to "$wText × 8"),
            Triple("S1", accentColor, "Cable Fly" to "15 ${unit.symbol} × 12"),
          ).forEach { (badge, badgeColor, texts) ->
            Surface(
              shape = AppDesignTokens.BadgeShape,
              color = editorBg,
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(shape = AppDesignTokens.PillShape, color = badgeColor) {
                    Text(
                      text = badge,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                      color = OnAccentLight,
                      modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                  }
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = texts.first,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = texts.second,
                  style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                  color = primaryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          Surface(shape = AppDesignTokens.BadgeShape, color = stepperBtnBg) {
            Text(
              text = "›",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = primaryText,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp),
            )
          }
        }
      }
    }
  }
}
