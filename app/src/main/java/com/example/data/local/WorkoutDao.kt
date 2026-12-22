package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

  @Query("SELECT * FROM mesocycles ORDER BY id DESC LIMIT 1")
  fun observeActiveMesocycle(): Flow<MesocycleEntity?>

  @Query("SELECT * FROM mesocycles ORDER BY id DESC LIMIT 1")
  suspend fun getActiveMesocycleOnce(): MesocycleEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMesocycle(mesocycle: MesocycleEntity): Long

  @Update suspend fun updateMesocycle(mesocycle: MesocycleEntity)

  @Query("SELECT * FROM workout_sessions ORDER BY endedAt DESC, id DESC")
  fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

  @Insert suspend fun insertSession(session: WorkoutSessionEntity): Long

  @Insert suspend fun insertSets(sets: List<LoggedSetEntity>)

  @Transaction
  suspend fun saveSessionWithSets(
    session: WorkoutSessionEntity,
    sets: List<LoggedSetEntity>,
  ): Long {
    val sessionId = insertSession(session)
    if (sets.isNotEmpty()) {
      insertSets(sets.map { it.copy(sessionId = sessionId) })
    }
    return sessionId
  }

  @Query("SELECT * FROM logged_sets ORDER BY loggedAt DESC, id DESC")
  fun observeAllLoggedSets(): Flow<List<LoggedSetEntity>>

  @Query("SELECT * FROM logged_sets WHERE exerciseId = :exerciseId ORDER BY loggedAt ASC, setOrder ASC, id ASC")
  fun observeSetsForExercise(exerciseId: String): Flow<List<LoggedSetEntity>>

  @Query(
    "SELECT MAX(estimated1RmKg) FROM logged_sets WHERE exerciseId = :exerciseId AND completed = 1 AND setType != 'WARMUP'"
  )
  suspend fun getBestE1RmForExercise(exerciseId: String): Double?

  @Query(
    "SELECT * FROM logged_sets WHERE exerciseId = :exerciseId AND completed = 1 AND setType != 'WARMUP' ORDER BY loggedAt DESC, id DESC LIMIT 12"
  )
  suspend fun getRecentSetsForExerciseOnce(exerciseId: String): List<LoggedSetEntity>

  @Query("SELECT * FROM readiness_checkins ORDER BY recordedAt DESC, id DESC LIMIT 1")
  fun observeLatestReadiness(): Flow<ReadinessCheckInEntity?>

  @Query("SELECT * FROM readiness_checkins ORDER BY checkInEpochDay DESC, recordedAt DESC LIMIT 45")
  fun observeRecentReadiness(): Flow<List<ReadinessCheckInEntity>>

  @Query("SELECT * FROM readiness_checkins WHERE checkInEpochDay = :epochDay LIMIT 1")
  suspend fun getReadinessForDayOnce(epochDay: Long): ReadinessCheckInEntity?

  @Insert suspend fun insertReadinessCheckIn(checkIn: ReadinessCheckInEntity)

  @Update suspend fun updateReadinessCheckIn(checkIn: ReadinessCheckInEntity)

  @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
  suspend fun deleteSession(sessionId: Long)

  @Query("DELETE FROM logged_sets WHERE sessionId = :sessionId")
  suspend fun deleteSetsForSession(sessionId: Long)

  @Transaction
  suspend fun deleteSessionAndSets(sessionId: Long) {
    deleteSetsForSession(sessionId)
    deleteSession(sessionId)
  }
}
