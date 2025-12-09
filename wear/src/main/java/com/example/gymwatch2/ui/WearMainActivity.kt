package com.example.gymwatch2.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import com.example.gymwatch2.sync.WearSyncManager

class WearMainActivity : ComponentActivity() {
    private val syncManager by lazy { WearSyncManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        syncManager.start()
        setContent {
            MaterialTheme {
                Surface { WorkoutScreen(syncManager) }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        syncManager.stop()
    }
}
