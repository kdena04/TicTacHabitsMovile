package com.example.tictachabitssmobile.repository

import com.example.tictachabitssmobile.data.Habit
import com.example.tictachabitssmobile.data.HabitCategory
import com.example.tictachabitssmobile.data.Priority
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class HabitsRepository {
    private val db = FirebaseFirestore.getInstance()
    private val habitsCollection = db.collection("habits")

    // Obtener todos los hábitos en tiempo real
    fun getHabits(): Flow<List<Habit>> = callbackFlow {
        val listener = habitsCollection
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val habits = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Habit(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            icon = doc.getString("icon") ?: "📝",
                            done = doc.getBoolean("done") ?: false,
                            category = when (doc.getString("category")) {
                                "HEALTH" -> HabitCategory.HEALTH
                                "EXERCISE" -> HabitCategory.EXERCISE
                                "PRODUCTIVITY" -> HabitCategory.PRODUCTIVITY
                                "MINDFULNESS" -> HabitCategory.MINDFULNESS
                                else -> HabitCategory.GENERAL
                            },
                            priority = when (doc.getString("priority")) {
                                "HIGH" -> Priority.HIGH
                                "LOW" -> Priority.LOW
                                else -> Priority.MEDIUM
                            },
                            streak = doc.getLong("streak")?.toInt() ?: 0,
                            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                            updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(habits)
            }

        awaitClose { listener.remove() }
    }

    // Agregar un nuevo hábito
    suspend fun addHabit(habit: Habit): Result<String> {
        return try {
            val habitData = mapOf(
                "name" to habit.name,
                "icon" to habit.icon,
                "done" to habit.done,
                "category" to habit.category.name,
                "priority" to habit.priority.name,
                "streak" to habit.streak,
                "createdAt" to System.currentTimeMillis(),
                "updatedAt" to System.currentTimeMillis()
            )

            val docRef = habitsCollection.add(habitData).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Actualizar un hábito existente
    suspend fun updateHabit(habit: Habit): Result<Unit> {
        return try {
            val updates = mapOf(
                "name" to habit.name,
                "icon" to habit.icon,
                "done" to habit.done,
                "category" to habit.category.name,
                "priority" to habit.priority.name,
                "streak" to habit.streak,
                "updatedAt" to System.currentTimeMillis()
            )

            habitsCollection.document(habit.id).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Eliminar un hábito
    suspend fun deleteHabit(habitId: String): Result<Unit> {
        return try {
            habitsCollection.document(habitId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Alternar estado de completado
    suspend fun toggleHabitDone(habitId: String, done: Boolean, newStreak: Int): Result<Unit> {
        return try {
            val updates = mapOf(
                "done" to done,
                "streak" to newStreak,
                "updatedAt" to System.currentTimeMillis()
            )
            habitsCollection.document(habitId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener estadísticas
    suspend fun getHabitStats(): Result<Map<String, Any>> {
        return try {
            val snapshot = habitsCollection.get().await()
            val habits = snapshot.documents.mapNotNull { doc ->
                doc.toObject(HashMap::class.java)
            }

            val totalHabits = habits.size
            val completedToday = habits.count { it["done"] == true }
            val avgStreak = if (totalHabits > 0) {
                habits.mapNotNull { it["streak"] as? Long }.average()
            } else 0.0

            val categoryStats = habits.groupBy { it["category"] }.mapValues { it.value.size }

            val stats = mapOf(
                "totalHabits" to totalHabits,
                "completedToday" to completedToday,
                "completionRate" to if (totalHabits > 0) completedToday.toDouble() / totalHabits else 0.0,
                "averageStreak" to avgStreak,
                "categoryStats" to categoryStats
            )

            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Resetear hábitos diarios (para ejecutar cada día)
    suspend fun resetDailyHabits(): Result<Unit> {
        return try {
            val snapshot = habitsCollection.get().await()

            snapshot.documents.forEach { doc ->
                habitsCollection.document(doc.id).update(
                    mapOf(
                        "done" to false,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Crear hábitos de ejemplo
    suspend fun createSampleHabits(): Result<Unit> {
        return try {
            val sampleHabits = listOf(
                mapOf(
                    "name" to "Beber 8 vasos de agua",
                    "icon" to "💧",
                    "done" to false,
                    "category" to "HEALTH",
                    "priority" to "HIGH",
                    "streak" to 0,
                    "createdAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                ),
                mapOf(
                    "name" to "Meditar 10 minutos",
                    "icon" to "🧘",
                    "done" to false,
                    "category" to "MINDFULNESS",
                    "priority" to "MEDIUM",
                    "streak" to 0,
                    "createdAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                ),
                mapOf(
                    "name" to "Hacer ejercicio",
                    "icon" to "🏃",
                    "done" to false,
                    "category" to "EXERCISE",
                    "priority" to "HIGH",
                    "streak" to 0,
                    "createdAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                ),
                mapOf(
                    "name" to "Leer 30 minutos",
                    "icon" to "📚",
                    "done" to false,
                    "category" to "PRODUCTIVITY",
                    "priority" to "MEDIUM",
                    "streak" to 0,
                    "createdAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                )
            )

            sampleHabits.forEach { habitData ->
                habitsCollection.add(habitData).await()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}