package com.vitasync.health.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vitasync.health.data.HealthRepository
import com.vitasync.health.data.food.BrazilianFoodCatalog
import com.vitasync.health.data.food.ScannedFood
import com.vitasync.health.data.healthconnect.HealthConnectStatus
import com.vitasync.health.data.local.FoodLogEntity
import com.vitasync.health.data.local.MealType
import com.vitasync.health.data.local.SleepEntryEntity
import com.vitasync.health.data.local.UserGoalsEntity
import com.vitasync.health.data.local.WeightEntryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DailyMacroSummary(
    val caloriesKcal: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val proteinGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val fiberGrams: Double = 0.0
)

data class ScannerUiState(
    val isSearching: Boolean = false,
    val lastBarcode: String? = null,
    val selectedFood: ScannedFood? = null,
    val searchQuery: String = "",
    val searchResults: List<ScannedFood> = BrazilianFoodCatalog.items.take(15),
    val statusMessage: String? = null
)

data class HealthUiState(
    val todayFoodLogs: List<FoodLogEntity> = emptyList(),
    val todayMacros: DailyMacroSummary = DailyMacroSummary(),
    val weights: List<WeightEntryEntity> = emptyList(),
    val latestWeight: WeightEntryEntity? = null,
    val sleepEntries: List<SleepEntryEntity> = emptyList(),
    val latestSleep: SleepEntryEntity? = null,
    val goals: UserGoalsEntity = UserGoalsEntity(),
    val healthConnectStatus: HealthConnectStatus = HealthConnectStatus(),
    val isSyncing: Boolean = false,
    val snackbarMessage: String? = null
)

class HealthViewModel(private val repository: HealthRepository) : ViewModel() {

    private val _hcStatus = MutableStateFlow(HealthConnectStatus())
    private val _isSyncing = MutableStateFlow(false)
    private val _snackbar = MutableStateFlow<String?>(null)

    private val _scannerState = MutableStateFlow(ScannerUiState())
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    val uiState: StateFlow<HealthUiState> = combine(
        repository.observeTodayFoodLogs(),
        repository.observeWeights(),
        repository.observeSleepEntries(),
        repository.observeGoals(),
        combine(_hcStatus, _isSyncing, _snackbar) { status, syncing, msg -> Triple(status, syncing, msg) }
    ) { todayFoods, weights, sleeps, goals, meta ->
        val macros = DailyMacroSummary(
            caloriesKcal = todayFoods.sumOf { it.caloriesKcal },
            carbsGrams = todayFoods.sumOf { it.carbsGrams },
            proteinGrams = todayFoods.sumOf { it.proteinGrams },
            fatGrams = todayFoods.sumOf { it.fatGrams },
            fiberGrams = todayFoods.sumOf { it.fiberGrams }
        )
        HealthUiState(
            todayFoodLogs = todayFoods,
            todayMacros = macros,
            weights = weights,
            latestWeight = weights.firstOrNull(),
            sleepEntries = sleeps,
            latestSleep = sleeps.firstOrNull(),
            goals = goals,
            healthConnectStatus = meta.first,
            isSyncing = meta.second,
            snackbarMessage = meta.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HealthUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultGoals()
            refreshHealthConnectStatus(autoSyncIfConnected = true)
        }
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun postMessage(message: String) {
        _snackbar.value = message
    }

    fun refreshHealthConnectStatus(autoSyncIfConnected: Boolean = false) {
        viewModelScope.launch {
            val status = repository.getHealthConnectStatus()
            _hcStatus.value = status
            if (autoSyncIfConnected && status.allPermissionsGranted) {
                syncWithHealthConnect(silentIfEmpty = true)
            }
        }
    }

    fun syncWithHealthConnect(silentIfEmpty: Boolean = false) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val report = repository.syncWithHealthConnect()
                val totalChanged = report.pushedWeights + report.pushedNutrition + report.pushedSleep +
                    report.pulledWeights + report.pulledNutrition + report.pulledSleep
                if (!silentIfEmpty || totalChanged > 0) {
                    _snackbar.value = report.message
                }
            } catch (e: Exception) {
                _snackbar.value = "Erro ao sincronizar com Google Health: ${e.localizedMessage ?: "tente novamente"}"
            } finally {
                _isSyncing.value = false
                _hcStatus.value = repository.getHealthConnectStatus()
            }
        }
    }

    // --- Scanner & Nutrição ---

    fun onBarcodeScanned(barcode: String) {
        if (_scannerState.value.isSearching || _scannerState.value.lastBarcode == barcode) return
        viewModelScope.launch {
            _scannerState.update {
                it.copy(
                    isSearching = true,
                    lastBarcode = barcode,
                    statusMessage = "Consultando código $barcode..."
                )
            }
            val found = repository.lookupBarcode(barcode)
            if (found != null) {
                _scannerState.update {
                    it.copy(
                        isSearching = false,
                        selectedFood = found,
                        statusMessage = "Produto encontrado: ${found.name}"
                    )
                }
            } else {
                _scannerState.update {
                    it.copy(
                        isSearching = false,
                        statusMessage = "Código $barcode não encontrado na base online. Tente fotografar o rótulo ou buscar pelo nome."
                    )
                }
            }
        }
    }

    fun onPhotoFoodAnalyzed(food: ScannedFood?, message: String) {
        _scannerState.update {
            it.copy(
                selectedFood = food ?: it.selectedFood,
                statusMessage = message
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _scannerState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            _scannerState.update { it.copy(isSearching = true) }
            val results = repository.searchFoods(query)
            _scannerState.update {
                it.copy(
                    isSearching = false,
                    searchResults = results
                )
            }
        }
    }

    fun selectScannedFood(food: ScannedFood) {
        _scannerState.update { it.copy(selectedFood = food, statusMessage = null) }
    }

    fun clearSelectedFood() {
        _scannerState.update { it.copy(selectedFood = null, lastBarcode = null) }
    }

    fun logFood(food: ScannedFood, portionGrams: Double, mealType: MealType) {
        viewModelScope.launch {
            val saved = repository.addFoodLog(food, portionGrams, mealType)
            _scannerState.update {
                it.copy(
                    selectedFood = null,
                    lastBarcode = null,
                    statusMessage = null
                )
            }
            val syncTag = if (saved.syncedToHealthConnect) " e sincronizado com Google Health!" else "!"
            _snackbar.value = "${food.name} registrado (${saved.caloriesKcal.toInt()} kcal)$syncTag"
        }
    }

    fun deleteFoodLog(entry: FoodLogEntity) {
        viewModelScope.launch {
            repository.deleteFoodLog(entry)
            _snackbar.value = "Registro de alimento removido."
        }
    }

    // --- Peso ---

    fun addWeight(weightKg: Double, note: String) {
        viewModelScope.launch {
            val saved = repository.addWeight(weightKg, note)
            val syncTag = if (saved.syncedToHealthConnect) " e enviado ao Google Health!" else "!"
            _snackbar.value = "Peso %.1f kg salvo$syncTag".format(weightKg)
        }
    }

    fun deleteWeight(entry: WeightEntryEntity) {
        viewModelScope.launch {
            repository.deleteWeight(entry)
            _snackbar.value = "Registro de peso removido."
        }
    }

    // --- Sono ---

    fun addSleep(
        startTimeMillis: Long,
        endTimeMillis: Long,
        qualityScore: Int,
        deepMinutes: Int,
        remMinutes: Int,
        lightMinutes: Int,
        awakeMinutes: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val saved = repository.addSleep(
                startTimeMillis = startTimeMillis,
                endTimeMillis = endTimeMillis,
                qualityScore = qualityScore,
                deepMinutes = deepMinutes,
                remMinutes = remMinutes,
                lightMinutes = lightMinutes,
                awakeMinutes = awakeMinutes,
                notes = notes
            )
            val syncTag = if (saved.syncedToHealthConnect) " e sincronizado com Google Health!" else "!"
            _snackbar.value = "Sono salvo (Qualidade ${saved.qualityScore}%)$syncTag"
        }
    }

    fun deleteSleep(entry: SleepEntryEntity) {
        viewModelScope.launch {
            repository.deleteSleep(entry)
            _snackbar.value = "Registro de sono removido."
        }
    }

    // --- Metas ---

    fun saveGoals(goals: UserGoalsEntity) {
        viewModelScope.launch {
            repository.saveGoals(goals)
            _snackbar.value = "Metas diárias atualizadas!"
        }
    }

    fun createHealthConnectInstallIntent() = repository.healthConnect.createInstallIntent()

    class Factory(private val repository: HealthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HealthViewModel(repository) as T
        }
    }
}
