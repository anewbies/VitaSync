package com.vitasync.health.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.vitasync.health.data.food.ScannedFood
import com.vitasync.health.data.local.FoodLogEntity
import com.vitasync.health.data.local.MealType
import com.vitasync.health.ui.HealthUiState
import com.vitasync.health.ui.ScannerUiState
import com.vitasync.health.ui.scanner.CameraScanMode
import com.vitasync.health.ui.scanner.FoodCameraView
import com.vitasync.health.ui.theme.CarbsAmber
import com.vitasync.health.ui.theme.FatBlue
import com.vitasync.health.ui.theme.ProteinRose
import com.vitasync.health.ui.theme.TealPrimary

private enum class ScannerTab(val label: String) {
    BARCODE("Código"),
    PHOTO_OCR("Foto / Rótulo"),
    SEARCH("Buscar")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    uiState: HealthUiState,
    scannerState: ScannerUiState,
    onBarcodeDetected: (String) -> Unit,
    onPhotoAnalyzed: (ScannedFood?, String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFood: (ScannedFood) -> Unit,
    onClearSelectedFood: () -> Unit,
    onLogFood: (ScannedFood, Double, MealType) -> Unit,
    onDeleteFoodLog: (FoodLogEntity) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(ScannerTab.BARCODE) }
    var showManualDialog by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Scanner de Alimentos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Calorias, proteínas e carboidratos em segundos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showManualDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Manual")
                }
            }
        }

        // Seletor de modo: Código de Barras | Foto / Rótulo | Buscar
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ScannerTab.entries.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(index, ScannerTab.entries.size),
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }

        // Câmera ou Busca
        if (activeTab == ScannerTab.BARCODE || activeTab == ScannerTab.PHOTO_OCR) {
            item {
                if (hasCameraPermission) {
                    val mode = if (activeTab == ScannerTab.BARCODE) {
                        CameraScanMode.BARCODE
                    } else {
                        CameraScanMode.FOOD_AI_OCR
                    }
                    FoodCameraView(
                        mode = mode,
                        isProcessing = scannerState.isSearching,
                        onBarcodeDetected = onBarcodeDetected,
                        onFoodAnalyzed = onPhotoAnalyzed
                    )
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Permissão de câmera necessária",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Permita o acesso à câmera para escanear códigos de barras, rótulos nutricionais e alimentos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
                            ) {
                                Text("Ativar Câmera")
                            }
                        }
                    }
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = scannerState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Buscar alimento (TACO + Open Food Facts)") },
                    placeholder = { Text("Ex: frango, arroz, banana, whey...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (scannerState.isSearching) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else if (scannerState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Limpar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }

        // Mensagem de status do scanner
        scannerState.statusMessage?.let { statusMsg ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = statusMsg,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Card de resultado do alimento escaneado/selecionado
        scannerState.selectedFood?.let { selected ->
            item {
                ScannedFoodResultCard(
                    food = selected,
                    onClose = onClearSelectedFood,
                    onConfirm = onLogFood
                )
            }
        }

        // Resultados da busca na aba Buscar
        if (activeTab == ScannerTab.SEARCH) {
            items(scannerState.searchResults.take(20)) { food ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFood(food) },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = food.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${food.brand.ifBlank { food.sourceLabel }} • por 100g",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Carbo %.1fg • Prot %.1fg • Gord %.1fg".format(
                                    food.carbsPer100g,
                                    food.proteinPer100g,
                                    food.fatPer100g
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "${food.caloriesPer100g.toInt()} kcal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Diário alimentar de hoje
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Refeições de Hoje (${uiState.todayFoodLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.todayFoodLogs.isEmpty()) {
            item {
                Text(
                    text = "Os alimentos escaneados hoje aparecerão aqui e serão sincronizados com o Google Health.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(uiState.todayFoodLogs, key = { "log_${it.id}" }) { item ->
                val mealLabel = runCatching { MealType.valueOf(item.mealType).labelPt }.getOrDefault("Refeição")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$mealLabel • %.0fg${if (item.syncedToHealthConnect) " • Google Health" else ""}".format(item.portionGrams),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${item.caloriesKcal.toInt()} kcal | Carbo %.1fg | Prot %.1fg | Gord %.1fg".format(
                                    item.carbsGrams,
                                    item.proteinGrams,
                                    item.fatGrams
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteFoodLog(item) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Remover",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showManualDialog) {
        ManualFoodDialog(
            onDismiss = { showManualDialog = false },
            onSave = { food, grams, meal ->
                showManualDialog = false
                onLogFood(food, grams, meal)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScannedFoodResultCard(
    food: ScannedFood,
    onClose: () -> Unit,
    onConfirm: (ScannedFood, Double, MealType) -> Unit
) {
    var portionText by remember(food) { mutableStateOf(food.defaultServingGrams.toInt().toString()) }
    var selectedMeal by remember { mutableStateOf(MealType.LUNCH) }
    val grams = portionText.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 3000.0) ?: 100.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = buildString {
                            if (food.brand.isNotBlank()) append("${food.brand} • ")
                            append(food.sourceLabel)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                }
            }

            // Destaque Calorias, Carboidratos, Proteínas e Gorduras
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MacroHighlightPill("Calorias", "${food.scaledCalories(grams).toInt()} kcal", TealPrimary)
                MacroHighlightPill("Carbo", "%.1fg".format(food.scaledCarbs(grams)), CarbsAmber)
                MacroHighlightPill("Proteína", "%.1fg".format(food.scaledProtein(grams)), ProteinRose)
                MacroHighlightPill("Gordura", "%.1fg".format(food.scaledFat(grams)), FatBlue)
            }

            // Porção em gramas
            OutlinedTextField(
                value = portionText,
                onValueChange = { portionText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                label = { Text("Porção consumida (gramas)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50, 100, 150, 200).forEach { preset ->
                    FilterChip(
                        selected = grams.toInt() == preset,
                        onClick = { portionText = preset.toString() },
                        label = { Text("${preset}g") }
                    )
                }
            }

            // Tipo de refeição
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MealType.entries.forEach { meal ->
                    FilterChip(
                        selected = selectedMeal == meal,
                        onClick = { selectedMeal = meal },
                        label = { Text(meal.labelPt) }
                    )
                }
            }

            Button(
                onClick = { onConfirm(food, grams, selectedMeal) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Adicionar ao Diário & Google Health")
            }
        }
    }
}

@Composable
private fun MacroHighlightPill(label: String, value: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ManualFoodDialog(
    onDismiss: () -> Unit,
    onSave: (ScannedFood, Double, MealType) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("0") }
    var portion by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo Alimento Manual") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do alimento") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    label = { Text("Porção (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Calorias da porção (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carboidratos (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Proteínas (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Gorduras (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = portion.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                    val factor = 100.0 / p
                    val food = ScannedFood(
                        name = name.trim().ifBlank { "Alimento Manual" },
                        brand = "Manual",
                        caloriesPer100g = (calories.replace(',', '.').toDoubleOrNull() ?: 0.0) * factor,
                        carbsPer100g = (carbs.replace(',', '.').toDoubleOrNull() ?: 0.0) * factor,
                        proteinPer100g = (protein.replace(',', '.').toDoubleOrNull() ?: 0.0) * factor,
                        fatPer100g = (fat.replace(',', '.').toDoubleOrNull() ?: 0.0) * factor,
                        defaultServingGrams = p,
                        sourceLabel = "Entrada Manual"
                    )
                    onSave(food, p, MealType.LUNCH)
                },
                enabled = name.isNotBlank() && calories.isNotBlank()
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
