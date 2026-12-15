package com.servistrack.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import at.favre.lib.crypto.bcrypt.BCrypt
import com.servistrack.app.data.repository.PenggunaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(val repository: PenggunaRepository) : ViewModel() {

    class Factory(private val repository: PenggunaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuthViewModel(repository) as T
    }

    private val _loginResult = MutableStateFlow<LoginResult?>(null)
    val loginResult = _loginResult.asStateFlow()

    sealed interface LoginResult {
        data class Success(val user: com.servistrack.app.data.local.entity.Pengguna) : LoginResult
        data class Error(val message: String) : LoginResult
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                _loginResult.value = repository.verifikasiLogin(email, password)?.let { user ->
                    if (user.aktif) LoginResult.Success(user)
                    else LoginResult.Error("Akun ini sedang dinonaktifkan")
                } ?: LoginResult.Error("Email atau password salah")
            } catch (e: Exception) {
                _loginResult.value =
                    LoginResult.Error("Gagal login: ${e.message ?: "Kesalahan tidak diketahui"}")
            }
        }
    }

    suspend fun register(nama: String, email: String, password: String, role: String): Long {
        val passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        val user = com.servistrack.app.data.local.entity.Pengguna(
            nama = nama,
            email = email,
            passwordHash = passwordHash,
            nomorTelepon = "",
            role = if (role == "pelanggan") com.servistrack.app.domain.model.Role.PELANGGAN else com.servistrack.app.domain.model.Role.ADMIN,
            createdAt = System.currentTimeMillis()
        )
        return repository.simpan(user)
    }

    suspend fun registerCustomer(
        nama: String,
        email: String,
        nomorTelepon: String,
        nomorWhatsApp: String?,
        alamat: String?,
        provinsi: String?,
        kab: String?,
        kec: String?,
        password: String,
        fotoProfil: String? = null
    ): Long {
        val normalizedEmail = email.trim().lowercase()
        require(nama.isNotBlank()) { "Nama wajib diisi" }
        require(
            android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()
        ) { "Format email tidak valid" }
        require(nomorTelepon.isNotBlank()) { "Nomor telepon wajib diisi" }
        require(password.length >= 6) { "Kata sandi minimal 6 karakter" }
        require(!repository.emailTerdaftar(normalizedEmail)) { "Email sudah terdaftar, silakan gunakan email lain" }
        val passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        val user = com.servistrack.app.data.local.entity.Pengguna(
            nama = nama,
            email = normalizedEmail,
            passwordHash = passwordHash,
            nomorTelepon = nomorTelepon,
            nomorWhatsApp = nomorWhatsApp.takeIf { it?.isNotBlank() == true },
            role = com.servistrack.app.domain.model.Role.PELANGGAN,
            createdAt = System.currentTimeMillis(),
            alamatToko = alamat,
            provinsi = provinsi,
            kab = kab,
            kec = kec,
            fotoProfil = fotoProfil
        )
        return repository.simpan(user)
    }

    suspend fun registerTechnician(
        nama: String,
        email: String,
        nomorTelepon: String,
        nomorWhatsApp: String?,
        alamatToko: String?,
        provinsi: String?,
        kab: String?,
        kec: String?,
        kategoriKeahlian: String?,
        pengalamanKerja: String?,
        sertifikatKeahlian: String?,
        areaJangkauan: String?,
        deskripsiToko: String?,
        password: String,
        fotoProfil: String? = null
    ): Long {
        val normalizedEmail = email.trim().lowercase()
        require(nama.isNotBlank()) { "Nama wajib diisi" }
        require(
            android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()
        ) { "Format email tidak valid" }
        require(nomorTelepon.isNotBlank()) { "Nomor telepon wajib diisi" }
        require(
            nomorWhatsApp.orEmpty().length in 10..15 && nomorWhatsApp.orEmpty().all(Char::isDigit)
        ) { "Nomor WhatsApp harus 10-15 digit angka" }
        require(password.length >= 6) { "Kata sandi minimal 6 karakter" }
        require(!repository.emailTerdaftar(normalizedEmail)) { "Email sudah terdaftar, silakan gunakan email lain" }
        val passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        val user = com.servistrack.app.data.local.entity.Pengguna(
            nama = nama,
            email = normalizedEmail,
            passwordHash = passwordHash,
            nomorTelepon = nomorTelepon,
            nomorWhatsApp = nomorWhatsApp.takeIf { it?.isNotBlank() == true },
            role = com.servistrack.app.domain.model.Role.ADMIN,
            createdAt = System.currentTimeMillis(),
            alamatToko = alamatToko,
            provinsi = provinsi,
            kab = kab,
            kec = kec,
            kategoriKeahlian = kategoriKeahlian,
            pengalamanKerja = pengalamanKerja,
            sertifikatKeahlian = sertifikatKeahlian,
            areaJangkauan = areaJangkauan,
            deskripsiToko = deskripsiToko,
            fotoProfil = fotoProfil
        )
        return repository.simpan(user)
    }

    fun clearResult() {
        _loginResult.value = null
    }

    // Public method untuk set login result dari luar (e.g., social login)
    fun setLoginSuccess(user: com.servistrack.app.data.local.entity.Pengguna) {
        _loginResult.value = LoginResult.Success(user)
    }

    fun setLoginError(message: String) {
        _loginResult.value = LoginResult.Error(message)
    }
}
