package com.vitasync.health.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MealType(val labelPt: String) {
    BREAKFAST("Café da Manhã"),
    LUNCH("Almoço"),
    DINNER("Jantar"),
    SNACK("Lanche")
}

@Entity(tableName = "food_logs")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String = "",
    val barcode: String? = null,
    val mealType: String = MealType.LUNCH.name,
    val portionGrams: Double = 100.0,
    val caloriesKcal: Double,
    val carbsGrams: Double,
    val proteinGrams: Double,
    val fatGrams: Double,
    val fiberGrams: Double = 0.0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val healthConnectId: String? = null,
    val syncedToHealthConnect: Boolean = false
)

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Double,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val healthConnectId: String? = null,
    val syncedToHealthConnect: Boolean = false
)

@Entity(tableName = "sleep_entries")
data class SleepEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMinutes: Int,
    val qualityScore: Int, // 0..100
    val deepMinutes: Int = 0,
    val remMinutes: Int = 0,
    val lightMinutes: Int = 0,
    val awakeMinutes: Int = 0,
    val notes: String = "",
    val healthConnectId: String? = null,
    val syncedToHealthConnect: Boolean = false
)

@Entity(tableName = "user_goals")
data class UserGoalsEntity(
    @PrimaryKey val id: Int = 1,
    val dailyCalorieGoal: Double = 2100.0,
    val dailyCarbsGoalGrams: Double = 240.0,
    val dailyProteinGoalGrams: Double = 140.0,
    val dailyFatGoalGrams: Double = 65.0,
    val targetWeightKg: Double = 72.0,
    val heightCm: Double = 174.0,
    val sleepGoalMinutes: Int = 480
)
