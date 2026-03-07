package com.example.meshchat


import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID

@Parcelize
data class MeshMessage(
    val messageId: String = UUID.randomUUID().toString(),
    val senderId: String,
    val destinationId: String,
    val payload: ByteArray,
    val timestamp: Long,
    var ttl: Int,
    var hops: Int,
    val type: MessageType = MessageType.TEXT,
    var status: MessageStatus = MessageStatus.SENT,
    val fileMetadata: FileMetadata? = null
) : Parcelable {

    enum class MessageType { TEXT, FILE, CONTROL }
    enum class MessageStatus { SENT, DELIVERED, READ }

    @Parcelize
    data class FileMetadata(
        val fileName: String,
        val fileSize: Long,
        val fileType: String,
        val chunks: Int,
        val chunkIndex: Int
    ) : Parcelable
}
