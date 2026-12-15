package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.servistrack.app.data.local.entity.Alamat
import kotlinx.coroutines.flow.Flow

@Dao
interface AlamatDao {
    @Query("SELECT * FROM alamat WHERE penggunaId = :penggunaId ORDER BY utama DESC, id DESC")
    fun observeByPengguna(penggunaId: Long): Flow<List<Alamat>>

    @Insert
    suspend fun insert(alamat: Alamat): Long

    @Update
    suspend fun update(alamat: Alamat): Int

    @Delete
    suspend fun delete(alamat: Alamat): Int

    @Query("UPDATE alamat SET utama = 0 WHERE penggunaId = :penggunaId")
    suspend fun clearUtama(penggunaId: Long)

    @Query("DELETE FROM alamat WHERE penggunaId = :penggunaId")
    suspend fun deleteByPengguna(penggunaId: Long): Int
}
