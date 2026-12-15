package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.servistrack.app.data.local.entity.LayananServis
import kotlinx.coroutines.flow.Flow

@Dao
interface LayananServisDao {
    @Insert
    suspend fun insert(layanan: LayananServis): Long

    @Insert
    suspend fun insertAll(layanan: List<LayananServis>): List<Long>

    @Update
    suspend fun update(layanan: LayananServis): Int

    @Delete
    suspend fun delete(layanan: LayananServis): Int

    @Query("SELECT * FROM layanan_servis WHERE teknisiId = :teknisiId ORDER BY createdAt DESC")
    fun observeByTeknisi(teknisiId: Long): Flow<List<LayananServis>>

    @Query("SELECT * FROM layanan_servis WHERE teknisiId = :teknisiId")
    suspend fun listByTeknisi(teknisiId: Long): List<LayananServis>

    @Query("SELECT * FROM layanan_servis WHERE teknisiId = :teknisiId AND aktif = 1 ORDER BY createdAt DESC")
    fun observeAktifByTeknisi(teknisiId: Long): Flow<List<LayananServis>>

    @Query("SELECT * FROM layanan_servis WHERE id = :id")
    suspend fun findById(id: Long): LayananServis?

    @Query("SELECT COUNT(*) FROM layanan_servis WHERE teknisiId = :teknisiId")
    suspend fun countByTeknisi(teknisiId: Long): Int

    /** Nonaktifkan/aktifkan tanpa menghapus baris, agar tetap tampil di dashboard teknisi. */
    @Query("UPDATE layanan_servis SET aktif = :aktif WHERE id = :layananId")
    suspend fun setAktif(layananId: Long, aktif: Boolean): Int

    @Query("DELETE FROM layanan_servis WHERE teknisiId = :teknisiId")
    suspend fun deleteByTeknisi(teknisiId: Long): Int
}