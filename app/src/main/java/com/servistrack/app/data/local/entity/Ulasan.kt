package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Ulasan & rating nyata yang dikirim pelanggan setelah servis selesai. */
@Entity(
    tableName = "ulasan",
    foreignKeys = [
        ForeignKey(
            entity = PesananServis::class,
            parentColumns = ["id"],
            childColumns = ["pesananId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pesananId"), Index("teknisiId")]
)
data class Ulasan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pesananId: Long,
    val teknisiId: Long,
    val pelangganId: Long,
    val rating: Int,
    val komentar: String? = null,
    val createdAt: Long
)

/** Hasil agregasi rating per teknisi, dihitung langsung dari tabel ulasan. */
data class RatingRingkasan(
    val teknisiId: Long,
    val rataRata: Float,
    val jumlah: Int
)
