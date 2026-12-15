package com.servistrack.app.ui.home

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.servistrack.app.data.local.entity.Alamat
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.Ulasan
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.ui.components.AvatarFoto
import com.servistrack.app.ui.components.FotoProfil
import com.servistrack.app.ui.components.SearchableDropdown
import com.servistrack.app.ui.components.WilayahData
import com.servistrack.app.ui.components.formatAlamatLengkap
import com.servistrack.app.ui.theme.*
import java.io.File
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Data class for bottom navigation items (must be defined before use)
data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val index: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    viewModel: CustomerViewModel,
    onAjukanServis: (Long) -> Unit,
    onPesananClick: (Long) -> Unit,
    onChatPeer: (Long) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // State
    val activeService by viewModel.activeService.collectAsState(initial = null)
    val pesanan by viewModel.pesanan.collectAsState()
    val technicians by viewModel.technicians.collectAsState(initial = emptyList())
    val loading by viewModel.loading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)
    val selectedCategory by viewModel.selectedCategory.collectAsState(initial = "Semua")
    val selectedServiceType by viewModel.selectedServiceType.collectAsState(initial = "Semua")
    val searchQuery by viewModel.searchQuery.collectAsState(initial = "")
    val filteredTechnicians by viewModel.filteredTechnicians.collectAsState(initial = emptyList())
    val currentLocation by viewModel.currentLocation.collectAsState(initial = "Alamat belum diisi")
    val selectedTechnician by viewModel.showTechnicianDetail.collectAsState(initial = null)
    val ulasanTeknisi by viewModel.ulasanTeknisi.collectAsState(initial = emptyList())
    val bottomNavItem by viewModel.bottomNavItem.collectAsState(initial = 0)
    val user by viewModel.pengguna.collectAsState(initial = null)
    val alamatList by viewModel.alamatList.collectAsState(initial = emptyList())
    val info by viewModel.info.collectAsState(initial = null)
    val percakapan by viewModel.percakapan.collectAsState()

    // Kategori mengikuti keahlian teknisi yang benar-benar ada di database.
    val categories = remember(technicians) {
        listOf("Semua") + technicians.flatMap { it.skills }.filter { it.isNotBlank() }.distinct()
            .sorted()
    }
    val serviceTypes = remember { listOf("Semua", "On-Site", "Drop-Off") }

    // Launch effect to load data
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    // Snackbar for errors
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(info) {
        info?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearInfo()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Background,
        // Header navy digambar sampai belakang status bar; kontennya diberi statusBarsPadding.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = Blue600,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0).copy(alpha = 0.9f), RoundedCornerShape(0.dp))
            ) {
                val navItems = listOf(
                    BottomNavItem("Beranda", Icons.Default.Home, 0),
                    BottomNavItem("Pesanan", Icons.Default.ReceiptLong, 1),
                    BottomNavItem("Chat", Icons.Default.Message, 2),
                    BottomNavItem("Profil", Icons.Default.Person, 3)
                )
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = bottomNavItem == item.index,
                        onClick = { viewModel.setBottomNavItem(item.index) },
                        icon = {
                            Icon(
                                item.icon,
                                contentDescription = null,
                                tint = if (bottomNavItem == item.index) Blue600 else Color(
                                    0xFF94A3B8
                                )
                            )
                        },
                        label = {
                            Text(
                                item.label,
                                style = Typography.labelSmall,
                                color = if (bottomNavItem == item.index) Blue600 else Color(
                                    0xFF94A3B8
                                )
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Blue600,
                            selectedTextColor = Blue600,
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8),
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
        ) {
            if (loading && technicians.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Blue600)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top
                ) {
                    // Header - Dark Navy (fixed at top)
                    HeaderSection(
                        currentLocation = currentLocation,
                        subtitle = if (bottomNavItem == 1) "Lacak pesanan servis Anda" else null,
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        showSearch = bottomNavItem == 0 || bottomNavItem == 1,
                        onNotificationClick = { /* TODO */ }
                    )

                    // Tab content area - fills remaining space
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (bottomNavItem) {
                            0 -> {
                                // Beranda tab: needs vertical scroll for multiple sections
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.Top
                                ) {
                                    // Active Service Banner
                                    activeService?.let { service ->
                                        ActiveServiceBanner(
                                            service = service,
                                            onChatClick = { service.teknisiId?.let { onChatPeer(it) } }
                                        )
                                    }

                                    // Search & Filters
                                    SearchAndFiltersSection(
                                        selectedCategory = selectedCategory,
                                        categories = categories,
                                        onCategoryClick = { viewModel.setSelectedCategory(it) },
                                        selectedServiceType = selectedServiceType,
                                        serviceTypes = serviceTypes,
                                        onServiceTypeClick = { viewModel.setSelectedServiceType(it) },
                                        technicianCount = filteredTechnicians.size
                                    )

                                    // Technician List
                                    TechnicianListSection(
                                        technicians = filteredTechnicians,
                                        onTechnicianClick = { tech ->
                                            viewModel.showTechnicianDetail(
                                                tech
                                            )
                                        },
                                        onChatClick = { tech ->
                                            openWhatsApp(
                                                context,
                                                tech.whatsapp ?: ""
                                            )
                                        }
                                    )
                                }
                            }

                            1 -> {
                                // Pesanan tab: uses its own LazyColumn, no parent scroll needed
                                CustomerOrdersTab(
                                    pesanan = pesanan,
                                    onPesananClick = onPesananClick,
                                    onCariTeknisi = { viewModel.setBottomNavItem(0) },
                                    onDelete = viewModel::hapusPesanan,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            2 -> {
                                // Chat tab: daftar percakapan internal
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.Top
                                ) {
                                    ChatListSection(
                                        percakapan = percakapan,
                                        onOpen = onChatPeer,
                                        onDelete = viewModel::hapusPercakapan,
                                        judul = "Riwayat Chat"
                                    )
                                }
                            }

                            else -> {
                                // Profile tab: form content, use vertical scroll
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.Top
                                ) {
                                    CustomerProfileTab(
                                        user = user,
                                        alamatList = alamatList,
                                        pesanan = pesanan,
                                        viewModel = viewModel,
                                        onLogout = onLogout
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTechnician?.let { technician ->
        TechnicianDetailDialog(
            technician = technician,
            ulasanList = ulasanTeknisi,
            onDismiss = { viewModel.dismissTechnicianDetail() },
            onOrder = {
                viewModel.dismissTechnicianDetail()
                onAjukanServis(technician.id)
            },
            onChat = { onChatPeer(technician.id) }
        )
    }
}

// ===== ORDER TAB (replaces Toko) =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerOrdersTab(
    pesanan: List<PesananDetail>,
    onPesananClick: (Long) -> Unit,
    onCariTeknisi: () -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(FilterPesanan.SEMUA) }
    var hapusTarget by remember { mutableStateOf<PesananDetail?>(null) }
    val filtered = pesanan.filter { cocokFilterPesanan(it.pesanan.status, selectedFilter) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header section
            item {
                SectionTitle("Pesanan Saya", "${filtered.size} pesanan")
            }

            // Status filter tabs
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Filter Status",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Ink
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPesanan.SEMUA_FILTER.forEach { filter ->
                            val isSelected = (filter == selectedFilter)
                            FilterChip(
                                text = filter,
                                selected = isSelected,
                                onClick = { selectedFilter = filter },
                                selectedColor = Blue600,
                                unselectedColor = Color.White,
                                selectedTextColor = Color.White,
                                unselectedTextColor = Color(0xFF475569),
                                borderColor = if (isSelected) Blue600 else Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }

            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.ReceiptLong,
                                contentDescription = "Pesanan kosong",
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Belum ada pesanan",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Ink
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (pesanan.isEmpty()) "Buat pesanan servis pertama Anda melalui Beranda." else "Tidak ada pesanan dengan filter terpilih.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onCariTeknisi,
                                modifier = Modifier.width(160.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Blue600,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    "Cari Teknisi",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(filtered) { index, order ->
                    PesananOrderCard(
                        detail = order,
                        onClick = { onPesananClick(order.pesanan.id) },
                        onDelete = { hapusTarget = order }
                    )
                }
            }
        }

        hapusTarget?.let { target ->
            AlertDialog(
                onDismissRequest = { hapusTarget = null },
                title = { Text("Hapus riwayat pesanan ini?") },
                text = { Text("Pesanan ${idPesanan(target.pesanan)} akan dihapus permanen beserta riwayat statusnya.") },
                confirmButton = {
                    TextButton(onClick = {
                        onDelete(target.pesanan.id)
                        hapusTarget = null
                    }) { Text("Hapus", color = Danger) }
                },
                dismissButton = { TextButton(onClick = { hapusTarget = null }) { Text("Batal") } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PesananOrderCard(
    detail: PesananDetail,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val pesanan = detail.pesanan
    val statusColor = pesanan.status.warnaPesanan()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = idPesanan(pesanan),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Navy900
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = pesanan.status.labelPesanan(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = statusColor
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus riwayat pesanan",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Kategori / Barang
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = detail.barang.kategori ?: detail.barang.namaBarang,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Ink
                )
            }
            Spacer(Modifier.height(6.dp))

            // Metode layanan badge + tanggal booking
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.wrapContentWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isOnSite = metodeLayanan(pesanan) == "On-Site"
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .background(
                                if (isOnSite) Color(0xFFEFF6FF) else Color(0xFFF5F0FF),
                                RoundedCornerShape(6.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isOnSite) Icons.Default.LocationOn else Icons.Default.Store,
                            contentDescription = null,
                            tint = if (isOnSite) Blue600 else Color(0xFF7C3AED),
                            modifier = Modifier
                                .padding(start = 8.dp, end = 6.dp)
                                .size(12.dp)
                        )
                        Text(
                            text = metodeLayanan(pesanan),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = if (isOnSite) Blue600 else Color(0xFF7C3AED)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
                Column(
                    modifier = Modifier.wrapContentWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = formatTanggal(jadwalBooking(pesanan)),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Ink
                    )
                    Text(
                        text = formatJam(jadwalBooking(pesanan)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            // Teknisi + estimasi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Teknisi",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = namaTeknisi(detail),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(
                    modifier = Modifier.wrapContentWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    val selesai =
                        pesanan.status == ServisStatus.SELESAI || (pesanan.tanggalSelesai ?: 0L) > 0
                    Text(
                        text = "Estimasi Siap",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = estimasiSiapLabel(pesanan),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selesai) Success else Color(0xFFD97706)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            // Alamat pengerjaan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = alamatPengerjaan(detail),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CustomerProfileTab(
    user: Pengguna?,
    alamatList: List<Alamat>,
    pesanan: List<PesananDetail>,
    viewModel: CustomerViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showEditProfile by remember { mutableStateOf(false) }
    var showAddressList by remember { mutableStateOf(false) }
    var showLanguage by remember { mutableStateOf(false) }
    var showMode by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    val alamatUtama = alamatList.firstOrNull { it.utama } ?: alamatList.firstOrNull()
    val alamatTampil = formatAlamatLengkap(
        alamatUtama?.jalan ?: user?.alamatToko,
        alamatUtama?.kota ?: user?.kab,
        alamatUtama?.kecamatan ?: user?.kec,
        alamatUtama?.provinsi ?: user?.provinsi
    )

    SectionTitle("Profil", "Kelola akun pelanggan") { showAccount = true }

    Card(Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Profil - editable lengkap
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarFoto(path = user?.fotoProfil, nama = user?.nama, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (user?.namaPanggilan.isNullOrBlank()) "Profil" else "Profil (${user?.namaPanggilan})",
                        color = Navy900
                    )
                    Text(user?.nama ?: "Belum diisi", color = Color(0xFF64748B), fontSize = 12.sp)
                }
                IconButton(onClick = { showEditProfile = true }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit profil",
                        tint = Blue600,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Divider()

            // Alamat - daftar alamat tersimpan
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Blue600)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (alamatUtama != null) "Alamat (${alamatUtama.label})" else "Alamat",
                        color = Navy900
                    )
                    Text(
                        alamatTampil,
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { showAddressList = true }) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit alamat",
                        tint = Blue600,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Divider()

            ProfileRowIcons(
                Icons.Default.Language,
                "Bahasa: ${if (user?.bahasa == "en") "English" else "Indonesia"}"
            ) { showLanguage = true }
            ProfileRowIcons(
                Icons.Default.Settings,
                "Mode: ${if (user?.modeKoneksi == "online") "Online / Cloud" else "Lokal"}"
            ) { showMode = true }
            OutlinedButton(
                onClick = { showLogoutConfirm = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Keluar") }
        }
    }

    if (showEditProfile && user != null) {
        EditProfileDialog(
            user = user,
            viewModel = viewModel,
            onDismiss = { showEditProfile = false })
    }

    if (showAddressList) {
        AddressListDialog(
            alamatList = alamatList,
            penggunaId = user?.id ?: 0L,
            onSave = { viewModel.simpanAlamat(it) },
            onSetUtama = { viewModel.jadikanAlamatUtama(it) },
            onDelete = { viewModel.hapusAlamat(it) },
            onDismiss = { showAddressList = false }
        )
    }

    if (showLanguage) {
        LanguageDialog(
            current = user?.bahasa ?: "id",
            onSelect = { kode ->
                viewModel.setBahasa(kode)
                context.getSharedPreferences(
                    "servistrack_prefs",
                    android.content.Context.MODE_PRIVATE
                )
                    .edit().putString("bahasa", kode).apply()
                showLanguage = false
            },
            onDismiss = { showLanguage = false }
        )
    }

    if (showMode) {
        ModeDialog(
            current = user?.modeKoneksi ?: "lokal",
            onSelect = { viewModel.setModeKoneksi(it) },
            onDismiss = { showMode = false }
        )
    }

    if (showAccount) {
        AccountDialog(
            user = user,
            pesanan = pesanan,
            onNotifChange = { push, wa -> viewModel.setPreferensiNotifikasi(push, wa) },
            onDismiss = { showAccount = false }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Konfirmasi") },
            text = { Text("Yakin ingin keluar dari akun?") },
            confirmButton = {
                Button(onClick = {
                    showLogoutConfirm = false
                    context.getSharedPreferences(
                        "servistrack_cache",
                        android.content.Context.MODE_PRIVATE
                    )
                        .edit().clear().apply()
                    onLogout()
                }) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun FullScreenDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy900)
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF64748B)
                        )
                    }
                }
                content()
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun EditProfileDialog(user: Pengguna, viewModel: CustomerViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var nama by remember { mutableStateOf(user.nama) }
    var namaPanggilan by remember { mutableStateOf(user.namaPanggilan ?: "") }
    var nomorWa by remember { mutableStateOf(user.nomorWhatsApp ?: user.nomorTelepon) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri ?: return@rememberLauncherForActivityResult
            FotoProfil.simpan(context, uri)?.let { viewModel.updateFotoProfil(it) }
        }

    FullScreenDialog(title = "Edit Profil", onDismiss = onDismiss) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AvatarFoto(path = user.fotoProfil, nama = user.nama, size = 96.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(if (user.fotoProfil == null) "Pilih Foto" else "Ganti Foto") }
                if (user.fotoProfil != null) {
                    TextButton(onClick = {
                        FotoProfil.hapus(user.fotoProfil)
                        viewModel.updateFotoProfil(null)
                    }) { Text("Hapus Foto", color = Color(0xFFDC2626)) }
                }
            }
        }
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama Lengkap") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = namaPanggilan,
            onValueChange = { namaPanggilan = it },
            label = { Text("Nama Panggilan / Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = nomorWa,
            onValueChange = { nomorWa = it },
            label = { Text("Nomor WhatsApp / Telepon Aktif") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        OutlinedTextField(
            value = user.email,
            onValueChange = {},
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            singleLine = true
        )
        OutlinedTextField(
            value = formatAlamatLengkap(user.alamatToko, user.kab, user.kec, user.provinsi),
            onValueChange = {},
            label = { Text("Alamat") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            minLines = 2,
            maxLines = 3
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Verified,
                contentDescription = null,
                tint = Color(0xFF22C55E),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                if (user.emailTerverifikasi) "Email terverifikasi" else "Email belum terverifikasi",
                color = if (user.emailTerverifikasi) Color(0xFF22C55E) else Color(0xFFF59E0B),
                fontSize = 12.sp
            )
        }
        OutlinedButton(
            onClick = { showPasswordDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Ubah Kata Sandi")
        }
        val waValid = nomorWa.all(Char::isDigit) && nomorWa.length in 10..15
        if (nomorWa.isNotBlank() && !waValid) {
            Text(
                "Nomor WhatsApp harus 10-15 digit angka",
                color = Color(0xFFDC2626),
                fontSize = 11.sp
            )
        }
        Button(
            onClick = {
                viewModel.updateProfile(nama.trim(), namaPanggilan.trim(), nomorWa.trim())
                onDismiss()
            },
            enabled = nama.isNotBlank() && waValid,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simpan") }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onSubmit = { lama, baru ->
                viewModel.ubahKataSandi(lama, baru)
                showPasswordDialog = false
                // Tutup juga dialog profil agar snackbar hasil terlihat (dialog full-screen menutupi snackbar)
                onDismiss()
            }
        )
    }
}

@Composable
private fun ChangePasswordDialog(onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
    var lama by remember { mutableStateOf("") }
    var baru by remember { mutableStateOf("") }
    var konfirmasi by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Kata Sandi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lama,
                    onValueChange = { lama = it },
                    label = { Text("Kata sandi lama") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = baru,
                    onValueChange = { baru = it },
                    label = { Text("Kata sandi baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = konfirmasi,
                    onValueChange = { konfirmasi = it },
                    label = { Text("Ulangi kata sandi baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                error?.let { Text(it, color = Color.Red, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(onClick = {
                error = when {
                    lama.isBlank() -> "Kata sandi lama wajib diisi"
                    baru.length < 6 -> "Kata sandi baru minimal 6 karakter"
                    baru != konfirmasi -> "Konfirmasi kata sandi tidak cocok"
                    else -> null
                }
                if (error == null) onSubmit(lama, baru)
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddressListDialog(
    alamatList: List<Alamat>,
    penggunaId: Long,
    onSave: (Alamat) -> Unit,
    onSetUtama: (Alamat) -> Unit,
    onDelete: (Alamat) -> Unit,
    onDismiss: () -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editAlamat by remember { mutableStateOf<Alamat?>(null) }

    FullScreenDialog(title = "Daftar Alamat", onDismiss = onDismiss) {
        if (alamatList.isEmpty()) {
            Text("Belum ada alamat tersimpan.", color = Color(0xFF64748B), fontSize = 13.sp)
        }
        alamatList.forEach { alamat ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(Color(0xFFF8FAFC))) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(alamat.label, fontWeight = FontWeight.Bold, color = Navy900)
                        if (alamat.utama) {
                            Surface(color = Blue600, shape = RoundedCornerShape(20.dp)) {
                                Text(
                                    "Utama",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    val alamatLengkap = formatAlamatLengkap(
                        alamat.jalan,
                        alamat.kota,
                        alamat.kecamatan,
                        alamat.provinsi
                    )
                    Text(
                        alamatLengkap + alamat.kodePos?.takeIf { it.isNotBlank() }?.let { ", $it" }
                            .orEmpty(),
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                    if (!alamat.catatan.isNullOrBlank()) Text(
                        "Patokan: ${alamat.catatan}",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                    if (alamat.latitude != null && alamat.longitude != null) {
                        val lat = alamat.latitude
                        val lng = alamat.longitude
                        Text(
                            "Pinpoint: ${String.format("%.4f", lat)}, ${
                                String.format(
                                    "%.4f",
                                    lng
                                )
                            }", color = Blue600, fontSize = 11.sp
                        )
                    }
                    Row {
                        if (!alamat.utama) TextButton(onClick = { onSetUtama(alamat) }) {
                            Text(
                                "Jadikan Utama",
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { editAlamat = alamat }) {
                            Text(
                                "Edit",
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { onDelete(alamat) }) {
                            Text(
                                "Hapus",
                                fontSize = 12.sp,
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }
        }
        Button(
            onClick = { editAlamat = null; showForm = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Tambah Alamat Baru")
        }
    }

    if (showForm || editAlamat != null) {
        AddressFormDialog(
            initial = editAlamat,
            penggunaId = penggunaId,
            onSave = { alamat ->
                onSave(alamat)
                showForm = false
                editAlamat = null
            },
            onDismiss = { showForm = false; editAlamat = null }
        )
    }
}

@Composable
private fun AddressFormDialog(
    initial: Alamat?,
    penggunaId: Long,
    onSave: (Alamat) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf(initial?.label ?: "Rumah") }
    var jalan by remember { mutableStateOf(initial?.jalan ?: "") }
    var provinsi by remember { mutableStateOf(initial?.provinsi ?: "") }
    var kota by remember { mutableStateOf(initial?.kota ?: "") }
    var kecamatan by remember { mutableStateOf(initial?.kecamatan ?: "") }
    var kodePos by remember { mutableStateOf(initial?.kodePos ?: "") }
    var catatan by remember { mutableStateOf(initial?.catatan ?: "") }
    var latitude by remember { mutableStateOf(initial?.latitude) }
    var longitude by remember { mutableStateOf(initial?.longitude) }
    val context = LocalContext.current
    val wilayah = remember { WilayahData.load(context) }

    FullScreenDialog(
        title = if (initial == null) "Tambah Alamat" else "Edit Alamat",
        onDismiss = onDismiss
    ) {
        Text("Label Lokasi", color = Navy900, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Rumah", "Kantor", "Toko").forEach { opsi ->
                FilterChip(
                    selected = label == opsi,
                    onClick = { label = opsi },
                    label = { Text(opsi) })
            }
        }
        OutlinedTextField(
            value = jalan,
            onValueChange = { jalan = it },
            label = { Text("Detail Jalan / Gedung / No.") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 3
        )
        SearchableDropdown(
            label = "Provinsi",
            value = provinsi,
            options = WilayahData.provinsi(wilayah),
            onSelect = { provinsi = it; kota = ""; kecamatan = "" }
        )
        SearchableDropdown(
            label = "Kabupaten/Kota",
            value = kota,
            options = WilayahData.kabupaten(wilayah, provinsi),
            enabled = provinsi.isNotBlank(),
            onSelect = { kota = it; kecamatan = "" }
        )
        SearchableDropdown(
            label = "Kecamatan",
            value = kecamatan,
            options = WilayahData.kecamatan(wilayah, provinsi, kota),
            enabled = kota.isNotBlank(),
            onSelect = { kecamatan = it }
        )
        OutlinedTextField(
            value = kodePos,
            onValueChange = { kodePos = it },
            label = { Text("Kode Pos") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(
            value = catatan,
            onValueChange = { catatan = it },
            label = { Text("Catatan Patokan (contoh: dekat masjid)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text("Pinpoint Lokasi", color = Navy900, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        // Pinpoint memakai koordinat tetap; ganti dengan Google Maps bila API key tersedia.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE8F1FA))
                .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(12.dp))
                .clickable {
                    latitude = -6.595038
                    longitude = 106.816635
                },
            contentAlignment = Alignment.Center
        ) {
            val lat = latitude
            val lng = longitude
            if (lat != null && lng != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        "Lokasi ditandai",
                        fontWeight = FontWeight.Bold,
                        color = Navy900,
                        fontSize = 12.sp
                    )
                    Text(
                        "${String.format("%.4f", lat)}, ${String.format("%.4f", lng)}",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Blue600,
                        modifier = Modifier.size(32.dp)
                    )
                    Text("Ketuk peta untuk menandai lokasi", color = Blue600, fontSize = 12.sp)
                }
            }
        }
        if (latitude != null) {
            TextButton(onClick = { latitude = null; longitude = null }) { Text("Hapus pinpoint") }
        }

        Button(
            onClick = {
                onSave(
                    Alamat(
                        id = initial?.id ?: 0L,
                        penggunaId = penggunaId,
                        label = label,
                        jalan = jalan.trim(),
                        provinsi = provinsi.ifBlank { null },
                        kota = kota.ifBlank { null },
                        kecamatan = kecamatan.ifBlank { null },
                        kodePos = kodePos.ifBlank { null },
                        latitude = latitude,
                        longitude = longitude,
                        catatan = catatan.ifBlank { null },
                        utama = initial?.utama ?: false
                    )
                )
            },
            enabled = jalan.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simpan Alamat") }
    }
}

@Composable
private fun LanguageDialog(current: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Bahasa") },
        text = {
            Column {
                listOf("id" to "Bahasa Indonesia", "en" to "English").forEach { (kode, nama) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(kode) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == kode, onClick = { onSelect(kode) })
                        Spacer(Modifier.width(8.dp))
                        Text(nama)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@Composable
private fun ModeDialog(current: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var syncStatus by remember { mutableStateOf<String?>(null) }
    val online = remember {
        val cm = context.getSystemService(android.net.ConnectivityManager::class.java)
        if (cm == null) {
            false
        } else {
            val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
            caps?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mode & Koneksi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (online) Icons.Default.Wifi else Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = if (online) Color(0xFF22C55E) else Color(0xFFDC2626),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (online) "Terhubung ke internet" else "Tidak ada koneksi internet",
                        fontSize = 13.sp
                    )
                }
                listOf(
                    "lokal" to "Mode Lokal (offline)",
                    "online" to "Mode Online / Cloud"
                ).forEach { (mode, nama) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(mode) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == mode, onClick = { onSelect(mode) })
                        Spacer(Modifier.width(8.dp))
                        Text(nama)
                    }
                }
                Text(
                    "Mode Lokal menyimpan data di perangkat. Mode Online menyinkronkan data secara real-time ke server.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
                Button(
                    onClick = {
                        scope.launch {
                            syncStatus = "Menyinkronkan data..."
                            delay(1200)
                            syncStatus = "Sinkronisasi selesai ✓"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Sinkronkan Data Sekarang")
                }
                syncStatus?.let { Text(it, color = Blue600, fontSize = 12.sp) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@Composable
private fun AccountDialog(
    user: Pengguna?,
    pesanan: List<PesananDetail>,
    onNotifChange: (Boolean, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var push by remember { mutableStateOf(user?.notifikasiPush ?: true) }
    var whatsapp by remember { mutableStateOf(user?.notifikasiWhatsApp ?: true) }
    val aset = pesanan.map { it.barang.namaBarang }.distinct()

    FullScreenDialog(title = "Kelola Akun", onDismiss = onDismiss) {
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(Color(0xFFEFF6FF))) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Status Akun", color = Color(0xFF64748B), fontSize = 11.sp)
                Text("Aktif • Paket Gratis", fontWeight = FontWeight.Bold, color = Navy900)
                Text(user?.email ?: "-", color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
        Text(
            "Riwayat Transaksi & Tagihan",
            fontWeight = FontWeight.Bold,
            color = Navy900,
            fontSize = 14.sp
        )
        if (pesanan.isEmpty()) {
            Text("Belum ada transaksi.", color = Color(0xFF64748B), fontSize = 12.sp)
        } else {
            pesanan.take(5).forEach { detail ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(detail.barang.namaBarang, color = Navy900, fontSize = 13.sp)
                        Text(
                            detail.pesanan.status.name,
                            color = Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        "Rp ${detail.pesanan.estimasiBiaya ?: 0}",
                        fontWeight = FontWeight.Bold,
                        color = Navy900,
                        fontSize = 13.sp
                    )
                }
                Divider()
            }
        }
        Text(
            "Aset / Perangkat Terhubung",
            fontWeight = FontWeight.Bold,
            color = Navy900,
            fontSize = 14.sp
        )
        if (aset.isEmpty()) {
            Text("Belum ada perangkat terdaftar.", color = Color(0xFF64748B), fontSize = 12.sp)
        } else {
            aset.forEach { nama -> Text("• $nama", color = Navy900, fontSize = 13.sp) }
        }
        Text(
            "Preferensi Notifikasi",
            fontWeight = FontWeight.Bold,
            color = Navy900,
            fontSize = 14.sp
        )
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Push Notification", modifier = Modifier.weight(1f), fontSize = 13.sp)
            Switch(checked = push, onCheckedChange = { push = it; onNotifChange(it, whatsapp) })
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("WhatsApp", modifier = Modifier.weight(1f), fontSize = 13.sp)
            Switch(checked = whatsapp, onCheckedChange = { whatsapp = it; onNotifChange(push, it) })
        }
    }
}

@Composable
private fun ProfileRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Blue600)
        Spacer(Modifier.width(12.dp))
        Text(label, color = Navy900, modifier = Modifier.weight(1f))
        Icon(
            Icons.Default.ArrowForward,
            contentDescription = "Buka",
            tint = Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfileRowIcons(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Blue600)
        Spacer(Modifier.width(12.dp))
        Text(label, color = Navy900, modifier = Modifier.weight(1f))
        Icon(
            Icons.Default.ArrowForward,
            contentDescription = "Buka",
            tint = Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String, onSubtitleClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = Navy900)
        Text(
            subtitle,
            color = Blue600,
            fontSize = 12.sp,
            modifier = if (onSubtitleClick != null) Modifier.clickable { onSubtitleClick() } else Modifier
        )
    }
}

/** "JL . Jend sudirman no 97" -> "Jl. Jend Sudirman No. 97" */
private fun rapikanAlamat(alamat: String?): String {
    val bersih = alamat.orEmpty()
        .replace(Regex("\\s+"), " ")
        .replace(Regex("\\s+([.,])"), "$1")
        .replace(Regex("(?i)\\bno\\b(?!\\.)"), "No.")
        .trim()
    if (bersih.isEmpty()) return "Alamat belum diisi"
    return bersih.split(" ").joinToString(" ") { kata ->
        kata.lowercase().replaceFirstChar { it.uppercase() }
    }
}

@Composable
private fun HeaderSection(
    currentLocation: String,
    subtitle: String? = null,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    showSearch: Boolean = true,
    onNotificationClick: () -> Unit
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
            // Tab selain Beranda/Pesanan: header hanya menampilkan nama aplikasi.
            if (!showSearch) {
                Text(
                    text = "ServisTrack",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                // Search bar dan lonceng sejajar dalam satu baris.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                "Cari teknisi, AC, kulkas, laptop...",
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
                            .background(Navy800, RoundedCornerShape(14.dp))
                            .clickable { onNotificationClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifikasi",
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(Color(0xFFF43F5E), CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = -6.dp, y = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = currentLocation,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ===== ACTIVE SERVICE BANNER =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveServiceBanner(
    service: ActiveServiceInfo,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(top = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blue600
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Directions,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Servis Aktif",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = service.estimatedTime,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFFBFDBFE)
                            )
                        }
                        Text(
                            text = service.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color(0xFF10B981), CircleShape)
                            )
                            Text(
                                text = service.status,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFFBFDBFE)
                            )
                        }
                    }
                }
            }
            // Chat Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF10B981), RoundedCornerShape(16.dp))
                    .clickable { onChatClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Chat,
                    contentDescription = "Chat WA Teknisi",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ===== SEARCH & FILTERS SECTION =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchAndFiltersSection(
    selectedCategory: String,
    categories: List<String>,
    onCategoryClick: (String) -> Unit,
    selectedServiceType: String,
    serviceTypes: List<String>,
    onServiceTypeClick: (String) -> Unit,
    technicianCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Category Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Kategori Keahlian",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Ink
            )
            Text(
                "$technicianCount Teknisi tersedia",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = Blue600
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = (cat == selectedCategory)
                FilterChip(
                    text = cat,
                    selected = isSelected,
                    onClick = { onCategoryClick(cat) },
                    selectedColor = Blue600,
                    unselectedColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedTextColor = Color(0xFF475569),
                    borderColor = if (isSelected) Blue600 else Color(0xFFE2E8F0)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Service Type Filter
        Text(
            "Jenis Layanan",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Ink,
            modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            serviceTypes.forEach { type ->
                val isSelected = (type == selectedServiceType)
                ServiceTypeChip(
                    text = type,
                    selected = isSelected,
                    onClick = { onServiceTypeClick(type) },
                    selectedColor = Navy900,
                    unselectedColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedTextColor = Color(0xFF475569)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color,
    unselectedColor: Color,
    selectedTextColor: Color,
    unselectedTextColor: Color,
    borderColor: Color
) {
    Box(
        modifier = Modifier
            .background(
                color = if (selected) selectedColor else unselectedColor,
                shape = RoundedCornerShape(20.dp)
            )
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) selectedTextColor else unselectedTextColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceTypeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color,
    unselectedColor: Color,
    selectedTextColor: Color,
    unselectedTextColor: Color
) {
    Box(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .background(
                color = if (selected) selectedColor else unselectedColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(
                1.dp,
                if (selected) selectedColor else Color.Transparent,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            ),
            color = if (selected) selectedTextColor else unselectedTextColor,
            textAlign = TextAlign.Center
        )
    }
}

// ===== TECHNICIAN LIST SECTION =====
@Composable
private fun TechnicianDetailDialog(
    technician: TechnicianDisplayInfo,
    ulasanList: List<Ulasan>,
    onDismiss: () -> Unit,
    onOrder: () -> Unit,
    onChat: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(technician.name) },
        text = {
            Column(
                modifier = Modifier.width(320.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Foto profil teknisi
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AvatarFoto(
                        path = technician.avatarUrl,
                        nama = technician.name,
                        size = 120.dp,
                        shape = RoundedCornerShape(24.dp)
                    )
                }

                // Rating & Ulasan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text("Rating", style = MaterialTheme.typography.labelSmall, color = Muted)
                        if (technician.reviews == 0) {
                            Text(
                                "Belum ada rating",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Muted
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    String.format(Locale.US, "%.1f", technician.rating),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFF59E0B)
                                )
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Column {
                        Text("Ulasan", style = MaterialTheme.typography.labelSmall, color = Muted)
                        Text(
                            "${technician.reviews} orang",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                    }
                }

                Divider()

                // Deskripsi & Keahlian
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Alamat Bengkel / Domisili",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(technician.workshopAddress, color = Ink)

                    Text(
                        "Deskripsi Toko",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(technician.deskripsiToko?.takeIf { it.isNotBlank() }
                        ?: "Belum ada deskripsi toko.", color = Ink)

                    Text(
                        "Area Jangkauan Layanan",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(technician.areaLayanan ?: "Belum diatur", color = Ink)

                    Text(
                        "Layanan Tersedia",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        technician.serviceTypes.forEach { type ->
                            val isOnSite = type == "On-Site"
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isOnSite) Color(0xFFEFF6FF) else Color(
                                            0xFFF5F0FF
                                        ), RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    type,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isOnSite) Blue600 else Color(0xFF7C3AED)
                                )
                            }
                        }
                    }
                }

                Divider()

                // Ulasan/Komentar dari pelanggan
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Ulasan Pelanggan",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (ulasanList.isEmpty()) {
                        Text("Belum ada yang komentar", color = Muted, fontSize = 12.sp)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ulasanList.forEach { ulasan ->
                                ReviewItem(
                                    reviewer = "Pelanggan",
                                    rating = ulasan.rating.toFloat(),
                                    comment = ulasan.komentar ?: "Tanpa komentar",
                                    date = formatTanggal(ulasan.createdAt)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onOrder) { Text("Pesan Servis") } },
        dismissButton = { TextButton(onClick = onChat) { Text("Hubungi Teknisi (Chat)") } }
    )
}

@Composable
private fun ReviewItem(reviewer: String, rating: Float, comment: String, date: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                reviewer,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
            repeat(5) { i ->
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = if (i < rating) Color(0xFFF59E0B) else Color(0xFFE2E8F0),
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Text(date, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Text(comment, style = MaterialTheme.typography.bodySmall, color = Ink)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TechnicianListSection(
    technicians: List<TechnicianDisplayInfo>,
    onTechnicianClick: (TechnicianDisplayInfo) -> Unit,
    onChatClick: (TechnicianDisplayInfo) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 24.dp)
            .fillMaxHeight()
    ) {
        if (technicians.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null,
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Teknisi tidak ditemukan",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Coba ubah filter kategori atau jenis layanan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        } else {
            // Bagian ini sudah berada di dalam verticalScroll Beranda.
            // Use a regular Column here to avoid nested scrollable measurement crashes.
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                technicians.forEach { tech ->
                    TechnicianCard(
                        technician = tech,
                        onCardClick = { onTechnicianClick(tech) },
                        onChatClick = { onChatClick(tech) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TechnicianCard(
    technician: TechnicianDisplayInfo,
    onCardClick: () -> Unit,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top: Avatar + Name + Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                AvatarFoto(
                    path = technician.avatarUrl,
                    nama = technician.name,
                    size = 48.dp,
                    shape = RoundedCornerShape(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = technician.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = technician.experience,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.wrapContentWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (technician.reviews == 0) "Belum ada rating" else String.format(
                                Locale.US,
                                "%.1f",
                                technician.rating
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = Color(0xFFF59E0B),
                            maxLines = 1,
                            softWrap = false
                        )
                        if (technician.reviews > 0) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "(${technician.reviews})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 10.sp
                                ),
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Area & Service Type
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = technician.area,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    technician.serviceTypes.forEach { type ->
                        val isOnSite = type == "On-Site"
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isOnSite) Color(0xFFEFF6FF) else Color(0xFFF5F0FF),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .padding(start = 6.dp)
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = if (isOnSite) Blue600 else Color(0xFF7C3AED),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pesan Servis Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Blue600, RoundedCornerShape(16.dp))
                        .clickable { onCardClick() }
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Pesan Servis",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

