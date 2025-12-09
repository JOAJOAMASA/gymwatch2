package com.example.gymwatch2.sync.datalayer

import android.content.Context
import com.example.gymwatch2.data.model.SetUpdateEvent
import com.example.gymwatch2.data.model.TodayRoutinePacket
import com.example.gymwatch2.data.repository.WorkoutRepository
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DataLayerSync(
    private val context: Context,
    private val repository: WorkoutRepository,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : DataClient.OnDataChangedListener, MessageClient.OnMessageReceivedListener {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val dataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)

    fun start() {
        dataClient.addListener(this)
        messageClient.addListener(this)
        scope.launch { pushTodayRoutine() }
    }

    fun stop() {
        dataClient.removeListener(this)
        messageClient.removeListener(this)
    }

    private suspend fun pushTodayRoutine() {
        repository.observeToday().collect { packet ->
            packet ?: return@collect
            val request = PutDataMapRequest.create("/today_routine").apply {
                dataMap.putString("payload", json.encodeToString(packet))
                dataMap.putLong("lastModified", packet.lastModified)
            }
            dataClient.putDataItem(request.asPutDataRequest())
        }
    }

    override fun onDataChanged(dataEvents: com.google.android.gms.wearable.DataEventBuffer) {
        // no-op for phone
    }

    override fun onMessageReceived(event: com.google.android.gms.wearable.MessageEvent) {
        if (event.path == "/set_update") {
            val payload = String(event.data)
            val update = json.decodeFromString<SetUpdateEvent>(payload)
            scope.launch { repository.applySetUpdate(update) }
        }
    }
}
