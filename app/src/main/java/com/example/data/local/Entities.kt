package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType

@Entity(tableName = "mesocycles")
data class MesocycleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val model: PeriodizationModel,
  val totalWeeks: Int,
  val currentWeek: Int,
  val manualDeloadActive: Boolean,
  val startMondayEpochDay: Long = 0L,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "workout_sessions",
  indices =
    [
      Index(value = ["mesocycleId"]),
      Index(value = ["endedAt"]),
    ],
)
data class WorkoutSessionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val muscleGroup: MuscleGroup,
  val startedAt: Long,
  val endedAt: Long,
  val mesocycleId: Long,
  val weekNumber: Int,
  val isDeloadSession: Boolean,
  val totalTonnageKg: Double,
  val notes: String = "",
)

@Entity(
  tableName = "logged_sets",
  foreignKeys =
    [
      ForeignKey(
        entity = WorkoutSessionEntity::class,
        parentColumns = ["id"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices =
    [
      Index(value = ["sessionId"]),
      Index(value = ["exerciseId", "completed", "loggedAt"]),
    ],
)
data class LoggedSetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sessionId: Long,
  val exerciseId: String,
  val setOrder: Int,
  val setType: SetType,
  val weightKg: Double,
  val reps: Int,
  val rir: Int,
  val tempo: String,
  val completed: Boolean,
  val estimated1RmKg: Double,
  val isPr: Boolean,
  val loggedAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "readiness_checkins",
  indices = [Index(value = ["checkInEpochDay"])],
)
data class ReadinessCheckInEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sleepQuality: Int,
  val muscleSoreness: Int,
  val jointFatigue: Int,
  val readinessScore: Int,
  val recommendDeload: Boolean,
  val checkInEpochDay: Long = 0L,
  val evaluatedEpochDay: Long = 0L,
  val mesocycleWeek: Int = 1,
  val recordedAt: Long = System.currentTimeMillis(),
)
