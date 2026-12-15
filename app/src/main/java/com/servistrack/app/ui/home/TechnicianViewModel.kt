package com.servistrack.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.servistrack.app.data.local.entity.LayananServis
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.RatingRingkasan
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.data.repository.AkunRepository
import com.servistrack.app.data.repository.ChatRepository
import com.servistrack.app.data.repository.LayananServisRepository
import com.servistrack.app.data.repository.PenggunaRepository
import com.servistrack.app.data.repository.Percakapan
import com.servistrack.app.data.repository.PesananRepository
import com.servistrack.app.domain.model.ServisStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TechnicianViewModel(
    private val pesananRepository: PesananRepository,
    private val penggunaRepository: PenggunaRepository,
    private val layananServisRepository: LayananServisRepository,
    private val chatRepository: ChatRepository,
    private val akunRepository: AkunRepository,
    private val teknisiId: Long
) : ViewModel() {

    class Factory(
        private val pesananRepository: PesananRepository,
        private val penggunaRepository: PenggunaRepository,
        private val layananServisRepository: LayananServisRepository,
        private val chatRepository: ChatRepository,
        private val akunRepository: AkunRepository,
        private val teknisiId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TechnicianViewModel(
                pesananRepository,
                penggunaRepository,
                layananServisRepository,
                chatRepository,
                akunRepository,
                teknisiId
            ) as T
    }

    private val _akunDihapus = MutableStateFlow(false)
    val akunDihapus: Flow<Boolean> = _akunDihapus.asStateFlow()

    fun hapusAkunPermanen() {
        viewModelScope.launch {
            try {
                if (akunRepository.hapusPermanen(teknisiId)) {
                    _akunDihapus.value = true
                } else {
                    _error.value = "Gagal menghapus akun"
                }
            } catch (e: Exception) {
                _error.value = "Gagal menghapus akun: ${e.message}"
            }
        }
    }

    // Teknisi yang sedang login
    private val _currentUser = MutableStateFlow<Pengguna?>(null)
    val currentUser: Flow<Pengguna?> = _currentUser.asStateFlow()

    // Online/Offline status
    private val _onlineStatus = MutableStateFlow(true)
    val onlineStatus: Flow<Boolean> = _onlineStatus.asStateFlow()

    // Filter status aktif
    private val _selectedStatus = MutableStateFlow<ServisStatus?>(null)
    val selectedStatus: Flow<ServisStatus?> = _selectedStatus.asStateFlow()

    // Pesanan hanya milik teknisi yang sedang login; otomatis berganti saat akun berganti.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val allPesanan: Flow<List<PesananDetail>> = _currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else pesananRepository.observeByTeknisi(user.id)
    }

    // Pesanan yang difilter
    val filteredPesanan: Flow<List<PesananDetail>> =
        combine(allPesanan, _selectedStatus) { pesananList, status ->
            if (status == null) pesananList
            else pesananList.filter { it.pesanan.status == status }
        }.distinctUntilChanged()

    // Statistik
    val totalPesanan: Flow<Int> = allPesanan.map { it.size }

    val pesananMenunggu: Flow<Int> = allPesanan.map { list ->
        list.count { it.pesanan.status == ServisStatus.MENUNGGU }
    }

    val pesananDiproses: Flow<Int> = allPesanan.map { list ->
        list.count { it.pesanan.status in setOf(ServisStatus.DIPERIKSA, ServisStatus.DIPERBAIKI) }
    }

    val pesananMenungguPersetujuan: Flow<Int> = allPesanan.map { list ->
        list.count { it.pesanan.status == ServisStatus.MENUNGGU_PERSETUJUAN }
    }

    val pesananSelesai: Flow<Int> = allPesanan.map { list ->
        list.count { it.pesanan.status == ServisStatus.SELESAI }
    }

    private val _loading = MutableStateFlow(true)
    val loading: Flow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: Flow<String?> = _error.asStateFlow()

    // Profile dialog
    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: Flow<Boolean> = _showProfileDialog.asStateFlow()

    // Bottom navigation
    private val _bottomNavItem = MutableStateFlow(0)
    val bottomNavItem: Flow<Int> = _bottomNavItem.asStateFlow()

    // Saving profile
    private val _savingProfile = MutableStateFlow(false)
    val savingProfile: Flow<Boolean> = _savingProfile.asStateFlow()

    // Layanan servis: dashboard teknisi menampilkan semua (aktif & nonaktif).
    val layananServis: Flow<List<LayananServis>> =
        layananServisRepository.observeByTeknisi(teknisiId)

    // Rating nyata dari tabel ulasan (null = belum ada rating)
    val ratingSaya: Flow<RatingRingkasan?> = pesananRepository.observeRating()
        .map { daftar -> daftar.firstOrNull { it.teknisiId == teknisiId } }

    // Daftar percakapan chat internal
    val percakapan: Flow<List<Percakapan>> = chatRepository.observeConversations(teknisiId)

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            try {
                // Cadangan untuk alur login lama yang tidak membawa id teknisi.
                val teknisi = penggunaRepository.detail(teknisiId)
                    ?: penggunaRepository.getFirstTeknisi()
                if (teknisi == null) {
                    _error.value =
                        "Data teknisi tidak ditemukan. Silakan daftarkan akun teknisi terlebih dahulu."
                } else {
                    _currentUser.value = teknisi
                    _onlineStatus.value = teknisi.online
                    // Fallback akun lama: isi layanan dari kategori keahlian jika belum ada.
                    layananServisRepository.sinkronDariKategori(
                        teknisi.id,
                        teknisi.kategoriKeahlian
                    )
                }
            } catch (e: Exception) {
                _error.value = "Gagal memuat dashboard: ${e.message ?: "database tidak tersedia"}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun setCurrentUser(user: Pengguna) {
        _currentUser.value = user
    }

    /** Satu sumber status online untuk header dashboard dan tab Pengaturan. */
    fun toggleOnlineStatus() {
        val baru = !_onlineStatus.value
        _onlineStatus.value = baru
        viewModelScope.launch {
            try {
                _currentUser.value?.let { user ->
                    val updated = user.copy(online = baru)
                    penggunaRepository.perbarui(updated)
                    _currentUser.value = updated
                }
            } catch (e: Exception) {
                _error.value = "Gagal menyimpan status online: ${e.message}"
            }
        }
    }

    fun setStatusFilter(status: ServisStatus?) {
        _selectedStatus.value = status
    }

    fun clearFilter() {
        _selectedStatus.value = null
    }

    fun setShowProfileDialog(show: Boolean) {
        _showProfileDialog.value = show
    }

    fun setBottomNavItem(index: Int) {
        _bottomNavItem.value = index
    }

    fun updateProfile(updatedUser: Pengguna, metodeLayanan: String = "On-Site & Drop-Off") {
        viewModelScope.launch {
            _savingProfile.value = true
            _error.value = null
            try {
                penggunaRepository.perbarui(updatedUser)
                _currentUser.value = updatedUser
                // Daftar di tab Layanan ikut menyesuaikan kategori & metode yang disimpan.
                layananServisRepository.sinkronProfil(
                    updatedUser.id,
                    updatedUser.kategoriKeahlian,
                    metodeLayanan
                )
            } catch (e: Exception) {
                _error.value = "Gagal memperbarui profil: ${e.message}"
            } finally {
                _savingProfile.value = false
            }
        }
    }

    // Update order progress (next step)
    fun updateOrderProgress(pesananId: Long) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                // Get current order
                val order = pesananRepository.getById(pesananId)
                order?.let { currentOrder ->
                    val currentStatus: ServisStatus = currentOrder.pesanan.status
                    // Alur 3 tahap: tahap 2 (Sedang Diperbaiki) langsung ditandai Selesai.
                    val nextStatus = when (currentStatus) {
                        ServisStatus.MENUNGGU -> ServisStatus.DIPERBAIKI
                        ServisStatus.SELESAI, ServisStatus.DIBATALKAN, ServisStatus.DITOLAK -> currentStatus
                        else -> ServisStatus.SELESAI
                    }

                    if (nextStatus != currentStatus) {
                        val teknisi = _currentUser.value?.nama ?: "Teknisi"
                        val success = pesananRepository.ubahStatus(
                            pesananId,
                            nextStatus,
                            "Progres diperbarui ke $nextStatus",
                            teknisi
                        )
                        if (!success) {
                            _error.value = "Gagal mengubah status"
                        }
                    }
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error mengubah status"
            } finally {
                _loading.value = false
            }
        }
    }

    // Accept incoming order: teknisi wajib mengisi estimasi siap
    fun acceptOrder(pesananId: Long, estimasiSiap: Long) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val user = _currentUser.value
                val teknisi = user?.nama ?: "Teknisi"
                val success = pesananRepository.konfirmasiPesanan(
                    pesananId = pesananId,
                    estimasiSiap = estimasiSiap,
                    teknisiId = user?.id ?: teknisiId,
                    teknisiNama = teknisi
                )
                if (!success) {
                    _error.value = "Gagal menerima order"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error menerima order"
            } finally {
                _loading.value = false
            }
        }
    }

    // Reject incoming order
    fun rejectOrder(pesananId: Long) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val teknisi = _currentUser.value?.nama ?: "Teknisi"
                val success = pesananRepository.ubahStatus(
                    pesananId,
                    ServisStatus.DITOLAK,
                    "Order ditolak oleh teknisi",
                    teknisi
                )
                if (!success) {
                    _error.value = "Gagal menolak order"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error menolak order"
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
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

    // Layanan servis management
    fun tambahLayanan(
        namaLayanan: String,
        deskripsi: String?,
        hargaEstimasi: Long,
        metodeLayanan: String = "On-Site & Drop-Off"
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val layanan = LayananServis(
                    teknisiId = teknisiId,
                    namaLayanan = namaLayanan,
                    deskripsi = deskripsi.takeIf { it?.isNotBlank() == true },
                    hargaEstimasi = hargaEstimasi,
                    aktif = true,
                    createdAt = System.currentTimeMillis(),
                    metodeLayanan = metodeLayanan
                )
                layananServisRepository.simpan(layanan)
            } catch (e: Exception) {
                _error.value = "Gagal menambah layanan: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun perbaruiLayanan(layanan: LayananServis) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                layananServisRepository.perbarui(layanan)
            } catch (e: Exception) {
                _error.value = "Gagal memperbarui layanan: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun hapusLayanan(layananId: Long) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                layananServisRepository.hapus(
                    LayananServis(
                        id = layananId,
                        teknisiId = teknisiId,
                        namaLayanan = ""
                    )
                )
            } catch (e: Exception) {
                _error.value = "Gagal menghapus layanan: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateStatusLayanan(layananId: Long, aktif: Boolean) {
        viewModelScope.launch {
            _error.value = null
            try {
                withContext(Dispatchers.IO) {
                    layananServisRepository.setAktif(layananId, aktif)
                }
            } catch (e: Exception) {
                _error.value = "Gagal mengubah status layanan: ${e.message}"
            }
        }
    }

    // Nonaktifkan profil teknisi
    fun nonaktifkanProfil() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                penggunaRepository.setAktif(teknisiId, false)
                _currentUser.value = _currentUser.value?.copy(aktif = false)
            } catch (e: Exception) {
                _error.value = "Gagal menonaktifkan profil: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }
}