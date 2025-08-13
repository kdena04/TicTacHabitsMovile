package com.example.tictachabitssmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.tictachabitssmobile.data.Habit
import com.example.tictachabitssmobile.data.HabitCategory
import com.example.tictachabitssmobile.data.Priority
import com.example.tictachabitssmobile.repository.HabitsRepository

data class HabitUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val stats: Map<String, Any> = emptyMap(),
    val selectedCategory: HabitCategory? = null,
    val selectedPriority: Priority? = null,
    val searchQuery: String = ""
)

class HabitViewModel : ViewModel() {

    private val repository = HabitsRepository()

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    init {
        observeHabits()
        loadStats()
    }

    private fun observeHabits() {
        viewModelScope.launch {
            repository.getHabits().collect { habitsList ->
                _uiState.value = _uiState.value.copy(
                    habits = applyFilters(habitsList),
                    isLoading = false
                )
            }
        }
    }

    private fun applyFilters(habits: List<Habit>): List<Habit> {
        var filteredHabits = habits

        // Filtrar por categoría
        _uiState.value.selectedCategory?.let { category ->
            filteredHabits = filteredHabits.filter { it.category == category }
        }

        // Filtrar por prioridad
        _uiState.value.selectedPriority?.let { priority ->
            filteredHabits = filteredHabits.filter { it.priority == priority }
        }

        // Filtrar por búsqueda
        if (_uiState.value.searchQuery.isNotBlank()) {
            filteredHabits = filteredHabits.filter {
                it.name.contains(_uiState.value.searchQuery, ignoreCase = true)
            }
        }

        return filteredHabits
    }

    fun toggleHabit(habitId: String) {
        viewModelScope.launch {
            val habit = _uiState.value.habits.find { it.id == habitId } ?: return@launch
            val newDone = !habit.done
            val newStreak = if (newDone) habit.streak + 1 else maxOf(0, habit.streak - 1)

            val result = repository.toggleHabitDone(habitId, newDone, newStreak)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al actualizar hábito"
                )
            }
            loadStats() // Actualizar estadísticas
        }
    }

    fun addHabit(name: String, icon: String, category: HabitCategory, priority: Priority) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val habit = Habit(
                name = name,
                icon = icon,
                category = category,
                priority = priority
            )

            val result = repository.addHabit(habit)

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = if (result.isFailure) "Error al agregar hábito" else null
            )

            if (result.isSuccess) {
                loadStats()
            }
        }
    }

    fun editHabit(habitId: String, name: String, icon: String, category: HabitCategory, priority: Priority) {
        viewModelScope.launch {
            val currentHabit = _uiState.value.habits.find { it.id == habitId } ?: return@launch
            val updatedHabit = currentHabit.copy(
                name = name,
                icon = icon,
                category = category,
                priority = priority
            )

            val result = repository.updateHabit(updatedHabit)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al editar hábito"
                )
            } else {
                loadStats()
            }
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            val result = repository.deleteHabit(habitId)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al eliminar hábito"
                )
            } else {
                loadStats()
            }
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            val result = repository.getHabitStats()
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    stats = result.getOrDefault(emptyMap())
                )
            }
        }
    }

    fun resetDailyHabits() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val result = repository.resetDailyHabits()

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = if (result.isFailure) "Error al resetear hábitos" else null
            )

            if (result.isSuccess) {
                loadStats()
            }
        }
    }

    fun createSampleHabits() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val result = repository.createSampleHabits()

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = if (result.isFailure) "Error al crear hábitos de ejemplo" else null
            )
        }
    }

    // Filtros y búsqueda
    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        // Re-aplicar filtros
        val allHabits = repository.getHabits()
        viewModelScope.launch {
            allHabits.collect { habits ->
                _uiState.value = _uiState.value.copy(
                    habits = applyFilters(habits)
                )
            }
        }
    }

    fun setSelectedCategory(category: HabitCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        refreshFilters()
    }

    fun setSelectedPriority(priority: Priority?) {
        _uiState.value = _uiState.value.copy(selectedPriority = priority)
        refreshFilters()
    }

    private fun refreshFilters() {
        val allHabits = repository.getHabits()
        viewModelScope.launch {
            allHabits.collect { habits ->
                _uiState.value = _uiState.value.copy(
                    habits = applyFilters(habits)
                )
            }
        }
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedCategory = null,
            selectedPriority = null,
            searchQuery = ""
        )
        refreshFilters()
    }

    // Utilidades para UI
    fun getCompletedHabitsCount(): Int {
        return _uiState.value.habits.count { it.done }
    }

    fun getTotalHabitsCount(): Int {
        return _uiState.value.habits.size
    }

    fun getCompletionPercentage(): Float {
        val total = getTotalHabitsCount()
        return if (total > 0) getCompletedHabitsCount().toFloat() / total else 0f
    }

    fun getHabitsByCategory(): Map<HabitCategory, List<Habit>> {
        return _uiState.value.habits.groupBy { it.category }
    }

    fun getHabitsByPriority(): Map<Priority, List<Habit>> {
        return _uiState.value.habits.groupBy { it.priority }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}