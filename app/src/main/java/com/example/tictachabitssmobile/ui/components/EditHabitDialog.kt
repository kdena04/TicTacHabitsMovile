package com.example.tictachabitssmobile.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.tictachabitssmobile.data.Habit
import com.example.tictachabitssmobile.data.HabitCategory
import com.example.tictachabitssmobile.data.HabitIcons
import com.example.tictachabitssmobile.data.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitDialog(
    habit: Habit,
    onDismiss: () -> Unit,
    onSave: (name: String, icon: String, category: HabitCategory, priority: Priority) -> Unit
) {
    var name by remember { mutableStateOf(habit.name) }
    var selectedIcon by remember { mutableStateOf(habit.icon) }
    var selectedCategory by remember { mutableStateOf(habit.category) }
    var selectedPriority by remember { mutableStateOf(habit.priority) }

    // Obtener iconos según la categoría seleccionada
    val categoryIcons = HabitIcons.categories[selectedCategory] ?: HabitIcons.icons.take(5)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2E2E54)
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Título
                Text(
                    text = "Editar Hábito",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                // Campo de nombre
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del hábito", color = Color.White.copy(0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(0.5f)
                    )
                )

                // Información de estadísticas del hábito
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Estadísticas",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Racha Actual",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(0.7f)
                                )
                                Text(
                                    text = "${habit.streak} días",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFFF9800),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column {
                                Text(
                                    text = "Estado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(0.7f)
                                )
                                Text(
                                    text = if (habit.done) "Completado" else "Pendiente",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (habit.done) Color(0xFF4CAF50) else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Selección de icono
                Column {
                    Text(
                        text = "Icono:",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categoryIcons) { icon ->
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(
                                        color = if (selectedIcon == icon)
                                            Color.White.copy(0.3f)
                                        else
                                            Color.White.copy(0.1f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedIcon = icon },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = icon,
                                    fontSize = 24.sp
                                )
                            }
                        }
                    }
                }

                // Selección de categoría
                Column {
                    Text(
                        text = "Categoría:",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(HabitCategory.values()) { category ->
                            FilterChip(
                                onClick = {
                                    selectedCategory = category
                                    // Mantener el icono actual si está en la nueva categoría
                                    if (selectedIcon !in (HabitIcons.categories[category] ?: emptyList())) {
                                        selectedIcon = HabitIcons.categories[category]?.first() ?: selectedIcon
                                    }
                                },
                                label = {
                                    Text(
                                        text = category.displayName,
                                        color = if (selectedCategory == category) Color.White else Color.Black
                                    )
                                },
                                selected = selectedCategory == category,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = category.color,
                                    containerColor = Color.White.copy(0.9f)
                                )
                            )
                        }
                    }
                }

                // Selección de prioridad
                Column {
                    Text(
                        text = "Prioridad:",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Priority.values().forEach { priority ->
                            FilterChip(
                                onClick = { selectedPriority = priority },
                                label = {
                                    Text(
                                        text = priority.displayName,
                                        color = if (selectedPriority == priority) Color.White else Color.Black
                                    )
                                },
                                selected = selectedPriority == priority,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = priority.color,
                                    containerColor = Color.White.copy(0.9f)
                                )
                            )
                        }
                    }
                }

                // Botones
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color.White.copy(0.7f)
                        )
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, selectedIcon, selectedCategory, selectedPriority)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = selectedCategory.color
                        )
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}