package com.servistrack.app.data.repository

import com.servistrack.app.data.local.dao.LayananServisDao
import com.servistrack.app.data.local.entity.LayananServis
import kotlinx.coroutines.flow.Flow

class LayananServisRepository(private val dao: LayananServisDao) {
    suspend fun simpan(layanan: LayananServis): Long = dao.insert(layanan)

    suspend fun perbarui(layanan: LayananServis): Int = dao.update(layanan)

    suspend fun hapus(layanan: LayananServis): Int = dao.delete(layanan)

    suspend fun setAktif(layananId: Long, aktif: Boolean): Int = dao.setAktif(layananId, aktif)

    suspend fun hapusSemuaByTeknisi(teknisiId: Long): Int = dao.deleteByTeknisi(teknisiId)

    fun observeByTeknisi(teknisiId: Long): Flow<List<LayananServis>> =
        dao.observeByTeknisi(teknisiId)

    fun observeAktifByTeknisi(teknisiId: Long): Flow<List<LayananServis>> =
        dao.observeAktifByTeknisi(teknisiId)

    suspend fun detail(id: Long): LayananServis? = dao.findById(id)

    /**
     * Buat item layanan awal dari kategori keahlian teknisi. Idempoten:
     * tidak menambah apa pun jika teknisi sudah punya layanan.
     */
    suspend fun sinkronDariKategori(teknisiId: Long, kategoriKeahlian: String?): Int {
        val kategori = kategoriKeahlian.orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
        if (kategori.isEmpty()) return 0
        if (dao.countByTeknisi(teknisiId) > 0) return 0
        val now = System.currentTimeMillis()
        return dao.insertAll(
            kategori.map { nama ->
                LayananServis(
                    teknisiId = teknisiId,
                    namaLayanan = nama,
                    deskripsi = "Layanan $nama",
                    hargaEstimasi = 0,
                    aktif = true,
                    createdAt = now
                )
            }
        ).size
    }

    /**
     * Sinkronisasi saat Edit Profil disimpan: tambah layanan untuk kategori baru,
     * dan samakan metode layanan semua layanan milik teknisi.
     */
    suspend fun sinkronProfil(
        teknisiId: Long,
        kategoriKeahlian: String?,
        metodeLayanan: String
    ): Int {
        val kategori = kategoriKeahlian.orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
        val existing = dao.listByTeknisi(teknisiId)
        existing.forEach { layanan ->
            if (layanan.metodeLayanan != metodeLayanan) {
                dao.update(layanan.copy(metodeLayanan = metodeLayanan))
            }
        }
        val baru = kategori.filter { nama ->
            existing.none {
                it.namaLayanan.equals(
                    nama,
                    ignoreCase = true
                )
            }
        }
        if (baru.isEmpty()) return 0
        val now = System.currentTimeMillis()
        return dao.insertAll(
            baru.map {
                LayananServis(
                    teknisiId = teknisiId,
                    namaLayanan = it,
                    deskripsi = "Layanan $it",
                    hargaEstimasi = 0,
                    aktif = true,
                    createdAt = now,
                    metodeLayanan = metodeLayanan
                )
            }
        ).size
    }
}