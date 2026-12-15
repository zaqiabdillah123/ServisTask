package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.servistrack.app.data.local.entity.Pembayaran

@Dao
interface PembayaranDao {
    @Insert
    suspend fun insert(pembayaran: Pembayaran): Long

    @Update
    suspend fun update(pembayaran: Pembayaran): Int

    @Query("SELECT * FROM pembayaran WHERE pesananId = :pesananId")
    suspend fun findByPesanan(pesananId: Long): Pembayaran?
}
