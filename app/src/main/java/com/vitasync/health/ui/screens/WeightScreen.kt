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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vitasync.health.data.local.WeightEntryEntity
import com.vitasync.health.ui.HealthUiState
import com.vitasync.health.ui.components.WeightTrendChart
import com.vitasync.health.ui.components.formatDateTimePt
import com.vitasync.health.ui.theme.WeightBlue

@Composable
fun WeightScreen(
    uiState: HealthUiState,
    onAddWeight: (Double, String) -> Unit,
    onDeleteWeight: (WeightEntryEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val latest = uiState.latestWeight
    val heightMeters = (uiState.goals.heightCm / 100.0).coerceAtLeast(1.0)
    val bmi = latest?.let { it.weightKg / (heightMeters * heightMeters) }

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
                        text = "Controle de Peso",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Evolução corporal conectada ao Google Health",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pesar")
                }
            }
        }

        // Card destaque Peso Atual & IMC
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Peso Atual",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = latest?.let { "%.1f kg".format(it.weightKg) } ?: "-- kg",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = WeightBlue
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.MonitorWeight,
                            contentDescription = null,
                            tint = WeightBlue.copy(alpha = 0.25f),
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeightMetricChip(
                            label = "Meta",
                            value = "%.1f kg".format(uiState.goals.targetWeightKg),
                            modifier = Modifier.weight(1f)
                        )
                        WeightMetricChip(
                            label = "IMC",
                            value = bmi?.let { "%.1f".format(it) } ?: "--",
                            modifier = Modifier.weight(1f)
                        )
                        WeightMetricChip(
                            label = "Classificação",
                            value = bmiClassification(bmi),
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }
        }

        // Gráfico de tendência de peso
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Evolução do Peso",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    WeightTrendChart(
                        entries = uiState.weights,
                        targetWeightKg = uiState.goals.targetWeightKg,
                        lineColor = WeightBlue
                    )
                }
            }
        }

        item {
            Text(
                text = "Histórico de Pesagens (${uiState.weights.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.weights.isEmpty()) {
            item {
                Text(
                    text = "Nenhuma pesagem registrada ainda. Toque em 'Pesar' ou sincronize com o Google Health.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(uiState.weights, key = { it.id }) { entry ->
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
                                text = "%.1f kg".format(entry.weightKg),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = WeightBlue
                            )
                            Text(
                                text = formatDateTimePt(entry.timestampMillis) +
                                    if (entry.syncedToHealthConnect) " • Google Health" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (entry.note.isNotBlank()) {
                                Text(
                                    text = entry.note,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteWeight(entry) }) {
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

    if (showAddDialog) {
        AddWeightDialog(
            initialWeight = latest?.weightKg ?: uiState.goals.targetWeightKg,
            onDismiss = { showAddDialog = false },
            onSave = { kg, note ->
                showAddDialog = false
                onAddWeight(kg, note)
            }
        )
    }
}

@Composable
private fun WeightMetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

private fun bmiClassification(bmi: Double?): String = when {
    bmi == null -> "--"
    bmi < 18.5 -> "Abaixo"
    bmi < 25.0 -> "Normal"
    bmi < 30.0 -> "Sobrepeso"
    else -> "Obesidade"
}

@Composable
private fun AddWeightDialog(
    initialWeight: Double,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var weightText by remember { mutableStateOf("%.1f".format(initialWeight).replace(',', '.')) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Peso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text("Peso (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Observação (opcional)") },
                    placeholder = { Text("Ex: Em jejum pela manhã") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kg = weightText.replace(',', '.').toDoubleOrNull()
                    if (kg != null && kg in 20.0..350.0) {
                        onSave(kg, note.trim())
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
