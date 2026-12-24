package com.vitasync.health.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FoodLogEntity::class,
        WeightEntryEntity::class,
        SleepEntryEntity::class,
        UserGoalsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VitaSyncDatabase : RoomDatabase() {
    abstract fun foodLogDao(): FoodLogDao
    abstract fun weightDao(): WeightDao
    abstract fun sleepDao(): SleepDao
    abstract fun userGoalsDao(): UserGoalsDao

    companion object {
        @Volatile
        private var INSTANCE: VitaSyncDatabase? = null

        fun getInstance(context: Context): VitaSyncDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitaSyncDatabase::class.java,
                    "vitasync_health.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
