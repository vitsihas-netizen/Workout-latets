package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.AppThemeMode
import com.example.domain.model.MuscleGroup
import com.example.domain.model.WorkoutDaySlot
import androidx.compose.material3.ButtonDefaults
import com.example.notifications.WorkoutLiveNotificationHelper
import com.example.ui.components.AppAlertDialog
import com.example.ui.components.AppDestructiveButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppTextButton
import com.example.ui.components.CreateCustomExerciseDialog
import com.example.ui.components.CyclePlannerSheet
import com.example.ui.components.ExerciseDetailSheet
import com.example.ui.components.ExerciseSwapSheet
import com.example.ui.components.GlossaryTopic
import com.example.ui.components.MuscleGroupHistorySheet
import com.example.ui.components.PlateCalculatorSheet
import com.example.ui.components.ProvideAppModalSheetHost
import com.example.ui.components.RestTimerBanner
import com.example.ui.components.TrainingGlossarySheet
import com.example.ui.components.WorkoutSessionDetailSheet
import com.example.ui.screens.ActiveLoggerScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AnatomyAtlasScreen
import com.example.ui.screens.CoachScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.ToolsAndSettingsScreen
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AnatomyFlowTheme
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDeepText
import com.example.ui.theme.DisplayNumericLarge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDeepText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.viewmodel.ExerciseSwapTarget
import com.example.ui.viewmodel.WorkoutViewModel
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow

const val ROUTE_TODAY = "today"
const val ROUTE_COACH = "coach"
const val ROUTE_ANATOMY = "anatomy"
const val ROUTE_ANALYTICS = "analytics"
const val ROUTE_TOOLS = "tools"

private data class BottomNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val TopTabs =
  listOf(
    BottomNavTab(ROUTE_COACH, "Coach", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    BottomNavTab(ROUTE_TODAY, "Today", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(
      ROUTE_ANATOMY,
      "Anatomy",
      Icons.Filled.AccessibilityNew,
      Icons.Outlined.AccessibilityNew,
    ),
    BottomNavTab(ROUTE_ANALYTICS, "Analytics", Icons.Filled.Analytics, Icons.Outlined.Analytics),
    BottomNavTab(ROUTE_TOOLS, "Tools", Icons.Filled.Build, Icons.Outlined.Build),
  )

class MainActivity : ComponentActivity() {
  private val openActiveLoggerTrigger = MutableStateFlow(0)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if (intent?.getBooleanExtra(WorkoutLiveNotificationHelper.EXTRA_OPEN_ACTIVE_LOGGER, false) == true) {
      openActiveLoggerTrigger.value += 1
    }
    setContent {
      val vm: WorkoutViewModel = viewModel(factory = WorkoutViewModel.factory(application))
      val dashboard by vm.dashboardState.collectAsStateWithLifecycle()
      val isDark =
        when (dashboard.prefs.themeMode) {
          AppThemeMode.SYSTEM -> isSystemInDarkTheme()
          AppThemeMode.LIGHT -> false
          AppThemeMode.DARK -> true
        }
      AnatomyFlowTheme(darkTheme = isDark) {
        val openLoggerSignal by openActiveLoggerTrigger.collectAsStateWithLifecycle()
        AnatomyFlowRoot(
          vm = vm,
          openLoggerSignal = openLoggerSignal,
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (intent.getBooleanExtra(WorkoutLiveNotificationHelper.EXTRA_OPEN_ACTIVE_LOGGER, false)) {
      openActiveLoggerTrigger.value += 1
    }
  }
}

@Composable
fun AnatomyFlowRoot(
  vm: WorkoutViewModel,
  openLoggerSignal: Int = 0,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current

  val dashboard by vm.dashboardState.collectAsStateWithLifecycle()
  val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()
  val restTimer by vm.restTimer.collectAsStateWithLifecycle()
  val liveNotificationDismissed by vm.liveNotificationDismissed.collectAsStateWithLifecycle()
  val plateSheet by vm.plateSheet.collectAsStateWithLifecycle()
  val exerciseDetail by vm.exerciseDetail.collectAsStateWithLifecycle()
  val finishSummary by vm.finishSummary.collectAsStateWithLifecycle()
  val selectedMuscleHistory by vm.selectedMuscleHistory.collectAsStateWithLifecycle()
  val selectedSessionDetail by vm.selectedSessionDetail.collectAsStateWithLifecycle()
  val glossaryTopic by vm.glossaryTopic.collectAsStateWithLifecycle()
  val coachState by vm.coachState.collectAsStateWithLifecycle()
  val cyclePlannerOpen by vm.cyclePlannerOpen.collectAsStateWithLifecycle()
  val exerciseSwapTarget by vm.exerciseSwapTarget.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_COACH

  var isLoggerExpanded by remember { mutableStateOf(false) }
  var anatomyFilter by remember { mutableStateOf<MuscleGroup?>(null) }
  var pendingReplaceWorkoutGroup by remember { mutableStateOf<MuscleGroup?>(null) }
  var pendingReplaceWorkoutSlot by remember { mutableStateOf<Pair<WorkoutDaySlot, Int?>?>(null) }
  var createCustomDialogGroup by remember { mutableStateOf<MuscleGroup?>(null) }
  var showCreateCustomDialog by remember { mutableStateOf(false) }

  var hasNotificationPermission by remember {
    mutableStateOf(WorkoutLiveNotificationHelper.hasPostNotificationsPermission(context))
  }
  var canPostPromoted by remember {
    mutableStateOf(WorkoutLiveNotificationHelper.canPostPromotedNotifications(context))
  }
  var askedPermissionInSession by remember { mutableStateOf(false) }
  var permissionDeniedOnce by remember { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted || WorkoutLiveNotificationHelper.hasPostNotificationsPermission(context)
      canPostPromoted = WorkoutLiveNotificationHelper.canPostPromotedNotifications(context)
      if (!granted) {
        permissionDeniedOnce = true
      } else {
        vm.syncLiveNotificationWithPermission()
      }
    }

  fun openAppNotificationSettings() {
    val intent =
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
      }
    runCatching { context.startActivity(intent) }.onFailure {
      val fallback =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", context.packageName, null)
        }
      runCatching { context.startActivity(fallback) }
    }
  }

  fun openPromotedNotificationSettings() {
    if (Build.VERSION.SDK_INT >= 36) {
      val intent =
        Intent("android.settings.MANAGE_APP_PROMOTED_NOTIFICATIONS").apply {
          putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
      val launched = runCatching { context.startActivity(intent) }.isSuccess
      if (!launched) openAppNotificationSettings()
    } else {
      openAppNotificationSettings()
    }
  }

  fun requestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      hasNotificationPermission = true
      vm.syncLiveNotificationWithPermission()
      return
    }
    if (WorkoutLiveNotificationHelper.hasPostNotificationsPermission(context)) {
      hasNotificationPermission = true
      vm.syncLiveNotificationWithPermission()
      return
    }
    val activity = context as? Activity
    val shouldShowRationale =
      activity != null &&
        ActivityCompat.shouldShowRequestPermissionRationale(
          activity,
          Manifest.permission.POST_NOTIFICATIONS,
        )
    if (permissionDeniedOnce && !shouldShowRationale) {
      openAppNotificationSettings()
    } else {
      askedPermissionInSession = true
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  fun maybePromptNotificationPermissionOnWorkoutStart() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      dashboard.prefs.liveNotificationsEnabled &&
      !hasNotificationPermission &&
      !askedPermissionInSession
    ) {
      askedPermissionInSession = true
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        vm.refreshClockIfDayChanged()
        val granted = WorkoutLiveNotificationHelper.hasPostNotificationsPermission(context)
        val prevGranted = hasNotificationPermission
        hasNotificationPermission = granted
        canPostPromoted = WorkoutLiveNotificationHelper.canPostPromotedNotifications(context)
        if (granted && !prevGranted) {
          vm.syncLiveNotificationWithPermission()
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(openLoggerSignal) {
    if (openLoggerSignal > 0 && activeWorkout != null) {
      isLoggerExpanded = true
    }
  }

  val haptics = LocalHapticFeedback.current

  fun navigateToTab(route: String) {
    if (currentRoute != route) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun requestStartWorkout(group: MuscleGroup) {
    if (activeWorkout != null) {
      pendingReplaceWorkoutGroup = group
    } else {
      vm.startWorkout(group)
      isLoggerExpanded = true
      maybePromptNotificationPermissionOnWorkoutStart()
    }
  }

  fun requestStartSlotWorkout(slot: WorkoutDaySlot, dayOfWeek: Int? = null) {
    val hasDayExercises =
      dayOfWeek != null && dashboard.prefs.exerciseIdsForDay(dayOfWeek).isNotEmpty()
    if (slot.isRestDay && !hasDayExercises) return
    if (activeWorkout != null) {
      pendingReplaceWorkoutSlot = slot to dayOfWeek
    } else {
      vm.startSlotWorkout(slot, dayOfWeek)
      isLoggerExpanded = true
      maybePromptNotificationPermissionOnWorkoutStart()
    }
  }

  ProvideAppModalSheetHost {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 720.dp

    Box(modifier = Modifier.fillMaxSize()) {
      Scaffold(
        containerColor = AlabasterBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
          if (!useRail && !(isLoggerExpanded && activeWorkout != null)) {
            Column {
              HorizontalDivider(thickness = 0.75.dp, color = HairlineOutline)
              NavigationBar(
                containerColor = PureCardSurface,
                tonalElevation = 0.dp,
              ) {
                TopTabs.forEach { tab ->
                  val selected = currentRoute == tab.route
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateToTab(tab.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    },
                    label = {
                      Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = CobaltPrimary,
                        selectedTextColor = CobaltPrimary,
                        indicatorColor = CobaltContainer,
                        unselectedIconColor = SlateSecondaryText,
                        unselectedTextColor = SlateSecondaryText,
                      ),
                    modifier = Modifier.testTag("nav_${tab.route}"),
                  )
                }
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useRail && !(isLoggerExpanded && activeWorkout != null)) {
            NavigationRail(
              containerColor = PureCardSurface,
              modifier = Modifier.statusBarsPadding(),
            ) {
              TopTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateToTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = CobaltPrimary,
                      selectedTextColor = CobaltPrimary,
                      indicatorColor = CobaltContainer,
                      unselectedIconColor = SlateSecondaryText,
                      unselectedTextColor = SlateSecondaryText,
                    ),
                  modifier = Modifier.testTag("nav_${tab.route}"),
                )
              }
            }
            VerticalDivider(thickness = 0.75.dp, color = HairlineOutline)
          }

          Box(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentAlignment = Alignment.TopCenter,
          ) {
            val tabBottomPadding by
              animateDpAsState(
                targetValue = if (restTimer.isVisible) 92.dp else 16.dp,
                animationSpec = tween(durationMillis = 150),
                label = "tabBottomPadding",
              )
            NavHost(
              navController = navController,
              startDestination = ROUTE_COACH,
              enterTransition = { EnterTransition.None },
              exitTransition = { ExitTransition.None },
              popEnterTransition = { EnterTransition.None },
              popExitTransition = { ExitTransition.None },
              modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
            ) {
              composable(ROUTE_TODAY) {
                TodayScreen(
                  dashboard = dashboard,
                  activeWorkout = activeWorkout,
                  onStartWorkout = { group -> requestStartWorkout(group) },
                  onResumeWorkout = { isLoggerExpanded = true },
                  onSelectModel = vm::updatePeriodizationModel,
                  onStepWeek = vm::stepMesocycleWeek,
                  onSetWeekOffset = vm::setInspectedWeekOffset,
                  onJumpToCurrentWeek = vm::jumpToCurrentWeek,
                  onJumpToDate = vm::jumpToDate,
                  onSetBlockStartWeeksAgo = vm::setBlockStartWeeksAgo,
                  onToggleManualDeload = vm::toggleManualDeload,
                  onSubmitReadiness = vm::submitReadiness,
                  onOpenAnatomyGroup = { group ->
                    anatomyFilter = group
                    navigateToTab(ROUTE_ANATOMY)
                  },
                  onOpenMuscleHistory = vm::openMuscleHistory,
                  onOpenSessionDetail = vm::openSessionDetail,
                  onOpenGlossary = vm::openGlossary,
                  bottomContentPadding = tabBottomPadding,
                  onOpenCyclePlanner = vm::openCyclePlanner,
                  onOpenCoach = { navigateToTab(ROUTE_COACH) },
                )
              }

              composable(ROUTE_COACH) {
                CoachScreen(
                  dashboard = dashboard,
                  coach = coachState,
                  activeWorkout = activeWorkout,
                  onSelectDay = vm::selectCoachDay,
                  onStartSlotWorkout = { slot, day -> requestStartSlotWorkout(slot, day) },
                  onSelectModel = vm::updatePeriodizationModel,
                  onStepWeek = vm::stepMesocycleWeek,
                  onSetWeekOffset = vm::setInspectedWeekOffset,
                  onJumpToCurrentWeek = vm::jumpToCurrentWeek,
                  onJumpToDate = vm::jumpToDate,
                  onSetBlockStartWeeksAgo = vm::setBlockStartWeeksAgo,
                  onToggleManualDeload = vm::toggleManualDeload,
                  onSubmitReadiness = vm::submitReadiness,
                  onSwapSlotExercise = { slot, oldId ->
                    val targetDay =
                      if (dashboard.prefs.slotForDayOfWeek(coachState.selectedDayOfWeek) == slot) {
                        coachState.selectedDayOfWeek
                      } else {
                        null
                      }
                    vm.openExerciseSwap(ExerciseSwapTarget.SlotPlan(slot, oldId, dayOfWeek = targetDay))
                  },
                  onOpenCyclePlanner = vm::openCyclePlanner,
                  onOpenSessionDetail = vm::openSessionDetail,
                  onOpenGlossary = vm::openGlossary,
                  onOpenExerciseDetail = vm::openExerciseDetail,
                  onOpenPlateCalculator = { w, bar, exId, exName ->
                    vm.openPlateSheet(w, bar, exId, exName)
                  },
                  onOpenFullLogger = { isLoggerExpanded = true },
                  onUpdateSetWeightDisplay = vm::updateSetWeightDisplay,
                  onUpdateSetReps = vm::updateSetReps,
                  onUpdateSetRir = vm::updateSetRir,
                  onUpdateSetTempo = vm::updateSetTempo,
                  onCycleSetType = vm::cycleSetType,
                  onToggleSetComplete = vm::toggleSetCompleted,
                  onAddSet = vm::addSetToExercise,
                  onRemoveSet = vm::removeSetFromExercise,
                  onApplyWarmupSuggestion = vm::applyRecommendedWarmups,
                  onDismissWarmupSuggestion = vm::dismissWarmupSuggestion,
                  onUpdateNotes = vm::updateSessionNotes,
                  onSwapActiveExercise = { oldId ->
                    vm.openExerciseSwap(ExerciseSwapTarget.ActiveSession(oldId))
                  },
                  onAddActiveExercise = {
                    vm.openExerciseSwap(ExerciseSwapTarget.ActiveSession(null))
                  },
                  onFinishWorkout = { vm.finishActiveWorkout() },
                  bottomContentPadding = tabBottomPadding,
                  isFullLoggerExpanded = isLoggerExpanded,
                )
              }

              composable(ROUTE_ANATOMY) {
                AnatomyAtlasScreen(
                  selectedGroup = anatomyFilter,
                  onSelectGroup = { anatomyFilter = it },
                  allLoggedSets = dashboard.allLoggedSets,
                  unit = dashboard.prefs.weightUnit,
                  onSelectExercise = vm::openExerciseDetail,
                  bottomContentPadding = tabBottomPadding,
                  customExercises = dashboard.prefs.customExercises,
                  onOpenCreateCustomExercise = {
                    createCustomDialogGroup = anatomyFilter ?: MuscleGroup.ABS
                    showCreateCustomDialog = true
                  },
                )
              }

              composable(ROUTE_ANALYTICS) {
                AnalyticsScreen(
                  dashboard = dashboard,
                  onDeleteSession = vm::deleteSession,
                  onOpenExerciseDetail = vm::openExerciseDetail,
                  onOpenMuscleHistory = vm::openMuscleHistory,
                  onOpenSessionDetail = vm::openSessionDetail,
                  onOpenGlossary = vm::openGlossary,
                  onStartFirstWorkout = { navigateToTab(ROUTE_COACH) },
                  bottomContentPadding = tabBottomPadding,
                )
              }

              composable(ROUTE_TOOLS) {
                ToolsAndSettingsScreen(
                  dashboard = dashboard,
                  onOpenPlateCalculator = { w -> vm.openPlateSheet(w) },
                  onSetWeightUnit = vm::setWeightUnit,
                  onSetBarWeight = vm::setBarWeight,
                  onSetIntensityMode = vm::setIntensityMode,
                  onStartNewMesocycle = vm::startNewMesocycle,
                  bottomContentPadding = tabBottomPadding,
                  hasNotificationPermission = hasNotificationPermission,
                  canPostPromotedNotifications = canPostPromoted,
                  onSetLiveNotificationsEnabled = vm::setLiveNotificationsEnabled,
                  onRequestNotificationPermission = ::requestNotificationPermission,
                  onOpenPromotedNotificationSettings = ::openPromotedNotificationSettings,
                  onSetNotificationTheme = vm::setNotificationTheme,
                  onSetNotificationWeightStep = vm::setNotificationWeightStep,
                  onSetNotificationShowNextSets = vm::setNotificationShowNextSets,
                  onSetNotificationShowMuscleIcon = vm::setNotificationShowMuscleIcon,
                  onSetNotificationUseCompactLiveChip = vm::setNotificationUseCompactLiveChip,
                  onSetRestPresets = vm::setRestPresets,
                  onSetThemeMode = vm::setThemeMode,
                )
              }
            }
          }
        }
      }

      // Active Workout Logger Full-Screen Overlay
      val runningSession = activeWorkout
      AnimatedVisibility(
        visible = isLoggerExpanded && runningSession != null,
        enter = fadeIn(animationSpec = tween(durationMillis = 150)),
        exit = fadeOut(animationSpec = tween(durationMillis = 120)),
      ) {
        if (runningSession != null) {
          ActiveLoggerScreen(
            workout = runningSession,
            prefs = dashboard.prefs,
            onNavigateBack = { isLoggerExpanded = false },
            onOpenExerciseDetail = vm::openExerciseDetail,
            onOpenPlateCalculator = { w, bar, exId, exName ->
              vm.openPlateSheet(w, bar, exId, exName)
            },
            onUpdateWeightDisplay = vm::updateSetWeightDisplay,
            onUpdateReps = vm::updateSetReps,
            onUpdateRir = vm::updateSetRir,
            onUpdateTempo = vm::updateSetTempo,
            onCycleSetType = vm::cycleSetType,
            onToggleSetComplete = vm::toggleSetCompleted,
            onAddSet = vm::addSetToExercise,
            onRemoveSet = vm::removeSetFromExercise,
            onApplyWarmupSuggestion = vm::applyRecommendedWarmups,
            onDismissWarmupSuggestion = vm::dismissWarmupSuggestion,
            onUpdateNotes = vm::updateSessionNotes,
            onFinishWorkout = {
              vm.finishActiveWorkout()
              isLoggerExpanded = false
            },
            onDiscardWorkout = {
              vm.discardActiveWorkout()
              isLoggerExpanded = false
            },
            onOpenGlossary = vm::openGlossary,
            isRestTimerVisible = restTimer.isVisible,
            isLiveNotificationActive =
              dashboard.prefs.liveNotificationsEnabled &&
                !liveNotificationDismissed &&
                hasNotificationPermission,
            onToggleLiveNotification = {
              if (!hasNotificationPermission) {
                requestNotificationPermission()
              } else {
                vm.toggleLiveNotificationForSession()
              }
            },
            onSwapExercise = { oldId ->
              vm.openExerciseSwap(ExerciseSwapTarget.ActiveSession(oldId))
            },
            onAddExercise = {
              vm.openExerciseSwap(ExerciseSwapTarget.ActiveSession(null))
            },
          )
        }
      }

      // Floating Smart Rest Timer Banner (persists across tabs & logger)
      val bottomOffset = if ((isLoggerExpanded && runningSession != null) || useRail) 16.dp else 88.dp
      RestTimerBanner(
        state = restTimer,
        onAdjustSeconds = vm::adjustRestTimer,
        onSkip = vm::skipRestTimer,
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = bottomOffset)
            .widthIn(max = 620.dp),
      )
    }
  }

  // Modal Plate & Warm-Up Calculator Sheet
  plateSheet?.let { config ->
    PlateCalculatorSheet(
      config = config,
      prefs = dashboard.prefs,
      onDismiss = vm::closePlateSheet,
      onInsertWarmups = vm::insertWarmupStepsIntoExercise,
      onSetPlatePairCount = vm::setPlatePairCount,
      onResetPlateInventory = vm::resetPlateInventory,
    )
  }

  // Modal Muscle Group History & Volume Landmark Sheet
  selectedMuscleHistory?.let { group ->
    val volStatus = dashboard.weeklyVolume.find { it.muscleGroup == group }
    MuscleGroupHistorySheet(
      muscleGroup = group,
      volumeStatus = volStatus,
      sessions = dashboard.sessions,
      allLoggedSets = dashboard.allLoggedSets,
      unit = dashboard.prefs.weightUnit,
      intensityMode = dashboard.prefs.intensityMode,
      onStartWorkout = {
        vm.closeMuscleHistory()
        requestStartWorkout(group)
      },
      onInspectCues = {
        vm.closeMuscleHistory()
        anatomyFilter = group
        navigateToTab(ROUTE_ANATOMY)
      },
      onOpenExerciseDetail = vm::openExerciseDetail,
      onOpenGlossary = { vm.openGlossary(GlossaryTopic.VOLUME_LANDMARKS) },
      onDismiss = vm::closeMuscleHistory,
    )
  }

  // Modal Workout Session Set-by-Set Detail Sheet
  selectedSessionDetail?.let { session ->
    val sessionSets = dashboard.allLoggedSets.filter { it.sessionId == session.id }
    WorkoutSessionDetailSheet(
      session = session,
      sessionSets = sessionSets,
      unit = dashboard.prefs.weightUnit,
      intensityMode = dashboard.prefs.intensityMode,
      onOpenExerciseDetail = vm::openExerciseDetail,
      onDismiss = vm::closeSessionDetail,
    )
  }

  // Modal Exercise Anatomy, Form Cues & Full History Sheet
  exerciseDetail?.let { ex ->
    val exHistory = dashboard.allLoggedSets.filter { it.exerciseId == ex.id }
    ExerciseDetailSheet(
      exercise = ex,
      historySets = exHistory,
      sessions = dashboard.sessions,
      unit = dashboard.prefs.weightUnit,
      intensityMode = dashboard.prefs.intensityMode,
      onSelectRelatedExercise = vm::openExerciseDetail,
      onDismiss = vm::closeExerciseDetail,
    )
  }

  // Weekly Cycle & Custom Exercise Planner Sheet
  if (cyclePlannerOpen) {
    CyclePlannerSheet(
      prefs = dashboard.prefs,
      initialDayOfWeek = coachState.selectedDayOfWeek,
      onSelectPreset = vm::setCyclePreset,
      onSetDaySlot = vm::setScheduleDaySlot,
      onToggleDayMixSlot = vm::toggleScheduleDayMixSlot,
      onOpenSwapInSlot = { day, slot, oldId ->
        vm.openExerciseSwap(ExerciseSwapTarget.SlotPlan(slot, oldId, dayOfWeek = day))
      },
      onRemoveExerciseFromSlot = { day, slot, id ->
        vm.removeExerciseFromSlot(slot, id, dayOfWeek = day)
      },
      onResetSlotExercises = { day, slot ->
        vm.resetSlotExercises(slot, dayOfWeek = day)
      },
      onStartSlotWorkout = { day, slot -> requestStartSlotWorkout(slot, day) },
      onDismiss = vm::closeCyclePlanner,
    )
  }

  // Searchable 140-Exercise Swap / Add Sheet
  exerciseSwapTarget?.let { target ->
    val oldExId =
      when (target) {
        is ExerciseSwapTarget.SlotPlan -> target.oldExerciseId
        is ExerciseSwapTarget.ActiveSession -> target.oldExerciseId
      }
    val replacingExercise = oldExId?.let { AnatomyCatalogSeed.byId(it) }
    val showSaveCycle =
      when (target) {
        is ExerciseSwapTarget.SlotPlan -> true
        is ExerciseSwapTarget.ActiveSession -> activeWorkout?.slot != null
      }
    val defaultSave =
      when (target) {
        is ExerciseSwapTarget.SlotPlan -> target.dayOfWeek != null || cyclePlannerOpen
        is ExerciseSwapTarget.ActiveSession -> activeWorkout?.slot != null
      }
    ExerciseSwapSheet(
      replacingExercise = replacingExercise,
      showSaveToCycleOption = showSaveCycle,
      defaultSaveToCycle = defaultSave,
      customExercises = dashboard.prefs.customExercises,
      onOpenCreateCustomExercise = { preferredGroup ->
        createCustomDialogGroup =
          preferredGroup ?: replacingExercise?.muscleGroup ?: coachState.selectedSlot.primaryMuscleGroup
        showCreateCustomDialog = true
      },
      onConfirmSelection = { newId, saveToCycle ->
        when (target) {
          is ExerciseSwapTarget.SlotPlan ->
            vm.swapExerciseInSlot(target.slot, target.oldExerciseId, newId, saveToCycle, target.dayOfWeek)
          is ExerciseSwapTarget.ActiveSession ->
            vm.swapExerciseInActiveWorkout(target.oldExerciseId, newId, saveToCycle)
        }
        vm.closeExerciseSwap()
      },
      onDismiss = vm::closeExerciseSwap,
    )
  }

  if (showCreateCustomDialog) {
    val activeTarget = exerciseSwapTarget
    CreateCustomExerciseDialog(
      initialMuscleGroup = createCustomDialogGroup,
      onSave = { name, group, equipment, muscles, sets, minRep, maxRep, isBarbell ->
        val created =
          vm.createCustomExercise(
            name = name,
            muscleGroup = group,
            equipment = equipment,
            primaryMuscles = muscles,
            baseSets = sets,
            repMin = minRep,
            repMax = maxRep,
            isBarbell = isBarbell,
          )
        showCreateCustomDialog = false
        when (activeTarget) {
          is ExerciseSwapTarget.SlotPlan -> {
            vm.swapExerciseInSlot(
              slot = activeTarget.slot,
              oldExerciseId = activeTarget.oldExerciseId,
              newExerciseId = created.id,
              saveToCyclePlan = true,
              dayOfWeek = activeTarget.dayOfWeek,
            )
            vm.closeExerciseSwap()
          }
          is ExerciseSwapTarget.ActiveSession -> {
            vm.swapExerciseInActiveWorkout(activeTarget.oldExerciseId, created.id, saveToCyclePlan = activeWorkout?.slot != null)
            vm.closeExerciseSwap()
          }
          null -> Unit
        }
      },
      onDismiss = { showCreateCustomDialog = false },
    )
  }

  // Beginner-Friendly Training Glossary Sheet (MV / MEV / MAV / MRV / RIR / Tempo)
  glossaryTopic?.let { topic ->
    TrainingGlossarySheet(
      initialTopic = topic,
      onDismiss = vm::closeGlossary,
    )
  }

  // Workout Completed Summary Dialog (Peak-End Rule)
  finishSummary?.let { summary ->
    val mins = summary.durationSeconds / 60
    val secs = summary.durationSeconds % 60
    val durationText = String.format(Locale.US, "%02d:%02d", mins, secs)
    val tonnageText =
      PlateAndWarmupCalculator.formatWeightFromKg(
        summary.totalTonnageKg,
        dashboard.prefs.weightUnit,
      )
    AppAlertDialog(
      onDismissRequest = vm::dismissFinishSummary,
      eyebrow = "Workout Complete",
      eyebrowColor = EmeraldSuccess,
      title = "${summary.muscleGroup.displayName} Saved",
      body = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              "TIME" to durationText,
              "SETS" to summary.totalSets.toString(),
            ).forEach { (label, value) ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftMistSurface,
                modifier = Modifier.weight(1f),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateSecondaryText,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = value,
                    style = DisplayNumericLarge,
                    color = SlatePrimaryText,
                    maxLines = 1,
                  )
                }
              }
            }
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmeraldContainer,
            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "TOTAL VOLUME MOVED",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldDeepText,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = tonnageText,
                style = DisplayNumericLarge,
                color = EmeraldDeepText,
                maxLines = 1,
              )
            }
          }
          if (summary.prCount > 0) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AmberContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = androidx.compose.material.icons.Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = AmberDeepText,
                  modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                  text = "${summary.prCount} new personal record${if (summary.prCount == 1) "" else "s"}!",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = AmberDeepText,
                  textAlign = TextAlign.Center,
                )
              }
            }
          } else {
            Text(
              text = "Logged to your weekly volume & progressive overload history.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      },
      confirmButton = {
        AppPrimaryButton(
          onClick = vm::dismissFinishSummary,
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Done")
        }
      },
    )
  }

  pendingReplaceWorkoutGroup?.let { nextGroup ->
    val activeName = activeWorkout?.sessionTitle ?: activeWorkout?.muscleGroup?.displayName ?: "current"
    AppAlertDialog(
      onDismissRequest = { pendingReplaceWorkoutGroup = null },
      eyebrow = "Active Workout",
      eyebrowColor = CrimsonDanger,
      title = "Replace Active Session?",
      body = {
        Text(
          text =
            "You have an active $activeName workout in progress. Starting ${nextGroup.displayName} will discard unlogged sets from the current session.",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateSecondaryText,
        )
      },
      dismissButton = {
        AppTextButton(onClick = { pendingReplaceWorkoutGroup = null }) {
          Text("Keep Active")
        }
      },
      confirmButton = {
        AppDestructiveButton(
          onClick = {
            pendingReplaceWorkoutGroup = null
            vm.startWorkout(nextGroup)
            isLoggerExpanded = true
            maybePromptNotificationPermissionOnWorkoutStart()
          },
        ) {
          Text("Start ${nextGroup.displayName}")
        }
      },
    )
  }

  pendingReplaceWorkoutSlot?.let { (nextSlot, nextDay) ->
    val activeName = activeWorkout?.sessionTitle ?: activeWorkout?.muscleGroup?.displayName ?: "current"
    AppAlertDialog(
      onDismissRequest = { pendingReplaceWorkoutSlot = null },
      eyebrow = "Active Workout",
      eyebrowColor = CrimsonDanger,
      title = "Replace Active Session?",
      body = {
        Text(
          text =
            "You have an active $activeName workout in progress. Starting ${nextSlot.displayName} will discard unlogged sets from the current session.",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateSecondaryText,
        )
      },
      dismissButton = {
        AppTextButton(onClick = { pendingReplaceWorkoutSlot = null }) {
          Text("Keep Active")
        }
      },
      confirmButton = {
        AppDestructiveButton(
          onClick = {
            pendingReplaceWorkoutSlot = null
            vm.startSlotWorkout(nextSlot, nextDay)
            isLoggerExpanded = true
            maybePromptNotificationPermissionOnWorkoutStart()
          },
        ) {
          Text("Start ${nextSlot.shortTag}")
        }
      },
    )
  }
  }
}
