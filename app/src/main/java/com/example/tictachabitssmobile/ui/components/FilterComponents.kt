package com.example.tictachabitssmobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.tictachabitssmobile.data.HabitCategory
import com.example.tictachabitssmobile.data.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = "Buscar",
                tint = Color.White.copy(0.7f),
                modifier = Modifier.padding(8.dp)
            )

            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        "Buscar hábitos...",
                        color = Color.White.copy(0.5f)
                    )
                },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )

            IconButton(onClick = onClose) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White.copy(0.7f)
                )
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    selectedCategory: HabitCategory?,
    selectedPriority: Priority?,
    onClearCategory: () -> Unit,
    onClearPriority: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        selectedCategory?.let { category ->
            item {
                FilterChip(
                    onClick = onClearCategory,
                    label = { Text(category.displayName, color = Color.White) },
                    selected = true,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = category.color
                    ),
                    trailingIcon = {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Quitar filtro",
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                    }
                )
            }
        }

        selectedPriority?.let { priority ->
            item {
                FilterChip(
                    onClick = onClearPriority,
                    label = { Text(priority.displayName, color = Color.White) },
                    selected = true,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = priority.color
                    ),
                    trailingIcon = {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Quitar filtro",
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                    }
                )
            }
        }

        if (selectedCategory != null || selectedPriority != null) {
            item {
                TextButton(onClick = onClearAll) {
                    Text(
                        "Limpiar todo",
                        color = Color.White.copy(0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun FilterDialog(
    selectedCategory: HabitCategory?,
    selectedPriority: Priority?,
    onCategoryChange: (HabitCategory?) -> Unit,
    onPriorityChange: (Priority?) -> Unit,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit
) {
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Título
                Text(
                    text = "Filtrar Hábitos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                // Filtro por categoría
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Categoría:",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(HabitCategory.values()) { category ->
                            FilterChip(
                                onClick = {
                                    onCategoryChange(
                                        if (selectedCategory == category) null else category
                                    )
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

                // Filtro por prioridad
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Prioridad:",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Priority.values().forEach { priority ->
                            FilterChip(
                                onClick = {
                                    onPriorityChange(
                                        if (selectedPriority == priority) null else priority
                                    )
                                },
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
                        onClick = {
                            onClearAll()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color.White.copy(0.7f)
                        )
                    ) {
                        Text("Limpiar")
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color.White.copy(0.7f)
                        )
                    ) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    onCreateSample: () -> Unit,
    hasFilters: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "🎯",
                style = MaterialTheme.typography.displayMedium
            )

            Text(
                text = if (hasFilters) "No hay hábitos que coincidan con los filtros" else "No tienes hábitos aún",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = if (hasFilters)
                    "Intenta cambiar los filtros o buscar con otros términos"
                else
                    "Comienza creando tu primer hábito o prueba algunos ejemplos",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(0.7f)
            )

            if (!hasFilters) {
                Button(
                    onClick = onCreateSample,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Crear hábitos de ejemplo")
                }
            }
        }
    }
}