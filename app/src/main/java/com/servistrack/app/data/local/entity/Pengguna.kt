package com.servistrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.servistrack.app.domain.model.Role

@Entity(
    tableName = "pengguna",
    indices = [Index(value = ["email"], unique = true)]
)
data class Pengguna(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val email: String,
    val passwordHash: String,
    val nomorTelepon: String = "",
    val role: Role,
    val createdAt: Long,
    // Teknisi profile fields (nullable for backward compatibility)
    val nomorWhatsApp: String? = null,
    val fotoProfil: String? = null,
    val kategoriKeahlian: String? = null, // JSON array atau comma-separated
    val pengalamanKerja: String? = null,
    val sertifikatKeahlian: String? = null,
    val areaJangkauan: String? = null,
    val alamatToko: String? = null,
    val provinsi: String? = null,
    val kab: String? = null,
    val kec: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val deskripsiToko: String? = null,
    val aktif: Boolean = true,
    // Profil & preferensi pelanggan
    val namaPanggilan: String? = null,
    val emailTerverifikasi: Boolean = true,
    val bahasa: String = "id",
    val modeKoneksi: String = "lokal",
    val notifikasiPush: Boolean = true,
    val notifikasiWhatsApp: Boolean = true,
    /** Status online teknisi; satu sumber untuk header dashboard dan tab Pengaturan. */
    @ColumnInfo(defaultValue = "1")
    val online: Boolean = true
)
