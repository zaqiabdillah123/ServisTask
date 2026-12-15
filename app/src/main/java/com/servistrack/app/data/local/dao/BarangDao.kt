package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.servistrack.app.data.local.entity.Barang

@Dao
interface BarangDao {
    @Insert
    suspend fun insert(barang: Barang): Long

    @Query("SELECT * FROM barang WHERE id = :id")
    suspend fun findById(id: Long): Barang?
}
