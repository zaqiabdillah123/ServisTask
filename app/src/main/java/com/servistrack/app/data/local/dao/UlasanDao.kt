package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.servistrack.app.data.local.entity.RatingRingkasan
import com.servistrack.app.data.local.entity.Ulasan
import kotlinx.coroutines.flow.Flow

@Dao
interface UlasanDao {
    @Insert
    suspend fun insert(ulasan: Ulasan): Long

    @Query("SELECT * FROM ulasan WHERE teknisiId = :teknisiId ORDER BY createdAt DESC")
    fun observeByTeknisi(teknisiId: Long): Flow<List<Ulasan>>

    // rating = 0 berarti pelanggan hanya menulis komentar tanpa bintang.
    @Query(
        "SELECT teknisiId AS teknisiId, IFNULL(AVG(CASE WHEN rating > 0 THEN rating END), 0) AS rataRata, " +
                "SUM(CASE WHEN rating > 0 THEN 1 ELSE 0 END) AS jumlah FROM ulasan GROUP BY teknisiId"
    )
    fun observeRingkasan(): Flow<List<RatingRingkasan>>

    @Query("SELECT * FROM ulasan WHERE pesananId = :pesananId LIMIT 1")
    suspend fun findByPesanan(pesananId: Long): Ulasan?

    @Update
    suspend fun update(ulasan: Ulasan): Int

    @Query("SELECT COUNT(*) FROM ulasan WHERE pesananId = :pesananId")
    suspend fun countByPesanan(pesananId: Long): Int

    @Query("DELETE FROM ulasan WHERE teknisiId = :penggunaId OR pelangganId = :penggunaId")
    suspend fun deleteForUser(penggunaId: Long): Int
}
