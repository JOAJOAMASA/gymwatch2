package com.example.gymwatch2.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gymwatch2.data.model.ExerciseInRoutine
import com.example.gymwatch2.data.model.ExerciseTemplate
import com.example.gymwatch2.data.model.SetEntry
import com.example.gymwatch2.data.model.WorkoutDay

@Database(
    entities = [ExerciseTemplate::class, WorkoutDay::class, ExerciseInRoutine::class, SetEntry::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
}
