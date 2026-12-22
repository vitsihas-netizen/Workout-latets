package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppThemeMode
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.WeightUnit
import com.example.ui.components.AppScreenHeader
import com.example.ui.components.SectionHeader
import com.example.ui.screens.tools.LiveNotificationsCard
import com.example.ui.screens.tools.NewMesocycleCard
import com.example.ui.screens.tools.OneRmPercentageCard
import com.example.ui.screens.tools.PlateToolLauncherCard
import com.example.ui.screens.tools.UnitsAndIntensityCard
import com.example.ui.viewmodel.MainDashboardState

@Composable
fun ToolsAndSettingsScreen(
  dashboard: MainDashboardState,
  onOpenPlateCalculator: (Double) -> Unit,
  onSetWeightUnit: (WeightUnit) -> Unit,
  onSetBarWeight: (Double, WeightUnit) -> Unit,
  onSetIntensityMode: (IntensityDisplayMode) -> Unit,
  onStartNewMesocycle: (String, PeriodizationModel, Int) -> Unit,
  modifier: Modifier = Modifier,
  bottomContentPadding: Dp = 16.dp,
  hasNotificationPermission: Boolean = true,
  canPostPromotedNotifications: Boolean = true,
  onSetLiveNotificationsEnabled: (Boolean) -> Unit = {},
  onRequestNotificationPermission: () -> Unit = {},
  onOpenPromotedNotificationSettings: () -> Unit = {},
  onSetNotificationTheme: (NotificationThemeStyle) -> Unit = {},
  onSetNotificationWeightStep: (Double, WeightUnit) -> Unit = { _, _ -> },
  onSetNotificationShowNextSets: (Boolean) -> Unit = {},
  onSetNotificationShowMuscleIcon: (Boolean) -> Unit = {},
  onSetNotificationUseCompactLiveChip: (Boolean) -> Unit = {},
  onSetRestPresets: (Int, Int) -> Unit = { _, _ -> },
  onSetThemeMode: (AppThemeMode) -> Unit = {},
) {
  val prefs = dashboard.prefs
  val unit = prefs.weightUnit
  val activeBar = if (unit == WeightUnit.KG) prefs.barWeightKg else prefs.barWeightLb
  val barPresets = if (unit == WeightUnit.KG) listOf(20.0, 15.0, 10.0) else listOf(45.0, 35.0, 25.0)

  var calcWeightInput by remember(unit) { mutableStateOf(if (unit == WeightUnit.KG) "100" else "225") }
  var calcRepsInput by remember { mutableStateOf("6") }

  var newMesoName by remember { mutableStateOf("Hypertrophy Block #2") }
  var newMesoWeeks by remember { mutableStateOf(6) }
  var newMesoModel by remember { mutableStateOf(PeriodizationModel.ACCUMULATING_WAVE) }
  var mesoLaunchedBanner by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("tools_lazy_column"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      AppScreenHeader(
        eyebrow = "GYM UTILITIES & SETTINGS",
        title = "Tools & Gym",
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    item {
      SectionHeader(
        title = "Calculators",
        subtitle = "Load plates accurately and estimate max strength",
      )
    }

    item {
      PlateToolLauncherCard(
        activeBar = activeBar,
        unit = unit,
        onOpenPlateCalculator = onOpenPlateCalculator,
      )
    }

    item {
      OneRmPercentageCard(
        unit = unit,
        calcWeightInput = calcWeightInput,
        calcRepsInput = calcRepsInput,
        onWeightInputChange = { calcWeightInput = it },
        onRepsInputChange = { calcRepsInput = it },
        onLoadInPlateCalc = onOpenPlateCalculator,
      )
    }

    item {
      SectionHeader(
        title = "Training Preferences",
        subtitle = "Default units, barbell, effort scale & rest timers",
      )
    }

    item {
      UnitsAndIntensityCard(
        unit = unit,
        activeBar = activeBar,
        barPresets = barPresets,
        intensityMode = prefs.intensityMode,
        onSetWeightUnit = onSetWeightUnit,
        onSetBarWeight = onSetBarWeight,
        onSetIntensityMode = onSetIntensityMode,
        compoundRestSec = prefs.defaultCompoundRestSec,
        isolationRestSec = prefs.defaultIsolationRestSec,
        onSetRestPresets = onSetRestPresets,
        themeMode = prefs.themeMode,
        onSetThemeMode = onSetThemeMode,
      )
    }

    item {
      SectionHeader(
        title = "Alerts & Program",
        subtitle = "Lock-screen controls and mesocycle blocks",
      )
    }

    item {
      LiveNotificationsCard(
        prefs = prefs,
        unit = unit,
        hasNotificationPermission = hasNotificationPermission,
        canPostPromotedNotifications = canPostPromotedNotifications,
        onSetLiveNotificationsEnabled = onSetLiveNotificationsEnabled,
        onRequestNotificationPermission = onRequestNotificationPermission,
        onOpenPromotedNotificationSettings = onOpenPromotedNotificationSettings,
        onSetNotificationTheme = onSetNotificationTheme,
        onSetNotificationWeightStep = onSetNotificationWeightStep,
        onSetNotificationShowNextSets = onSetNotificationShowNextSets,
        onSetNotificationShowMuscleIcon = onSetNotificationShowMuscleIcon,
        onSetNotificationUseCompactLiveChip = onSetNotificationUseCompactLiveChip,
      )
    }

    item {
      NewMesocycleCard(
        newMesoName = newMesoName,
        newMesoWeeks = newMesoWeeks,
        newMesoModel = newMesoModel,
        mesoLaunchedBanner = mesoLaunchedBanner,
        onNameChange = {
          newMesoName = it
          mesoLaunchedBanner = false
        },
        onSelectWeeks = { newMesoWeeks = it },
        onSelectModel = { newMesoModel = it },
        onLaunchMesocycle = {
          val resolvedName = newMesoName.trim().ifBlank { "Hypertrophy Block" }
          newMesoName = resolvedName
          onStartNewMesocycle(resolvedName, newMesoModel, newMesoWeeks)
          mesoLaunchedBanner = true
        },
      )
    }
  }
}
