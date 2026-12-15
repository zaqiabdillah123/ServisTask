package com.servistrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "layanan_servis",
    indices = [Index(value = ["teknisiId"])]
)
data class LayananServis(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teknisiId: Long,
    val namaLayanan: String,
    val deskripsi: String? = null,
    val hargaEstimasi: Long = 0,
    val aktif: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "'On-Site & Drop-Off'")
    val metodeLayanan: String = "On-Site & Drop-Off"
)