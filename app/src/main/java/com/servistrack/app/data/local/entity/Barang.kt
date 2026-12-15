package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barang")
data class Barang(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val namaBarang: String,
    val merek: String,
    val model: String,
    val kategori: String
)
