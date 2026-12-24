package com.vitasync.health.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.WeightRecord
import com.vitasync.health.data.healthconnect.HealthConnectAvailability
import com.vitasync.health.data.local.UserGoalsEntity
import com.vitasync.health.ui.HealthUiState
import com.vitasync.health.ui.theme.SuccessGreen

@Composable
fun GoogleHealthScreen(
    uiState: HealthUiState,
    onRequestHealthPermissions: () -> Unit,
    onInstallHealthConnect: () -> Unit,
    onSyncNow: () -> Unit,
    onSaveGoals: (UserGoalsEntity) -> Unit
) {
    val hcStatus = uiState.healthConnectStatus
    val goals = uiState.goals

    var calGoal by remember(goals) { mutableStateOf(goals.dailyCalorieGoal.toInt().toString()) }
    var carbsGoal by remember(goals) { mutableStateOf(goals.dailyCarbsGoalGrams.toInt().toString()) }
    var proteinGoal by remember(goals) { mutableStateOf(goals.dailyProteinGoalGrams.toInt().toString()) }
    var fatGoal by remember(goals) { mutableStateOf(goals.dailyFatGoalGrams.toInt().toString()) }
    var weightGoal by remember(goals) { mutableStateOf("%.1f".format(goals.targetWeightKg).replace(',', '.')) }
    var heightCm by remember(goals) { mutableStateOf(goals.heightCm.toInt().toString()) }
    var sleepHours by remember(goals) { mutableStateOf("%.1f".format(goals.sleepGoalMinutes / 60.0).replace(',', '.')) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Google Health & Metas",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Conexão oficial com o Google Health Connect",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Card de conexão Google Health Connect
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = if (hcStatus.allPermissionsGranted) SuccessGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Column {
                            Text(
                                text = "Google Health Connect",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    hcStatus.availability == HealthConnectAvailability.NOT_SUPPORTED ->
                                        "Indisponível neste dispositivo"
                                    hcStatus.availability == HealthConnectAvailability.UPDATE_REQUIRED ->
                                        "Instale ou atualize o Health Connect na Play Store"
                                    hcStatus.allPermissionsGranted ->
                                        "Conectado e sincronizado"
                                    else ->
                                        "Disponível — conceda as permissões abaixo"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Checklist de permissões
                    val granted = hcStatus.grantedPermissions
                    PermissionStatusRow(
                        label = "Peso (Leitura e Escrita)",
                        granted = granted.contains(HealthPermission.getReadPermission(WeightRecord::class)) &&
                            granted.contains(HealthPermission.getWritePermission(WeightRecord::class))
                    )
                    PermissionStatusRow(
                        label = "Nutrição — Calorias, Carboidratos e Proteínas",
                        granted = granted.contains(HealthPermission.getReadPermission(NutritionRecord::class)) &&
                            granted.contains(HealthPermission.getWritePermission(NutritionRecord::class))
                    )
                    PermissionStatusRow(
                        label = "Sono — Duração e Estágios",
                        granted = granted.contains(HealthPermission.getReadPermission(SleepSessionRecord::class)) &&
                            granted.contains(HealthPermission.getWritePermission(SleepSessionRecord::class))
                    )

                    when (hcStatus.availability) {
                        HealthConnectAvailability.AVAILABLE -> {
                            if (!hcStatus.allPermissionsGranted) {
                                Button(
                                    onClick = onRequestHealthPermissions,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Conectar ao Google Health")
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onSyncNow,
                                        enabled = !uiState.isSyncing,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        if (uiState.isSyncing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        } else {
                                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sincronizar")
                                    }
                                    OutlinedButton(
                                        onClick = onRequestHealthPermissions,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Permissões")
                                    }
                                }
                            }
                        }

                        HealthConnectAvailability.UPDATE_REQUIRED -> {
                            Button(
                                onClick = onInstallHealthConnect,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Instalar Google Health Connect")
                            }
                        }

                        HealthConnectAvailability.NOT_SUPPORTED -> {
                            Text(
                                text = "Seu aparelho ainda pode usar todas as funções do VitaSync offline. Em aparelhos com Android 9+ e Google Play, instale o Health Connect para sincronização automática.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Card de Metas Pessoais
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Minhas Metas Diárias",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = calGoal,
                            onValueChange = { calGoal = it.filter(Char::isDigit) },
                            label = { Text("Calorias (kcal)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = carbsGoal,
                            onValueChange = { carbsGoal = it.filter(Char::isDigit) },
                            label = { Text("Carboidratos (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = proteinGoal,
                            onValueChange = { proteinGoal = it.filter(Char::isDigit) },
                            label = { Text("Proteínas (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fatGoal,
                            onValueChange = { fatGoal = it.filter(Char::isDigit) },
                            label = { Text("Gorduras (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightGoal,
                            onValueChange = { weightGoal = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            label = { Text("Meta Peso (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it.filter(Char::isDigit) },
                            label = { Text("Altura (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = sleepHours,
                        onValueChange = { sleepHours = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text("Meta de Sono (horas/noite)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val updated = UserGoalsEntity(
                                id = 1,
                                dailyCalorieGoal = calGoal.toDoubleOrNull()?.coerceIn(800.0, 6000.0) ?: goals.dailyCalorieGoal,
                                dailyCarbsGoalGrams = carbsGoal.toDoubleOrNull()?.coerceIn(20.0, 900.0) ?: goals.dailyCarbsGoalGrams,
                                dailyProteinGoalGrams = proteinGoal.toDoubleOrNull()?.coerceIn(20.0, 400.0) ?: goals.dailyProteinGoalGrams,
                                dailyFatGoalGrams = fatGoal.toDoubleOrNull()?.coerceIn(15.0, 300.0) ?: goals.dailyFatGoalGrams,
                                targetWeightKg = weightGoal.replace(',', '.').toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: goals.targetWeightKg,
                                heightCm = heightCm.toDoubleOrNull()?.coerceIn(100.0, 240.0) ?: goals.heightCm,
                                sleepGoalMinutes = ((sleepHours.replace(',', '.').toDoubleOrNull() ?: 8.0) * 60.0).toInt().coerceIn(240, 720)
                            )
                            onSaveGoals(updated)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Salvar Metas")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PermissionStatusRow(label: String, granted: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = if (granted) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (granted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
