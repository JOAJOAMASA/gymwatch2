package com.example.gymwatch2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.gymwatch2.data.db.AppDatabase
import com.example.gymwatch2.data.repository.WorkoutRepository
import com.example.gymwatch2.sync.datalayer.DataLayerSync
import com.example.gymwatch2.ui.calendar.CalendarScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val db by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "workout.db").build()
    }
    private val repository by lazy { WorkoutRepository(db.workoutDao()) }
    private val sync by lazy { DataLayerSync(this, repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sync.start()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalendarScreen(repository = repository)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sync.stop()
    }
}
