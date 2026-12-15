package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.servistrack.app.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Insert
    suspend fun insertMessage(message: ChatMessageEntity): Long

    /** Pesan satu percakapan, urut waktu naik (paling lama di atas). */
    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC, id ASC")
    fun observeMessages(conversationId: String): Flow<List<ChatMessageEntity>>

    /** Satu baris terakhir per percakapan milik pengguna, untuk daftar chat. */
    @Query(
        "SELECT * FROM chat_messages WHERE id IN (" +
                "SELECT MAX(id) FROM chat_messages WHERE senderId = :me OR receiverId = :me GROUP BY conversationId" +
                ") ORDER BY timestamp DESC"
    )
    fun observeConversations(me: Long): Flow<List<ChatMessageEntity>>

    @Query("UPDATE chat_messages SET isRead = 1 WHERE conversationId = :conversationId AND receiverId = :me")
    suspend fun markRead(conversationId: String, me: Long)

    @Delete
    suspend fun deleteMessage(message: ChatMessageEntity): Int

    @Query("DELETE FROM chat_messages WHERE conversationId = :conversationId")
    suspend fun deleteConversation(conversationId: String): Int

    @Query("DELETE FROM chat_messages WHERE senderId = :penggunaId OR receiverId = :penggunaId")
    suspend fun deleteForUser(penggunaId: Long): Int
}
