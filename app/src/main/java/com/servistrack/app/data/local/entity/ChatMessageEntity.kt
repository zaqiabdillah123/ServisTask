package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Pesan chat internal pelanggan <-> teknisi. */
@Entity(
    tableName = "chat_messages",
    indices = [Index("conversationId"), Index("senderId"), Index("receiverId")]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String,
    val senderId: Long,
    val receiverId: Long,
    val senderRole: String,
    val messageText: String,
    val timestamp: Long,
    val isRead: Boolean = false
)
