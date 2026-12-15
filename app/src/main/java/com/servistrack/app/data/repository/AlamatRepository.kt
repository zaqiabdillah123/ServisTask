package com.servistrack.app.data.repository

import com.servistrack.app.data.local.dao.AlamatDao
import com.servistrack.app.data.local.entity.Alamat
import kotlinx.coroutines.flow.Flow

class AlamatRepository(private val dao: AlamatDao) {
    fun observe(penggunaId: Long): Flow<List<Alamat>> = dao.observeByPengguna(penggunaId)

    suspend fun simpan(alamat: Alamat): Long {
        if (alamat.utama) dao.clearUtama(alamat.penggunaId)
        return if (alamat.id == 0L) {
            dao.insert(alamat)
        } else {
            dao.update(alamat)
            alamat.id
        }
    }

    suspend fun hapus(alamat: Alamat): Int = dao.delete(alamat)

    suspend fun jadikanUtama(alamat: Alamat) {
        dao.clearUtama(alamat.penggunaId)
        dao.update(alamat.copy(utama = true))
    }
}
