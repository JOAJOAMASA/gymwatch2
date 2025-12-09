package com.example.gymwatch2.state

data class WorkoutSessionState(
    val exercises: List<ExerciseState> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val isFinished: Boolean = false
)

data class ExerciseState(
    val id: Long,
    val title: String,
    val sets: List<SetState>,
    val currentSetIndex: Int = 0
)

data class SetState(
    val id: Long,
    val weight: Int,
    val reps: Int,
    val restSec: Int,
    val status: SetProgressStatus = SetProgressStatus.PLANNED,
    val remainingRest: Int = restSec
)

enum class SetProgressStatus { PLANNED, COMPLETED, RESTING }
