package com.example.gymwatch2.ui.routine

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymwatch2.data.model.TodayRoutinePacket
import com.example.gymwatch2.ui.components.PillAdjuster

@Composable
fun RoutineEditor(packet: TodayRoutinePacket) {
    Text(text = "Routine", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
    LazyColumn {
        items(packet.exercises.size) { index ->
            val exercise = packet.exercises[index]
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = exercise.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    exercise.sets.forEachIndexed { setIndex, set ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(text = "Set ${setIndex + 1}/${exercise.sets.size}")
                            Row(modifier = Modifier.fillMaxWidth()) {
                                PillAdjuster(label = "Weight", value = set.weight, onIncrement = {}, onDecrement = {})
                                PillAdjuster(label = "Reps", value = set.reps, onIncrement = {}, onDecrement = {})
                                PillAdjuster(label = "Rest", value = set.restSec, onIncrement = {}, onDecrement = {})
                            }
                        }
                    }
                }
            }
        }
    }
}
