package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "alamat", indices = [Index("penggunaId")])
data class Alamat(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val penggunaId: Long,
    val label: String = "Rumah",
    val jalan: String,
    val provinsi: String? = null,
    val kota: String? = null,
    val kecamatan: String? = null,
    val kodePos: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val catatan: String? = null,
    val utama: Boolean = false
)
