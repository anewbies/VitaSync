package com.vitasync.health.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vitasync.health.data.healthconnect.HealthConnectAvailability
import com.vitasync.health.data.local.MealType
import com.vitasync.health.ui.HealthUiState
import com.vitasync.health.ui.components.CircularScoreRing
import com.vitasync.health.ui.components.MacroProgressBar
import com.vitasync.health.ui.components.formatDurationMinutes
import com.vitasync.health.ui.theme.CarbsAmber
import com.vitasync.health.ui.theme.FatBlue
import com.vitasync.health.ui.theme.ProteinRose
import com.vitasync.health.ui.theme.SleepIndigo
import com.vitasync.health.ui.theme.SuccessGreen
import com.vitasync.health.ui.theme.TealPrimary
import com.vitasync.health.ui.theme.WeightBlue

@Composable
fun DashboardScreen(
    uiState: HealthUiState,
    onNavigateToScanner: () -> Unit,
    onNavigateToWeight: () -> Unit,
    onNavigateToSleep: () -> Unit,
    onNavigateToGoogleHealth: () -> Unit,
    onSyncNow: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VitaSync",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Seu monitoramento diário de saúde",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = onNavigateToScanner,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Escanear")
                }
            }
        }

        // Banner Google Health Connect
        item {
            val connected = uiState.healthConnectStatus.allPermissionsGranted
            val available = uiState.healthConnectStatus.availability == HealthConnectAvailability.AVAILABLE
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToGoogleHealth() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (connected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (connected) Icons.Rounded.CheckCircle else Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = if (connected) SuccessGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Google Health Connect",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    connected -> "Conectado • Peso, Nutrição e Sono"
                                    available -> "Toque para conectar e sincronizar"
                                    else -> "Toque para configurar no dispositivo"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (connected) {
                        FilledTonalButton(
                            onClick = onSyncNow,
                            enabled = !uiState.isSyncing,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (uiState.isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Sincronizar")
                            }
                        }
                    }
                }
            }
        }

        // Card principal de Calorias & Macros (Carboidratos, Proteínas, Gorduras)
        item {
            val macros = uiState.todayMacros
            val goals = uiState.goals
            val calProgress = if (goals.dailyCalorieGoal > 0) {
                (macros.caloriesKcal / goals.dailyCalorieGoal).toFloat()
            } else 0f

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nutrição de Hoje",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Meta: ${goals.dailyCalorieGoal.toInt()} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        CircularScoreRing(
                            progress = calProgress,
                            color = TealPrimary,
                            centerTitle = "${macros.caloriesKcal.toInt()}",
                            centerSubtitle = "kcal",
                            size = 114.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MacroProgressBar(
                                label = "Carboidratos",
                                valueGrams = macros.carbsGrams,
                                goalGrams = goals.dailyCarbsGoalGrams,
                                color = CarbsAmber
                            )
                            MacroProgressBar(
                                label = "Proteínas",
                                valueGrams = macros.proteinGrams,
                                goalGrams = goals.dailyProteinGoalGrams,
                                color = ProteinRose
                            )
                            MacroProgressBar(
                                label = "Gorduras",
                                valueGrams = macros.fatGrams,
                                goalGrams = goals.dailyFatGoalGrams,
                                color = FatBlue
                            )
                        }
                    }

                    Button(
                        onClick = onNavigateToScanner,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Escanear Alimento (Calorias, Proteína e Carbo)")
                    }
                }
            }
        }

        // Cards lado a lado: Peso & Qualidade do Sono
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card Peso
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToWeight() },
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonitorWeight,
                                contentDescription = null,
                                tint = WeightBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Peso",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val latestWeight = uiState.latestWeight
                        if (latestWeight != null) {
                            Text(
                                text = "%.1f kg".format(latestWeight.weightKg),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = WeightBlue
                            )
                            val diff = latestWeight.weightKg - uiState.goals.targetWeightKg
                            val diffText = when {
                                diff > 0.1 -> "%.1f kg acima da meta".format(diff)
                                diff < -0.1 -> "%.1f kg abaixo da meta".format(-diff)
                                else -> "Na meta!"
                            }
                            Text(
                                text = diffText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "-- kg",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Toque para registrar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Card Sono
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToSleep() },
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = SleepIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Sono",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val latestSleep = uiState.latestSleep
                        if (latestSleep != null) {
                            Text(
                                text = "${latestSleep.qualityScore}%",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = SleepIndigo
                            )
                            Text(
                                text = "Duração: ${formatDurationMinutes(latestSleep.durationMinutes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "-- %",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Toque para registrar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Lista rápida de refeições registradas hoje
        item {
            Text(
                text = "Alimentos registrados hoje (${uiState.todayFoodLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.todayFoodLogs.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nenhum alimento registrado hoje",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Escaneie um código de barras, fotografe um alimento ou busque na Tabela TACO.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.todayFoodLogs, key = { it.id }) { food ->
                val mealLabel = runCatching { MealType.valueOf(food.mealType).labelPt }
                    .getOrDefault("Refeição")
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                                text = "$mealLabel • %.0fg".format(food.portionGrams),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Carbo %.1fg • Prot %.1fg • Gord %.1fg".format(
                                    food.carbsGrams,
                                    food.proteinGrams,
                                    food.fatGrams
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "${food.caloriesKcal.toInt()} kcal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
