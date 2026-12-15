package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.servistrack.app.data.local.entity.RiwayatStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface RiwayatStatusDao {
    @Insert
    suspend fun insert(riwayat: RiwayatStatus): Long

    @Query("SELECT * FROM riwayat_status WHERE pesananId = :pesananId ORDER BY waktuPerubahan ASC, id ASC")
    fun observeByPesanan(pesananId: Long): Flow<List<RiwayatStatus>>

    @Query("SELECT * FROM riwayat_status WHERE pesananId = :pesananId ORDER BY waktuPerubahan ASC, id ASC")
    suspend fun findByPesanan(pesananId: Long): List<RiwayatStatus>
}
