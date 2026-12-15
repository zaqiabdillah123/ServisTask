package com.servistrack.app.data.repository

import com.servistrack.app.data.local.dao.ChatDao
import com.servistrack.app.data.local.dao.PenggunaDao
import com.servistrack.app.data.local.entity.ChatMessageEntity
import com.servistrack.app.domain.model.Role
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.math.min

/** Ringkasan percakapan untuk daftar chat. */
data class Percakapan(
    val conversationId: String,
    val lawanId: Long,
    val lawanNama: String,
    val lawanRole: Role,
    val lawanFoto: String?,
    val pesanTerakhir: String,
    val waktu: Long
)

class ChatRepository(
    private val chatDao: ChatDao,
    private val penggunaDao: PenggunaDao
) {
    /** Satu percakapan per pasangan pengguna, id selalu sama dari dua sisi. */
    fun conversationId(a: Long, b: Long): String = "${min(a, b)}-${max(a, b)}"

    fun observeConversations(me: Long): Flow<List<Percakapan>> =
        chatDao.observeConversations(me).map { terakhir ->
            terakhir.mapNotNull { msg ->
                val lawanId = if (msg.senderId == me) msg.receiverId else msg.senderId
                val lawan = penggunaDao.findById(lawanId) ?: return@mapNotNull null
                Percakapan(
                    conversationId = msg.conversationId,
                    lawanId = lawanId,
                    lawanNama = lawan.nama,
                    lawanRole = lawan.role,
                    lawanFoto = lawan.fotoProfil,
                    pesanTerakhir = msg.messageText,
                    waktu = msg.timestamp
                )
            }
        }

    fun observeMessages(conversationId: String): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessages(conversationId)

    suspend fun kirim(
        senderId: Long,
        receiverId: Long,
        senderRole: Role,
        teks: String
    ): Long {
        require(teks.isNotBlank()) { "Pesan tidak boleh kosong" }
        return chatDao.insertMessage(
            ChatMessageEntity(
                conversationId = conversationId(senderId, receiverId),
                senderId = senderId,
                receiverId = receiverId,
                senderRole = senderRole.name,
                messageText = teks.trim(),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun tandaiDibaca(conversationId: String, me: Long) =
        chatDao.markRead(conversationId, me)

    suspend fun hapusPercakapan(conversationId: String): Int =
        chatDao.deleteConversation(conversationId)

    suspend fun hapusPesan(message: ChatMessageEntity): Int =
        chatDao.deleteMessage(message)
}
