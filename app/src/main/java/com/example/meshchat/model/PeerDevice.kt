package com.example.meshchat


data class PeerDevice(
    val deviceId: String,
    val name: String,
    var lastSeen: Long
)
