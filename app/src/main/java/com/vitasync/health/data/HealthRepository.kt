package com.vitasync.health.data

import com.vitasync.health.data.food.BrazilianFoodCatalog
import com.vitasync.health.data.food.OpenFoodFactsClient
import com.vitasync.health.data.food.ScannedFood
import com.vitasync.health.data.healthconnect.HealthConnectManager
import com.vitasync.health.data.healthconnect.HealthConnectStatus
import com.vitasync.health.data.local.FoodLogEntity
import com.vitasync.health.data.local.MealType
import com.vitasync.health.data.local.SleepEntryEntity
import com.vitasync.health.data.local.UserGoalsEntity
import com.vitasync.health.data.local.VitaSyncDatabase
import com.vitasync.health.data.local.WeightEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

data class SyncReport(
    val pushedWeights: Int = 0,
    val pushedNutrition: Int = 0,
    val pushedSleep: Int = 0,
    val pulledWeights: Int = 0,
    val pulledNutrition: Int = 0,
    val pulledSleep: Int = 0,
    val message: String = ""
)

class HealthRepository(
    private val db: VitaSyncDatabase,
    val healthConnect: HealthConnectManager,
    private val openFoodFacts: OpenFoodFactsClient = OpenFoodFactsClient()
) {
    private val foodDao = db.foodLogDao()
    private val weightDao = db.weightDao()
    private val sleepDao = db.sleepDao()
    private val goalsDao = db.userGoalsDao()

    fun observeTodayFoodLogs(): Flow<List<FoodLogEntity>> {
        val zone = ZoneId.systemDefault()
        val startOfDay = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfDay = LocalDate.now().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return foodDao.observeBetween(startOfDay, endOfDay)
    }

    fun observeAllFoodLogs(): Flow<List<FoodLogEntity>> = foodDao.observeAll()

    fun observeWeights(): Flow<List<WeightEntryEntity>> = weightDao.observeAll()

    fun observeLatestWeight(): Flow<WeightEntryEntity?> = weightDao.observeLatest()

    fun observeSleepEntries(): Flow<List<SleepEntryEntity>> = sleepDao.observeAll()

    fun observeLatestSleep(): Flow<SleepEntryEntity?> = sleepDao.observeLatest()

    fun observeGoals(): Flow<UserGoalsEntity> = goalsDao.observeGoals().map { it ?: UserGoalsEntity() }

    suspend fun ensureDefaultGoals() {
        if (goalsDao.getGoals() == null) {
            goalsDao.upsert(UserGoalsEntity())
        }
    }

    suspend fun saveGoals(goals: UserGoalsEntity) {
        goalsDao.upsert(goals)
    }

    suspend fun addFoodLog(
        food: ScannedFood,
        portionGrams: Double,
        mealType: MealType
    ): FoodLogEntity {
        val entry = FoodLogEntity(
            name = food.name,
            brand = food.brand,
            barcode = food.barcode,
            mealType = mealType.name,
            portionGrams = portionGrams,
            caloriesKcal = food.scaledCalories(portionGrams),
            carbsGrams = food.scaledCarbs(portionGrams),
            proteinGrams = food.scaledProtein(portionGrams),
            fatGrams = food.scaledFat(portionGrams),
            fiberGrams = food.scaledFiber(portionGrams),
            timestampMillis = System.currentTimeMillis()
        )
        val id = foodDao.insert(entry)
        val saved = entry.copy(id = id)

        val status = healthConnect.getStatus()
        if (status.allPermissionsGranted) {
            val hcId = healthConnect.writeNutrition(saved)
            if (hcId != null) {
                foodDao.markSynced(id, hcId)
                return saved.copy(healthConnectId = hcId, syncedToHealthConnect = true)
            }
        }
        return saved
    }

    suspend fun deleteFoodLog(entry: FoodLogEntity) {
        foodDao.delete(entry)
    }

    suspend fun addWeight(weightKg: Double, note: String = ""): WeightEntryEntity {
        val entry = WeightEntryEntity(
            weightKg = weightKg,
            note = note,
            timestampMillis = System.currentTimeMillis()
        )
        val id = weightDao.insert(entry)
        val saved = entry.copy(id = id)

        val status = healthConnect.getStatus()
        if (status.allPermissionsGranted) {
            val hcId = healthConnect.writeWeight(saved)
            if (hcId != null) {
                weightDao.markSynced(id, hcId)
                return saved.copy(healthConnectId = hcId, syncedToHealthConnect = true)
            }
        }
        return saved
    }

    suspend fun deleteWeight(entry: WeightEntryEntity) {
        weightDao.delete(entry)
    }

    suspend fun addSleep(
        startTimeMillis: Long,
        endTimeMillis: Long,
        qualityScore: Int,
        deepMinutes: Int,
        remMinutes: Int,
        lightMinutes: Int,
        awakeMinutes: Int,
        notes: String = ""
    ): SleepEntryEntity {
        val durationMinutes = ((endTimeMillis - startTimeMillis) / 60_000L).toInt().coerceAtLeast(1)
        val entry = SleepEntryEntity(
            startTimeMillis = startTimeMillis,
            endTimeMillis = endTimeMillis,
            durationMinutes = durationMinutes,
            qualityScore = qualityScore.coerceIn(1, 100),
            deepMinutes = deepMinutes,
            remMinutes = remMinutes,
            lightMinutes = lightMinutes,
            awakeMinutes = awakeMinutes,
            notes = notes
        )
        val id = sleepDao.insert(entry)
        val saved = entry.copy(id = id)

        val status = healthConnect.getStatus()
        if (status.allPermissionsGranted) {
            val hcId = healthConnect.writeSleep(saved)
            if (hcId != null) {
                sleepDao.markSynced(id, hcId)
                return saved.copy(healthConnectId = hcId, syncedToHealthConnect = true)
            }
        }
        return saved
    }

    suspend fun deleteSleep(entry: SleepEntryEntity) {
        sleepDao.delete(entry)
    }

    suspend fun lookupBarcode(barcode: String): ScannedFood? {
        return openFoodFacts.lookupBarcode(barcode)
    }

    suspend fun searchFoods(query: String): List<ScannedFood> {
        val localMatches = BrazilianFoodCatalog.search(query)
        val remoteMatches = if (query.trim().length >= 3) {
            openFoodFacts.searchProducts(query)
        } else {
            emptyList()
        }
        return (localMatches + remoteMatches).distinctBy { "${it.name.lowercase()}|${it.brand.lowercase()}" }
    }

    suspend fun getHealthConnectStatus(): HealthConnectStatus = healthConnect.getStatus()

    suspend fun syncWithHealthConnect(): SyncReport {
        val status = healthConnect.getStatus()
        if (!status.allPermissionsGranted) {
            return SyncReport(message = "Conceda todas as permissões do Google Health Connect primeiro.")
        }

        var pushedW = 0
        var pushedN = 0
        var pushedS = 0
        var pulledW = 0
        var pulledN = 0
        var pulledS = 0

        // 1. Enviar dados locais pendentes para o Google Health Connect
        for (weight in weightDao.getUnsynced()) {
            val hcId = healthConnect.writeWeight(weight)
            if (hcId != null) {
                weightDao.markSynced(weight.id, hcId)
                pushedW++
            }
        }
        for (food in foodDao.getUnsynced()) {
            val hcId = healthConnect.writeNutrition(food)
            if (hcId != null) {
                foodDao.markSynced(food.id, hcId)
                pushedN++
            }
        }
        for (sleep in sleepDao.getUnsynced()) {
            val hcId = healthConnect.writeSleep(sleep)
            if (hcId != null) {
                sleepDao.markSynced(sleep.id, hcId)
                pushedS++
            }
        }

        // 2. Importar dados novos do Google Health Connect
        for (remoteWeight in healthConnect.readWeights(30)) {
            val hcId = remoteWeight.healthConnectId ?: continue
            if (weightDao.findByHealthConnectId(hcId) == null) {
                weightDao.insert(remoteWeight)
                pulledW++
            }
        }
        for (remoteFood in healthConnect.readNutrition(14)) {
            val hcId = remoteFood.healthConnectId ?: continue
            if (foodDao.findByHealthConnectId(hcId) == null) {
                foodDao.insert(remoteFood)
                pulledN++
            }
        }
        for (remoteSleep in healthConnect.readSleepSessions(30)) {
            val hcId = remoteSleep.healthConnectId ?: continue
            if (sleepDao.findByHealthConnectId(hcId) == null) {
                sleepDao.insert(remoteSleep)
                pulledS++
            }
        }

        val totalSent = pushedW + pushedN + pushedS
        val totalReceived = pulledW + pulledN + pulledS
        val msg = "Sincronização concluída: $totalSent enviado(s), $totalReceived importado(s) do Google Health."
        return SyncReport(pushedW, pushedN, pushedS, pulledW, pulledN, pulledS, msg)
    }
}
