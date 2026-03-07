package com.example.meshchat


import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue

class BluetoothMeshController(
    private val context: Context,
    private val cryptoManager: CryptoManager,
    private val messageDatabase: MessageDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val messageQueue: Queue<MeshMessage> = ConcurrentLinkedQueue()

    fun sendFilePlaceholder() { /* ... */ }

    fun start() {
        scope.launch {
            // TODO handle BLE advertise/scan/send
        }
    }
}
