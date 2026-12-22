package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.MuscleGroup
import com.example.domain.model.SetType
import com.example.ui.components.AppHeaderActionButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppScreenHeader
import com.example.ui.components.BentoCard
import com.example.ui.components.GlossaryTopic
import com.example.ui.components.SectionHeader
import com.example.ui.screens.analytics.AnalyticsKpiSummaryTable
import com.example.ui.screens.analytics.DeleteSessionDialog
import com.example.ui.screens.analytics.E1RmTrendCard
import com.example.ui.screens.analytics.SessionHistoryCard
import com.example.ui.screens.analytics.WeeklyVolumeLandmarksTable
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.viewmodel.MainDashboardState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SessionDateTimeFormatter: DateTimeFormatter =
  DateTimeFormatter.ofPattern("MMM d • HH:mm", Locale.US)

private fun formatSessionTimestamp(epochMillis: Long): String =
  Instant.ofEpochMilli(epochMillis)
    .atZone(ZoneId.systemDefault())
    .format(SessionDateTimeFormatter)

@Composable
fun AnalyticsScreen(
  dashboard: MainDashboardState,
  onDeleteSession: (Long) -> Unit,
  onOpenExerciseDetail: (ExerciseDefinition) -> Unit,
  onOpenMuscleHistory: (MuscleGroup) -> Unit,
  onOpenSessionDetail: (WorkoutSessionEntity) -> Unit,
  onOpenGlossary: (GlossaryTopic) -> Unit,
  onStartFirstWorkout: () -> Unit = {},
  modifier: Modifier = Modifier,
  bottomContentPadding: Dp = 16.dp,
) {
  val unit = dashboard.prefs.weightUnit
  val workingSets =
    remember(dashboard.allLoggedSets) {
      dashboard.allLoggedSets.filter { it.completed && it.setType != SetType.WARMUP && it.estimated1RmKg > 0.0 }
    }
  val loggedExerciseIds = remember(workingSets) { workingSets.map { it.exerciseId }.distinct() }
  val candidateExercises =
    remember(loggedExerciseIds) {
      if (loggedExerciseIds.isNotEmpty()) {
        loggedExerciseIds.mapNotNull { AnatomyCatalogSeed.byId(it) }
      } else {
        listOfNotNull(
          AnatomyCatalogSeed.byId("lg_squats"),
          AnatomyCatalogSeed.byId("bk_deadlifts"),
          AnatomyCatalogSeed.byId("ch_flat_db_press"),
          AnatomyCatalogSeed.byId("sh_shoulder_press"),
        )
      }
    }

  // Preserve the user's selected chart exercise across live DB emissions unless it disappeared from candidates.
  var selectedExerciseId by rememberSaveable {
    mutableStateOf(candidateExercises.firstOrNull()?.id ?: "lg_squats")
  }
  LaunchedEffect(candidateExercises) {
    if (candidateExercises.isNotEmpty() && candidateExercises.none { it.id == selectedExerciseId }) {
      selectedExerciseId = candidateExercises.first().id
    }
  }
  val selectedExercise = remember(selectedExerciseId) { AnatomyCatalogSeed.byId(selectedExerciseId) }
  val selectedSets =
    remember(workingSets, selectedExerciseId) {
      workingSets.filter { it.exerciseId == selectedExerciseId }.sortedBy { it.loggedAt }
    }
  val bestE1Rm = selectedSets.maxOfOrNull { it.estimated1RmKg } ?: 0.0
  val totalPrs = workingSets.count { it.isPr }

  var pendingDeleteSession by remember { mutableStateOf<WorkoutSessionEntity?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      AppScreenHeader(
        eyebrow = "PERFORMANCE & LANDMARKS",
        title = "Analytics",
        modifier = Modifier.padding(top = 4.dp),
        trailing = {
          AppHeaderActionButton(
            label = "MEV / MRV",
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            onClick = { onOpenGlossary(GlossaryTopic.VOLUME_LANDMARKS) },
          )
        },
      )
    }

    item {
      AnalyticsKpiSummaryTable(
        sessionsCount = dashboard.sessions.size,
        workingSetsCount = workingSets.size,
        totalPrs = totalPrs,
      )
    }

    item {
      E1RmTrendCard(
        candidateExercises = candidateExercises,
        selectedExerciseId = selectedExerciseId,
        selectedExercise = selectedExercise,
        selectedSets = selectedSets,
        bestE1Rm = bestE1Rm,
        unit = unit,
        intensityMode = dashboard.prefs.intensityMode,
        onSelectExerciseId = { selectedExerciseId = it },
        onOpenExerciseDetail = onOpenExerciseDetail,
      )
    }

    item {
      SectionHeader(
        title = "Weekly Volume Landmarks",
        subtitle = "Active Week • Tap any muscle for history & targets",
      )
    }

    item {
      WeeklyVolumeLandmarksTable(
        weeklyVolume = dashboard.weeklyVolume,
        onOpenMuscleHistory = onOpenMuscleHistory,
      )
    }

    item {
      SectionHeader(
        title = "Session History",
        subtitle = "Tap any session to see every exercise & set",
      )
    }

    if (dashboard.sessions.isEmpty()) {
      item {
        BentoCard {
          Text(
            text = "No workouts saved yet",
            style = MaterialTheme.typography.titleSmall,
            color = SlatePrimaryText,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Finish your first session to unlock strength trends, PR tracking, and weekly volume insights.",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSecondaryText,
          )
          Spacer(modifier = Modifier.height(10.dp))
          AppPrimaryButton(
            onClick = onStartFirstWorkout,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("Go to Today's Workout")
          }
        }
      }
    } else {
      items(dashboard.sessions, key = { it.id }) { session ->
        val setCount =
          remember(dashboard.allLoggedSets, session.id) {
            dashboard.allLoggedSets.count { it.sessionId == session.id && it.completed }
          }
        SessionHistoryCard(
          session = session,
          setCount = setCount,
          formattedDate = formatSessionTimestamp(session.endedAt),
          unit = unit,
          onOpenDetail = { onOpenSessionDetail(session) },
          onRequestDelete = { pendingDeleteSession = session },
        )
      }
    }
  }

  pendingDeleteSession?.let { target ->
    DeleteSessionDialog(
      session = target,
      formattedDate = formatSessionTimestamp(target.endedAt),
      onConfirmDelete = {
        onDeleteSession(target.id)
        pendingDeleteSession = null
      },
      onDismiss = { pendingDeleteSession = null },
    )
  }
}
