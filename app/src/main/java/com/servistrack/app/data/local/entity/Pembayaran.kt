package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.servistrack.app.domain.model.MetodePembayaran
import com.servistrack.app.domain.model.StatusPembayaran

@Entity(
    tableName = "pembayaran",
    foreignKeys = [
        ForeignKey(
            entity = PesananServis::class,
            parentColumns = ["id"],
            childColumns = ["pesananId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pesananId"], unique = true)]
)
data class Pembayaran(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pesananId: Long,
    val jumlah: Long,
    val metodePembayaran: MetodePembayaran,
    val statusPembayaran: StatusPembayaran = StatusPembayaran.BELUM_DIBAYAR,
    val tanggalPembayaran: Long? = null
)
