package com.servistrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.domain.model.Role

@Dao
interface PenggunaDao {
    @Insert
    suspend fun insert(pengguna: Pengguna): Long

    @Update
    suspend fun update(pengguna: Pengguna): Int

    @Delete
    suspend fun delete(pengguna: Pengguna): Int

    @Query("SELECT * FROM pengguna WHERE id = :id")
    suspend fun findById(id: Long): Pengguna?

    @Query("SELECT * FROM pengguna WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): Pengguna?

    @Query("SELECT COUNT(*) FROM pengguna WHERE email = :email")
    suspend fun countByEmail(email: String): Int

    // New queries for technician browsing
    @Query("SELECT * FROM pengguna WHERE role = :role AND aktif = 1 ORDER BY createdAt DESC")
    suspend fun findByRole(role: Role): List<Pengguna>

    @Query("SELECT * FROM pengguna WHERE role = :role AND aktif = 1 ORDER BY createdAt DESC")
    fun observeByRole(role: Role): kotlinx.coroutines.flow.Flow<List<Pengguna>>

    @Query("SELECT * FROM pengguna WHERE role IN (:roles) ORDER BY createdAt DESC")
    suspend fun findByRoles(roles: List<Role>): List<Pengguna>

    @Query("SELECT * FROM pengguna WHERE role = :role AND aktif = 1 ORDER BY createdAt DESC LIMIT 1")
    suspend fun findFirstByRole(role: Role): Pengguna?

    @Query("UPDATE pengguna SET aktif = :aktif WHERE id = :id")
    suspend fun setAktif(id: Long, aktif: Boolean): Int

    @Query("DELETE FROM pengguna WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
