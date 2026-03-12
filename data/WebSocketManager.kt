package com.example.exam26a.data

import android.util.Log
import com.example.exam26a.data.Rental
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import okhttp3.*

class WebSocketManager(private val client: OkHttpClient, private val gson: Gson) {
    private var webSocket: WebSocket? = null
    private val _messages = MutableSharedFlow<Rental>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()

    fun connect() {
        val request = Request.Builder()
            .url("ws://127.0.0.1:2622") // Updated for physical device + adb reverse
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d("WebSocket", "Received: $text")
                try {
                    val rental = gson.fromJson(text, Rental::class.java)
                    CoroutineScope(Dispatchers.IO).launch {
                        _messages.emit(rental)
                    }
                } catch (e: Exception) {
                    Log.e("WebSocket", "Error parsing message: ${e.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("WebSocket", "Connection failed: ${t.message}")
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d("WebSocket", "Connection closed: $reason")
            }
        })
    }

    fun disconnect() {
        webSocket?.close(1000, "App closing")
    }
}
