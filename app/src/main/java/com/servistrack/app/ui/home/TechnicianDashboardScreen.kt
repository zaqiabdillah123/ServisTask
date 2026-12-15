package com.servistrack.app.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servistrack.app.data.local.entity.LayananServis
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.ui.components.AreaJangkauanSelector
import com.servistrack.app.ui.components.AvatarFoto
import com.servistrack.app.ui.components.FotoProfil
import com.servistrack.app.ui.components.KategoriKeahlian
import com.servistrack.app.ui.components.KategoriKeahlianSelector
import com.servistrack.app.ui.components.SearchableDropdown
import com.servistrack.app.ui.components.WilayahData
import com.servistrack.app.ui.components.WilayahIndonesia
import com.servistrack.app.ui.components.formatAlamatLengkap
import com.servistrack.app.ui.components.rapikanKapitalisasi
import com.servistrack.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Delete
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicianDashboardScreen(
    viewModel: TechnicianViewModel,
    onPesananClick: (Long) -> Unit,
    onChatPeer: (Long) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState(initial = null)
    val onlineStatus by viewModel.onlineStatus.collectAsState(initial = true)
    val filteredPesanan by viewModel.filteredPesanan.collectAsState(initial = emptyList())
    val loading by viewModel.loading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)
    val selectedStatus by viewModel.selectedStatus.collectAsState(initial = null)
    val totalPesanan by viewModel.totalPesanan.collectAsState(initial = 0)
    val pesananMenunggu by viewModel.pesananMenunggu.collectAsState(initial = 0)
    val pesananDiproses by viewModel.pesananDiproses.collectAsState(initial = 0)
    val pesananMenungguPersetujuan by viewModel.pesananMenungguPersetujuan.collectAsState(initial = 0)
    val pesananSelesai by viewModel.pesananSelesai.collectAsState(initial = 0)
    val showProfileDialog by viewModel.showProfileDialog.collectAsState(initial = false)
    val bottomNavItem by viewModel.bottomNavItem.collectAsState(initial = 0)
    val ratingSaya by viewModel.ratingSaya.collectAsState(initial = null)
    val akunDihapus by viewModel.akunDihapus.collectAsState(initial = false)
    LaunchedEffect(akunDihapus) {
        if (akunDihapus) {
            android.widget.Toast.makeText(
                context,
                "Akun Anda telah dihapus secara permanen",
                android.widget.Toast.LENGTH_LONG
            ).show()
            onLogout()
        }
    }
    val percakapan by viewModel.percakapan.collectAsState(initial = emptyList())
    val layananSemua by viewModel.layananServis.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    val pesananTampil = remember(filteredPesanan, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) filteredPesanan else filteredPesanan.filter {
            it.pengguna.nama.contains(q, true) ||
                    it.barang.namaBarang.contains(q, true) ||
                    it.barang.kategori.contains(q, true) ||
                    it.pesanan.deskripsiKerusakan.contains(q, true)
        }
    }
    var terimaTarget by remember { mutableStateOf<PesananDetail?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Background,
        // Header navy digambar sampai belakang status bar.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            CustomBottomNavigation(
                currentItem = bottomNavItem,
                onItemClick = { index -> viewModel.setBottomNavItem(index) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
        ) {
            if (loading && currentUser == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Blue600)
                }
            } else if (currentUser == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Blue600,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Dashboard Teknisi",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy900
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        error ?: "Data teknisi belum tersedia.",
                        textAlign = TextAlign.Center,
                        color = Color(0xFF64748B)
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onLogout) { Text("Kembali ke Login") }
                }
            } else {
                currentUser?.let { user ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Top
                    ) {
                        TechnicianHeaderSection(
                            user = user,
                            onlineStatus = onlineStatus,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            showSearch = bottomNavItem == 0 || bottomNavItem == 1,
                            onStatusToggle = { viewModel.toggleOnlineStatus() },
                            onEditProfileClick = { viewModel.setShowProfileDialog(true) }
                        )

                        when (bottomNavItem) {
                            0 -> {
                                StatsSection(
                                    activeOrders = pesananMenunggu + pesananDiproses + pesananMenungguPersetujuan,
                                    completedOrders = pesananSelesai,
                                    rating = ratingSaya?.rataRata ?: 0f
                                )
                                ActiveJobsSection(
                                    activeJobs = getActiveJobs(pesananTampil),
                                    onChatClick = { order -> onChatPeer(order.pengguna.id) },
                                    onProgressClick = { order ->
                                        if (order.pesanan.status == ServisStatus.MENUNGGU) {
                                            terimaTarget = order
                                        } else {
                                            viewModel.updateOrderProgress(order.pesanan.id)
                                        }
                                    },
                                    onOrderClick = { order -> onPesananClick(order.pesanan.id) }
                                )
                                IncomingOrdersSection(
                                    incomingOrders = getIncomingOrders(pesananTampil),
                                    onAcceptClick = { order -> terimaTarget = order },
                                    onRejectClick = { order -> viewModel.rejectOrder(order.pesanan.id) },
                                    onChatClick = { order -> onChatPeer(order.pengguna.id) },
                                    onOrderClick = { order -> onPesananClick(order.pesanan.id) }
                                )
                                ProfileVerificationCard(user)
                            }

                            1 -> TechnicianOrdersTab(
                                orders = pesananTampil,
                                onOrderClick = onPesananClick,
                                onAccept = { order -> terimaTarget = order },
                                onReject = { viewModel.rejectOrder(it) },
                                onDelete = viewModel::hapusPesanan
                            )

                            2 -> TechnicianLayananTab(
                                layananList = layananSemua,
                                onAddLayanan = { nama, deskripsi, harga, metode ->
                                    viewModel.tambahLayanan(nama, deskripsi, harga, metode)
                                },
                                onUpdateLayanan = { viewModel.perbaruiLayanan(it) },
                                onDeleteLayanan = { viewModel.hapusLayanan(it) },
                                onUpdateStatus = viewModel::updateStatusLayanan
                            )

                            3 -> ChatListSection(
                                percakapan = percakapan,
                                onOpen = onChatPeer,
                                onDelete = viewModel::hapusPercakapan,
                                judul = "Chat Pelanggan"
                            )

                            4 -> TechnicianSettingsTab(
                                user = user,
                                online = onlineStatus,
                                onToggleOnline = viewModel::toggleOnlineStatus,
                                onEditProfile = { viewModel.setShowProfileDialog(true) },
                                onNonaktifkanProfil = { viewModel.nonaktifkanProfil() },
                                onHapusAkun = { viewModel.hapusAkunPermanen() },
                                onLogout = onLogout
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileEditDialog(
            user = currentUser!!,
            layananList = layananSemua,
            onDismiss = { viewModel.setShowProfileDialog(false) },
            onSave = { updatedUser, metode ->
                viewModel.updateProfile(updatedUser, metode)
                viewModel.setShowProfileDialog(false)
            }
        )
    }

    terimaTarget?.let { order ->
        TerimaPesananDialog(
            order = order,
            onDismiss = { terimaTarget = null },
            onConfirm = { estimasiSiap ->
                viewModel.acceptOrder(order.pesanan.id, estimasiSiap)
                terimaTarget = null
            }
        )
    }
}

/** Input tanggal & jam estimasi siap sebelum teknisi menerima pesanan. */
@Composable
private fun TerimaPesananDialog(
    order: PesananDetail,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val format = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US) }
    val default = remember {
        Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 2) }.time
    }
    var tanggalJam by remember { mutableStateOf(format.format(default)) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Terima Pesanan", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${order.pengguna.nama} • ${order.barang.namaBarang}",
                    fontWeight = FontWeight.Bold
                )
                Text(order.pesanan.deskripsiKerusakan)
                OutlinedTextField(
                    value = tanggalJam,
                    onValueChange = { tanggalJam = it },
                    label = { Text("Tanggal & Jam Estimasi Siap") },
                    placeholder = { Text("dd/MM/yyyy HH:mm") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = Color(0xFFDC2626), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = try {
                    format.parse(tanggalJam.trim())?.time
                } catch (_: Exception) {
                    null
                }
                if (parsed == null) {
                    error = "Format tanggal & jam tidak valid (dd/MM/yyyy HH:mm)"
                } else if (parsed <= System.currentTimeMillis()) {
                    error = "Estimasi siap harus setelah waktu sekarang"
                } else {
                    onConfirm(parsed)
                }
            }) { Text("Konfirmasi") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomBottomNavigation(
    currentItem: Int,
    onItemClick: (Int) -> Unit
) {
    val navItems = listOf(
        BottomNavItemTech("Dashboard", Icons.Default.Dashboard, 0),
        BottomNavItemTech("Pesanan", Icons.Default.Inbox, 1),
        BottomNavItemTech("Layanan", Icons.Default.Build, 2),
        BottomNavItemTech("Chat", Icons.Default.Message, 3),
        BottomNavItemTech("Pengaturan", Icons.Default.Settings, 4)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(1.dp, Color(0xFFE2E8F0).copy(alpha = 0.9f), RoundedCornerShape(0.dp))
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        navItems.forEach { item ->
            val isSelected = currentItem == item.index
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onItemClick(item.index) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = if (isSelected) Blue600 else Color(0xFF94A3B8),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    item.label,
                    style = Typography.labelSmall,
                    color = if (isSelected) Blue600 else Color(0xFF94A3B8)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TechnicianHeaderSection(
    user: Pengguna,
    onlineStatus: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    showSearch: Boolean,
    onStatusToggle: () -> Unit,
    onEditProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Navy900)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .padding(bottom = 16.dp)
    ) {
        Column {
            // Search bar dan lonceng sejajar dalam satu baris.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!showSearch) {
                    Text(
                        "ServisTrack",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                "Cari pesanan, nama pelanggan, atau keluhan...",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = Color(0xFF94A3B8)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Blue600
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Navy800, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifikasi",
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarFoto(
                    path = user.fotoProfil,
                    nama = user.nama,
                    size = 48.dp,
                    shape = RoundedCornerShape(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = user.nama,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        if (user.kategoriKeahlian?.isNotBlank() == true) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color(0xFF10B981).copy(alpha = 0.2f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        "Terverifikasi",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp
                                        ),
                                        color = Color(0xFF34D399)
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (onlineStatus) Color(0xFF10B981) else Color(
                                        0xFF94A3B8
                                    ), CircleShape
                                )
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (onlineStatus) "Online • Siap Terima Order" else "Offline • Tidak Terima Order",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Navy800, RoundedCornerShape(12.dp))
                        .clickable { onEditProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit Profil",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy800.copy(alpha = 0.9f), RoundedCornerShape(20.dp))
                    .padding(12.dp)
                    .border(1.dp, Navy800, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (onlineStatus) Color(0xFF10B981) else Color(
                                            0xFF94A3B8
                                        ), CircleShape
                                    )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (onlineStatus) "Online • Siap Terima Order" else "Offline • Tidak Terima Order",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Blue500,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Area: ${
                                    WilayahIndonesia.areaJangkauan(user.areaJangkauan)
                                        .joinToString(" • ")
                                        .ifBlank { "Belum diatur" }
                                } • On-Site & Drop-Off",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Switch(
                        checked = onlineStatus,
                        onCheckedChange = { onStatusToggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF10B981),
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFF475569),
                            uncheckedBorderColor = Color(0xFF94A3B8)
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatsSection(
    activeOrders: Int,
    completedOrders: Int,
    rating: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            StatCard(
                "Order Aktif",
                activeOrders.toString(),
                Icons.Default.Build,
                Blue600,
                Color(0xFFEFF6FF)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            StatCard(
                "Selesai Bln Ini",
                completedOrders.toString(),
                Icons.Default.CheckCircle,
                Navy900,
                Color.White
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            val ratingText =
                if (rating > 0f) String.format(Locale.US, "%.1f ★", rating) else "Belum ada"
            StatCard("Rating", ratingText, Icons.Default.Star, Color(0xFFF59E0B), Color(0xFFFFFBE6))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    bgColor: Color
) {
    Column(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(20.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Navy900
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            ),
            color = Color(0xFF64748B)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveJobsSection(
    activeJobs: List<PesananDetail>,
    onChatClick: (PesananDetail) -> Unit,
    onProgressClick: (PesananDetail) -> Unit,
    onOrderClick: (PesananDetail) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Blue600, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Pekerjaan Aktif",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Ink
                )
            }
            Text(
                "Update progres kerja",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = Color(0xFF64748B)
            )
        }
        Spacer(Modifier.height(10.dp))

        if (activeJobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Belum ada pekerjaan aktif saat ini.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                activeJobs.forEach { job ->
                    ActiveJobCard(
                        job = job,
                        onChatClick = { onChatClick(job) },
                        onProgressClick = { onProgressClick(job) },
                        onOrderClick = { onOrderClick(job) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveJobCard(
    job: PesananDetail,
    onChatClick: () -> Unit,
    onProgressClick: () -> Unit,
    onOrderClick: () -> Unit
) {
    val status = job.pesanan.status
    // 3 tahap standar: Menunggu Konfirmasi -> Sedang Diperbaiki -> Selesai.
    val tahap = when (status) {
        ServisStatus.MENUNGGU -> 1
        ServisStatus.SELESAI -> 3
        ServisStatus.DIBATALKAN, ServisStatus.DITOLAK -> 1
        else -> 2
    }
    val labelStatus = when (tahap) {
        1 -> "Menunggu Konfirmasi"
        2 -> "Sedang Diperbaiki"
        else -> "Selesai"
    }
    val warnaStatus = when (tahap) {
        1 -> Color(0xFFF59E0B)
        2 -> Blue600
        else -> Color(0xFF059669)
    }
    val aksiLabel = if (tahap == 1) "Konfirmasi & Mulai Perbaikan" else "Tandai Selesai"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .clickable { onOrderClick() }
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${job.pesanan.id} • ${job.barang.kategori ?: job.barang.namaBarang}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = Blue600
                )
                Box(
                    modifier = Modifier
                        .background(warnaStatus.copy(alpha = 0.12f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$labelStatus ($tahap/3)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = warnaStatus
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = job.pengguna.nama,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = job.pesanan.deskripsiKerusakan ?: "-",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
            )
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFF43F5E),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = job.tempatServis?.alamat ?: "-",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (1..3).forEach { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                color = if (index <= tahap) Blue600 else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFECFDF5), RoundedCornerShape(12.dp))
                        .clickable { onChatClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Message,
                        contentDescription = "Chat Pelanggan",
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Navy900, RoundedCornerShape(16.dp))
                        .clickable { onProgressClick() }
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$aksiLabel ->",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IncomingOrdersSection(
    incomingOrders: List<PesananDetail>,
    onAcceptClick: (PesananDetail) -> Unit,
    onRejectClick: (PesananDetail) -> Unit,
    onChatClick: (PesananDetail) -> Unit,
    onOrderClick: (PesananDetail) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color(0xFFF59E0B), CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Order Masuk Terbaru",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Ink
                )
            }
            Text(
                text = "${incomingOrders.size} Permintaan",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = Blue600
            )
        }
        Spacer(Modifier.height(10.dp))

        if (incomingOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Inbox,
                        contentDescription = null,
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Semua order masuk telah diproses",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF64748B)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Menunggu permintaan servis baru...",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                incomingOrders.forEach { order ->
                    IncomingOrderCard(
                        order = order,
                        onAcceptClick = { onAcceptClick(order) },
                        onRejectClick = { onRejectClick(order) },
                        onChatClick = { onChatClick(order) },
                        onOrderClick = { onOrderClick(order) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IncomingOrderCard(
    order: PesananDetail,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit,
    onChatClick: () -> Unit,
    onOrderClick: () -> Unit
) {
    val isOnSite = false // No jenisLayanan field in entity

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
            .clickable { onOrderClick() }
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isOnSite) Color(0xFFEFF6FF) else Color(0xFFF5F0FF),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isOnSite) "Home Service (On-Site)" else "Drop-Off",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp
                        ),
                        color = if (isOnSite) Blue600 else Color(0xFF7C3AED)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = order.pengguna.nama,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${order.barang.kategori ?: order.barang.namaBarang} • ${order.pesanan.deskripsiKerusakan ?: "-"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Blue600
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFF43F5E),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatAlamatLengkap(
                        order.pengguna.alamatToko,
                        order.pengguna.kab,
                        order.pengguna.kec,
                        order.pengguna.provinsi,
                        fallback = order.tempatServis?.alamat?.ifBlank { "-" } ?: "-"
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFFFEF2F2), RoundedCornerShape(16.dp))
                        .clickable { onRejectClick() }
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Tolak",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFEF4444)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFFECFDF5), RoundedCornerShape(16.dp))
                        .clickable { onChatClick() }
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Message,
                            contentDescription = null,
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Chat",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF059669)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .background(Blue600, RoundedCornerShape(16.dp))
                        .clickable { onAcceptClick() }
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Terima",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileVerificationCard(user: Pengguna) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 24.dp)
            .background(Color.White, RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Profil & Verifikasi Teknisi",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Ink
                    )
                    Text(
                        "Kelengkapan data pendaftaran akun",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFF94A3B8)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Divider(color = Color(0xFFE2E8F0))
            Spacer(Modifier.height(12.dp))

            ProfileInfoRow(
                icon = Icons.Default.Store,
                iconColor = Color(0xFF94A3B8),
                label = "Alamat Bengkel / Domisili",
                value = formatAlamatLengkap(
                    user.alamatToko,
                    user.kab,
                    user.kec,
                    user.provinsi
                )
            )
            Spacer(Modifier.height(12.dp))
            ProfileInfoRow(
                icon = Icons.Default.Phone,
                iconColor = Color(0xFF94A3B8),
                label = "Nomor WhatsApp Aktif",
                value = user.nomorWhatsApp?.takeIf { it.isNotBlank() }
                    ?: user.nomorTelepon.ifBlank { "Belum diisi" }
            )
            Spacer(Modifier.height(12.dp))
            ProfileInfoRow(
                icon = Icons.Default.Build,
                iconColor = Color(0xFF94A3B8),
                label = "Kategori Keahlian",
                value = user.kategoriKeahlian
                    ?.split(",")
                    ?.map { it.rapikanKapitalisasi() }
                    ?.filter { it.isNotEmpty() }
                    ?.takeIf { it.isNotEmpty() }
                    ?.joinToString(" • ")
                    ?: "Belum diisi"
            )
            Spacer(Modifier.height(12.dp))
            ProfileInfoRow(
                icon = Icons.Default.CheckCircle,
                iconColor = Blue600,
                label = "Sertifikat Keahlian",
                value = user.sertifikatKeahlian?.takeIf { it.isNotBlank() } ?: "Belum diisi"
            )
            Spacer(Modifier.height(12.dp))
            ProfileInfoRow(
                icon = Icons.Default.LocationOn,
                iconColor = Color(0xFF94A3B8),
                label = "Area Jangkauan Layanan",
                value = WilayahIndonesia.areaJangkauan(user.areaJangkauan)
                    .ifEmpty { listOfNotNull(user.provinsi?.takeIf { it.isNotBlank() }) }
                    .joinToString(" • ")
                    .ifBlank { "Belum diisi" }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp).padding(top = 2.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color(0xFF94A3B8)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Ink
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileEditDialog(
    user: Pengguna,
    layananList: List<LayananServis>,
    onDismiss: () -> Unit,
    onSave: (Pengguna, String) -> Unit
) {
    var nama by remember { mutableStateOf(user.nama) }
    var fotoProfil by remember { mutableStateOf(user.fotoProfil) }
    var alamatToko by remember { mutableStateOf(user.alamatToko ?: "") }
    var provinsi by remember { mutableStateOf(user.provinsi ?: "") }
    var kab by remember { mutableStateOf(user.kab ?: "") }
    var kec by remember { mutableStateOf(user.kec ?: "") }
    var nomorWhatsApp by remember { mutableStateOf(user.nomorWhatsApp ?: "") }
    var kategoriKeahlian by remember { mutableStateOf(user.kategoriKeahlian ?: "") }
    var areaJangkauan by remember { mutableStateOf(user.areaJangkauan ?: "") }
    var provinsiArea by remember { mutableStateOf("") }
    var pengalamanKerja by remember { mutableStateOf(user.pengalamanKerja ?: "") }
    var sertifikatKeahlian by remember { mutableStateOf(user.sertifikatKeahlian ?: "") }
    var deskripsiToko by remember { mutableStateOf(user.deskripsiToko ?: "") }
    var errorEdit by remember { mutableStateOf<String?>(null) }
    val metodeAwal = remember(layananList) {
        val semua = layananList
            .flatMap { it.metodeLayanan.split("&").map(String::trim) }
            .filter { it.isNotBlank() }
            .distinct()
        when {
            semua.isEmpty() -> "On-Site & Drop-Off"
            semua.containsAll(listOf("On-Site", "Drop-Off")) -> "On-Site & Drop-Off"
            else -> semua.joinToString(" & ")
        }
    }
    var metodeLayanan by remember { mutableStateOf(metodeAwal) }
    val kategoriTerpilih = KategoriKeahlian.parse(kategoriKeahlian)
    val context = LocalContext.current
    val wilayah = remember { WilayahData.load(context) }
    val pickFoto =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { fotoProfil = FotoProfil.simpan(context, it) }
        }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF081B36).copy(alpha = 0.6f))
                .clickable { onDismiss() }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Edit Profil & Layanan",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = Navy900
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFF1F5F9), CircleShape)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Divider(color = Color(0xFFE2E8F0))
                Spacer(Modifier.height(16.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AvatarFoto(
                            path = fotoProfil,
                            nama = nama,
                            size = 88.dp,
                            shape = RoundedCornerShape(24.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                pickFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) { Text(if (fotoProfil == null) "Pilih Foto" else "Ganti Foto") }
                            if (fotoProfil != null) {
                                TextButton(onClick = {
                                    FotoProfil.hapus(fotoProfil)
                                    fotoProfil = null
                                }) { Text("Hapus Foto", color = Color(0xFFDC2626)) }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = {
                            Text(
                                "Nama Lengkap / Nama Bengkel",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = alamatToko,
                        onValueChange = { alamatToko = it },
                        label = {
                            Text(
                                "Alamat Bengkel / Domisili",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        supportingText = {
                            Text(
                                "Nama jalan, nomor, RT/RW, kelurahan (tanpa kota/kabupaten)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )
                    SearchableDropdown(
                        label = "Provinsi",
                        value = provinsi,
                        options = WilayahData.provinsi(wilayah),
                        onSelect = { provinsi = it; kab = ""; kec = "" },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SearchableDropdown(
                        label = "Kabupaten/Kota",
                        value = kab,
                        options = WilayahData.kabupaten(wilayah, provinsi),
                        onSelect = { kab = it; kec = "" },
                        enabled = provinsi.isNotBlank(),
                        placeholder = if (provinsi.isBlank()) "Pilih provinsi dulu" else "Pilih kabupaten/kota",
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = kec,
                        onValueChange = { kec = it },
                        label = { Text("Kecamatan", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nomorWhatsApp,
                        onValueChange = { nomorWhatsApp = it },
                        label = {
                            Text(
                                "Nomor WhatsApp",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Kategori Keahlian (pilih satu atau lebih)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Navy900
                        )
                        KategoriKeahlianSelector(
                            terpilih = kategoriTerpilih,
                            onToggle = {
                                kategoriKeahlian = KategoriKeahlian.toggle(kategoriKeahlian, it)
                            },
                            onTambah = {
                                kategoriKeahlian = KategoriKeahlian.tambah(kategoriKeahlian, it)
                            }
                        )
                        if (kategoriTerpilih.isEmpty()) {
                            Text(
                                "Pilih minimal 1 kategori",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Area Jangkauan Layanan",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Navy900
                        )
                        AreaJangkauanSelector(
                            nilai = areaJangkauan,
                            onUbah = { areaJangkauan = it },
                            provinsiTerpilih = provinsiArea,
                            onProvinsiChange = { provinsiArea = it }
                        )
                    }
                    OutlinedTextField(
                        value = pengalamanKerja,
                        onValueChange = { pengalamanKerja = it },
                        label = {
                            Text(
                                "Pengalaman Kerja (opsional)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = sertifikatKeahlian,
                        onValueChange = { sertifikatKeahlian = it },
                        label = {
                            Text(
                                "Sertifikat Keahlian (opsional)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Metode Layanan Tersedia",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Navy900
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("On-Site", "Drop-Off").forEach { opsi ->
                                FilterChip(
                                    selected = metodeLayanan == opsi,
                                    onClick = { metodeLayanan = opsi },
                                    label = {
                                        Text(
                                            opsi,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                        FilterChip(
                            selected = metodeLayanan == "On-Site & Drop-Off",
                            onClick = { metodeLayanan = "On-Site & Drop-Off" },
                            label = {
                                Text(
                                    "On-Site & Drop-Off",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                    OutlinedTextField(
                        value = deskripsiToko,
                        onValueChange = { deskripsiToko = it },
                        label = {
                            Text(
                                "Deskripsi Toko",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        supportingText = {
                            Text(
                                "Ditampilkan ke pelanggan di detail teknisi",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }

                Spacer(Modifier.height(20.dp))
                errorEdit?.let {
                    Text(it, color = Color(0xFFDC2626), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            "Batal",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Button(
                        onClick = {
                            val areaFinal =
                                (WilayahIndonesia.areaJangkauan(areaJangkauan) + provinsiArea)
                                    .filter { it.isNotBlank() }
                                    .distinctBy { it.lowercase() }
                                    .joinToString(",")
                            val error = when {
                                nama.isBlank() -> "Nama wajib diisi"
                                alamatToko.isBlank() -> "Alamat wajib diisi"
                                provinsi.isBlank() -> "Provinsi domisili wajib dipilih"
                                !nomorWhatsApp.all(Char::isDigit) || nomorWhatsApp.length !in 10..15 ->
                                    "Nomor WhatsApp harus 10-15 digit angka"

                                kategoriTerpilih.isEmpty() -> "Pilih minimal 1 kategori keahlian"
                                else -> null
                            }
                            if (error != null) {
                                errorEdit = error
                            } else {
                                errorEdit = null
                                onSave(
                                    user.copy(
                                        nama = nama.trim(),
                                        fotoProfil = fotoProfil,
                                        alamatToko = alamatToko,
                                        provinsi = provinsi,
                                        kab = if (kab.isBlank()) null else kab,
                                        kec = if (kec.isBlank()) null else kec,
                                        nomorWhatsApp = nomorWhatsApp,
                                        pengalamanKerja = if (pengalamanKerja.isBlank()) null else pengalamanKerja,
                                        kategoriKeahlian = KategoriKeahlian.encode(kategoriTerpilih)
                                            .ifBlank { null },
                                        areaJangkauan = areaFinal.ifBlank { null },
                                        sertifikatKeahlian = if (sertifikatKeahlian.isBlank()) null else sertifikatKeahlian,
                                        deskripsiToko = if (deskripsiToko.isBlank()) null else deskripsiToko
                                    ),
                                    metodeLayanan
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blue600,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            "Simpan Perubahan",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

private fun getActiveJobs(pesananList: List<PesananDetail>): List<PesananDetail> {
    return pesananList.filter {
        it.pesanan.status in setOf(
            ServisStatus.MENUNGGU,
            ServisStatus.DIPERIKSA,
            ServisStatus.DIPERBAIKI,
            ServisStatus.MENUNGGU_PERSETUJUAN,
            ServisStatus.DISETUJUI
        )
    }
}

private fun getIncomingOrders(pesananList: List<PesananDetail>): List<PesananDetail> {
    return pesananList.filter { it.pesanan.status == ServisStatus.MENUNGGU }
}

@Composable
private fun TechnicianOrdersTab(
    orders: List<PesananDetail>,
    onOrderClick: (Long) -> Unit,
    onAccept: (PesananDetail) -> Unit,
    onReject: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    var hapusTarget by remember { mutableStateOf<PesananDetail?>(null) }
    SectionTitle("Semua Pesanan", "${orders.size} order")
    orders.forEach { order ->
        OrderRow(order, onOrderClick, onAccept, onReject, onDelete = { hapusTarget = order })
    }
    hapusTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { hapusTarget = null },
            title = { Text("Hapus riwayat pesanan ini?") },
            text = { Text("Pesanan #${target.pesanan.id} akan dihapus permanen beserta riwayat statusnya.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(target.pesanan.id)
                    hapusTarget = null
                }) { Text("Hapus", color = Color(0xFFDC2626)) }
            },
            dismissButton = { TextButton(onClick = { hapusTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun OrderRow(
    order: PesananDetail,
    onOrderClick: (Long) -> Unit,
    onAccept: (PesananDetail) -> Unit,
    onReject: (Long) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable { onOrderClick(order.pesanan.id) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(order.barang.namaBarang, fontWeight = FontWeight.Bold, color = Navy900)
            Text(order.pengguna.nama, color = Color(0xFF64748B), fontSize = 12.sp)
            Text(order.pesanan.deskripsiKerusakan, color = Ink, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.pesanan.status.name, color = Blue600, fontSize = 12.sp)
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus riwayat pesanan",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (order.pesanan.status == ServisStatus.MENUNGGU) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onReject(order.pesanan.id) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Tolak") }
                    Button(
                        onClick = { onAccept(order) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Terima") }
                }
            }
        }
    }
}

@Composable
private fun TechnicianLayananTab(
    layananList: List<LayananServis>,
    onAddLayanan: (String, String?, Long, String) -> Unit,
    onUpdateLayanan: (LayananServis) -> Unit,
    onDeleteLayanan: (Long) -> Unit,
    onUpdateStatus: (Long, Boolean) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<LayananServis?>(null) }
    var namaLayanan by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var hargaEstimasi by remember { mutableStateOf("") }
    var metodeLayanan by remember { mutableStateOf("On-Site & Drop-Off") }

    fun bukaForm(layanan: LayananServis?) {
        editTarget = layanan
        namaLayanan = layanan?.namaLayanan ?: ""
        deskripsi = layanan?.deskripsi ?: ""
        hargaEstimasi = layanan?.hargaEstimasi?.takeIf { it > 0 }?.toString() ?: ""
        metodeLayanan = layanan?.metodeLayanan ?: "On-Site & Drop-Off"
        showForm = true
    }

    // Judul + aksi tambah, selalu tersedia termasuk saat daftar sudah terisi.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Layanan Servis", fontWeight = FontWeight.Bold, color = Navy900)
            Text("${layananList.size} layanan", color = Blue600, fontSize = 12.sp)
        }
        TextButton(onClick = { bukaForm(null) }) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Tambah Layanan", style = MaterialTheme.typography.labelMedium)
        }
    }

    if (layananList.isEmpty()) {
        Text(
            "Belum ada layanan. Tambahkan layanan pertama Anda.",
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            textAlign = TextAlign.Center,
            color = Color(0xFF64748B)
        )
    } else {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            layananList.forEach { layanan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (layanan.aktif) Color.White else Color(
                            0xFFF5F5F5
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(IntrinsicSize.Min)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                                .alpha(if (layanan.aktif) 1f else 0.55f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                layanan.namaLayanan,
                                fontWeight = FontWeight.Bold,
                                color = Navy900,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                layanan.metodeLayanan,
                                color = Blue600,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                layanan.deskripsi?.takeIf { it.isNotBlank() }
                                    ?: "Layanan servis elektronik",
                                color = Color(0xFF64748B),
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (layanan.hargaEstimasi > 0) "Rp ${
                                    String.format(
                                        "%,d",
                                        layanan.hargaEstimasi
                                    )
                                }" else "Harga menyesuaikan diagnosa",
                                color = Blue600,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (layanan.aktif) "Aktif" else "Nonaktif",
                                    color = if (layanan.aktif) Color(0xFF059669) else Color(
                                        0xFF94A3B8
                                    ),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Switch(
                                    checked = layanan.aktif,
                                    onCheckedChange = { onUpdateStatus(layanan.id, it) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color(0xFFEFF6FF), RoundedCornerShape(10.dp))
                                        .clickable { bukaForm(layanan) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = Blue600,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color(0xFFFEF2F2), RoundedCornerShape(10.dp))
                                        .clickable { onDeleteLayanan(layanan.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = Color.Red,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // Ruang napas agar kartu terakhir tidak tertutup bottom navigation.
    Spacer(Modifier.height(88.dp))

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editTarget == null) "Tambah Layanan Baru" else "Edit Layanan") },
            text = {
                Column(Modifier.padding(16.dp).width(280.dp)) {
                    OutlinedTextField(
                        value = namaLayanan,
                        onValueChange = { namaLayanan = it },
                        label = { Text("Nama Layanan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi (opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = hargaEstimasi,
                        onValueChange = { hargaEstimasi = it },
                        label = { Text("Harga Estimasi (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = metodeLayanan,
                        onValueChange = { metodeLayanan = it },
                        label = { Text("Metode Layanan") },
                        placeholder = { Text("On-Site / Drop-Off") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val harga = hargaEstimasi.filter { it.isDigit() }.toLongOrNull() ?: 0
                    val target = editTarget
                    if (target == null) {
                        onAddLayanan(
                            namaLayanan,
                            deskripsi.takeIf { it.isNotBlank() },
                            harga,
                            metodeLayanan
                        )
                    } else {
                        onUpdateLayanan(
                            target.copy(
                                namaLayanan = namaLayanan,
                                deskripsi = deskripsi.takeIf { it.isNotBlank() },
                                hargaEstimasi = harga,
                                metodeLayanan = metodeLayanan.ifBlank { "On-Site & Drop-Off" }
                            )
                        )
                    }
                    showForm = false
                }, enabled = namaLayanan.isNotBlank()) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun TechnicianSettingsTab(
    user: Pengguna,
    online: Boolean,
    onToggleOnline: () -> Unit,
    onEditProfile: () -> Unit,
    onNonaktifkanProfil: () -> Unit,
    onHapusAkun: () -> Unit,
    onLogout: () -> Unit
) {
    var showHapusDialog by remember { mutableStateOf(false) }
    SectionTitle("Pengaturan", "Kelola akun teknisi")
    Card(Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarFoto(path = user.fotoProfil, nama = user.nama, size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(user.nama, fontWeight = FontWeight.Bold, color = Navy900)
                    Text(user.email, color = Color(0xFF64748B), fontSize = 12.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (online) "Terima order sekarang" else "Tidak menerima order",
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = online, onCheckedChange = { onToggleOnline() })
            }
            OutlinedButton(
                onClick = onEditProfile,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Edit Profil") }
            OutlinedButton(
                onClick = onNonaktifkanProfil,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                )
            ) { Text("Nonaktifkan Profil") }
            Button(
                onClick = { showHapusDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626),
                    contentColor = Color.White
                )
            ) { Text("Hapus Akun Permanen") }
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
        }
    }

    if (showHapusDialog) {
        AlertDialog(
            onDismissRequest = { showHapusDialog = false },
            title = { Text("Hapus Akun Permanen?") },
            text = { Text("Seluruh data akun, pesanan, layanan, dan chat Anda akan dihapus permanen dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    showHapusDialog = false
                    onHapusAkun()
                }) { Text("Hapus Permanen", color = Color(0xFFDC2626)) }
            },
            dismissButton = { TextButton(onClick = { showHapusDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = Navy900)
        Text(subtitle, color = Blue600, fontSize = 12.sp)
    }
}

data class BottomNavItemTech(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val index: Int
)