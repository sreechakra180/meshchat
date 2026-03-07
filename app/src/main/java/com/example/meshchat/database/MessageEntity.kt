package com.example.meshchat


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val senderId: String,
    val destinationId: String,
    val payload: ByteArray,
    val timestamp: Long,
    val status: String
)
