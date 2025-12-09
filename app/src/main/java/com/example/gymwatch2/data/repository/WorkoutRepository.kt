package com.example.gymwatch2.data.repository

import com.example.gymwatch2.data.db.WorkoutDao
import com.example.gymwatch2.data.model.ExerciseInRoutine
import com.example.gymwatch2.data.model.ExercisePacket
import com.example.gymwatch2.data.model.SetEntry
import com.example.gymwatch2.data.model.SetPacket
import com.example.gymwatch2.data.model.SetUpdateEvent
import com.example.gymwatch2.data.model.TodayRoutinePacket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class WorkoutRepository(private val dao: WorkoutDao) {
    fun observeToday(): Flow<TodayRoutinePacket?> {
        val date = LocalDate.now().toEpochDay()
        return dao.observeWorkoutDay(date).filterNotNull().flatMapLatest { day ->
            dao.observeExercises(day.id).combineSets(day.id).map { packet ->
                packet.copy(workoutDayId = day.id)
            }
        }
    }

    private fun Flow<List<ExerciseInRoutine>>.combineSets(dayId: Long): Flow<TodayRoutinePacket> =
        this.flatMapLatest { exercises ->
            val flows = exercises.map { exercise ->
                dao.observeSets(exercise.id).map { sets -> exercise to sets }
            }
            if (flows.isEmpty()) return@flatMapLatest kotlinx.coroutines.flow.flow {
                emit(TodayRoutinePacket(dayId, emptyList(), System.currentTimeMillis()))
            }
            combine(flows) { pairs ->
                TodayRoutinePacket(
                    workoutDayId = dayId,
                    exercises = pairs.map { (exercise, sets) ->
                        ExercisePacket(
                            exerciseId = exercise.id,
                            title = exercise.title,
                            sets = sets.map { set ->
                                SetPacket(
                                    id = set.id,
                                    weight = set.plannedWeight,
                                    reps = set.plannedReps,
                                    restSec = set.plannedRestSec,
                                    completed = set.completed,
                                    completedAt = set.completedAt
                                )
                            }
                        )
                    },
                    lastModified = exercises.maxOfOrNull { it.lastModified } ?: System.currentTimeMillis()
                )
            }
        }

    suspend fun applySetUpdate(event: SetUpdateEvent) {
        val current = dao.getSetById(event.setId)
        val updated = SetEntry(
            id = event.setId,
            exerciseId = current?.exerciseId ?: 0,
            plannedWeight = event.weight,
            plannedReps = event.reps,
            plannedRestSec = event.restSec,
            completed = event.completed,
            completedAt = event.completedAt,
            lastModified = event.lastModified
        )
        dao.upsertSet(updated)
    }
}
