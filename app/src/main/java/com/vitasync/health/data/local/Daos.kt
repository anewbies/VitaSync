package com.vitasync.health.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_logs ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE timestampMillis >= :startMillis AND timestampMillis < :endMillis ORDER BY timestampMillis DESC")
    fun observeBetween(startMillis: Long, endMillis: Long): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE syncedToHealthConnect = 0")
    suspend fun getUnsynced(): List<FoodLogEntity>

    @Query("SELECT * FROM food_logs WHERE healthConnectId = :hcId LIMIT 1")
    suspend fun findByHealthConnectId(hcId: String): FoodLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FoodLogEntity): Long

    @Query("UPDATE food_logs SET syncedToHealthConnect = 1, healthConnectId = :hcId WHERE id = :id")
    suspend fun markSynced(id: Long, hcId: String?)

    @Delete
    suspend fun delete(entry: FoodLogEntity)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<WeightEntryEntity>>

    @Query("SELECT * FROM weight_entries ORDER BY timestampMillis DESC LIMIT 1")
    fun observeLatest(): Flow<WeightEntryEntity?>

    @Query("SELECT * FROM weight_entries WHERE syncedToHealthConnect = 0")
    suspend fun getUnsynced(): List<WeightEntryEntity>

    @Query("SELECT * FROM weight_entries WHERE healthConnectId = :hcId LIMIT 1")
    suspend fun findByHealthConnectId(hcId: String): WeightEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WeightEntryEntity): Long

    @Query("UPDATE weight_entries SET syncedToHealthConnect = 1, healthConnectId = :hcId WHERE id = :id")
    suspend fun markSynced(id: Long, hcId: String?)

    @Delete
    suspend fun delete(entry: WeightEntryEntity)
}

@Dao
interface SleepDao {
    @Query("SELECT * FROM sleep_entries ORDER BY endTimeMillis DESC")
    fun observeAll(): Flow<List<SleepEntryEntity>>

    @Query("SELECT * FROM sleep_entries ORDER BY endTimeMillis DESC LIMIT 1")
    fun observeLatest(): Flow<SleepEntryEntity?>

    @Query("SELECT * FROM sleep_entries WHERE syncedToHealthConnect = 0")
    suspend fun getUnsynced(): List<SleepEntryEntity>

    @Query("SELECT * FROM sleep_entries WHERE healthConnectId = :hcId LIMIT 1")
    suspend fun findByHealthConnectId(hcId: String): SleepEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SleepEntryEntity): Long

    @Query("UPDATE sleep_entries SET syncedToHealthConnect = 1, healthConnectId = :hcId WHERE id = :id")
    suspend fun markSynced(id: Long, hcId: String?)

    @Delete
    suspend fun delete(entry: SleepEntryEntity)
}

@Dao
interface UserGoalsDao {
    @Query("SELECT * FROM user_goals WHERE id = 1")
    fun observeGoals(): Flow<UserGoalsEntity?>

    @Query("SELECT * FROM user_goals WHERE id = 1")
    suspend fun getGoals(): UserGoalsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goals: UserGoalsEntity)
}
