package com.servistrack.app.data.repository

import at.favre.lib.crypto.bcrypt.BCrypt
import com.servistrack.app.data.local.dao.PenggunaDao
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.domain.model.Role

class PenggunaRepository(private val dao: PenggunaDao) {
    suspend fun emailTerdaftar(email: String): Boolean = dao.countByEmail(email) > 0

    suspend fun simpan(pengguna: Pengguna): Long {
        // Email adalah kolom NOT NULL; gagalkan dengan pesan jelas sebelum SQLite melempar constraint error.
        require(pengguna.email.isNotBlank()) { "Email tidak boleh kosong" }
        return dao.insert(pengguna)
    }

    suspend fun perbarui(pengguna: Pengguna): Int = dao.update(pengguna)

    suspend fun cariBerdasarkanEmail(email: String): Pengguna? = dao.findByEmail(email)

    suspend fun detail(id: Long): Pengguna? = dao.findById(id)

    /** Mengecek apakah password sesuai dengan hash di database */
    suspend fun verifikasiLogin(email: String, password: String): Pengguna? {
        return try {
            val user = dao.findByEmail(email)
            if (user != null) {
                val result = BCrypt.verifyer().verify(password.toCharArray(), user.passwordHash)
                if (result.verified) user else null
            } else null
        } catch (_: Exception) {
            // Hash/session lama yang korup tidak boleh membuat aplikasi crash.
            null
        }
    }

    // New methods for technician browsing
    suspend fun getAllTeknisi(): List<Pengguna> {
        return dao.findByRole(Role.ADMIN)
    }

    suspend fun getFirstTeknisi(): Pengguna? {
        return dao.findFirstByRole(Role.ADMIN)
    }

    /** Daftar teknisi reaktif: perubahan profil di Room langsung memancar ke UI. */
    fun observeTeknisi(): kotlinx.coroutines.flow.Flow<List<Pengguna>> =
        dao.observeByRole(Role.ADMIN)

    suspend fun setAktif(id: Long, aktif: Boolean) = dao.setAktif(id, aktif)

    /** Mengubah kata sandi jika kata sandi lama cocok. */
    suspend fun ubahKataSandi(id: Long, kataSandiLama: String, kataSandiBaru: String): Boolean {
        val user = dao.findById(id) ?: return false
        val cocok =
            BCrypt.verifyer().verify(kataSandiLama.toCharArray(), user.passwordHash).verified
        if (!cocok) return false
        dao.update(
            user.copy(
                passwordHash = BCrypt.withDefaults().hashToString(12, kataSandiBaru.toCharArray())
            )
        )
        return true
    }
}
