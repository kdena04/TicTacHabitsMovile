package com.example.tictachabitssmobile.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.tictachabitssmobile.ui.theme.BackgroundGradientEnd
import com.example.tictachabitssmobile.ui.theme.BackgroundGradientStart
import com.example.tictachabitssmobile.viewmodel.HabitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: HabitViewModel,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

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
                        text = "Configuración",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sección de Datos
                item {
                    SettingsSection(
                        title = "Gestión de Datos",
                        items = listOf(
                            SettingsItem(
                                icon = Icons.Default.Add,
                                title = "Crear hábitos de ejemplo",
                                subtitle = "Agrega algunos hábitos para comenzar",
                                onClick = { viewModel.createSampleHabits() }
                            ),
                            SettingsItem(
                                icon = Icons.Default.Refresh,
                                title = "Resetear hábitos diarios",
                                subtitle = "Marca todos los hábitos como no completados",
                                onClick = { showResetDialog = true }
                            )
                        )
                    )
                }

                // Sección de Información
                item {
                    SettingsSection(
                        title = "Información",
                        items = listOf(
                            SettingsItem(
                                icon = Icons.Default.Info,
                                title = "Versión de la app",
                                subtitle = "1.0.0",
                                onClick = { }
                            ),
                            SettingsItem(
                                icon = Icons.Default.Phone,
                                title = "Total de hábitos",
                                subtitle = "${uiState.habits.size} hábitos creados",
                                onClick = { }
                            ),
                            SettingsItem(
                                icon = Icons.Default.CheckCircle,
                                title = "Completados hoy",
                                subtitle = "${uiState.habits.count { it.done }} de ${uiState.habits.size}",
                                onClick = { }
                            )
                        )
                    )
                }

                // Sección de Zona Peligrosa
                item {
                    SettingsSection(
                        title = "Zona Peligrosa",
                        items = listOf(
                            SettingsItem(
                                icon = Icons.Default.Delete,
                                title = "Eliminar todos los hábitos",
                                subtitle = "Esta acción no se puede deshacer",
                                onClick = { showDeleteAllDialog = true },
                                isDestructive = true
                            )
                        )
                    )
                }
            }
        }
    }

    // Diálogo de confirmación para resetear
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Resetear Hábitos", color = Color.White) },
            text = {
                Text(
                    "¿Estás seguro de que quieres marcar todos los hábitos como no completados?",
                    color = Color.White.copy(0.8f)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetDailyHabits()
                        showResetDialog = false
                    }
                ) {
                    Text("Resetear", color = Color(0xFFFF9800))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancelar", color = Color.White.copy(0.7f))
                }
            },
            containerColor = Color(0xFF2E2E54)
        )
    }

    // Diálogo de confirmación para eliminar todo
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Eliminar Todo", color = Color.White) },
            text = {
                Text(
                    "¿Estás seguro de que quieres eliminar TODOS los hábitos? Esta acción no se puede deshacer.",
                    color = Color.White.copy(0.8f)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Eliminar todos los hábitos uno por uno
                        uiState.habits.forEach { habit ->
                            viewModel.deleteHabit(habit.id)
                        }
                        showDeleteAllDialog = false
                    }
                ) {
                    Text("Eliminar Todo", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancelar", color = Color.White.copy(0.7f))
                }
            },
            containerColor = Color(0xFF2E2E54)
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    items: List<SettingsItem>
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(0.1f)
            )
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    SettingsItemRow(
                        item = item,
                        showDivider = index < items.size - 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsItemRow(
    item: SettingsItem,
    showDivider: Boolean
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { item.onClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (item.isDestructive) Color.Red else Color.White,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (item.isDestructive) Color.Red else Color.White,
                    fontWeight = FontWeight.Medium
                )

                if (item.subtitle.isNotBlank()) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (item.isDestructive) Color.Red.copy(0.7f) else Color.White.copy(0.7f)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(0.5f)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                color = Color.White.copy(0.1f),
                thickness = 1.dp
            )
        }
    }
}

private data class SettingsItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String = "",
    val onClick: () -> Unit,
    val isDestructive: Boolean = false
)