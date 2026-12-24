package com.vitasync.health.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vitasync.health.data.local.SleepEntryEntity
import com.vitasync.health.data.local.WeightEntryEntity
import com.vitasync.health.ui.theme.SleepAwakeOrange
import com.vitasync.health.ui.theme.SleepDeepPurple
import com.vitasync.health.ui.theme.SleepLightBlue
import com.vitasync.health.ui.theme.SleepRemCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDateTimePt(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR"))
    return sdf.format(Date(millis))
}

fun formatDatePt(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    return sdf.format(Date(millis))
}

fun formatTimePt(millis: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale("pt", "BR"))
    return sdf.format(Date(millis))
}

fun formatDurationMinutes(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return "${h}h %02dm".format(m)
}

@Composable
fun CircularScoreRing(
    progress: Float,
    color: Color,
    centerTitle: String,
    centerSubtitle: String,
    size: Dp = 112.dp,
    strokeWidth: Dp = 11.dp
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val diameter = this.size.minDimension - strokeWidth.toPx()
            val topLeft = Offset(strokeWidth.toPx() / 2f, strokeWidth.toPx() / 2f)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    valueGrams: Double,
    goalGrams: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (goalGrams > 0) (valueGrams / goalGrams).toFloat().coerceIn(0f, 1f) else 0f
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "%.1fg / %.0fg".format(valueGrams, goalGrams),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun WeightTrendChart(
    entries: List<WeightEntryEntity>,
    targetWeightKg: Double,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val sorted = entries.take(14).reversed()
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val targetColor = MaterialTheme.colorScheme.primary

    if (sorted.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Adicione pelo menos 2 pesagens para ver o gráfico de evolução.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val allVals = sorted.map { it.weightKg } + targetWeightKg
    val minW = (allVals.minOrNull() ?: 50.0) - 1.5
    val maxW = (allVals.maxOrNull() ?: 90.0) + 1.5
    val range = (maxW - minW).coerceAtLeast(1.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 16f
            val usableW = w - padX * 2

            fun yFor(weight: Double): Float {
                val ratio = ((weight - minW) / range).toFloat()
                return h - (ratio * h)
            }

            // Linhas horizontais de grade
            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Linha tracejada da meta de peso
            val targetY = yFor(targetWeightKg)
            drawLine(
                color = targetColor.copy(alpha = 0.7f),
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 1.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
            )

            val path = Path()
            val points = sorted.mapIndexed { index, item ->
                val x = padX + (usableW * index / (sorted.size - 1).coerceAtLeast(1))
                val y = yFor(item.weightKg)
                Offset(x, y)
            }

            points.forEachIndexed { i, pt ->
                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }

            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            points.forEach { pt ->
                drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDatePt(sorted.first().timestampMillis),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Meta: %.1f kg".format(targetWeightKg),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = formatDatePt(sorted.last().timestampMillis),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SleepStagesBar(
    entry: SleepEntryEntity,
    modifier: Modifier = Modifier
) {
    val total = (entry.deepMinutes + entry.remMinutes + entry.lightMinutes + entry.awakeMinutes)
        .coerceAtLeast(1).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
        ) {
            if (entry.deepMinutes > 0) {
                Box(
                    modifier = Modifier
                        .weight(entry.deepMinutes / total)
                        .height(14.dp)
                        .background(SleepDeepPurple)
                )
            }
            if (entry.remMinutes > 0) {
                Box(
                    modifier = Modifier
                        .weight(entry.remMinutes / total)
                        .height(14.dp)
                        .background(SleepRemCyan)
                )
            }
            if (entry.lightMinutes > 0) {
                Box(
                    modifier = Modifier
                        .weight(entry.lightMinutes / total)
                        .height(14.dp)
                        .background(SleepLightBlue)
                )
            }
            if (entry.awakeMinutes > 0) {
                Box(
                    modifier = Modifier
                        .weight(entry.awakeMinutes / total)
                        .height(14.dp)
                        .background(SleepAwakeOrange)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StageLegendDot("Profundo", "${entry.deepMinutes}m", SleepDeepPurple)
            StageLegendDot("REM", "${entry.remMinutes}m", SleepRemCyan)
            StageLegendDot("Leve", "${entry.lightMinutes}m", SleepLightBlue)
            StageLegendDot("Acordado", "${entry.awakeMinutes}m", SleepAwakeOrange)
        }
    }
}

@Composable
private fun StageLegendDot(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
