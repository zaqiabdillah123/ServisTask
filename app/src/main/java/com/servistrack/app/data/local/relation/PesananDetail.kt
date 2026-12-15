package com.servistrack.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.servistrack.app.data.local.entity.Barang
import com.servistrack.app.data.local.entity.Pembayaran
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.entity.RiwayatStatus
import com.servistrack.app.data.local.entity.TempatServis

data class PesananDetail(
    @Embedded val pesanan: PesananServis,
    @Relation(parentColumn = "penggunaId", entityColumn = "id")
    val pengguna: Pengguna,
    @Relation(parentColumn = "tempatServisId", entityColumn = "id")
    val tempatServis: TempatServis,
    @Relation(parentColumn = "barangId", entityColumn = "id")
    val barang: Barang,
    @Relation(parentColumn = "id", entityColumn = "pesananId")
    val riwayatStatus: List<RiwayatStatus>,
    @Relation(parentColumn = "id", entityColumn = "pesananId")
    val pembayaran: Pembayaran? = null
)
