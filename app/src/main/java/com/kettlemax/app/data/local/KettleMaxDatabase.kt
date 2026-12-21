package com.kettlemax.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkoutSessionEntity::class,
        PersonalRecordEntity::class,
        SavedWorkoutEntity::class,
        ProgramCompletionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KettleMaxDatabase : RoomDatabase() {
    abstract fun dao(): KettleMaxDao

    companion object {
        @Volatile
        private var INSTANCE: KettleMaxDatabase? = null

        fun getInstance(context: Context): KettleMaxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KettleMaxDatabase::class.java,
                    "kettle_max.db"
                ).fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
