package com.servistrack.app.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servistrack.app.data.local.entity.ChatMessageEntity
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.repository.ChatRepository
import com.servistrack.app.data.repository.PenggunaRepository
import com.servistrack.app.data.repository.Percakapan
import com.servistrack.app.domain.model.Role
import com.servistrack.app.ui.components.AvatarFoto
import com.servistrack.app.ui.theme.*
import kotlinx.coroutines.launch

private fun inisial(nama: String?): String =
    nama.orEmpty().trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

/** Daftar percakapan untuk tab Chat pelanggan maupun menu Chat teknisi. */
@Composable
fun ChatListSection(
    percakapan: List<Percakapan>,
    onOpen: (Long) -> Unit,
    onDelete: (String) -> Unit,
    judul: String = "Chat"
) {
    var hapusTarget by remember { mutableStateOf<Percakapan?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            judul,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Ink
        )
        Spacer(Modifier.height(8.dp))

        if (percakapan.isEmpty()) {
            Text(
                "Belum ada percakapan",
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                textAlign = TextAlign.Center,
                color = Color(0xFF64748B)
            )
        } else {
            percakapan.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(item.lawanId) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarFoto(path = item.lawanFoto, nama = item.lawanNama, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.lawanNama,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            item.pesanTerakhir,
                            color = Color(0xFF64748B),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatJam(item.waktu), fontSize = 10.sp, color = Color(0xFF94A3B8))
                        IconButton(
                            onClick = { hapusTarget = item },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus riwayat chat",
                                tint = Danger,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFFE2E8F0))
            }
        }
    }

    hapusTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { hapusTarget = null },
            title = { Text("Hapus riwayat chat ini?") },
            text = { Text("Seluruh pesan dengan ${target.lawanNama} akan dihapus dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(target.conversationId)
                    hapusTarget = null
                }) { Text("Hapus", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { hapusTarget = null }) { Text("Batal") } }
        )
    }
}

/** Ruang obrolan dua arah bergaya WhatsApp. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatRoomScreen(
    chatRepository: ChatRepository,
    penggunaRepository: PenggunaRepository,
    currentUserId: Long,
    peerId: Long,
    onBack: () -> Unit
) {
    var peer by remember { mutableStateOf<Pengguna?>(null) }
    var me by remember { mutableStateOf<Pengguna?>(null) }
    LaunchedEffect(peerId, currentUserId) {
        peer = penggunaRepository.detail(peerId)
        me = penggunaRepository.detail(currentUserId)
    }

    val conversationId =
        remember(currentUserId, peerId) { chatRepository.conversationId(currentUserId, peerId) }
    val messages by chatRepository.observeMessages(conversationId)
        .collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    var hapusChat by remember { mutableStateOf(false) }
    var hapusPesan by remember { mutableStateOf<ChatMessageEntity?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(conversationId) { chatRepository.tandaiDibaca(conversationId, currentUserId) }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    ServisTrackTheme {
        Scaffold(
            containerColor = Background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarFoto(path = peer?.fotoProfil, nama = peer?.nama, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    peer?.nama ?: "Memuat...",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (peer?.role == Role.ADMIN) "Teknisi" else "Pelanggan",
                                    fontSize = 10.sp,
                                    color = Color(0xFFBFDBFE)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { hapusChat = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus riwayat chat",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Navy900,
                        titleContentColor = Color.White
                    )
                )
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFFECE5DD)),
                    state = listState,
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(
                            msg = msg,
                            keluar = msg.senderId == currentUserId,
                            onLongPress = { hapusPesan = msg }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Ketik pesan...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Blue600,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Blue600, CircleShape)
                            .clickable {
                                val teks = draft.trim()
                                if (teks.isNotEmpty()) {
                                    draft = ""
                                    scope.launch {
                                        chatRepository.kirim(
                                            senderId = currentUserId,
                                            receiverId = peerId,
                                            senderRole = me?.role ?: Role.PELANGGAN,
                                            teks = teks
                                        )
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Kirim",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (hapusChat) {
        AlertDialog(
            onDismissRequest = { hapusChat = false },
            title = { Text("Hapus riwayat chat ini?") },
            text = { Text("Seluruh pesan pada percakapan ini akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { chatRepository.hapusPercakapan(conversationId) }
                    hapusChat = false
                }) { Text("Hapus", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { hapusChat = false }) { Text("Batal") } }
        )
    }

    hapusPesan?.let { target ->
        AlertDialog(
            onDismissRequest = { hapusPesan = null },
            title = { Text("Hapus pesan ini?") },
            text = { Text(target.messageText) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { chatRepository.hapusPesan(target) }
                    hapusPesan = null
                }) { Text("Hapus", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { hapusPesan = null }) { Text("Batal") } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatBubble(
    msg: ChatMessageEntity,
    keluar: Boolean,
    onLongPress: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (keluar) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(
                    if (keluar) Color(0xFFDCF8C6) else Color.White,
                    if (keluar) RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                    else RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
                )
                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(msg.messageText, color = Color(0xFF111B21), fontSize = 14.sp)
            Text(
                formatJam(msg.timestamp),
                fontSize = 9.sp,
                color = Color(0xFF667781),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
