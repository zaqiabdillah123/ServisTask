package com.servistrack.app.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.repository.PenggunaRepository
import com.servistrack.app.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Extension function for String
internal fun String?.ifBlank(default: String?): String? =
    if (this.isNullOrBlank()) default else this

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicianProfileScreen(
    penggunaId: Long,
    onBack: () -> Unit,
    penggunaRepository: PenggunaRepository
) {
    val context = LocalContext.current
    val teknisiViewModel: TechnicianProfileViewModel = viewModel(
        factory = TechnicianProfileViewModel.Factory(penggunaRepository, penggunaId)
    )

    val currentUser by teknisiViewModel.currentUser.collectAsState(initial = null)
    val loading by teknisiViewModel.loading.collectAsState(initial = false)
    val saving by teknisiViewModel.saving.collectAsState(initial = false)
    val error by teknisiViewModel.error.collectAsState(initial = null)
    val successMessage by teknisiViewModel.successMessage.collectAsState(initial = null)
    val layananList by teknisiViewModel.layananList.collectAsState(initial = emptyList())

    // Dialog states
    var showAddLayananDialog by remember { mutableStateOf(false) }
    var showEditLayananDialog by remember { mutableStateOf(false) }
    var editingLayanan by remember {
        mutableStateOf<com.servistrack.app.data.local.entity.LayananServis?>(
            null
        )
    }
    var showDeleteProfileDialog by remember { mutableStateOf(false) }

    // Image picker launcher
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { teknisiViewModel.setFotoProfilUri(it) }
    }

    // Map picker launcher - open Google Maps app to pick location
    val pickLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.let { data ->
                val uri = data.data
                if (uri != null) {
                    // Parse geo: URI or google maps URI
                    teknisiViewModel.handleMapResult(uri)
                }
            }
        }
    }

    // Initialize layanan repository
    val layananRepo = remember {
        com.servistrack.app.data.repository.LayananServisRepository(
            com.servistrack.app.data.local.database.ServisTrackDatabase.getInstance(context)
                .layananServisDao()
        )
    }
    LaunchedEffect(key1 = penggunaId) {
        teknisiViewModel.setLayananRepository(layananRepo)
    }

    LaunchedEffect(key1 = penggunaId) {
        teknisiViewModel.loadUser()
    }

    // Show snackbar for error/success
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            teknisiViewModel.clearError()
        }
    }
    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            teknisiViewModel.clearSuccessMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Profil Teknisi") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy900,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                actions = {
                    IconButton(
                        onClick = { showDeleteProfileDialog = true },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Nonaktifkan akun",
                            tint = Color.White
                        )
                    }
                    TextButton(
                        onClick = { teknisiViewModel.saveProfile() },
                        enabled = !saving && currentUser != null,
                        modifier = Modifier.padding(end = 16.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            if (saving) "Menyimpan..." else "Simpan",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (loading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Blue600)
            }
        } else {
            currentUser?.let { user ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(bottom = 100.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Section 1: Foto Profil
                    item {
                        ProfileSection(
                            title = "Foto Profil",
                            subtitle = "Foto akan tampil di detail teknisi"
                        ) {
                            ProfilePhotoEditor(
                                currentPhotoUrl = user.fotoProfil,
                                onPickImage = { pickImageLauncher.launch("image/*") },
                                onRemoveImage = { teknisiViewModel.removeFotoProfil() }
                            )
                        }
                    }

                    // Section 2: Kontak & Verifikasi
                    item {
                        ProfileSection(
                            title = "Kontak & Verifikasi",
                            subtitle = "Nomor telepon dan WhatsApp untuk dihubungi pelanggan"
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = teknisiViewModel.nama.value,
                                    onValueChange = { teknisiViewModel.nama.value = it },
                                    label = {
                                        Text(
                                            "Nama Lengkap",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = teknisiViewModel.nomorTelepon.value,
                                    onValueChange = { teknisiViewModel.nomorTelepon.value = it },
                                    label = {
                                        Text(
                                            "Nomor Telepon",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = teknisiViewModel.nomorWhatsApp.value,
                                    onValueChange = { teknisiViewModel.nomorWhatsApp.value = it },
                                    label = {
                                        Text(
                                            "Nomor WhatsApp (opsional)",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Chat,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Nomor WhatsApp akan digunakan pelanggan untuk menghubungi Anda langsung",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted
                                )
                            }
                        }
                    }

                    // Section 3: Spesialisasi & Kompetensi
                    item {
                        ProfileSection(
                            title = "Spesialisasi & Kompetensi",
                            subtitle = "Kategori perangkat yang dikuasai, pengalaman, dan sertifikat"
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = teknisiViewModel.kategoriKeahlian.value,
                                    onValueChange = {
                                        teknisiViewModel.kategoriKeahlian.value = it
                                    },
                                    label = {
                                        Text(
                                            "Kategori Keahlian",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Build,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Contoh: Smartphone, Laptop, TV, Kulkas, AC, Mesin Cuci (pisahkan dengan koma)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = teknisiViewModel.pengalamanKerja.value,
                                    onValueChange = { teknisiViewModel.pengalamanKerja.value = it },
                                    label = {
                                        Text(
                                            "Pengalaman Kerja",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Work,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = teknisiViewModel.sertifikatKeahlian.value,
                                    onValueChange = {
                                        teknisiViewModel.sertifikatKeahlian.value = it
                                    },
                                    label = {
                                        Text(
                                            "Sertifikat Keahlian (opsional)",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Contoh: Sertifikat BNSP Teknisi Elektronika, Sertifikasi Brand Resmi (Samsung, Xiaomi, dll)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted
                                )
                            }
                        }
                    }

                    // Section 4: Cakupan & Jenis Operasional
                    item {
                        ProfileSection(
                            title = "Cakupan & Jenis Operasional",
                            subtitle = "Area jangkauan layanan Anda"
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = teknisiViewModel.areaJangkauan.value,
                                    onValueChange = { teknisiViewModel.areaJangkauan.value = it },
                                    label = {
                                        Text(
                                            "Area Jangkauan",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Contoh: Jakarta Selatan, Depok, Bogor (radius 15km dari toko)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted
                                )
                            }
                        }
                    }

                    // Section 5: Alamat Toko & Google Maps
                    item {
                        ProfileSection(
                            title = "Alamat Toko & Lokasi",
                            subtitle = "Tandai lokasi toko di Google Maps untuk memudahkan pelanggan"
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = teknisiViewModel.alamatToko.value,
                                    onValueChange = { teknisiViewModel.alamatToko.value = it },
                                    label = {
                                        Text(
                                            "Alamat Lengkap Toko",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Store,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    minLines = 2,
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = teknisiViewModel.deskripsiToko.value,
                                    onValueChange = { teknisiViewModel.deskripsiToko.value = it },
                                    label = {
                                        Text(
                                            "Deskripsi Toko",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            tint = Blue600
                                        )
                                    },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Deskripsi toko akan tampil di halaman detail teknisi untuk pelanggan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val intent = Intent(
                                                Intent.ACTION_VIEW, Uri.parse(
                                                    "https://www.google.com/maps/search/?api=1&query=${
                                                        Uri.encode(
                                                            teknisiViewModel.alamatToko.value
                                                        )
                                                    }"
                                                )
                                            )
                                            pickLocationLauncher.launch(intent)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Map,
                                                contentDescription = null,
                                                tint = Blue600
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "Pilih di Google Maps",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Blue600
                                            )
                                        }
                                    }
                                    if (teknisiViewModel.latitude.value != null && teknisiViewModel.longitude.value != null) {
                                        OutlinedButton(
                                            onClick = { teknisiViewModel.clearLocation() },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = Danger
                                            )
                                        ) {
                                            Text(
                                                "Hapus Lokasi",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Danger
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                if (teknisiViewModel.latitude.value != null && teknisiViewModel.longitude.value != null) {
                                    Text(
                                        "Lokasi tersimpan: ${teknisiViewModel.latitude.value}, ${teknisiViewModel.longitude.value}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Success
                                    )
                                } else {
                                    Text(
                                        "Belum ada lokasi ditandai. Gunakan 'Pilih di Google Maps' untuk menandai lokasi toko.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Muted
                                    )
                                }
                            }
                        }
                    }

                    // Section 6: Layanan Servis
                    item {
                        ProfileSection(
                            title = "Layanan Servis",
                            subtitle = "Kelola daftar layanan perbaikan yang Anda tawarkan"
                        ) {
                            val layananList =
                                teknisiViewModel.layananList.collectAsState(initial = emptyList()).value
                            LayananServisSection(
                                layananList = layananList,
                                onAddClick = { showAddLayananDialog = true },
                                onEditClick = { layanan ->
                                    editingLayanan = layanan; showEditLayananDialog = true
                                },
                                onDeleteClick = { teknisiViewModel.deleteLayanan(it) },
                                onToggleAktif = { teknisiViewModel.toggleLayananAktif(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSection(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy900
                    )
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                Icon(
                    Icons.Default.Info,
                    contentDescription = "Info",
                    tint = Blue600.copy(alpha = 0.6f)
                )
            }
            Divider(
                color = Color.Black.copy(alpha = 0.1f),
                modifier = Modifier.padding(vertical = 12.dp)
            )
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfilePhotoEditor(
    currentPhotoUrl: String?,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(Color.LightGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (currentPhotoUrl?.isNotBlank() == true) {
                // TODO: Load image from URL using Coil/Glide
                // AsyncImage(model = currentPhotoUrl, contentDescription = "Foto Profil", contentScale = ContentScale.Crop)
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Foto Profil",
                    tint = Muted,
                    modifier = Modifier.size(60.dp)
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Foto Profil",
                    tint = Muted,
                    modifier = Modifier.size(60.dp)
                )
            }
        }
        // Camera button overlay
        Box(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterHorizontally)
                .offset(x = -8.dp, y = -8.dp)
        ) {
            FloatingActionButton(
                onClick = onPickImage,
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                containerColor = Blue600,
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Default.Camera,
                    contentDescription = "Ganti Foto",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (currentPhotoUrl?.isNotBlank() == true) {
            TextButton(onClick = onRemoveImage) {
                Text("Hapus Foto", style = MaterialTheme.typography.labelMedium, color = Danger)
            }
        } else {
            TextButton(onClick = onPickImage) {
                Text(
                    "Pilih Foto dari Galeri",
                    style = MaterialTheme.typography.labelMedium,
                    color = Blue600
                )
            }
        }
    }
}

// ViewModel for Technician Profile
class TechnicianProfileViewModel(
    private val repository: PenggunaRepository,
    private val penggunaId: Long
) : ViewModel() {

    private val _currentUser = MutableStateFlow<Pengguna?>(null)
    val currentUser = _currentUser.asStateFlow()

    val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    val _successMessage = MutableStateFlow<String?>(null)
    val successMessage = _successMessage.asStateFlow()

    // Form fields
    val nama = MutableStateFlow("")
    val nomorTelepon = MutableStateFlow("")
    val nomorWhatsApp = MutableStateFlow("")
    val kategoriKeahlian = MutableStateFlow("")
    val pengalamanKerja = MutableStateFlow("")
    val sertifikatKeahlian = MutableStateFlow("")
    val areaJangkauan = MutableStateFlow("")
    val alamatToko = MutableStateFlow("")
    val deskripsiToko = MutableStateFlow("")
    val latitude = MutableStateFlow<Double?>(null)
    val longitude = MutableStateFlow<Double?>(null)
    val fotoProfilUri = MutableStateFlow<android.net.Uri?>(null)

    // Layanan servis
    private val _layananList =
        MutableStateFlow<List<com.servistrack.app.data.local.entity.LayananServis>>(emptyList())
    val layananList = _layananList.asStateFlow()

    private var layananRepo: com.servistrack.app.data.repository.LayananServisRepository? = null

    fun setLayananRepository(repo: com.servistrack.app.data.repository.LayananServisRepository) {
        layananRepo = repo
        loadLayanan()
    }

    fun loadLayanan() {
        layananRepo?.observeByTeknisi(penggunaId)?.let { flow ->
            viewModelScope.launch {
                flow.collect { list ->
                    _layananList.value = list
                }
            }
        }
    }

    fun addLayanan(namaLayanan: String, deskripsi: String?, hargaEstimasi: Long) {
        layananRepo?.let { repo ->
            viewModelScope.launch {
                try {
                    val layanan = com.servistrack.app.data.local.entity.LayananServis(
                        teknisiId = penggunaId,
                        namaLayanan = namaLayanan,
                        deskripsi = deskripsi.ifBlank(null),
                        hargaEstimasi = hargaEstimasi,
                        aktif = true,
                        createdAt = System.currentTimeMillis()
                    )
                    repo.simpan(layanan)
                    _successMessage.value = "Layanan ditambahkan"
                    loadLayanan()
                } catch (e: Exception) {
                    _error.value = "Gagal menambah layanan: ${e.message}"
                }
            }
        }
    }

    fun updateLayanan(layanan: com.servistrack.app.data.local.entity.LayananServis) {
        layananRepo?.let { repo ->
            viewModelScope.launch {
                try {
                    repo.perbarui(layanan)
                    _successMessage.value = "Layanan diperbarui"
                    loadLayanan()
                } catch (e: Exception) {
                    _error.value = "Gagal memperbarui layanan: ${e.message}"
                }
            }
        }
    }

    fun deleteLayanan(layananId: Long) {
        layananRepo?.let { repo ->
            viewModelScope.launch {
                try {
                    repo.hapus(
                        com.servistrack.app.data.local.entity.LayananServis(
                            id = layananId,
                            teknisiId = penggunaId,
                            namaLayanan = "",
                            hargaEstimasi = 0
                        )
                    )
                    _successMessage.value = "Layanan dihapus"
                    loadLayanan()
                } catch (e: Exception) {
                    _error.value = "Gagal menghapus layanan: ${e.message}"
                }
            }
        }
    }

    fun toggleLayananAktif(layanan: com.servistrack.app.data.local.entity.LayananServis) {
        layananRepo?.let { repo ->
            viewModelScope.launch {
                try {
                    val updated = layanan.copy(aktif = !layanan.aktif)
                    repo.perbarui(updated)
                    _successMessage.value =
                        if (updated.aktif) "Layanan diaktifkan" else "Layanan dinonaktifkan"
                    loadLayanan()
                } catch (e: Exception) {
                    _error.value = "Gagal mengubah status layanan: ${e.message}"
                }
            }
        }
    }

    fun loadUser() {
        _loading.value = true
        viewModelScope.launch {
            try {
                val user = repository.detail(penggunaId)
                _currentUser.value = user
                user?.let {
                    nama.value = it.nama
                    nomorTelepon.value = it.nomorTelepon ?: ""
                    nomorWhatsApp.value = it.nomorWhatsApp ?: ""
                    kategoriKeahlian.value = it.kategoriKeahlian ?: ""
                    pengalamanKerja.value = it.pengalamanKerja ?: ""
                    sertifikatKeahlian.value = it.sertifikatKeahlian ?: ""
                    areaJangkauan.value = it.areaJangkauan ?: ""
                    alamatToko.value = it.alamatToko ?: ""
                    deskripsiToko.value = it.deskripsiToko ?: ""
                    latitude.value = it.latitude
                    longitude.value = it.longitude
                }
            } catch (e: Exception) {
                _error.value = "Gagal memuat profil: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun setFotoProfilUri(uri: android.net.Uri) {
        fotoProfilUri.value = uri
        // TODO: simpan foto ke storage lokal lalu simpan path-nya, bukan URI saja
    }

    fun removeFotoProfil() {
        fotoProfilUri.value = null
        // TODO: Delete saved file
    }

    fun handleMapResult(uri: android.net.Uri) {
        // Parse geo: URI or google maps URI
        // Example: geo:latitude,longitude?q=address
        // or https://maps.google.com/?q=lat,lng
        val uriString = uri.toString()
        if (uriString.startsWith("geo:")) {
            // Parse geo: URI
            val coords = uriString.substringAfter("geo:").substringBefore("?").split(",")
            if (coords.size == 2) {
                latitude.value = coords[0].toDoubleOrNull()
                longitude.value = coords[1].toDoubleOrNull()
                // TODO: reverse geocode untuk mendapatkan alamat dari koordinat
            }
        } else if (uriString.contains("maps.google") || uriString.contains("goo.gl/maps")) {
            // TODO: parsing URL Google Maps yang lebih lengkap
        }
    }

    fun clearLocation() {
        latitude.value = null
        longitude.value = null
    }

    fun saveProfile() {
        _saving.value = true
        _currentUser.value?.let { user ->
            val updatedUser = user.copy(
                nama = nama.value,
                nomorTelepon = nomorTelepon.value,
                nomorWhatsApp = nomorWhatsApp.value.ifBlank { null },
                kategoriKeahlian = kategoriKeahlian.value.ifBlank { null },
                pengalamanKerja = pengalamanKerja.value.ifBlank { null },
                sertifikatKeahlian = sertifikatKeahlian.value.ifBlank { null },
                areaJangkauan = areaJangkauan.value.ifBlank { null },
                alamatToko = alamatToko.value.ifBlank { null },
                deskripsiToko = deskripsiToko.value.ifBlank { null },
                latitude = latitude.value,
                longitude = longitude.value
                // fotoProfil would be handled separately after upload
            )
            viewModelScope.launch {
                try {
                    repository.perbarui(updatedUser)
                    _successMessage.value = "Profil berhasil disimpan"
                    _currentUser.value = updatedUser
                } catch (e: Exception) {
                    _error.value = "Gagal menyimpan: ${e.message}"
                } finally {
                    _saving.value = false
                }
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    fun setAktif(aktif: Boolean) {
        viewModelScope.launch {
            try {
                repository.setAktif(penggunaId, aktif)
                _successMessage.value = if (aktif) "Akun diaktifkan" else "Akun dinonaktifkan"
                _currentUser.value = _currentUser.value?.copy(aktif = aktif)
            } catch (e: Exception) {
                _error.value = "Gagal mengubah status: ${e.message}"
            }
        }
    }

    class Factory(
        private val repository: PenggunaRepository,
        private val penggunaId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TechnicianProfileViewModel(repository, penggunaId) as T
        }
    }
}// Dialogs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicianProfileDialogs(
    showAddLayananDialog: Boolean,
    onDismissAddLayanan: () -> Unit,
    showEditLayananDialog: Boolean,
    editingLayanan: com.servistrack.app.data.local.entity.LayananServis?,
    onDismissEditLayanan: () -> Unit,
    onConfirmEditLayanan: (com.servistrack.app.data.local.entity.LayananServis) -> Unit,
    showDeleteProfileDialog: Boolean,
    onDismissDeleteProfile: () -> Unit,
    onConfirmDeleteProfile: () -> Unit,
    teknisiViewModel: TechnicianProfileViewModel
) {
    if (showAddLayananDialog) {
        AddEditLayananDialog(
            onDismiss = onDismissAddLayanan,
            onConfirm = { nama, deskripsi, harga ->
                teknisiViewModel.addLayanan(nama, deskripsi, harga)
                onDismissAddLayanan()
            },
            isEditing = false
        )
    }
    if (showEditLayananDialog) {
        editingLayanan?.let { layanan ->
            AddEditLayananDialog(
                onDismiss = onDismissEditLayanan,
                onConfirm = { nama, deskripsi, harga ->
                    onConfirmEditLayanan(
                        layanan.copy(
                            namaLayanan = nama,
                            deskripsi = deskripsi.ifBlank(null),
                            hargaEstimasi = harga
                        )
                    )
                    onDismissEditLayanan()
                },
                isEditing = true,
                initialNama = layanan.namaLayanan,
                initialDeskripsi = layanan.deskripsi ?: "",
                initialHarga = layanan.hargaEstimasi
            )
        }
    }
    if (showDeleteProfileDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteProfile,
            title = { Text("Nonaktifkan Akun") },
            text = { Text("Apakah Anda yakin ingin menonaktifkan akun? Data Anda akan tetap tersimpan tapi tidak bisa login atau menerima order.") },
            confirmButton = {
                Button(
                    onClick = onConfirmDeleteProfile,
                    colors = ButtonDefaults.buttonColors(containerColor = Danger)
                ) {
                    Text("Ya, Nonaktifkan")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteProfile) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LayananServisSection(
    layananList: List<com.servistrack.app.data.local.entity.LayananServis>,
    onAddClick: () -> Unit,
    onEditClick: (com.servistrack.app.data.local.entity.LayananServis) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onToggleAktif: (com.servistrack.app.data.local.entity.LayananServis) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Layanan", style = MaterialTheme.typography.labelMedium, color = Navy900)
            TextButton(onClick = onAddClick) {
                Text("Tambah", style = MaterialTheme.typography.labelMedium, color = Blue600)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (layananList.isEmpty()) {
            Text(
                "Belum ada layanan. Tambahkan layanan yang Anda tawarkan.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                layananList.forEach { layanan ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (layanan.aktif) Surface else Surface.copy(alpha = 0.6f)
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        layanan.namaLayanan,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Navy900
                                    )
                                    layanan.deskripsi?.let {
                                        Text(
                                            it,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Muted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        "Rp ${layanan.hargaEstimasi.formatWithComma()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Blue600
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { onToggleAktif(layanan) }
                                    ) {
                                        Icon(
                                            if (layanan.aktif) Icons.Default.CheckCircle else Icons.Default.Close,
                                            contentDescription = if (layanan.aktif) "Nonaktifkan" else "Aktifkan",
                                            tint = if (layanan.aktif) Success else Muted
                                        )
                                    }
                                    IconButton(onClick = { onEditClick(layanan) }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = Blue600
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteClick(layanan.id) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = Danger
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditLayananDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String?, Long) -> Unit,
    isEditing: Boolean = false,
    initialNama: String = "",
    initialDeskripsi: String = "",
    initialHarga: Long = 0
) {
    var nama by remember { mutableStateOf(initialNama) }
    var deskripsi by remember { mutableStateOf(initialDeskripsi) }
    var harga by remember { mutableStateOf(initialHarga.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Layanan" else "Tambah Layanan") },
        text = {
            Column(
                modifier = Modifier.width(300.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Layanan", style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = {
                        Text(
                            "Deskripsi (opsional)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
                )
                OutlinedTextField(
                    value = harga,
                    onValueChange = { harga = it },
                    label = {
                        Text(
                            "Harga Estimasi (Rp)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hargaValue = harga.toLongOrNull() ?: 0L
                    if (nama.isNotBlank() && hargaValue > 0) {
                        onConfirm(nama, deskripsi.ifBlank { null }, hargaValue)
                    }
                },
                enabled = nama.isNotBlank() && (harga.toLongOrNull() ?: 0L) > 0
            ) {
                Text(if (isEditing) "Simpan" else "Tambah")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

private fun Long.formatWithComma(): String =
    java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).format(this)

