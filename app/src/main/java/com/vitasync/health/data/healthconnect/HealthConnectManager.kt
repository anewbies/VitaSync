package com.vitasync.health.data.healthconnect

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.MealType as HcMealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import com.vitasync.health.data.local.FoodLogEntity
import com.vitasync.health.data.local.MealType
import com.vitasync.health.data.local.SleepEntryEntity
import com.vitasync.health.data.local.WeightEntryEntity
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.math.roundToInt

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    NOT_SUPPORTED
}

data class HealthConnectStatus(
    val availability: HealthConnectAvailability = HealthConnectAvailability.NOT_SUPPORTED,
    val grantedPermissions: Set<String> = emptySet(),
    val allPermissionsGranted: Boolean = false
)

class HealthConnectManager(private val context: Context) {

    companion object {
        const val PROVIDER_PACKAGE_NAME = "com.google.android.apps.healthdata"

        val REQUIRED_PERMISSIONS: Set<String> = setOf(
            HealthPermission.getReadPermission(WeightRecord::class),
            HealthPermission.getWritePermission(WeightRecord::class),
            HealthPermission.getReadPermission(NutritionRecord::class),
            HealthPermission.getWritePermission(NutritionRecord::class),
            HealthPermission.getReadPermission(SleepSessionRecord::class),
            HealthPermission.getWritePermission(SleepSessionRecord::class)
        )
    }

    private fun getClientOrNull(): HealthConnectClient? {
        return if (getAvailability() == HealthConnectAvailability.AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else {
            null
        }
    }

    fun getAvailability(): HealthConnectAvailability {
        return when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE_NAME)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    fun createInstallIntent(): Intent {
        val uriString =
            "market://details?id=$PROVIDER_PACKAGE_NAME&url=healthconnect%3A%2F%2Fonboarding"
        return Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.android.vending")
            data = Uri.parse(uriString)
            putExtra("overlay", true)
            putExtra("callerId", context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    suspend fun getStatus(): HealthConnectStatus {
        val availability = getAvailability()
        if (availability != HealthConnectAvailability.AVAILABLE) {
            return HealthConnectStatus(availability = availability)
        }
        return try {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            HealthConnectStatus(
                availability = availability,
                grantedPermissions = granted,
                allPermissionsGranted = granted.containsAll(REQUIRED_PERMISSIONS)
            )
        } catch (_: Exception) {
            HealthConnectStatus(availability = availability)
        }
    }

    suspend fun writeWeight(entry: WeightEntryEntity): String? {
        val client = getClientOrNull() ?: return null
        return try {
            val instant = Instant.ofEpochMilli(entry.timestampMillis)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(instant)
            val record = WeightRecord(
                time = instant,
                zoneOffset = zoneOffset,
                weight = Mass.kilograms(entry.weightKg),
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record)).recordIdsList.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun writeNutrition(entry: FoodLogEntity): String? {
        val client = getClientOrNull() ?: return null
        return try {
            val startInstant = Instant.ofEpochMilli(entry.timestampMillis)
            val endInstant = startInstant.plusSeconds(60)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(startInstant)
            val hcMealType = when (entry.mealType) {
                MealType.BREAKFAST.name -> HcMealType.MEAL_TYPE_BREAKFAST
                MealType.LUNCH.name -> HcMealType.MEAL_TYPE_LUNCH
                MealType.DINNER.name -> HcMealType.MEAL_TYPE_DINNER
                MealType.SNACK.name -> HcMealType.MEAL_TYPE_SNACK
                else -> HcMealType.MEAL_TYPE_UNKNOWN
            }
            val record = NutritionRecord(
                startTime = startInstant,
                startZoneOffset = zoneOffset,
                endTime = endInstant,
                endZoneOffset = zoneOffset,
                name = entry.name,
                mealType = hcMealType,
                energy = Energy.kilocalories(entry.caloriesKcal),
                totalCarbohydrate = Mass.grams(entry.carbsGrams),
                protein = Mass.grams(entry.proteinGrams),
                totalFat = Mass.grams(entry.fatGrams),
                dietaryFiber = if (entry.fiberGrams > 0) Mass.grams(entry.fiberGrams) else null,
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record)).recordIdsList.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun writeSleep(entry: SleepEntryEntity): String? {
        val client = getClientOrNull() ?: return null
        return try {
            val startInstant = Instant.ofEpochMilli(entry.startTimeMillis)
            val endInstant = Instant.ofEpochMilli(entry.endTimeMillis)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(startInstant)

            val stages = buildSleepStages(startInstant, endInstant, entry)
            val record = SleepSessionRecord(
                startTime = startInstant,
                startZoneOffset = zoneOffset,
                endTime = endInstant,
                endZoneOffset = zoneOffset,
                title = "Sono VitaSync (Qualidade ${entry.qualityScore}%)",
                notes = entry.notes.ifBlank { null },
                stages = stages,
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record)).recordIdsList.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    private fun buildSleepStages(
        start: Instant,
        end: Instant,
        entry: SleepEntryEntity
    ): List<SleepSessionRecord.Stage> {
        val stages = mutableListOf<SleepSessionRecord.Stage>()
        var cursor = start
        val totalStageMins = entry.lightMinutes + entry.deepMinutes + entry.remMinutes + entry.awakeMinutes
        if (totalStageMins <= 0) return emptyList()

        fun addStage(minutes: Int, type: Int) {
            if (minutes <= 0 || !cursor.isBefore(end)) return
            val next = cursor.plusSeconds(minutes * 60L).let { if (it.isAfter(end)) end else it }
            if (next.isAfter(cursor)) {
                stages.add(SleepSessionRecord.Stage(cursor, next, type))
                cursor = next
            }
        }

        addStage(entry.lightMinutes / 2, SleepSessionRecord.STAGE_TYPE_LIGHT)
        addStage(entry.deepMinutes, SleepSessionRecord.STAGE_TYPE_DEEP)
        addStage(entry.remMinutes, SleepSessionRecord.STAGE_TYPE_REM)
        addStage(entry.awakeMinutes, SleepSessionRecord.STAGE_TYPE_AWAKE)
        val remainingLight = entry.lightMinutes - (entry.lightMinutes / 2)
        addStage(remainingLight, SleepSessionRecord.STAGE_TYPE_LIGHT)
        return stages
    }

    suspend fun readWeights(daysBack: Long = 30): List<WeightEntryEntity> {
        val client = getClientOrNull() ?: return emptyList()
        return try {
            val now = Instant.now()
            val start = now.minus(Duration.ofDays(daysBack))
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = WeightRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, now)
                )
            )
            response.records.map { rec ->
                WeightEntryEntity(
                    weightKg = rec.weight.inKilograms,
                    note = "Importado do Google Health",
                    timestampMillis = rec.time.toEpochMilli(),
                    healthConnectId = rec.metadata.id,
                    syncedToHealthConnect = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun readNutrition(daysBack: Long = 14): List<FoodLogEntity> {
        val client = getClientOrNull() ?: return emptyList()
        return try {
            val now = Instant.now()
            val start = now.minus(Duration.ofDays(daysBack))
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = NutritionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, now)
                )
            )
            response.records.map { rec ->
                val mappedMeal = when (rec.mealType) {
                    HcMealType.MEAL_TYPE_BREAKFAST -> MealType.BREAKFAST.name
                    HcMealType.MEAL_TYPE_LUNCH -> MealType.LUNCH.name
                    HcMealType.MEAL_TYPE_DINNER -> MealType.DINNER.name
                    HcMealType.MEAL_TYPE_SNACK -> MealType.SNACK.name
                    else -> MealType.SNACK.name
                }
                FoodLogEntity(
                    name = rec.name?.takeIf { it.isNotBlank() } ?: "Refeição Google Health",
                    brand = "Google Health Connect",
                    mealType = mappedMeal,
                    portionGrams = 100.0,
                    caloriesKcal = rec.energy?.inKilocalories ?: 0.0,
                    carbsGrams = rec.totalCarbohydrate?.inGrams ?: 0.0,
                    proteinGrams = rec.protein?.inGrams ?: 0.0,
                    fatGrams = rec.totalFat?.inGrams ?: 0.0,
                    fiberGrams = rec.dietaryFiber?.inGrams ?: 0.0,
                    timestampMillis = rec.startTime.toEpochMilli(),
                    healthConnectId = rec.metadata.id,
                    syncedToHealthConnect = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun readSleepSessions(daysBack: Long = 30): List<SleepEntryEntity> {
        val client = getClientOrNull() ?: return emptyList()
        return try {
            val now = Instant.now()
            val start = now.minus(Duration.ofDays(daysBack))
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, now)
                )
            )
            response.records.map { rec ->
                val durationMins = Duration.between(rec.startTime, rec.endTime).toMinutes().toInt().coerceAtLeast(1)
                var deep = 0
                var rem = 0
                var light = 0
                var awake = 0
                for (stage in rec.stages) {
                    val mins = Duration.between(stage.startTime, stage.endTime).toMinutes().toInt().coerceAtLeast(0)
                    when (stage.stage) {
                        SleepSessionRecord.STAGE_TYPE_DEEP -> deep += mins
                        SleepSessionRecord.STAGE_TYPE_REM -> rem += mins
                        SleepSessionRecord.STAGE_TYPE_LIGHT,
                        SleepSessionRecord.STAGE_TYPE_SLEEPING -> light += mins
                        SleepSessionRecord.STAGE_TYPE_AWAKE,
                        SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED -> awake += mins
                    }
                }
                if (deep == 0 && rem == 0 && light == 0) {
                    deep = (durationMins * 0.20).roundToInt()
                    rem = (durationMins * 0.22).roundToInt()
                    awake = (durationMins * 0.06).roundToInt()
                    light = (durationMins - deep - rem - awake).coerceAtLeast(0)
                }
                val quality = calculateSleepQuality(durationMins, deep, rem, awake)
                SleepEntryEntity(
                    startTimeMillis = rec.startTime.toEpochMilli(),
                    endTimeMillis = rec.endTime.toEpochMilli(),
                    durationMinutes = durationMins,
                    qualityScore = quality,
                    deepMinutes = deep,
                    remMinutes = rem,
                    lightMinutes = light,
                    awakeMinutes = awake,
                    notes = rec.notes ?: "Sincronizado via Google Health",
                    healthConnectId = rec.metadata.id,
                    syncedToHealthConnect = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun calculateSleepQuality(
        durationMinutes: Int,
        deepMinutes: Int,
        remMinutes: Int,
        awakeMinutes: Int
    ): Int {
        val durationScore = ((durationMinutes.toDouble() / 480.0).coerceAtMost(1.05) * 55.0)
        val restorativeRatio = if (durationMinutes > 0) (deepMinutes + remMinutes).toDouble() / durationMinutes else 0.0
        val restorativeScore = ((restorativeRatio / 0.40).coerceAtMost(1.0) * 30.0)
        val awakePenalty = if (durationMinutes > 0) (awakeMinutes.toDouble() / durationMinutes) * 40.0 else 0.0
        val efficiencyScore = (15.0 - awakePenalty).coerceIn(0.0, 15.0)
        return (durationScore + restorativeScore + efficiencyScore).roundToInt().coerceIn(15, 100)
    }
}
