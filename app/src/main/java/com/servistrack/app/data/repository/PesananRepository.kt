package com.servistrack.app.data.repository

import androidx.room.withTransaction
import com.servistrack.app.data.local.database.ServisTrackDatabase
import com.servistrack.app.data.local.entity.Barang
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.entity.RatingRingkasan
import com.servistrack.app.data.local.entity.RiwayatStatus
import com.servistrack.app.data.local.entity.Ulasan
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.domain.model.ServisStatus
import kotlinx.coroutines.flow.Flow

class PesananRepository(private val database: ServisTrackDatabase) {
    fun observeByPengguna(penggunaId: Long): Flow<List<PesananDetail>> =
        database.pesananServisDao().observeByPengguna(penggunaId)

    fun observeSemua(): Flow<List<PesananDetail>> = database.pesananServisDao().observeAll()

    fun observeByTeknisi(teknisiId: Long): Flow<List<PesananDetail>> =
        database.pesananServisDao().observeByTeknisi(teknisiId)

    suspend fun detail(id: Long): PesananDetail? = database.pesananServisDao().findDetailById(id)

    fun observeDetail(id: Long): Flow<PesananDetail?> =
        database.pesananServisDao().observeDetailById(id)

    suspend fun getById(id: Long): PesananDetail? = database.pesananServisDao().findDetailById(id)

    suspend fun getActiveOrderByPengguna(penggunaId: Long): PesananDetail? =
        database.pesananServisDao().findActiveByPengguna(penggunaId)

    suspend fun buatPengajuan(
        pengguna: Pengguna,
        tempatServisId: Long,
        teknisiId: Long,
        barang: Barang,
        deskripsiKerusakan: String,
        fotoPath: String?,
        metodeLayanan: String = "Drop-Off",
        jadwalBooking: Long? = null,
        alamatPengerjaan: String = ""
    ): Long {
        require(deskripsiKerusakan.isNotBlank()) { "Deskripsi kerusakan wajib diisi" }
        require(teknisiId > 0L) { "Teknisi tujuan tidak valid. Pilih teknisi terlebih dahulu." }
        return database.withTransaction {
            val barangId = database.barangDao().insert(barang)
            val waktu = System.currentTimeMillis()
            val pesananId = database.pesananServisDao().insert(
                PesananServis(
                    penggunaId = pengguna.id,
                    tempatServisId = tempatServisId,
                    teknisiId = teknisiId,
                    barangId = barangId,
                    deskripsiKerusakan = deskripsiKerusakan.trim(),
                    fotoPath = fotoPath,
                    status = ServisStatus.MENUNGGU,
                    tanggalPengajuan = waktu,
                    metodeLayanan = metodeLayanan,
                    jadwalBooking = jadwalBooking,
                    alamatPengerjaan = alamatPengerjaan.trim()
                )
            )
            database.riwayatStatusDao().insert(
                RiwayatStatus(
                    pesananId = pesananId,
                    status = ServisStatus.MENUNGGU,
                    keterangan = "Pengajuan servis dibuat",
                    waktuPerubahan = waktu,
                    diubahOleh = pengguna.nama
                )
            )
            pesananId
        }
    }

    suspend fun getRiwayat(pesananId: Long): List<RiwayatStatus> =
        database.riwayatStatusDao().findByPesanan(pesananId)

    /** Hapus pesanan beserta riwayat status, pembayaran, dan ulasannya (FK CASCADE). */
    suspend fun hapus(pesananId: Long): Boolean = database.withTransaction {
        val pesanan =
            database.pesananServisDao().findById(pesananId) ?: return@withTransaction false
        database.pesananServisDao().delete(pesanan) > 0
    }

    /** Konfirmasi teknisi: mulai dikerjakan, simpan estimasi siap, catat penanggung jawab. */
    suspend fun konfirmasiPesanan(
        pesananId: Long,
        estimasiSiap: Long,
        teknisiId: Long,
        teknisiNama: String
    ): Boolean {
        require(estimasiSiap > System.currentTimeMillis() - 60_000L) { "Estimasi siap tidak boleh di masa lalu" }
        return database.withTransaction {
            database.pesananServisDao().findById(pesananId) ?: return@withTransaction false
            val waktu = System.currentTimeMillis()
            database.pesananServisDao()
                .updateKonfirmasi(pesananId, ServisStatus.DIPERBAIKI, estimasiSiap, teknisiId)
            database.riwayatStatusDao().insert(
                RiwayatStatus(
                    pesananId = pesananId,
                    status = ServisStatus.DIPERBAIKI,
                    keterangan = "Pesanan dikonfirmasi teknisi",
                    waktuPerubahan = waktu,
                    diubahOleh = teknisiNama
                )
            )
            true
        }
    }

    fun observeRating(): Flow<List<RatingRingkasan>> = database.ulasanDao().observeRingkasan()

    fun observeUlasan(teknisiId: Long): Flow<List<Ulasan>> =
        database.ulasanDao().observeByTeknisi(teknisiId)

    suspend fun sudahDiulas(pesananId: Long): Boolean =
        database.ulasanDao().countByPesanan(pesananId) > 0

    /** Simpan/ubah ulasan satu pesanan; rating dan komentar bisa dikirim terpisah. */
    suspend fun kirimUlasan(
        pesananId: Long,
        teknisiId: Long,
        pelangganId: Long,
        rating: Int? = null,
        komentar: String? = null
    ): Long {
        val dao = database.ulasanDao()
        val lama = dao.findByPesanan(pesananId)
        return if (lama != null) {
            dao.update(
                lama.copy(
                    teknisiId = teknisiId,
                    rating = rating?.coerceIn(1, 5) ?: lama.rating,
                    komentar = komentar?.takeIf { it.isNotBlank() } ?: lama.komentar
                )
            )
            lama.id
        } else {
            dao.insert(
                Ulasan(
                    pesananId = pesananId,
                    teknisiId = teknisiId,
                    pelangganId = pelangganId,
                    rating = rating?.coerceIn(1, 5) ?: 0,
                    komentar = komentar?.takeIf { it.isNotBlank() },
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun ubahStatus(
        pesananId: Long,
        statusBaru: ServisStatus,
        keterangan: String,
        diubahOleh: String
    ): Boolean {
        require(keterangan.isNotBlank()) { "Keterangan perubahan status wajib diisi" }
        return database.withTransaction {
            val pesanan = database.pesananServisDao().findById(pesananId)
                ?: return@withTransaction false
            val waktu = System.currentTimeMillis()
            val tanggalSelesai =
                if (statusBaru == ServisStatus.SELESAI) waktu else pesanan.tanggalSelesai
            database.pesananServisDao().updateStatus(pesananId, statusBaru, tanggalSelesai)
            database.riwayatStatusDao().insert(
                RiwayatStatus(
                    pesananId = pesananId,
                    status = statusBaru,
                    keterangan = keterangan.trim(),
                    waktuPerubahan = waktu,
                    diubahOleh = diubahOleh
                )
            )
            true
        }
    }
}
