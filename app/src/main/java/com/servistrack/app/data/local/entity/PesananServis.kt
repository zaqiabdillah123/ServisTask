package com.servistrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.servistrack.app.domain.model.ServisStatus

@Entity(
    tableName = "pesanan_servis",
    foreignKeys = [
        ForeignKey(
            entity = Pengguna::class,
            parentColumns = ["id"],
            childColumns = ["penggunaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TempatServis::class,
            parentColumns = ["id"],
            childColumns = ["tempatServisId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["id"],
            childColumns = ["barangId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("penggunaId"),
        Index("tempatServisId"),
        Index("barangId"),
        Index("status"),
        Index("teknisiId")
    ]
)
data class PesananServis(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val penggunaId: Long,
    val tempatServisId: Long,
    val barangId: Long,
    val deskripsiKerusakan: String,
    val fotoPath: String? = null,
    val estimasiBiaya: Long? = null,
    val catatanTeknisi: String? = null,
    val status: ServisStatus = ServisStatus.MENUNGGU,
    val tanggalPengajuan: Long,
    val tanggalSelesai: Long? = null,
    val metodeLayanan: String = "Drop-Off",
    val jadwalBooking: Long? = null,
    val alamatPengerjaan: String = "",
    /** Diisi teknisi saat menerima pesanan; kosong = menunggu konfirmasi. */
    val estimasiSiap: Long? = null,
    val teknisiId: Long? = null
)
