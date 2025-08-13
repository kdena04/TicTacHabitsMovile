package com.example.tictachabitssmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.tictachabitssmobile.ui.components.CategoryCompletionDonutChart
import com.example.tictachabitssmobile.ui.components.PriorityProgressBarChart
import com.example.tictachabitssmobile.ui.components.TopStreaksChart
import com.example.tictachabitssmobile.ui.theme.BackgroundGradientEnd
import com.example.tictachabitssmobile.ui.theme.BackgroundGradientStart
import com.example.tictachabitssmobile.viewmodel.HabitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: HabitViewModel,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Calcular estadísticas básicas
    val totalHabits = uiState.habits.size
    val completedToday = uiState.habits.count { it.done }
    val completionRate = if (totalHabits > 0) (completedToday.toFloat() / totalHabits * 100).toInt() else 0
    val avgStreak = if (totalHabits > 0) uiState.habits.map { it.streak }.average().toInt() else 0
    val bestStreak = uiState.habits.maxOfOrNull { it.streak } ?: 0

    // Estadísticas por categoría y prioridad
    val categoryStats = uiState.habits.groupBy { it.category }.mapValues { it.value.size }
    val priorityStats = uiState.habits.groupBy { it.priority }.mapValues { it.value.size }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BackgroundGradientStart,
                        BackgroundGradientEnd
                    )
                )
            )
    ) {
        Column {
            // Top App Bar
            TopAppBar(
                title = {
                    Text(
                        text = "📊 Estadísticas",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                // Resumen rápido
                item {
                    QuickStatsCard(
                        totalHabits = totalHabits,
                        completedToday = completedToday,
                        completionRate = completionRate,
                        bestStreak = bestStreak
                    )
                }

                // 🥧 Gráfica de Dona - Completitud por Categoría
                item {
                    CategoryCompletionDonutChart(habits = uiState.habits)
                }

                // 📈 Gráfica de Barras - Progreso por Prioridad
                item {
                    PriorityProgressBarChart(habits = uiState.habits)
                }

                // 🔥 Gráfica de Top Rachas
                item {
                    TopStreaksChart(habits = uiState.habits)
                }

                // Estadísticas adicionales
                if (categoryStats.isNotEmpty() || priorityStats.isNotEmpty()) {
                    item {
                        AdditionalStatsCard(
                            categoryStats = categoryStats,
                            priorityStats = priorityStats,
                            avgStreak = avgStreak
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStatsCard(
    totalHabits: Int,
    completedToday: Int,
    completionRate: Int,
    bestStreak: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "📈 Resumen de Hoy",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickStatItem(
                    value = totalHabits.toString(),
                    label = "Total",
                    icon = "🎯"
                )

                QuickStatItem(
                    value = "$completedToday/$totalHabits",
                    label = "Completados",
                    icon = "✅"
                )

                QuickStatItem(
                    value = "$completionRate%",
                    label = "Progreso",
                    icon = "📊"
                )

                QuickStatItem(
                    value = bestStreak.toString(),
                    label = "Mejor Racha",
                    icon = "🔥"
                )
            }
        }
    }
}

@Composable
private fun QuickStatItem(
    value: String,
    label: String,
    icon: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(0.7f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AdditionalStatsCard(
    categoryStats: Map<*, Int>,
    priorityStats: Map<*, Int>,
    avgStreak: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "📋 Información Adicional",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Racha promedio
            StatRowComponent(
                label = "Racha promedio",
                value = "$avgStreak días",
                icon = "⭐"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Categoría más popular
            if (categoryStats.isNotEmpty()) {
                val mostPopularCategory = categoryStats.maxByOrNull { it.value }
                mostPopularCategory?.let { (category, count) ->
                    StatRowComponent(
                        label = "Categoría principal",
                        value = "${category.toString().lowercase().replaceFirstChar { it.uppercase() }} ($count)",
                        icon = "🏆"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prioridad más común
            if (priorityStats.isNotEmpty()) {
                val mostCommonPriority = priorityStats.maxByOrNull { it.value }
                mostCommonPriority?.let { (priority, count) ->
                    StatRowComponent(
                        label = "Prioridad más usada",
                        value = "${priority.toString().lowercase().replaceFirstChar { it.uppercase() }} ($count)",
                        icon = "🎯"
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRowComponent(
    label: String,
    value: String,
    icon: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(0.8f)
            )
        }

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}