package com.example.tictachabitssmobile.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    object Habits : Screen("habits", "Hábitos", Icons.Default.Home)
    object Stats : Screen("stats", "Estadísticas", Icons.Default.BarChart)
    object Settings : Screen("settings", "Configuración", Icons.Default.Settings)
}