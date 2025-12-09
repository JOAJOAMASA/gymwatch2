package com.example.gymwatch2.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.time.Instant

@Entity
data class ExerciseTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val defaultWeight: Int,
    val defaultReps: Int,
    val defaultRestSec: Int,
    val lastModified: Long = Instant.now().toEpochMilli()
)

@Entity
data class WorkoutDay(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val notes: String = "",
    val lastModified: Long = Instant.now().toEpochMilli()
)

@Entity
data class ExerciseInRoutine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutDayId: Long,
    val templateId: Long,
    val orderIndex: Int,
    val title: String,
    val lastModified: Long = Instant.now().toEpochMilli()
)

@Entity
data class SetEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val plannedWeight: Int,
    val plannedReps: Int,
    val plannedRestSec: Int,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val lastModified: Long = Instant.now().toEpochMilli()
)

@Serializable
data class SetUpdateEvent(
    val setId: Long,
    val weight: Int,
    val reps: Int,
    val restSec: Int,
    val completed: Boolean,
    val completedAt: Long? = null,
    val lastModified: Long
)

@Serializable
data class TodayRoutinePacket(
    val workoutDayId: Long,
    val exercises: List<ExercisePacket>,
    val lastModified: Long
)

@Serializable
data class ExercisePacket(
    val exerciseId: Long,
    val title: String,
    val sets: List<SetPacket>
)

@Serializable
data class SetPacket(
    val id: Long,
    val weight: Int,
    val reps: Int,
    val restSec: Int,
    val completed: Boolean,
    val completedAt: Long?
)
