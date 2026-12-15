package com.servistrack.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.servistrack.app.data.local.entity.Alamat
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.entity.Ulasan
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.data.repository.AlamatRepository
import com.servistrack.app.data.repository.ChatRepository
import com.servistrack.app.data.repository.LayananServisRepository
import com.servistrack.app.data.repository.PenggunaRepository
import com.servistrack.app.data.repository.Percakapan
import com.servistrack.app.data.repository.PesananRepository
import com.servistrack.app.data.repository.TempatServisRepository
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.domain.model.Role
import com.servistrack.app.ui.components.formatAlamatLengkap
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class CustomerViewModel(
    private val penggunaRepository: PenggunaRepository,
    private val pesananRepository: PesananRepository,
    private val tempatServisRepository: TempatServisRepository,
    private val alamatRepository: AlamatRepository,
    private val chatRepository: ChatRepository,
    private val layananServisRepository: LayananServisRepository,
    private val penggunaId: Long
) : ViewModel() {

    class Factory(
        private val penggunaRepository: PenggunaRepository,
        private val pesananRepository: PesananRepository,
        private val tempatServisRepository: TempatServisRepository,
        private val alamatRepository: AlamatRepository,
        private val chatRepository: ChatRepository,
        private val layananServisRepository: LayananServisRepository,
        private val penggunaId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CustomerViewModel(
                penggunaRepository,
                pesananRepository,
                tempatServisRepository,
                alamatRepository,
                chatRepository,
                layananServisRepository,
                penggunaId
            ) as T
    }

    // User data
    private val _pengguna = MutableStateFlow<Pengguna?>(null)
    val pengguna: StateFlow<Pengguna?> = _pengguna.asStateFlow()

    // Pesanan user
    private val _pesanan = MutableStateFlow<List<PesananDetail>>(emptyList())
    val pesanan: StateFlow<List<PesananDetail>> = _pesanan.asStateFlow()

    // Loading & Error
    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _info = MutableStateFlow<String?>(null)
    val info: StateFlow<String?> = _info.asStateFlow()

    // Alamat tersimpan (multi alamat)
    private val _alamatList = MutableStateFlow<List<Alamat>>(emptyList())
    val alamatList: StateFlow<List<Alamat>> = _alamatList.asStateFlow()

    // Daftar percakapan chat internal
    val percakapan: StateFlow<List<Percakapan>> = chatRepository.observeConversations(penggunaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    // ===== NEW: Technician browsing state =====
    private val _technicians = MutableStateFlow<List<TechnicianDisplayInfo>>(emptyList())
    val technicians: StateFlow<List<TechnicianDisplayInfo>> = _technicians.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedServiceType = MutableStateFlow("Semua")
    val selectedServiceType: StateFlow<String> = _selectedServiceType.asStateFlow()

    // Filtered technicians
    val filteredTechnicians: StateFlow<List<TechnicianDisplayInfo>> = combine(
        technicians, searchQuery, selectedCategory, selectedServiceType
    ) { techList, query, category, serviceType ->
        techList.filter { tech ->
            val matchCategory = category == "Semua" || tech.skills.contains(category)
            val matchService = serviceType == "Semua" || tech.serviceTypes.contains(serviceType)
            val matchSearch = query.isBlank() ||
                    tech.name.lowercase().contains(query.lowercase()) ||
                    tech.skills.any { it.lowercase().contains(query.lowercase()) } ||
                    tech.area.lowercase().contains(query.lowercase()) ||
                    tech.workshopAddress.lowercase().contains(query.lowercase())
            matchCategory && matchService && matchSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    // Active service banner
    private val _activeService = MutableStateFlow<ActiveServiceInfo?>(null)
    val activeService: StateFlow<ActiveServiceInfo?> = _activeService.asStateFlow()

    // Current location
    private val _currentLocation = MutableStateFlow("Alamat belum diisi")
    val currentLocation: StateFlow<String> = _currentLocation.asStateFlow()

    // Bottom navigation
    private val _bottomNavItem = MutableStateFlow(0)
    val bottomNavItem: StateFlow<Int> = _bottomNavItem.asStateFlow()

    // Technician detail dialog
    private val _showTechnicianDetail = MutableStateFlow<TechnicianDisplayInfo?>(null)
    val showTechnicianDetail: StateFlow<TechnicianDisplayInfo?> =
        _showTechnicianDetail.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                _loading.value = true

                // Load user - null jika guest (penggunaId = 0L)
                val user = if (penggunaId > 0) penggunaRepository.detail(penggunaId) else null
                _pengguna.value = user

                // Amati daftar alamat tersimpan (hanya jika bukan guest)
                if (penggunaId > 0) {
                    launch {
                        alamatRepository.observe(penggunaId).collect { _alamatList.value = it }
                    }
                }

                loadTechnicians()
                if (user != null && user.id > 0) {
                    // Collector Room dipisah karena collect() tidak pernah selesai.
                    launch {
                        pesananRepository.observeByPengguna(user.id).collect { list ->
                            _pesanan.value = list
                        }
                    }
                    checkActiveService(user.id)

                    // Alamat header mengikuti alamat pengguna.
                    _currentLocation.value = formatAlamatLengkap(
                        user.alamatToko,
                        user.kab,
                        user.kec,
                        user.provinsi,
                        fallback = "Alamat belum diatur"
                    )
                }

                _loading.value = false
            } catch (e: Exception) {
                _error.value = e.message
                _loading.value = false
            }
        }
    }

    private var teknisiJob: Job? = null

    /**
     * Satu collector reaktif: daftar teknisi dari Room digabung dengan rating.
     * Filter (kata kunci/kategori/jenis layanan) ada di StateFlow terpisah,
     * jadi perubahan data tidak mereset pilihan pengguna.
     */
    private fun loadTechnicians() {
        if (teknisiJob?.isActive == true) return
        teknisiJob = viewModelScope.launch {
            try {
                combine(
                    penggunaRepository.observeTeknisi(),
                    pesananRepository.observeRating()
                ) { users, ringkasan ->
                    val perTeknisi = ringkasan.associateBy { it.teknisiId }
                    users.filter { it.role == Role.ADMIN }.map { user ->
                        val userIdInt = user.id.toInt()
                        // Jenis layanan pelanggan mengikuti data Layanan Servis teknisi.
                        val metode = layananServisRepository.observeAktifByTeknisi(user.id).first()
                            .flatMap { it.metodeLayanan.split("&").map { m -> m.trim() } }
                            .filter { it.isNotBlank() }
                            .distinct()
                        val r = perTeknisi[user.id]
                        val alamat = formatAlamatLengkap(
                            user.alamatToko,
                            user.kab,
                            user.kec,
                            user.provinsi,
                            fallback = "Domisili belum diisi"
                        )
                        TechnicianDisplayInfo(
                            id = user.id,
                            name = user.nama,
                            avatarUrl = user.fotoProfil,
                            rating = r?.rataRata ?: 0f,
                            reviews = r?.jumlah ?: 0,
                            experience = listOf(
                                formatPengalaman(user.pengalamanKerja),
                                user.sertifikatKeahlian?.trim().orEmpty()
                            ).filter { it.isNotBlank() }.joinToString(" • "),
                            skills = user.kategoriKeahlian?.split(",")?.map { it.trim() }
                                ?: emptyList(),
                            area = alamat,
                            areaLayanan = user.areaJangkauan?.takeIf { it.isNotBlank() },
                            deskripsiToko = user.deskripsiToko,
                            serviceTypes = metode.ifEmpty { listOf("On-Site") },
                            workshopAddress = alamat,
                            whatsapp = user.nomorWhatsApp ?: user.nomorTelepon,
                            feeEstimate = "Mulai Rp ${50000 + (userIdInt % 5) * 10000}"
                        )
                    }
                }.collect { list ->
                    _technicians.value = list
                    _loading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Gagal memuat teknisi: ${e.message}"
                _loading.value = false
            }
        }
    }

    private fun checkActiveService(userId: Long) {
        if (userId <= 0) return
        viewModelScope.launch {
            try {
                val order = pesananRepository.getActiveOrderByPengguna(userId)
                val masihAktif = order != null && order.pesanan.status !in setOf(
                    ServisStatus.SELESAI, ServisStatus.DIBATALKAN, ServisStatus.DITOLAK
                )
                if (!masihAktif || order == null) {
                    _activeService.value = null
                    return@launch
                }
                val teknisi = order.pesanan.teknisiId?.let { penggunaRepository.detail(it) }
                val estimasi = order.pesanan.estimasiSiap
                _activeService.value = ActiveServiceInfo(
                    title = "Servis ${order.barang.namaBarang} • Teknisi: ${namaTeknisi(order)}",
                    status = order.pesanan.status.labelPesanan(),
                    estimatedTime = if (estimasi != null && estimasi > 0) sisaEstimasi(estimasi) else "Menunggu konfirmasi teknisi",
                    teknisiWhatsApp = teknisi?.nomorWhatsApp ?: teknisi?.nomorTelepon,
                    teknisiId = order.pesanan.teknisiId
                )
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSelectedServiceType(serviceType: String) {
        _selectedServiceType.value = serviceType
    }

    fun setBottomNavItem(index: Int) {
        _bottomNavItem.value = index
    }

    private val _ulasanTeknisi = MutableStateFlow<List<Ulasan>>(emptyList())
    val ulasanTeknisi: StateFlow<List<Ulasan>> = _ulasanTeknisi.asStateFlow()
    private var ulasanJob: Job? = null

    fun showTechnicianDetail(tech: TechnicianDisplayInfo) {
        _showTechnicianDetail.value = tech
        ulasanJob?.cancel()
        ulasanJob = viewModelScope.launch {
            pesananRepository.observeUlasan(tech.id).collect { _ulasanTeknisi.value = it }
        }
    }

    fun dismissTechnicianDetail() {
        _showTechnicianDetail.value = null
        ulasanJob?.cancel()
        _ulasanTeknisi.value = emptyList()
    }

    fun hapusPercakapan(conversationId: String) {
        viewModelScope.launch {
            try {
                chatRepository.hapusPercakapan(conversationId)
            } catch (e: Exception) {
                _error.value = "Gagal menghapus chat: ${e.message}"
            }
        }
    }

    fun hapusPesanan(pesananId: Long) {
        viewModelScope.launch {
            try {
                pesananRepository.hapus(pesananId)
            } catch (e: Exception) {
                _error.value = "Gagal menghapus pesanan: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearInfo() {
        _info.value = null
    }

    fun refresh() {
        loadData()
    }

    private fun simpanPengguna(updated: Pengguna, pesan: String) {
        viewModelScope.launch {
            try {
                penggunaRepository.perbarui(updated)
                _pengguna.value = updated
                _currentLocation.value = formatAlamatLengkap(
                    updated.alamatToko,
                    updated.kab,
                    updated.kec,
                    updated.provinsi,
                    fallback = "Alamat belum diatur"
                )
                _info.value = pesan
            } catch (e: Exception) {
                _error.value = "Gagal menyimpan: ${e.message}"
            }
        }
    }

    fun updateProfile(nama: String, namaPanggilan: String, nomorWhatsApp: String) {
        _pengguna.value?.let { user ->
            simpanPengguna(
                user.copy(
                    nama = nama,
                    namaPanggilan = namaPanggilan.ifBlank { null },
                    nomorWhatsApp = nomorWhatsApp.ifBlank { null },
                    nomorTelepon = nomorWhatsApp
                ),
                "Profil berhasil diperbarui"
            )
        }
    }

    fun updateFotoProfil(path: String?) {
        _pengguna.value?.let { user ->
            simpanPengguna(
                user.copy(fotoProfil = path),
                if (path == null) "Foto profil dihapus" else "Foto profil diperbarui"
            )
        }
    }

    fun ubahKataSandi(kataSandiLama: String, kataSandiBaru: String) {
        viewModelScope.launch {
            try {
                if (penggunaRepository.ubahKataSandi(penggunaId, kataSandiLama, kataSandiBaru)) {
                    _info.value = "Kata sandi berhasil diubah"
                } else {
                    _error.value = "Kata sandi lama salah"
                }
            } catch (e: Exception) {
                _error.value = "Gagal mengubah kata sandi: ${e.message}"
            }
        }
    }

    fun setBahasa(kode: String) {
        _pengguna.value?.let { simpanPengguna(it.copy(bahasa = kode), "Bahasa diperbarui") }
    }

    fun setModeKoneksi(mode: String) {
        _pengguna.value?.let {
            simpanPengguna(
                it.copy(modeKoneksi = mode),
                "Mode koneksi diperbarui"
            )
        }
    }

    fun setPreferensiNotifikasi(push: Boolean, whatsApp: Boolean) {
        _pengguna.value?.let {
            simpanPengguna(
                it.copy(notifikasiPush = push, notifikasiWhatsApp = whatsApp),
                "Preferensi notifikasi disimpan"
            )
        }
    }

    fun simpanAlamat(alamat: Alamat) {
        viewModelScope.launch {
            try {
                val pertama = _alamatList.value.isEmpty()
                val data = alamat.copy(utama = alamat.utama || pertama)
                alamatRepository.simpan(data)
                if (data.utama) sinkronAlamatUtama(data)
                _info.value = if (alamat.id == 0L) "Alamat ditambahkan" else "Alamat diperbarui"
            } catch (e: Exception) {
                _error.value = "Gagal menyimpan alamat: ${e.message}"
            }
        }
    }

    fun jadikanAlamatUtama(alamat: Alamat) {
        viewModelScope.launch {
            try {
                alamatRepository.jadikanUtama(alamat)
                sinkronAlamatUtama(alamat)
                _info.value = "Alamat utama diperbarui"
            } catch (e: Exception) {
                _error.value = "Gagal memperbarui alamat: ${e.message}"
            }
        }
    }

    fun hapusAlamat(alamat: Alamat) {
        viewModelScope.launch {
            try {
                alamatRepository.hapus(alamat)
                if (alamat.utama) {
                    _alamatList.value.firstOrNull { it.id != alamat.id }?.let {
                        alamatRepository.jadikanUtama(it)
                        sinkronAlamatUtama(it)
                    }
                }
                _info.value = "Alamat dihapus"
            } catch (e: Exception) {
                _error.value = "Gagal menghapus alamat: ${e.message}"
            }
        }
    }

    private suspend fun sinkronAlamatUtama(alamat: Alamat) {
        _pengguna.value?.let { user ->
            val updated = user.copy(
                alamatToko = alamat.jalan,
                provinsi = alamat.provinsi,
                kab = alamat.kota,
                kec = alamat.kecamatan
            )
            penggunaRepository.perbarui(updated)
            _pengguna.value = updated
            _currentLocation.value = formatAlamatLengkap(
                updated.alamatToko,
                updated.kab,
                updated.kec,
                updated.provinsi,
                fallback = "Alamat belum diatur"
            )
        }
    }

    // Stats
    val totalPesanan: Flow<Int> = pesanan.map { it.size }

    private val activeStatuses = setOf(
        ServisStatus.MENUNGGU,
        ServisStatus.DIPERIKSA,
        ServisStatus.MENUNGGU_PERSETUJUAN,
        ServisStatus.DISETUJUI,
        ServisStatus.DIPERBAIKI
    )

    val pesananAktif: Flow<Int> = pesanan.map { list ->
        list.count { it.pesanan.status in activeStatuses }
    }

    val pesananSelesai: Flow<Int> = pesanan.map { list ->
        list.count { it.pesanan.status == ServisStatus.SELESAI }
    }
}

// Data classes for UI
/** "10" atau "10 Tahun" -> "10 Thn Pengalaman"; kosong -> "". */
fun formatPengalaman(nilai: String?): String {
    val teks = nilai?.trim().orEmpty()
    if (teks.isBlank()) return ""
    val angka = Regex("\\d+").find(teks)?.value
    return if (angka != null) "$angka Thn Pengalaman" else "$teks Pengalaman"
}

data class TechnicianDisplayInfo(
    val id: Long,
    val name: String,
    val avatarUrl: String?,
    val rating: Float,
    val reviews: Int,
    val experience: String,
    val skills: List<String>,
    val area: String,
    val areaLayanan: String? = null,
    val deskripsiToko: String?,
    val serviceTypes: List<String>,
    val workshopAddress: String,
    val whatsapp: String?,
    val feeEstimate: String
)

data class ActiveServiceInfo(
    val title: String,
    val status: String,
    val estimatedTime: String,
    val teknisiWhatsApp: String?,
    val teknisiId: Long? = null
)
