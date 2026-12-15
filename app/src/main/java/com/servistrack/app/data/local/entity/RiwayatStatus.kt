package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.servistrack.app.domain.model.ServisStatus

@Entity(
    tableName = "riwayat_status",
    foreignKeys = [
        ForeignKey(
            entity = PesananServis::class,
            parentColumns = ["id"],
            childColumns = ["pesananId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pesananId")]
)
data class RiwayatStatus(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pesananId: Long,
    val status: ServisStatus,
    val keterangan: String,
    val waktuPerubahan: Long,
    val diubahOleh: String
)
