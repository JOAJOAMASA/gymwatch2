package com.example.gymwatch2.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gymwatch2.data.repository.WorkoutRepository
import com.example.gymwatch2.ui.routine.RoutineEditor

@Composable
fun CalendarScreen(repository: WorkoutRepository) {
    val packet by repository.observeToday().collectAsState(initial = null)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1D39))
            .padding(16.dp)
    ) {
        Text(text = "Workout Calendar", color = Color.White, style = MaterialTheme.typography.titleLarge)
        LazyColumn(modifier = Modifier.weight(1f)) {
            item {
                Card(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = "Today's routine",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        packet?.let { RoutineEditor(it) }
    }
}
