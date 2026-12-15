package com.servistrack.app.data.repository

import com.servistrack.app.data.local.dao.PembayaranDao
import com.servistrack.app.data.local.entity.Pembayaran

class PembayaranRepository(private val dao: PembayaranDao) {
    suspend fun simpan(pembayaran: Pembayaran): Long = dao.insert(pembayaran)

    suspend fun detail(pesananId: Long): Pembayaran? = dao.findByPesanan(pesananId)
}
