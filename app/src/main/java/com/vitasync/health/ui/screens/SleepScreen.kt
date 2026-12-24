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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vitasync.health.data.local.SleepEntryEntity
import com.vitasync.health.ui.HealthUiState
import com.vitasync.health.ui.components.CircularScoreRing
import com.vitasync.health.ui.components.SleepStagesBar
import com.vitasync.health.ui.components.formatDatePt
import com.vitasync.health.ui.components.formatDurationMinutes
import com.vitasync.health.ui.components.formatTimePt
import com.vitasync.health.ui.theme.SleepIndigo
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

@Composable
fun SleepScreen(
    uiState: HealthUiState,
    onAddSleep: (Long, Long, Int, Int, Int, Int, Int, String) -> Unit,
    onDeleteSleep: (SleepEntryEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val latest = uiState.latestSleep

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
                        text = "Qualidade do Sono",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Duração, estágios e pontuação via Google Health",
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
                    Text("Sono")
                }
            }
        }

        // Card principal da última noite de sono
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (latest != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            CircularScoreRing(
                                progress = latest.qualityScore / 100f,
                                color = SleepIndigo,
                                centerTitle = "${latest.qualityScore}%",
                                centerSubtitle = sleepQualityLabel(latest.qualityScore),
                                size = 114.dp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Última Noite",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatDurationMinutes(latest.durationMinutes),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SleepIndigo
                                )
                                Text(
                                    text = "${formatTimePt(latest.startTimeMillis)} → ${formatTimePt(latest.endTimeMillis)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Meta: ${formatDurationMinutes(uiState.goals.sleepGoalMinutes)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        SleepStagesBar(entry = latest)
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = SleepIndigo,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Nenhum registro de sono ainda",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Registre sua noite de sono ou sincronize dados do seu smartwatch via Google Health Connect.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Histórico de noites
        item {
            Text(
                text = "Histórico de Sono (${uiState.sleepEntries.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(uiState.sleepEntries, key = { it.id }) { entry ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${formatDurationMinutes(entry.durationMinutes)} • Qualidade ${entry.qualityScore}% (${sleepQualityLabel(entry.qualityScore)})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SleepIndigo
                            )
                            Text(
                                text = "${formatDatePt(entry.endTimeMillis)} (${formatTimePt(entry.startTimeMillis)} - ${formatTimePt(entry.endTimeMillis)})" +
                                    if (entry.syncedToHealthConnect) " • Google Health" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteSleep(entry) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Remover",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    SleepStagesBar(entry = entry)
                    if (entry.notes.isNotBlank()) {
                        Text(
                            text = entry.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showAddDialog) {
        AddSleepDialog(
            onDismiss = { showAddDialog = false },
            onSave = { startMs, endMs, quality, deep, rem, light, awake, notes ->
                showAddDialog = false
                onAddSleep(startMs, endMs, quality, deep, rem, light, awake, notes)
            }
        )
    }
}

private fun sleepQualityLabel(score: Int): String = when {
    score >= 85 -> "Excelente"
    score >= 70 -> "Bom"
    score >= 50 -> "Regular"
    else -> "Baixo"
}

@Composable
private fun AddSleepDialog(
    onDismiss: () -> Unit,
    onSave: (Long, Long, Int, Int, Int, Int, Int, String) -> Unit
) {
    var sleepHours by remember { mutableFloatStateOf(7.5f) }
    var qualityScore by remember { mutableFloatStateOf(82f) }
    var notes by remember { mutableStateOf("") }

    val totalMinutes = (sleepHours * 60f).roundToInt()
    val deepRatio = 0.14f + (qualityScore / 100f) * 0.12f
    val remRatio = 0.16f + (qualityScore / 100f) * 0.10f
    val awakeRatio = (1f - qualityScore / 100f) * 0.15f

    val deepMin = (totalMinutes * deepRatio).roundToInt()
    val remMin = (totalMinutes * remRatio).roundToInt()
    val awakeMin = (totalMinutes * awakeRatio).roundToInt()
    val lightMin = (totalMinutes - deepMin - remMin - awakeMin).coerceAtLeast(0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Sono") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Duração: ${formatDurationMinutes(totalMinutes)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = sleepHours,
                    onValueChange = { sleepHours = it },
                    valueRange = 2f..12f,
                    steps = 39
                )

                Text(
                    text = "Qualidade percebida: ${qualityScore.roundToInt()}% (${sleepQualityLabel(qualityScore.roundToInt())})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = qualityScore,
                    onValueChange = { qualityScore = it },
                    valueRange = 20f..100f
                )

                Text(
                    text = "Estágios estimados: Profundo ${deepMin}m • REM ${remMin}m • Leve ${lightMin}m • Acordado ${awakeMin}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observação (opcional)") },
                    placeholder = { Text("Ex: Dormi bem sem acordar") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val zone = ZoneId.systemDefault()
                    val wakeInstant = LocalDate.now().atTime(LocalTime.of(7, 0)).atZone(zone).toInstant()
                    val sleepInstant = wakeInstant.minusSeconds(totalMinutes * 60L)
                    onSave(
                        sleepInstant.toEpochMilli(),
                        wakeInstant.toEpochMilli(),
                        qualityScore.roundToInt(),
                        deepMin,
                        remMin,
                        lightMin,
                        awakeMin,
                        notes.trim()
                    )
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
