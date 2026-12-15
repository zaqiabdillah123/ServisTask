package com.servistrack.app.data.repository

import com.servistrack.app.data.local.dao.TempatServisDao
import com.servistrack.app.data.local.entity.TempatServis
import kotlinx.coroutines.flow.Flow

class TempatServisRepository(private val dao: TempatServisDao) {
    fun observeAktif(): Flow<List<TempatServis>> = dao.observeAktif()

    suspend fun detail(id: Long): TempatServis? = dao.findById(id)

    /** Pesanan tidak lagi memilih tempat servis; pakai yang aktif atau buat satu default. */
    suspend fun pastikanDefault(): TempatServis {
        dao.findFirstAktif()?.let { return it }
        val baru = TempatServis(
            namaTempat = "ServisTrack",
            alamat = "-",
            deskripsi = "",
            nomorTelepon = "-"
        )
        return baru.copy(id = dao.insert(baru))
    }
}
