package com.example.tictachabitssmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.tictachabitssmobile.data.Habit
import com.example.tictachabitssmobile.data.HabitCategory
import com.example.tictachabitssmobile.data.Priority
import com.example.tictachabitssmobile.ui.components.*
import com.example.tictachabitssmobile.ui.navigation.Screen
import com.example.tictachabitssmobile.ui.theme.*
import com.example.tictachabitssmobile.viewmodel.HabitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: HabitViewModel,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<Habit?>(null) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }

    // Calcular progreso en tiempo real
    val completedCount = uiState.habits.count { it.done }
    val totalCount = uiState.habits.size
    val completionPercentage = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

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
            // Top App Bar personalizado
            TopAppBar(
                title = {
                    Text(
                        text = "TicTacHabits",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showSearchBar = !showSearchBar }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filtrar",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { navController.navigate(Screen.Stats.route) }) {
                        Icon(
                            Icons.Default.BarChart,
                            contentDescription = "Estadísticas",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            // Barra de búsqueda
            if (showSearchBar) {
                SearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::setSearchQuery,
                    onClose = { showSearchBar = false }
                )
            }

            // Contenido principal
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
            ) {
                // Tarjeta de progreso
                item {
                    ProgressCard(
                        completionPercentage = completionPercentage,
                        completedCount = completedCount,
                        totalCount = totalCount
                    )
                }

                // Filtros activos
                if (uiState.selectedCategory != null || uiState.selectedPriority != null) {
                    item {
                        FilterChipsRow(
                            selectedCategory = uiState.selectedCategory,
                            selectedPriority = uiState.selectedPriority,
                            onClearCategory = { viewModel.setSelectedCategory(null) },
                            onClearPriority = { viewModel.setSelectedPriority(null) },
                            onClearAll = viewModel::clearFilters
                        )
                    }
                }

                // Lista de hábitos
                items(
                    items = uiState.habits,
                    key = { it.id }
                ) { habit ->
                    HabitCard(
                        habit = habit,
                        onToggle = { viewModel.toggleHabit(habit.id) },
                        onEdit = {
                            habitToEdit = habit
                            showEditDialog = true
                        },
                        onDelete = { viewModel.deleteHabit(habit.id) }
                    )
                }

                // Estado vacío
                if (uiState.habits.isEmpty() && !uiState.isLoading) {
                    item {
                        EmptyStateCard(
                            onCreateSample = viewModel::createSampleHabits,
                            hasFilters = uiState.selectedCategory != null ||
                                    uiState.selectedPriority != null ||
                                    uiState.searchQuery.isNotBlank()
                        )
                    }
                }
            }
        }

        // FAB para agregar hábitos
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = PrimaryColor,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agregar hábito")
        }

        // Loading overlay
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        }

        // Diálogos
        if (showAddDialog) {
            AddHabitDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, icon, category, priority ->
                    viewModel.addHabit(name, icon, category, priority)
                    showAddDialog = false
                }
            )
        }

        if (showEditDialog && habitToEdit != null) {
            EditHabitDialog(
                habit = habitToEdit!!,
                onDismiss = {
                    showEditDialog = false
                    habitToEdit = null
                },
                onSave = { name, icon, category, priority ->
                    viewModel.editHabit(habitToEdit!!.id, name, icon, category, priority)
                    showEditDialog = false
                    habitToEdit = null
                }
            )
        }

        if (showFilterDialog) {
            FilterDialog(
                selectedCategory = uiState.selectedCategory,
                selectedPriority = uiState.selectedPriority,
                onCategoryChange = viewModel::setSelectedCategory,
                onPriorityChange = viewModel::setSelectedPriority,
                onDismiss = { showFilterDialog = false },
                onClearAll = {
                    viewModel.clearFilters()
                    showFilterDialog = false
                }
            )
        }
    }

    // Error handling
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Aquí puedes mostrar un Snackbar o Toast
            viewModel.clearError()
        }
    }
}