package com.example.tictachabitssmobile.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tictachabitssmobile.data.Habit
import com.example.tictachabitssmobile.data.HabitCategory
import com.example.tictachabitssmobile.data.Priority
import kotlin.math.*

// 🥧 Gráfica de Dona - Completitud por Categoría
@Composable
fun CategoryCompletionDonutChart(
    habits: List<Habit>,
    modifier: Modifier = Modifier
) {
    val categoryData = habits.groupBy { it.category }
        .mapValues { (_, habits) ->
            val completed = habits.count { it.done }
            val total = habits.size
            if (total > 0) completed.toFloat() / total else 0f
        }
        .filter { it.value > 0 }

    val animatedProgress = categoryData.mapValues { (_, progress) ->
        val animatedValue by animateFloatAsState(
            targetValue = progress,
            animationSpec = tween(durationMillis = 1500, easing = EaseOutCubic),
            label = "CategoryProgress"
        )
        animatedValue
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🥧 Completitud por Categoría",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            if (categoryData.isEmpty()) {
                EmptyChartMessage("No hay datos de categorías")
            } else {
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DonutChart(
                        data = animatedProgress,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Centro con texto
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${(animatedProgress.values.average() * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Promedio",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Leyenda
                CategoryLegend(categoryData)
            }
        }
    }
}

// 📈 Gráfica de Barras - Progreso por Prioridad
@Composable
fun PriorityProgressBarChart(
    habits: List<Habit>,
    modifier: Modifier = Modifier
) {
    val priorityData = Priority.values().map { priority ->
        val priorityHabits = habits.filter { it.priority == priority }
        val completed = priorityHabits.count { it.done }
        val total = priorityHabits.size
        val percentage = if (total > 0) completed.toFloat() / total else 0f

        PriorityChartData(
            priority = priority,
            completed = completed,
            total = total,
            percentage = percentage
        )
    }.filter { it.total > 0 }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "📈 Progreso por Prioridad",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            if (priorityData.isEmpty()) {
                EmptyChartMessage("No hay datos de prioridades")
            } else {
                priorityData.forEach { data ->
                    PriorityBar(data = data)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

// 🔥 Gráfica de Barras Horizontales - Top Rachas
@Composable
fun TopStreaksChart(
    habits: List<Habit>,
    modifier: Modifier = Modifier
) {
    val topStreaks = habits
        .filter { it.streak > 0 }
        .sortedByDescending { it.streak }
        .take(7)

    val maxStreak = topStreaks.maxOfOrNull { it.streak } ?: 1

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "🔥 Top Rachas Actuales",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            if (topStreaks.isEmpty()) {
                EmptyChartMessage("Aún no tienes rachas activas")
            } else {
                topStreaks.forEachIndexed { index, habit ->
                    StreakBar(
                        habit = habit,
                        maxStreak = maxStreak,
                        rank = index + 1
                    )
                    if (index < topStreaks.size - 1) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

// Componentes auxiliares

@Composable
private fun DonutChart(
    data: Map<HabitCategory, Float>,
    modifier: Modifier = Modifier
) {
    val categories = data.keys.toList()
    val values = data.values.toList()

    Canvas(modifier = modifier) {
        val strokeWidth = 40.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        var startAngle = -90f

        values.forEachIndexed { index, value ->
            val sweepAngle = value * 360f
            val category = categories[index]

            drawArc(
                color = category.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(
                    center.x - radius,
                    center.y - radius
                ),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth)
            )

            startAngle += sweepAngle
        }
    }
}

@Composable
private fun CategoryLegend(
    data: Map<HabitCategory, Float>
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(data.toList()) { (category, percentage) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        color = category.color.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = category.color,
                            shape = RoundedCornerShape(2.dp)
                        )
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(percentage * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PriorityBar(
    data: PriorityChartData
) {
    val animatedProgress by animateFloatAsState(
        targetValue = data.percentage,
        animationSpec = tween(durationMillis = 1000, easing = EaseOutCubic),
        label = "PriorityProgress"
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = data.priority.displayName,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "${data.completed}/${data.total}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(0.8f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                data.priority.color,
                                data.priority.color.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${(animatedProgress * 100).toInt()}% completado",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(0.7f)
        )
    }
}

@Composable
private fun StreakBar(
    habit: Habit,
    maxStreak: Int,
    rank: Int
) {
    val animatedProgress by animateFloatAsState(
        targetValue = habit.streak.toFloat() / maxStreak,
        animationSpec = tween(durationMillis = 1000, delayMillis = rank * 100, easing = EaseOutCubic),
        label = "StreakProgress"
    )

    val rankColors = listOf(
        Color(0xFFFFD700), // Oro
        Color(0xFFC0C0C0), // Plata
        Color(0xFFCD7F32), // Bronce
        Color(0xFF4CAF50), // Verde
        Color(0xFF2196F3), // Azul
        Color(0xFF9C27B0), // Púrpura
        Color(0xFFFF9800)  // Naranja
    )

    val barColor = rankColors.getOrElse(rank - 1) { Color(0xFF757575) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ranking
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = barColor,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$rank",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${habit.icon} ${habit.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .clip(RoundedCornerShape(4.dp))
                        .background(barColor)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "${habit.streak}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "días",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(0.7f)
            )
        }
    }
}

@Composable
private fun EmptyChartMessage(
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📊",
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Data classes
private data class PriorityChartData(
    val priority: Priority,
    val completed: Int,
    val total: Int,
    val percentage: Float
)