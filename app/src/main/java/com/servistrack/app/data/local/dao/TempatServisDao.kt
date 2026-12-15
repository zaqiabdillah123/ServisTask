package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.servistrack.app.data.local.entity.TempatServis
import kotlinx.coroutines.flow.Flow

@Dao
interface TempatServisDao {
    @Insert
    suspend fun insert(tempatServis: TempatServis): Long

    @Insert
    suspend fun insertAll(tempatServis: List<TempatServis>): List<Long>

    @Update
    suspend fun update(tempatServis: TempatServis): Int

    @Delete
    suspend fun delete(tempatServis: TempatServis): Int

    @Query("SELECT * FROM tempat_servis ORDER BY namaTempat")
    fun observeAll(): Flow<List<TempatServis>>

    @Query("SELECT * FROM tempat_servis WHERE statusAktif = 1 ORDER BY namaTempat")
    fun observeAktif(): Flow<List<TempatServis>>

    @Query("SELECT * FROM tempat_servis WHERE id = :id")
    suspend fun findById(id: Long): TempatServis?

    @Query("SELECT * FROM tempat_servis WHERE statusAktif = 1 ORDER BY id LIMIT 1")
    suspend fun findFirstAktif(): TempatServis?

    @Query("SELECT COUNT(*) FROM tempat_servis")
    suspend fun count(): Int
}
