package com.servistrack.app.data.repository

import androidx.room.withTransaction
import com.servistrack.app.data.local.database.ServisTrackDatabase

/** Operasi akun yang menyentuh banyak tabel sekaligus. */
class AkunRepository(private val database: ServisTrackDatabase) {

    /**
     * Hapus akun beserta seluruh data miliknya secara permanen.
     * Pesanan dihapus lebih dulu karena FK pengguna memakai RESTRICT.
     */
    suspend fun hapusPermanen(penggunaId: Long): Boolean = database.withTransaction {
        database.pesananServisDao().deleteByPengguna(penggunaId)
        database.chatDao().deleteForUser(penggunaId)
        database.layananServisDao().deleteByTeknisi(penggunaId)
        database.alamatDao().deleteByPengguna(penggunaId)
        database.ulasanDao().deleteForUser(penggunaId)
        database.penggunaDao().deleteById(penggunaId) > 0
    }
}
