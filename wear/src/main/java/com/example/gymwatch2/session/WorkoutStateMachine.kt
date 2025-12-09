package com.example.gymwatch2.session

import com.example.gymwatch2.state.ExerciseState
import com.example.gymwatch2.state.SetProgressStatus
import com.example.gymwatch2.state.SetState
import com.example.gymwatch2.state.WorkoutSessionState

class WorkoutStateMachine(initial: WorkoutSessionState) {
    private var _state: WorkoutSessionState = initial
    val state: WorkoutSessionState get() = _state

    fun nextSet() {
        val exercise = _state.exercises[_state.currentExerciseIndex]
        val setIndex = exercise.currentSetIndex
        val updatedSets = exercise.sets.mapIndexed { index, set ->
            when {
                index < setIndex -> set.copy(status = SetProgressStatus.COMPLETED)
                index == setIndex -> set.copy(status = SetProgressStatus.COMPLETED)
                else -> set
            }
        }
        advance(exercise.copy(sets = updatedSets, currentSetIndex = (setIndex + 1).coerceAtMost(updatedSets.lastIndex)))
    }

    fun previousSet() {
        val exercise = _state.exercises[_state.currentExerciseIndex]
        val prev = (exercise.currentSetIndex - 1).coerceAtLeast(0)
        val updated = exercise.copy(currentSetIndex = prev)
        replaceExercise(updated)
    }

    private fun advance(updatedExercise: ExerciseState) {
        replaceExercise(updatedExercise)
        val atEnd = updatedExercise.currentSetIndex > updatedExercise.sets.lastIndex
        if (atEnd) {
            val nextExerciseIndex = _state.currentExerciseIndex + 1
            if (nextExerciseIndex >= _state.exercises.size) {
                _state = _state.copy(isFinished = true)
            } else {
                _state = _state.copy(currentExerciseIndex = nextExerciseIndex)
            }
        }
    }

    private fun replaceExercise(newExercise: ExerciseState) {
        val list = _state.exercises.toMutableList()
        list[_state.currentExerciseIndex] = newExercise
        _state = _state.copy(exercises = list)
    }

    fun touchSet(): SetState {
        val exercise = _state.exercises[_state.currentExerciseIndex]
        val current = exercise.sets[exercise.currentSetIndex]
        return when (current.status) {
            SetProgressStatus.PLANNED -> current.copy(status = SetProgressStatus.COMPLETED, remainingRest = current.restSec)
            SetProgressStatus.COMPLETED -> current.copy(status = SetProgressStatus.RESTING)
            SetProgressStatus.RESTING -> current.copy(status = SetProgressStatus.PLANNED)
        }.also { newSet ->
            val updatedSets = exercise.sets.toMutableList()
            updatedSets[exercise.currentSetIndex] = newSet
            replaceExercise(exercise.copy(sets = updatedSets))
        }
    }
}
