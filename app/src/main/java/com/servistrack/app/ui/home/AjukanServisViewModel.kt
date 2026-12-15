package com.servistrack.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.servistrack.app.data.local.entity.Barang
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.entity.TempatServis
import com.servistrack.app.data.repository.PenggunaRepository
import com.servistrack.app.data.repository.PesananRepository
import com.servistrack.app.data.repository.TempatServisRepository
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.ui.components.formatAlamatLengkap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AjukanServisViewModel(
    private val penggunaRepository: PenggunaRepository,
    private val tempatServisRepository: TempatServisRepository,
    private val pesananRepository: PesananRepository,
    private val penggunaId: Long,
    private val teknisiId: Long
) : ViewModel() {

    class Factory(
        private val penggunaRepository: PenggunaRepository,
        private val tempatServisRepository: TempatServisRepository,
        private val pesananRepository: PesananRepository,
        private val penggunaId: Long,
        private val teknisiId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AjukanServisViewModel(
                penggunaRepository,
                tempatServisRepository,
                pesananRepository,
                penggunaId,
                teknisiId
            ) as T
    }

    // State form
    private val _namaBarang = MutableStateFlow("")
    val namaBarang: Flow<String> = _namaBarang.asStateFlow()

    private val _merek = MutableStateFlow("")
    val merek: Flow<String> = _merek.asStateFlow()

    private val _model = MutableStateFlow("")
    val model: Flow<String> = _model.asStateFlow()

    private val _kategori = MutableStateFlow("")
    val kategori: Flow<String> = _kategori.asStateFlow()

    private val _deskripsiKerusakan = MutableStateFlow("")
    val deskripsiKerusakan: Flow<String> = _deskripsiKerusakan.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: Flow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: Flow<String?> = _error.asStateFlow()

    private val _success = MutableStateFlow(false)
    val success: Flow<Boolean> = _success.asStateFlow()

    fun setNamaBarang(nama: String) {
        _namaBarang.value = nama
    }

    fun setMerek(merek: String) {
        _merek.value = merek
    }

    fun setModel(model: String) {
        _model.value = model
    }

    fun setKategori(kategori: String) {
        _kategori.value = kategori
    }

    fun setDeskripsiKerusakan(deskripsi: String) {
        _deskripsiKerusakan.value = deskripsi
    }

    suspend fun submit() {
        _loading.value = true
        _error.value = null
        _success.value = false

        try {
            if (teknisiId <= 0L) throw IllegalArgumentException("Teknisi tujuan tidak valid. Pilih teknisi terlebih dahulu.")
            val pengguna = penggunaRepository.detail(penggunaId)
                ?: throw IllegalStateException("Pengguna tidak ditemukan")

            // Tidak ada lagi pilihan tempat servis / metode / jadwal di form.
            val tempat = tempatServisRepository.pastikanDefault()
            val tempatId = tempat.id
            val alamatPengerjaan = tempat.alamat

            // Validasi input
            if (_namaBarang.value.isBlank()) throw IllegalArgumentException("Nama barang wajib diisi")
            if (_merek.value.isBlank()) throw IllegalArgumentException("Merek wajib diisi")
            if (_model.value.isBlank()) throw IllegalArgumentException("Model wajib diisi")
            if (_kategori.value.isBlank()) throw IllegalArgumentException("Kategori wajib diisi")
            if (_deskripsiKerusakan.value.isBlank()) throw IllegalArgumentException("Deskripsi kerusakan wajib diisi")

            val barang = Barang(
                namaBarang = _namaBarang.value.trim(),
                merek = _merek.value.trim(),
                model = _model.value.trim(),
                kategori = _kategori.value.trim()
            )

            val pesananId = pesananRepository.buatPengajuan(
                pengguna = pengguna,
                tempatServisId = tempatId,
                teknisiId = teknisiId,
                barang = barang,
                deskripsiKerusakan = _deskripsiKerusakan.value.trim(),
                fotoPath = null,
                metodeLayanan = "Drop-Off",
                jadwalBooking = null,
                alamatPengerjaan = alamatPengerjaan
            )

            _success.value = true
        } catch (e: Exception) {
            _error.value = e.message ?: "Gagal mengajukan servis"
        } finally {
            _loading.value = false
        }
    }

    fun reset() {
        _namaBarang.value = ""
        _merek.value = ""
        _model.value = ""
        _kategori.value = ""
        _deskripsiKerusakan.value = ""
        _error.value = null
        _success.value = false
    }
}
