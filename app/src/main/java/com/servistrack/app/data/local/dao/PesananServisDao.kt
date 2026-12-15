package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.domain.model.ServisStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PesananServisDao {
    @Insert
    suspend fun insert(pesanan: PesananServis): Long

    @Update
    suspend fun update(pesanan: PesananServis): Int

    @Delete
    suspend fun delete(pesanan: PesananServis): Int

    @Query("SELECT * FROM pesanan_servis WHERE id = :id")
    suspend fun findById(id: Long): PesananServis?

    @Transaction
    @Query("SELECT * FROM pesanan_servis WHERE id = :id")
    suspend fun findDetailById(id: Long): PesananDetail?

    @Transaction
    @Query("SELECT * FROM pesanan_servis WHERE id = :id")
    fun observeDetailById(id: Long): Flow<PesananDetail?>

    @Transaction
    @Query("SELECT * FROM pesanan_servis WHERE penggunaId = :penggunaId ORDER BY tanggalPengajuan DESC")
    fun observeByPengguna(penggunaId: Long): Flow<List<PesananDetail>>

    @Transaction
    @Query("SELECT * FROM pesanan_servis ORDER BY tanggalPengajuan DESC")
    fun observeAll(): Flow<List<PesananDetail>>

    /** Isolasi data: hanya pesanan yang ditujukan ke teknisi ini. */
    @Transaction
    @Query("SELECT * FROM pesanan_servis WHERE teknisiId = :teknisiId ORDER BY tanggalPengajuan DESC")
    fun observeByTeknisi(teknisiId: Long): Flow<List<PesananDetail>>

    @Query("UPDATE pesanan_servis SET status = :status, tanggalSelesai = :tanggalSelesai WHERE id = :id")
    suspend fun updateStatus(id: Long, status: ServisStatus, tanggalSelesai: Long?): Int

    @Query("UPDATE pesanan_servis SET estimasiBiaya = :estimasiBiaya, catatanTeknisi = :catatan WHERE id = :id")
    suspend fun updateEstimasi(id: Long, estimasiBiaya: Long, catatan: String?): Int

    /** Konfirmasi teknisi: status pengerjaan, jam estimasi siap, dan teknisi penanggung jawab. */
    @Query("UPDATE pesanan_servis SET status = :status, estimasiSiap = :estimasiSiap, teknisiId = :teknisiId WHERE id = :id")
    suspend fun updateKonfirmasi(
        id: Long,
        status: ServisStatus,
        estimasiSiap: Long,
        teknisiId: Long
    ): Int

    @Query("SELECT COUNT(*) FROM pesanan_servis WHERE status = :status")
    fun observeCountByStatus(status: ServisStatus): Flow<Int>

    @Query("DELETE FROM pesanan_servis WHERE penggunaId = :penggunaId")
    suspend fun deleteByPengguna(penggunaId: Long): Int

    // New query for active order (not completed/cancelled)
    @Transaction
    @Query("SELECT * FROM pesanan_servis WHERE penggunaId = :penggunaId AND status NOT IN ('SELESAI', 'DIBATALKAN') ORDER BY tanggalPengajuan DESC LIMIT 1")
    suspend fun findActiveByPengguna(penggunaId: Long): PesananDetail?
}
