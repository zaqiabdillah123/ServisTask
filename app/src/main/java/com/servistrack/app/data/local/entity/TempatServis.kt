package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tempat_servis")
data class TempatServis(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val namaTempat: String,
    val alamat: String,
    val deskripsi: String,
    val nomorTelepon: String,
    val statusAktif: Boolean = true
)
