package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.model.MuscleGroup
import com.example.domain.model.PeriodizationModel
import com.example.domain.model.SetType

class AnatomyConverters {
  @TypeConverter fun fromMuscleGroup(value: MuscleGroup): String = value.name

  @TypeConverter
  fun toMuscleGroup(value: String): MuscleGroup =
    runCatching { MuscleGroup.valueOf(value) }.getOrDefault(MuscleGroup.CHEST)

  @TypeConverter fun fromPeriodizationModel(value: PeriodizationModel): String = value.name

  @TypeConverter
  fun toPeriodizationModel(value: String): PeriodizationModel =
    runCatching { PeriodizationModel.valueOf(value) }
      .getOrDefault(PeriodizationModel.ACCUMULATING_WAVE)

  @TypeConverter fun fromSetType(value: SetType): String = value.name

  @TypeConverter
  fun toSetType(value: String): SetType =
    runCatching { SetType.valueOf(value) }.getOrDefault(SetType.WORKING)
}

@Database(
  entities =
    [
      MesocycleEntity::class,
      WorkoutSessionEntity::class,
      LoggedSetEntity::class,
      ReadinessCheckInEntity::class,
    ],
  version = 3,
  exportSchema = false,
)
@TypeConverters(AnatomyConverters::class)
abstract class AnatomyFlowDatabase : RoomDatabase() {
  abstract fun workoutDao(): WorkoutDao

  companion object {
    @Volatile private var INSTANCE: AnatomyFlowDatabase? = null

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_workout_sessions_mesocycleId` ON `workout_sessions` (`mesocycleId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_workout_sessions_endedAt` ON `workout_sessions` (`endedAt`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_readiness_checkins_checkInEpochDay` ON `readiness_checkins` (`checkInEpochDay`)"
          )

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `logged_sets_new` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `sessionId` INTEGER NOT NULL,
              `exerciseId` TEXT NOT NULL,
              `setOrder` INTEGER NOT NULL,
              `setType` TEXT NOT NULL,
              `weightKg` REAL NOT NULL,
              `reps` INTEGER NOT NULL,
              `rir` INTEGER NOT NULL,
              `tempo` TEXT NOT NULL,
              `completed` INTEGER NOT NULL,
              `estimated1RmKg` REAL NOT NULL,
              `isPr` INTEGER NOT NULL,
              `loggedAt` INTEGER NOT NULL,
              FOREIGN KEY(`sessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            INSERT INTO `logged_sets_new` (
              `id`, `sessionId`, `exerciseId`, `setOrder`, `setType`, `weightKg`,
              `reps`, `rir`, `tempo`, `completed`, `estimated1RmKg`, `isPr`, `loggedAt`
            )
            SELECT
              `id`, `sessionId`, `exerciseId`, `setOrder`, `setType`, `weightKg`,
              `reps`, `rir`, `tempo`, `completed`, `estimated1RmKg`, `isPr`, `loggedAt`
            FROM `logged_sets`
            WHERE `sessionId` IN (SELECT `id` FROM `workout_sessions`)
            """.trimIndent()
          )
          db.execSQL("DROP TABLE `logged_sets`")
          db.execSQL("ALTER TABLE `logged_sets_new` RENAME TO `logged_sets`")
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_logged_sets_sessionId` ON `logged_sets` (`sessionId`)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_logged_sets_exerciseId_completed_loggedAt` ON `logged_sets` (`exerciseId`, `completed`, `loggedAt`)"
          )
        }
      }

    fun getInstance(context: Context): AnatomyFlowDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val appContext = context.applicationContext ?: context
          val instance =
            Room.databaseBuilder(
                appContext,
                AnatomyFlowDatabase::class.java,
                "anatomy_flow_db",
              )
              .addMigrations(MIGRATION_2_3)
              .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
