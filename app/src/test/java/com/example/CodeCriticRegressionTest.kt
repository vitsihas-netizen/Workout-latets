package com.example

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AnatomyFlowDatabase
import com.example.data.local.LoggedSetEntity
import com.example.data.local.MesocycleEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PeriodizationEngine
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.engine.VolumeAnalyticsEngine
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.notifications.LiveNotificationSnapshot
import com.example.notifications.LiveWorkoutCoordinator
import com.example.notifications.WorkoutLiveNotificationHelper
import com.example.notifications.WorkoutNotificationActionReceiver
import com.example.ui.viewmodel.WorkoutViewModel
import java.io.File
import android.os.Looper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CodeCriticRegressionTest {

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    LiveWorkoutCoordinator.resetForTests()
  }

  @Test
  fun `biceps femoris in secondary muscles credits legs and never arms`() {
    assertEquals(
      MuscleGroup.LEGS,
      VolumeAnalyticsEngine.mapAnatomicalLabelToGroup("Biceps Femoris"),
    )
    assertEquals(
      MuscleGroup.ARMS,
      VolumeAnalyticsEngine.mapAnatomicalLabelToGroup("Biceps Brachii"),
    )

    val deadliftSets =
      listOf(
        LoggedSetEntity(
          sessionId = 1L,
          exerciseId = "bk_deadlifts",
          setOrder = 1,
          setType = SetType.WORKING,
          weightKg = 140.0,
          reps = 6,
          rir = 2,
          tempo = "2-0-1-0",
          completed = true,
          estimated1RmKg = 168.0,
          isPr = false,
          loggedAt = 1000L,
        ),
        LoggedSetEntity(
          sessionId = 1L,
          exerciseId = "bk_deadlifts",
          setOrder = 2,
          setType = SetType.WARMUP,
          weightKg = 80.0,
          reps = 8,
          rir = 4,
          tempo = "2-0-1-0",
          completed = true,
          estimated1RmKg = 0.0,
          isPr = false,
          loggedAt = 1001L,
        ),
      )

    val volume = VolumeAnalyticsEngine.computeWeeklyVolume(deadliftSets)
    val legs = volume.first { it.muscleGroup == MuscleGroup.LEGS }
    val arms = volume.first { it.muscleGroup == MuscleGroup.ARMS }
    val back = volume.first { it.muscleGroup == MuscleGroup.BACK }

    assertEquals(1.0, back.directSets, 0.001)
    assertEquals(0.5, legs.indirectSets, 0.001)
    assertEquals(0.0, arms.indirectSets, 0.001)
  }

  @Test
  fun `plate calculator preserves 0_5 lb precision and guards NaN or extreme reps`() {
    // 100 kg = 220.46 lb -> 0.5 lb increment rounds to 220.5 lb (not 220 lb)
    assertEquals(
      "220.5 lb",
      PlateAndWarmupCalculator.formatWeightFromKg(100.0, WeightUnit.LB),
    )

    // Non-finite & extreme-rep safety in Epley 1RM
    assertEquals(0.0, PlateAndWarmupCalculator.estimate1RM(Double.NaN, 5), 0.001)
    assertEquals(0.0, PlateAndWarmupCalculator.estimate1RM(Double.POSITIVE_INFINITY, 5), 0.001)
    assertEquals(0.0, PlateAndWarmupCalculator.estimate1RM(-20.0, 5), 0.001)
    assertEquals(
      PlateAndWarmupCalculator.estimate1RM(100.0, 100),
      PlateAndWarmupCalculator.estimate1RM(100.0, 9999),
      0.001,
    )

    // Sub-barbell generateWarmupRamp stays strictly <= workingWeight
    val subBarSteps =
      PlateAndWarmupCalculator.generateWarmupRamp(
        workingWeight = 12.0,
        barWeight = 20.0,
        unit = WeightUnit.KG,
      )
    assertTrue(subBarSteps.isNotEmpty())
    assertTrue(subBarSteps.all { it.targetWeight < 12.0 })
  }

  @Test
  fun `periodization biofeedback clamps invalid scores and rounds LB deload loads`() {
    val lowClamped = PeriodizationEngine.evaluateBiofeedback(sleepQuality = 0, muscleSoreness = 99, jointFatigue = 8)
    assertEquals(1, lowClamped.sleepQuality)
    assertEquals(5, lowClamped.muscleSoreness)
    assertEquals(5, lowClamped.jointFatigue)
    assertTrue(lowClamped.recommendDeload)

    val highClamped = PeriodizationEngine.evaluateBiofeedback(sleepQuality = 9, muscleSoreness = 0, jointFatigue = 0)
    assertEquals(5, highClamped.sleepQuality)
    assertEquals(1, highClamped.muscleSoreness)
    assertEquals(1, highClamped.jointFatigue)
    assertFalse(highClamped.recommendDeload)

    val squat = AnatomyCatalogSeed.byId("lg_squats")!!
    val lbDeload =
      PeriodizationEngine.computePrescription(
        exercise = squat,
        model = PeriodizationModel.ACCUMULATING_WAVE,
        weekNumber = 6,
        totalWeeks = 6,
        manualDeloadActive = true,
        lastBestWeightKg = PlateAndWarmupCalculator.displayToKg(200.0, WeightUnit.LB),
        lastAvgReps = 8.0,
        lastAvgRir = 2.0,
        unit = WeightUnit.LB,
      )
    val deloadDisplayLb = PlateAndWarmupCalculator.kgToDisplay(lbDeload.suggestedWeightKg!!, WeightUnit.LB)
    assertEquals(170.0, PlateAndWarmupCalculator.roundToIncrement(deloadDisplayLb, 5.0), 0.1)
  }

  @Test
  fun `room migration 2 to 3 enforces cascade delete and filters warmups from recent working sets`() = runTest {
    val dbName = "migration_test_${System.nanoTime()}.db"
    val dbFile = context.getDatabasePath(dbName)
    dbFile.parentFile?.mkdirs()

    val callback =
      object : SupportSQLiteOpenHelper.Callback(2) {
        override fun onCreate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "CREATE TABLE IF NOT EXISTS `mesocycles` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `model` TEXT NOT NULL, `totalWeeks` INTEGER NOT NULL, `currentWeek` INTEGER NOT NULL, `startMondayEpochDay` INTEGER NOT NULL, `manualDeloadActive` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)"
          )
          db.execSQL(
            "CREATE TABLE IF NOT EXISTS `workout_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `muscleGroup` TEXT NOT NULL, `mesocycleId` INTEGER NOT NULL, `weekNumber` INTEGER NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER NOT NULL, `totalTonnageKg` REAL NOT NULL, `isDeloadSession` INTEGER NOT NULL, `notes` TEXT NOT NULL)"
          )
          db.execSQL(
            "CREATE TABLE IF NOT EXISTS `logged_sets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `exerciseId` TEXT NOT NULL, `setOrder` INTEGER NOT NULL, `setType` TEXT NOT NULL, `weightKg` REAL NOT NULL, `reps` INTEGER NOT NULL, `rir` INTEGER NOT NULL, `tempo` TEXT NOT NULL, `completed` INTEGER NOT NULL, `estimated1RmKg` REAL NOT NULL, `isPr` INTEGER NOT NULL, `loggedAt` INTEGER NOT NULL)"
          )
          db.execSQL(
            "CREATE TABLE IF NOT EXISTS `readiness_checkins` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sleepQuality` INTEGER NOT NULL, `muscleSoreness` INTEGER NOT NULL, `jointFatigue` INTEGER NOT NULL, `readinessScore` INTEGER NOT NULL, `recommendDeload` INTEGER NOT NULL, `checkInEpochDay` INTEGER NOT NULL, `evaluatedEpochDay` INTEGER NOT NULL, `mesocycleWeek` INTEGER NOT NULL, `recordedAt` INTEGER NOT NULL)"
          )
          db.execSQL("INSERT INTO `workout_sessions` VALUES (10, 'CHEST', 1, 1, 1000, 2000, 1000.0, 0, '')")
          db.execSQL("INSERT INTO `logged_sets` VALUES (1, 10, 'ch_flat_db_press', 1, 'WARMUP', 15.0, 10, 4, '2-0-1-0', 1, 0.0, 0, 2000)")
          db.execSQL("INSERT INTO `logged_sets` VALUES (2, 10, 'ch_flat_db_press', 2, 'WORKING', 35.0, 10, 2, '2-0-1-0', 1, 46.6, 1, 2001)")
          db.execSQL("INSERT INTO `logged_sets` VALUES (99, 999, 'ch_flat_db_press', 1, 'WORKING', 40.0, 8, 2, '2-0-1-0', 1, 50.6, 0, 2002)")
        }

        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
      }

    val v2Helper =
      FrameworkSQLiteOpenHelperFactory().create(
        SupportSQLiteOpenHelper.Configuration.builder(context)
          .name(dbFile.absolutePath)
          .callback(callback)
          .build()
      )
    v2Helper.writableDatabase.close()

    val migratedDb =
      Room.databaseBuilder(context, AnatomyFlowDatabase::class.java, dbName)
        .addMigrations(AnatomyFlowDatabase.MIGRATION_2_3)
        .allowMainThreadQueries()
        .build()

    try {
      val dao = migratedDb.workoutDao()
      dao.insertMesocycle(
        MesocycleEntity(
          name = "Meso",
          model = PeriodizationModel.ACCUMULATING_WAVE,
          totalWeeks = 6,
          currentWeek = 1,
          manualDeloadActive = false,
          startMondayEpochDay = 1L,
        )
      )

      // Orphaned set id=99 referencing missing session 999 was pruned, leaving 2 valid sets
      val allSets = dao.observeAllLoggedSets().first()
      assertEquals(2, allSets.size)

      // getRecentSetsForExerciseOnce excludes WARMUP sets
      val recentWorking = dao.getRecentSetsForExerciseOnce("ch_flat_db_press")
      assertEquals(1, recentWorking.size)
      assertEquals(SetType.WORKING, recentWorking.first().setType)

      // Deleting the parent session cascades to delete its logged_sets via FK constraint
      dao.deleteSession(10L)
      assertTrue(dao.observeAllLoggedSets().first().isEmpty())
    } finally {
      migratedDb.close()
      File(dbFile.absolutePath).delete()
    }
  }

  @Test
  fun `rest alert claim allows single owner per timer end wall ms`() {
    assertFalse(LiveWorkoutCoordinator.tryClaimRestAlert(0L))
    assertTrue(LiveWorkoutCoordinator.tryClaimRestAlert(55_000L))
    assertFalse("Duplicate claim for same timer must fail", LiveWorkoutCoordinator.tryClaimRestAlert(55_000L))
    assertTrue("New timer epoch must succeed", LiveWorkoutCoordinator.tryClaimRestAlert(90_000L))

    LiveWorkoutCoordinator.resetForTests()
    assertTrue(LiveWorkoutCoordinator.tryClaimRestAlert(55_000L))
  }

  @Test
  fun `notification action receiver cleans up stale notification when no workout active`() {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    LiveWorkoutCoordinator.publishSnapshot(LiveNotificationSnapshot(isWorkoutActive = false))

    val receiver = WorkoutNotificationActionReceiver()
    receiver.onReceive(context, Intent(WorkoutNotificationActionReceiver.ACTION_LOG_NEXT_SET))

    val activeLive =
      nm.activeNotifications.firstOrNull { it.id == WorkoutLiveNotificationHelper.NOTIFICATION_ID_LIVE }
    assertNull("Stale live notification should not remain when workout is inactive", activeLive)
  }

  @Test
  fun `view model toggleSetCompleted fills blank reps and finishActiveWorkout is idempotent`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = WorkoutViewModel(app)
    val mainLooper = Shadows.shadowOf(Looper.getMainLooper())

    mainLooper.idle()
    vm.startWorkout(MuscleGroup.ARMS)
    var attempts = 0
    while (vm.activeWorkout.value == null && attempts < 200) {
      mainLooper.idle()
      Thread.sleep(25)
      attempts++
    }
    mainLooper.idle()
    val workout = vm.activeWorkout.value
    assertNotNull("Expected workout to start", workout)

    val firstBlock = workout!!.blocks.first()
    val firstSet = firstBlock.sets.first { it.setType != SetType.WARMUP }
    val initialCount = firstBlock.sets.size

    // Add a working set cleanly
    vm.addSetToExercise(firstBlock.exercise.id, SetType.WORKING)
    mainLooper.idle()
    assertEquals(initialCount + 1, vm.activeWorkout.value!!.blocks.first().sets.size)

    // Blank out reps then toggle complete -> auto-fills exercise repMin
    vm.updateSetReps(firstBlock.exercise.id, firstSet.localId, null)
    assertTrue(vm.activeWorkout.value!!.blocks.first().sets.first { it.localId == firstSet.localId }.isRepsBlank)

    vm.toggleSetCompleted(firstBlock.exercise.id, firstSet.localId)
    val completedSet = vm.activeWorkout.value!!.blocks.first().sets.first { it.localId == firstSet.localId }
    assertTrue(completedSet.completed)
    assertFalse(completedSet.isRepsBlank)
    assertEquals(firstBlock.exercise.repMin, completedSet.reps)

    // Double finishActiveWorkout is safe and transitions cleanly to finishSummary
    vm.finishActiveWorkout()
    vm.finishActiveWorkout()
    var finishAttempts = 0
    while (vm.activeWorkout.value != null && finishAttempts < 200) {
      mainLooper.idle()
      Thread.sleep(25)
      finishAttempts++
    }
    mainLooper.idle()
    assertNull(vm.activeWorkout.value)
    assertNotNull(vm.finishSummary.value)
  }
}
