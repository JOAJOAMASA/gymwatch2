package com.example.gymwatch2.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymwatch2.components.ProgressRing
import com.example.gymwatch2.session.WorkoutStateMachine
import com.example.gymwatch2.state.SetProgressStatus
import com.example.gymwatch2.sync.WearSyncManager

@Composable
fun WorkoutScreen(syncManager: WearSyncManager) {
    val state by syncManager.sessionState.collectAsState()
    val machine = WorkoutStateMachine(state)
    val exercise = state.exercises.getOrNull(state.currentExerciseIndex)
    val set = exercise?.sets?.getOrNull(exercise.currentSetIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(state) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount > 0) machine.previousSet() else machine.nextSet()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        ProgressRing(progress = if (set?.status == SetProgressStatus.RESTING) 1f else 0f)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(text = exercise?.title ?: "", fontSize = 14.sp, textAlign = TextAlign.Center)
            Text(text = "Set ${exercise?.currentSetIndex?.plus(1) ?: 0}/${exercise?.sets?.size ?: 0}")
            Text(text = "${set?.weight ?: 0} kg / ${set?.reps ?: 0} reps")
            Text(text = "Rest: ${set?.restSec ?: 0}s")
            RowAdjuster(label = "Weight", value = set?.weight ?: 0, onMinus = { }, onPlus = { })
            RowAdjuster(label = "Reps", value = set?.reps ?: 0, onMinus = { }, onPlus = { })
            RowAdjuster(label = "Rest", value = set?.restSec ?: 0, onMinus = { }, onPlus = { })
        }
    }
}

@Composable
private fun RowAdjuster(label: String, value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onMinus) { Icon(Icons.Default.Remove, contentDescription = null) }
            Text(text = value.toString())
            IconButton(onClick = onPlus) { Icon(Icons.Default.Add, contentDescription = null) }
        }
    }
}
