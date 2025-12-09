package com.example.gymwatch2.sync

import android.content.Context
import com.example.gymwatch2.state.WorkoutSessionState
import com.example.gymwatch2.state.ExerciseState
import com.example.gymwatch2.state.SetState
import com.example.gymwatch2.state.SetProgressStatus
import com.example.gymwatch2.data.model.SetUpdateEvent
import com.example.gymwatch2.data.model.TodayRoutinePacket
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WearSyncManager(private val context: Context) : DataClient.OnDataChangedListener, MessageClient.OnMessageReceivedListener {
    private val json = Json { ignoreUnknownKeys = true }
    private val dataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val nodeClient = Wearable.getNodeClient(context)
    private val scope = CoroutineScope(Dispatchers.IO)

    val sessionState = MutableStateFlow(WorkoutSessionState())

    fun start() {
        dataClient.addListener(this)
        messageClient.addListener(this)
    }

    fun stop() {
        dataClient.removeListener(this)
        messageClient.removeListener(this)
    }

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == "/today_routine") {
                val payload = event.dataItem.data?.let { String(it) } ?: continue
                val packet = json.decodeFromString<TodayRoutinePacket>(payload)
                sessionState.value = packet.toSessionState()
            }
        }
    }

    override fun onMessageReceived(p0: MessageEvent) { /* watch ignores */ }

    fun sendSetUpdate(update: SetUpdateEvent) {
        scope.launch {
            val bytes = json.encodeToString(update).toByteArray()
            nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                nodes.firstOrNull()?.let { node ->
                    messageClient.sendMessage(node.id, "/set_update", bytes)
                }
            }
        }
    }
}

private fun TodayRoutinePacket.toSessionState(): WorkoutSessionState = WorkoutSessionState(
    exercises = exercises.map { exercise ->
        ExerciseState(
            id = exercise.exerciseId,
            title = exercise.title,
            sets = exercise.sets.map { set ->
                SetState(
                    id = set.id,
                    weight = set.weight,
                    reps = set.reps,
                    restSec = set.restSec,
                    status = if (set.completed) SetProgressStatus.COMPLETED else SetProgressStatus.PLANNED
                )
            }
        )
    }
)
