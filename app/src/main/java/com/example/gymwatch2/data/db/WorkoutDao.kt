package com.example.gymwatch2.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymwatch2.data.model.ExerciseInRoutine
import com.example.gymwatch2.data.model.SetEntry
import com.example.gymwatch2.data.model.WorkoutDay
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM WorkoutDay WHERE dateEpochDay = :date")
    fun observeWorkoutDay(date: Long): Flow<WorkoutDay?>

    @Query("SELECT * FROM ExerciseInRoutine WHERE workoutDayId = :dayId ORDER BY orderIndex")
    fun observeExercises(dayId: Long): Flow<List<ExerciseInRoutine>>

    @Query("SELECT * FROM SetEntry WHERE exerciseId = :exerciseId ORDER BY id")
    fun observeSets(exerciseId: Long): Flow<List<SetEntry>>

    @Query("SELECT * FROM SetEntry WHERE id = :id")
    suspend fun getSetById(id: Long): SetEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutDay(day: WorkoutDay): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercise(exercise: ExerciseInRoutine): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSet(entry: SetEntry): Long

    @Update
    suspend fun updateSet(entry: SetEntry)
}
