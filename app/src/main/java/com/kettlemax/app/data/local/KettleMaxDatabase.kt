package com.kettlemax.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WorkoutSessionEntity::class,
        PersonalRecordEntity::class,
        SavedWorkoutEntity::class,
        ProgramCompletionEntity::class,
        BenchmarkResultEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KettleMaxDatabase : RoomDatabase() {
    abstract fun dao(): KettleMaxDao

    companion object {
        @Volatile
        private var INSTANCE: KettleMaxDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `benchmark_results` (
                        `benchmarkId` TEXT NOT NULL,
                        `validatedWeightKg` INTEGER NOT NULL,
                        `bestTimeSeconds` INTEGER,
                        `achievedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`benchmarkId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): KettleMaxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KettleMaxDatabase::class.java,
                    "kettle_max.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
